package com.example.ui

import com.example.data.local.BudgetPeriod
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WishlistEntity
import com.example.ui.util.CurrencyUtils

enum class AhmaTab(val badgeLabel: String) {
    HOME("Beranda"),
    WISHLIST("Wishlist"),
    HISTORY("Riwayat"),
}

enum class HistoryFilter {
    TODAY,
    MONTH,
    ALL,
}

data class WalletSummary(
    val wallet: WalletEntity,
    val balance: Long,
)

data class CategoryBreakdown(
    val category: String,
    val amount: Long,
    val fraction: Float,
)

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data class AddTransaction(val type: String, val defaultWalletId: String? = null) : ActiveSheet
    data class EditTransaction(val transaction: TransactionEntity) : ActiveSheet
    data object AddWishlist : ActiveSheet
    data class EditWishlist(val wishlist: WishlistEntity) : ActiveSheet
    data class SaveToWishlist(val wishlist: WishlistEntity) : ActiveSheet
    data object ManageWallets : ActiveSheet
    data object BudgetSettings : ActiveSheet
    data object SecuritySettings : ActiveSheet
    data class EditSavingsGoal(val goal: SavingsGoalEntity?) : ActiveSheet
}

sealed interface AhmaEvent {
    data class Message(val text: String, val isError: Boolean = false) : AhmaEvent
    data class WishlistAchieved(val name: String, val addedMessage: String) : AhmaEvent
    data class TransactionDeleted(val deleted: TransactionEntity) : AhmaEvent
    data class WishlistDeleted(val deleted: WishlistEntity) : AhmaEvent
}

data class AhmaUiState(
    val selectedTab: AhmaTab = AhmaTab.HOME,
    val historyFilter: HistoryFilter = HistoryFilter.TODAY,
    val selectedYearMonth: String = CurrencyUtils.getCurrentYearMonth(),
    val searchQuery: String = "",
    val selectedWalletFilterId: String? = null,
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val todayIso: String = CurrencyUtils.getTodayIso(),
    val todayDisplay: String = CurrencyUtils.getTodayDisplay(),
    val transactions: List<TransactionEntity> = emptyList(),
    val wishlists: List<WishlistEntity> = emptyList(),
    val wallets: List<WalletEntity> = emptyList(),
    val walletSummaries: List<WalletSummary> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val balance: Long = 0L,
    val todayIn: Long = 0L,
    val todayOut: Long = 0L,
    val monthOut: Long = 0L,
    val filteredIn: Long = 0L,
    val filteredOut: Long = 0L,
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val totalWishlistSaved: Long = 0L,
    val totalWishlistTarget: Long = 0L,
    val completedWishlistCount: Int = 0,
    val currentStreakDays: Int = 0,
    val loggedToday: Boolean = false,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val budgetEnabled: Boolean = false,
    val budgetPeriod: BudgetPeriod = BudgetPeriod.MONTHLY,
    val budgetLimit: Long = 1_500_000L,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val hasPasswordLock: Boolean = false,
    val autoLockEnabled: Boolean = true,
    val isLocked: Boolean = false,
) {
    val budgetSpent: Long
        get() = if (budgetPeriod == BudgetPeriod.DAILY) todayOut else monthOut

    val primarySavingsGoal: SavingsGoalEntity?
        get() = savingsGoals.firstOrNull()

    fun walletName(walletId: String): String {
        return wallets.firstOrNull { it.id == walletId }?.name ?: "Tunai"
    }
}
