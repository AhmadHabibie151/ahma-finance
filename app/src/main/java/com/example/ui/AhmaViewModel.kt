package com.example.ui

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.BudgetPeriod
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WishlistEntity
import com.example.data.repository.AhmaRepository
import com.example.data.repository.RestoreResult
import com.example.ui.util.CurrencyUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class FilterControls(
    val tab: AhmaTab = AhmaTab.HOME,
    val historyFilter: HistoryFilter = HistoryFilter.TODAY,
    val selectedYearMonth: String = CurrencyUtils.getCurrentYearMonth(),
    val searchQuery: String = "",
    val selectedWalletFilterId: String? = null,
    val activeSheet: ActiveSheet = ActiveSheet.None,
)

private data class PrefsState(
    val budgetEnabled: Boolean,
    val budgetPeriod: BudgetPeriod,
    val budgetLimit: Long,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val hasPasswordLock: Boolean,
    val autoLockEnabled: Boolean,
    val isLocked: Boolean,
)

private data class DataBundle(
    val transactions: List<TransactionEntity>,
    val wishlists: List<WishlistEntity>,
    val wallets: List<WalletEntity>,
    val savingsGoals: List<SavingsGoalEntity>,
)

class AhmaViewModel(
    private val repository: AhmaRepository,
    private val appPreferences: AppPreferences,
) : ViewModel() {

    private val controls = MutableStateFlow(FilterControls())
    private val prefsState = MutableStateFlow(
        PrefsState(
            budgetEnabled = appPreferences.readBudgetEnabled(),
            budgetPeriod = appPreferences.readBudgetPeriod(),
            budgetLimit = appPreferences.readBudgetLimit(),
            reminderEnabled = appPreferences.readReminderEnabled(),
            reminderHour = appPreferences.readReminderHour(),
            reminderMinute = appPreferences.readReminderMinute(),
            hasPasswordLock = appPreferences.hasPasswordLock(),
            autoLockEnabled = appPreferences.readAutoLockEnabled(),
            isLocked = appPreferences.hasPasswordLock(),
        )
    )

    private val eventChannel = Channel<AhmaEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private val dataFlow = combine(
        repository.transactions,
        repository.wishlists,
        repository.wallets,
        repository.savingsGoals,
    ) { txList, wlList, wallets, savings ->
        DataBundle(txList, wlList, wallets, savings)
    }

    val uiState: StateFlow<AhmaUiState> = combine(
        dataFlow,
        controls,
        prefsState,
    ) { bundle, ctrl, prefs ->
        val txList = bundle.transactions
        val wlList = bundle.wishlists
        val wallets = bundle.wallets
        val savings = bundle.savingsGoals

        val todayIso = CurrencyUtils.getTodayIso()
        val currentMonth = CurrencyUtils.getCurrentYearMonth()
        val walletMap = wallets.associateBy { it.id }

        val walletBalances = mutableMapOf<String, Long>()
        wallets.forEach { walletBalances[it.id] = 0L }

        val activeDates = mutableSetOf<String>()
        var totalBalance = 0L
        var todayIn = 0L
        var todayOut = 0L
        var monthOut = 0L

        for (tx in txList) {
            activeDates.add(tx.date)
            val delta = if (tx.type == "in") tx.amount else -tx.amount
            totalBalance += delta
            if (walletBalances.containsKey(tx.walletId)) {
                walletBalances[tx.walletId] = (walletBalances[tx.walletId] ?: 0L) + delta
            }
            if (tx.date == todayIso) {
                if (tx.type == "in") todayIn += tx.amount else todayOut += tx.amount
            }
            if (tx.type == "out" && tx.date.startsWith(currentMonth)) {
                monthOut += tx.amount
            }
        }

        // Daily Logging Streak
        val loggedToday = todayIso in activeDates
        var streak = 0
        var cursor = if (loggedToday) todayIso else CurrencyUtils.shiftIsoDate(todayIso, -1)
        while (cursor in activeDates && streak < 3650) {
            streak += 1
            cursor = CurrencyUtils.shiftIsoDate(cursor, -1)
        }

        val walletSummaries = wallets.map { wallet ->
            WalletSummary(
                wallet = wallet,
                balance = walletBalances[wallet.id] ?: 0L,
            )
        }

        val activeWalletFilter = ctrl.selectedWalletFilterId?.takeIf { it in walletMap }
        val homeTxSource = if (activeWalletFilter != null) {
            txList.filter { it.walletId == activeWalletFilter }
        } else {
            txList
        }

        val periodFiltered = when (ctrl.historyFilter) {
            HistoryFilter.TODAY -> txList.filter { it.date == todayIso }
            HistoryFilter.MONTH -> txList.filter { it.date.startsWith(ctrl.selectedYearMonth) }
            HistoryFilter.ALL -> txList
        }

        val query = ctrl.searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            periodFiltered
        } else {
            periodFiltered.filter { tx ->
                val walletName = walletMap[tx.walletId]?.name ?: ""
                tx.note.contains(query, ignoreCase = true) ||
                    tx.category.contains(query, ignoreCase = true) ||
                    walletName.contains(query, ignoreCase = true)
            }
        }

        var filteredIn = 0L
        var filteredOut = 0L
        val expenseByCategory = mutableMapOf<String, Long>()
        for (tx in filtered) {
            if (tx.type == "in") {
                filteredIn += tx.amount
            } else {
                filteredOut += tx.amount
                expenseByCategory[tx.category] = (expenseByCategory[tx.category] ?: 0L) + tx.amount
            }
        }

        val breakdown = if (filteredOut > 0L) {
            expenseByCategory.entries
                .sortedByDescending { it.value }
                .map { (cat, amt) ->
                    CategoryBreakdown(
                        category = cat,
                        amount = amt,
                        fraction = (amt.toFloat() / filteredOut.toFloat()).coerceIn(0f, 1f),
                    )
                }
        } else {
            emptyList()
        }

        val sortedWishlists = wlList.sortedWith(
            compareBy<WishlistEntity>(
                { it.target > 0L && it.saved >= it.target },
                { priorityRank(it.priority) },
                { it.deadlineDate ?: "9999-12-31" },
                { -it.createdAt },
            )
        )

        var wlSaved = 0L
        var wlTarget = 0L
        var wlDone = 0
        for (wl in wlList) {
            wlSaved += wl.saved
            wlTarget += wl.target
            if (wl.target > 0L && wl.saved >= wl.target) wlDone++
        }

        AhmaUiState(
            selectedTab = ctrl.tab,
            historyFilter = ctrl.historyFilter,
            selectedYearMonth = ctrl.selectedYearMonth,
            searchQuery = ctrl.searchQuery,
            selectedWalletFilterId = activeWalletFilter,
            activeSheet = ctrl.activeSheet,
            todayIso = todayIso,
            todayDisplay = CurrencyUtils.getTodayDisplay(),
            transactions = txList,
            wishlists = sortedWishlists,
            wallets = wallets,
            walletSummaries = walletSummaries,
            savingsGoals = savings,
            balance = totalBalance,
            todayIn = todayIn,
            todayOut = todayOut,
            monthOut = monthOut,
            filteredIn = filteredIn,
            filteredOut = filteredOut,
            categoryBreakdown = breakdown,
            totalWishlistSaved = wlSaved,
            totalWishlistTarget = wlTarget,
            completedWishlistCount = wlDone,
            currentStreakDays = streak,
            loggedToday = loggedToday,
            recentTransactions = homeTxSource.take(5),
            filteredTransactions = filtered,
            budgetEnabled = prefs.budgetEnabled,
            budgetPeriod = prefs.budgetPeriod,
            budgetLimit = prefs.budgetLimit,
            reminderEnabled = prefs.reminderEnabled,
            reminderHour = prefs.reminderHour,
            reminderMinute = prefs.reminderMinute,
            hasPasswordLock = prefs.hasPasswordLock,
            autoLockEnabled = prefs.autoLockEnabled,
            isLocked = prefs.isLocked,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AhmaUiState(),
    )

    private fun priorityRank(priority: String): Int = when (priority) {
        WishlistEntity.PRIORITY_HIGH -> 0
        WishlistEntity.PRIORITY_MEDIUM -> 1
        else -> 2
    }

    fun selectTab(tab: AhmaTab) {
        controls.value = controls.value.copy(tab = tab)
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        controls.value = controls.value.copy(historyFilter = filter)
    }

    fun shiftMonth(delta: Int) {
        val next = CurrencyUtils.shiftYearMonth(controls.value.selectedYearMonth, delta)
        controls.value = controls.value.copy(selectedYearMonth = next)
    }

    fun updateSearchQuery(query: String) {
        controls.value = controls.value.copy(searchQuery = query)
    }

    fun toggleWalletFilter(walletId: String) {
        val current = controls.value.selectedWalletFilterId
        controls.value = controls.value.copy(
            selectedWalletFilterId = if (current == walletId) null else walletId
        )
    }

    fun openAddTransaction(type: String) {
        val normalized = if (type == "in") "in" else "out"
        controls.value = controls.value.copy(
            activeSheet = ActiveSheet.AddTransaction(
                type = normalized,
                defaultWalletId = controls.value.selectedWalletFilterId,
            )
        )
    }

    fun openEditTransaction(item: TransactionEntity) {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.EditTransaction(item))
    }

    fun openAddWishlist() {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.AddWishlist)
    }

    fun openEditWishlist(item: WishlistEntity) {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.EditWishlist(item))
    }

    fun openSaveToWishlist(item: WishlistEntity) {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.SaveToWishlist(item))
    }

    fun openManageWallets() {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.ManageWallets)
    }

    fun openBudgetSettings() {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.BudgetSettings)
    }

    fun openSecuritySettings() {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.SecuritySettings)
    }

    fun openEditSavingsGoal(goal: SavingsGoalEntity?) {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.EditSavingsGoal(goal))
    }

    fun dismissSheet() {
        controls.value = controls.value.copy(activeSheet = ActiveSheet.None)
    }

    // Security & Local SHA-256 Lock
    fun unlock(password: String): Boolean {
        val ok = appPreferences.verifyPassword(password)
        if (ok) {
            prefsState.value = prefsState.value.copy(isLocked = false)
        }
        return ok
    }

    fun lockNow() {
        if (appPreferences.hasPasswordLock()) {
            dismissSheet()
            prefsState.value = prefsState.value.copy(isLocked = true)
        }
    }

    fun onAppBackgrounded() {
        if (appPreferences.hasPasswordLock() && appPreferences.readAutoLockEnabled()) {
            dismissSheet()
            prefsState.value = prefsState.value.copy(isLocked = true)
        }
    }

    fun setAutoLockEnabled(enabled: Boolean) {
        appPreferences.saveAutoLockEnabled(enabled)
        prefsState.value = prefsState.value.copy(autoLockEnabled = enabled)
    }

    fun setOrChangePassword(oldPassword: String?, newPassword: String, confirmPassword: String): String? {
        if (appPreferences.hasPasswordLock()) {
            if (oldPassword == null || !appPreferences.verifyPassword(oldPassword)) {
                return "Password lama salah"
            }
        }
        if (newPassword.length < 4) {
            return "Password minimal 4 karakter"
        }
        if (newPassword != confirmPassword) {
            return "Konfirmasi password tidak cocok"
        }
        appPreferences.savePasswordLock(newPassword)
        prefsState.value = prefsState.value.copy(hasPasswordLock = true)
        dismissSheet()
        emitMessage("Password lokal berhasil disimpan!")
        return null
    }

    fun resetPassword() {
        appPreferences.clearPasswordLock()
        prefsState.value = prefsState.value.copy(hasPasswordLock = false, isLocked = false)
        dismissSheet()
        emitMessage("Password lokal direset")
    }

    // Transactions
    fun submitTransaction(
        type: String,
        amount: Long,
        category: String,
        note: String,
        walletId: String,
    ) {
        if (amount <= 0L) {
            emitMessage("Masukkan nominal yang valid", isError = true)
            return
        }
        viewModelScope.launch {
            repository.addTransaction(type, amount, category, note, walletId)
            dismissSheet()
            val msg = if (type == "in") "Uang masuk dicatat!" else "Pengeluaran dicatat!"
            emitMessage(msg)
        }
    }

    fun updateTransaction(
        original: TransactionEntity,
        type: String,
        amount: Long,
        category: String,
        note: String,
        walletId: String,
    ) {
        if (amount <= 0L) {
            emitMessage("Masukkan nominal yang valid", isError = true)
            return
        }
        viewModelScope.launch {
            repository.updateTransaction(
                original.copy(
                    type = if (type == "in") "in" else "out",
                    amount = amount,
                    category = category,
                    note = note,
                    walletId = walletId,
                )
            )
            dismissSheet()
            emitMessage("Transaksi diperbarui!")
        }
    }

    fun deleteTransaction(item: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(item.id)
            if (controls.value.activeSheet is ActiveSheet.EditTransaction) {
                dismissSheet()
            }
            eventChannel.send(AhmaEvent.TransactionDeleted(item))
        }
    }

    fun undoDeleteTransaction(item: TransactionEntity) {
        viewModelScope.launch {
            repository.restoreTransaction(item)
        }
    }

    // Wishlists
    fun submitWishlist(
        name: String,
        target: Long,
        saved: Long,
        priority: String,
        deadlineDate: String?,
    ) {
        if (name.isBlank() || target <= 0L) {
            emitMessage("Isi nama dan harga target", isError = true)
            return
        }
        viewModelScope.launch {
            repository.addWishlist(name, target, saved, priority, deadlineDate)
            dismissSheet()
            if (saved >= target) {
                eventChannel.send(
                    AhmaEvent.WishlistAchieved(
                        name = name.trim(),
                        addedMessage = "Target ${name.trim()} tercapai 100%!",
                    )
                )
            } else {
                emitMessage("Wishlist ditambahkan!")
            }
        }
    }

    fun updateWishlist(
        original: WishlistEntity,
        name: String,
        target: Long,
        saved: Long,
        priority: String,
        deadlineDate: String?,
    ) {
        if (name.isBlank() || target <= 0L) {
            emitMessage("Isi nama dan harga target", isError = true)
            return
        }
        viewModelScope.launch {
            val result = repository.updateWishlist(
                original.copy(
                    name = name,
                    target = target,
                    saved = saved,
                    priority = priority,
                    deadlineDate = deadlineDate,
                )
            )
            dismissSheet()
            if (result.justAchievedTarget) {
                eventChannel.send(
                    AhmaEvent.WishlistAchieved(
                        name = result.updated.name,
                        addedMessage = "Target ${result.updated.name} tercapai 100%!",
                    )
                )
            } else {
                emitMessage("Wishlist diperbarui!")
            }
        }
    }

    fun deleteWishlist(item: WishlistEntity) {
        viewModelScope.launch {
            repository.deleteWishlist(item.id)
            if (controls.value.activeSheet is ActiveSheet.EditWishlist) {
                dismissSheet()
            }
            eventChannel.send(AhmaEvent.WishlistDeleted(item))
        }
    }

    fun undoDeleteWishlist(item: WishlistEntity) {
        viewModelScope.launch {
            repository.restoreWishlist(item)
        }
    }

    fun submitSaveToWishlist(
        wishlistId: String,
        amount: Long,
        walletId: String,
        recordAsTransaction: Boolean,
    ) {
        if (amount <= 0L) {
            emitMessage("Masukkan nominal tabungan", isError = true)
            return
        }
        viewModelScope.launch {
            val result = repository.addSavingToWishlist(wishlistId, amount, walletId, recordAsTransaction)
            dismissSheet()
            if (result != null) {
                if (result.justAchievedTarget) {
                    eventChannel.send(
                        AhmaEvent.WishlistAchieved(
                            name = result.updated.name,
                            addedMessage = "Target ${result.updated.name} tercapai 100%!",
                        )
                    )
                } else {
                    emitMessage("+${CurrencyUtils.formatRp(amount)} masuk ke ${result.updated.name}!")
                }
            }
        }
    }

    // Savings Goal / Reksa Dana quick deposit
    fun quickDepositToSavings(goal: SavingsGoalEntity, amount: Long) {
        if (amount <= 0L) return
        val defaultWallet = uiState.value.selectedWalletFilterId
            ?: uiState.value.wallets.firstOrNull()?.id
            ?: TransactionEntity.DEFAULT_WALLET_ID
        viewModelScope.launch {
            val result = repository.depositToSavingsGoal(
                goalId = goal.id,
                amount = amount,
                walletId = defaultWallet,
                recordAsTransaction = true,
            )
            if (result != null) {
                if (result.justAchievedTarget) {
                    emitMessage("Target ${result.updated.name} tercapai 100%!")
                } else {
                    emitMessage("+${CurrencyUtils.formatRp(amount)} disetor ke ${result.updated.name}!")
                }
            }
        }
    }

    fun saveSavingsGoal(name: String, target: Long, balance: Long, kind: String, existingId: String?) {
        if (name.isBlank() || target <= 0L) {
            emitMessage("Isi nama dan harga target", isError = true)
            return
        }
        viewModelScope.launch {
            repository.saveSavingsGoal(name, target, balance, kind, existingId)
            dismissSheet()
            emitMessage("Target tabungan disimpan!")
        }
    }

    // Wallets
    fun addWallet(name: String, iconKey: String, colorKey: String) {
        if (name.isBlank()) {
            emitMessage("Isi nama dompet dulu", isError = true)
            return
        }
        viewModelScope.launch {
            repository.addWallet(name, iconKey, colorKey)
            emitMessage("Dompet \"$name\" ditambahkan!")
        }
    }

    fun deleteWallet(wallet: WalletEntity) {
        val allWallets = uiState.value.wallets
        if (allWallets.size <= 1) {
            emitMessage("Minimal harus ada 1 dompet", isError = true)
            return
        }
        val fallback = allWallets.firstOrNull { it.id != wallet.id } ?: return
        viewModelScope.launch {
            repository.deleteWallet(wallet.id, fallback.id)
            if (controls.value.selectedWalletFilterId == wallet.id) {
                controls.value = controls.value.copy(selectedWalletFilterId = null)
            }
            emitMessage("Dompet dihapus")
        }
    }

    // Budgets
    fun saveBudget(enabled: Boolean, period: BudgetPeriod, limit: Long) {
        if (enabled && limit <= 0L) {
            emitMessage("Masukkan nominal yang valid", isError = true)
            return
        }
        val safeLimit = if (limit > 0L) limit else 1_500_000L
        appPreferences.saveBudget(enabled, period, safeLimit)
        prefsState.value = prefsState.value.copy(
            budgetEnabled = enabled,
            budgetPeriod = period,
            budgetLimit = safeLimit,
        )
        dismissSheet()
        emitMessage("Batas budget disimpan!")
    }

    // Reminder
    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        appPreferences.saveReminder(enabled, hour, minute)
        prefsState.value = prefsState.value.copy(
            reminderEnabled = enabled,
            reminderHour = hour,
            reminderMinute = minute,
        )
    }

    fun showInfoError(text: String) {
        emitMessage(text, isError = true)
    }

    // Backup / Export / Restore
    fun writeBackupJson(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    val json = repository.buildBackupJson()
                    contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } != null
                } catch (_: Exception) {
                    false
                }
            }
            if (success) emitMessage("Backup JSON berhasil disimpan!")
            else emitMessage("Gagal menyimpan file backup", isError = true)
        }
    }

    fun writeExportCsv(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    val csv = repository.buildExportCsv()
                    contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } != null
                } catch (_: Exception) {
                    false
                }
            }
            if (success) emitMessage("File CSV berhasil disimpan!")
            else emitMessage("Gagal menyimpan file CSV", isError = true)
        }
    }

    fun restoreBackupJson(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val raw = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (raw == null) {
                emitMessage("Gagal membaca file JSON", isError = true)
                return@launch
            }
            when (repository.restoreFromJson(raw)) {
                RestoreResult.Success -> emitMessage("Backup berhasil dipulihkan!")
                RestoreResult.InvalidFormat -> emitMessage("Format file backup tidak cocok", isError = true)
                RestoreResult.ReadError -> emitMessage("Gagal membaca file JSON", isError = true)
            }
        }
    }

    private fun emitMessage(text: String, isError: Boolean = false) {
        viewModelScope.launch {
            eventChannel.send(AhmaEvent.Message(text, isError))
        }
    }

    class Factory(
        private val repository: AhmaRepository,
        private val appPreferences: AppPreferences,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AhmaViewModel::class.java)) {
                return AhmaViewModel(repository, appPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
