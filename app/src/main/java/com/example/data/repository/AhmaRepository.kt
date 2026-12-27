package com.example.data.repository

import com.example.data.local.AhmaDao
import com.example.data.local.AhmaDatabase
import com.example.data.model.BackupPayload
import com.example.data.model.BackupSavingsGoalDto
import com.example.data.model.BackupTransactionDto
import com.example.data.model.BackupWalletDto
import com.example.data.model.BackupWishlistDto
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WishlistEntity
import com.example.ui.util.CurrencyUtils
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed interface RestoreResult {
    data object Success : RestoreResult
    data object InvalidFormat : RestoreResult
    data object ReadError : RestoreResult
}

data class SavingResult(
    val updated: WishlistEntity,
    val justAchievedTarget: Boolean,
)

data class GoalDepositResult(
    val updated: SavingsGoalEntity,
    val justAchievedTarget: Boolean,
)

class AhmaRepository(private val dao: AhmaDao) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(BackupPayload::class.java).indent("  ")

    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val wishlists: Flow<List<WishlistEntity>> = dao.observeWishlists()
    val wallets: Flow<List<WalletEntity>> = dao.observeWallets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()

    suspend fun addTransaction(
        type: String,
        amount: Long,
        category: String,
        note: String,
        walletId: String,
        date: String = CurrencyUtils.getTodayIso(),
    ) {
        val normalizedType = if (type == "in") "in" else "out"
        val cleanNote = note.trim().ifEmpty { category }
        val entity = TransactionEntity(
            id = "t_${System.currentTimeMillis()}",
            type = normalizedType,
            amount = amount,
            category = category,
            note = cleanNote,
            date = date,
            walletId = walletId.ifBlank { TransactionEntity.DEFAULT_WALLET_ID },
            createdAt = System.currentTimeMillis(),
        )
        dao.insertTransaction(entity)
    }

    suspend fun updateTransaction(entity: TransactionEntity) {
        val cleanNote = entity.note.trim().ifEmpty { entity.category }
        dao.updateTransaction(
            entity.copy(
                note = cleanNote,
                walletId = entity.walletId.ifBlank { TransactionEntity.DEFAULT_WALLET_ID },
            )
        )
    }

    suspend fun restoreTransaction(entity: TransactionEntity) {
        dao.insertTransaction(entity)
    }

    suspend fun deleteTransaction(id: String) {
        dao.deleteTransactionById(id)
    }

    suspend fun addWishlist(
        name: String,
        target: Long,
        saved: Long,
        priority: String,
        deadlineDate: String?,
    ) {
        val entity = WishlistEntity(
            id = "w_${System.currentTimeMillis()}",
            name = name.trim(),
            target = target,
            saved = saved.coerceAtLeast(0L),
            priority = priority,
            deadlineDate = deadlineDate?.takeIf { it.isNotBlank() },
            createdAt = System.currentTimeMillis(),
        )
        dao.insertWishlist(entity)
    }

    suspend fun updateWishlist(entity: WishlistEntity): SavingResult {
        val existing = dao.getWishlistById(entity.id)
        val wasDone = existing != null && existing.target > 0L && existing.saved >= existing.target
        val cleaned = entity.copy(
            name = entity.name.trim(),
            saved = entity.saved.coerceAtLeast(0L),
            deadlineDate = entity.deadlineDate?.takeIf { it.isNotBlank() },
        )
        dao.updateWishlist(cleaned)
        val nowDone = cleaned.target > 0L && cleaned.saved >= cleaned.target
        return SavingResult(updated = cleaned, justAchievedTarget = !wasDone && nowDone)
    }

    suspend fun restoreWishlist(entity: WishlistEntity) {
        dao.insertWishlist(entity)
    }

    suspend fun deleteWishlist(id: String) {
        dao.deleteWishlistById(id)
    }

    suspend fun addSavingToWishlist(
        wishlistId: String,
        amount: Long,
        walletId: String,
        recordAsTransaction: Boolean,
    ): SavingResult? {
        val existing = dao.getWishlistById(wishlistId) ?: return null
        val wasDone = existing.target > 0L && existing.saved >= existing.target
        val tx = if (recordAsTransaction) {
            TransactionEntity(
                id = "t_${System.currentTimeMillis()}",
                type = "out",
                amount = amount,
                category = "Tabungan",
                note = "Nabung: ${existing.name}",
                date = CurrencyUtils.getTodayIso(),
                walletId = walletId.ifBlank { TransactionEntity.DEFAULT_WALLET_ID },
                createdAt = System.currentTimeMillis(),
            )
        } else {
            null
        }
        val updated = dao.addSavingToWishlist(wishlistId, amount, tx) ?: return null
        val nowDone = updated.target > 0L && updated.saved >= updated.target
        return SavingResult(updated = updated, justAchievedTarget = !wasDone && nowDone)
    }

    suspend fun depositToSavingsGoal(
        goalId: String,
        amount: Long,
        walletId: String,
        recordAsTransaction: Boolean,
    ): GoalDepositResult? {
        val existing = dao.getSavingsGoalById(goalId) ?: return null
        val wasDone = existing.target > 0L && existing.balance >= existing.target
        val tx = if (recordAsTransaction) {
            TransactionEntity(
                id = "t_${System.currentTimeMillis()}",
                type = "out",
                amount = amount,
                category = "Tabungan",
                note = "Setor: ${existing.name}",
                date = CurrencyUtils.getTodayIso(),
                walletId = walletId.ifBlank { TransactionEntity.DEFAULT_WALLET_ID },
                createdAt = System.currentTimeMillis(),
            )
        } else {
            null
        }
        val updated = dao.depositToSavingsGoal(goalId, amount, tx) ?: return null
        val nowDone = updated.target > 0L && updated.balance >= updated.target
        return GoalDepositResult(updated = updated, justAchievedTarget = !wasDone && nowDone)
    }

    suspend fun saveSavingsGoal(name: String, target: Long, balance: Long, kind: String, existingId: String? = null) {
        val entity = SavingsGoalEntity(
            id = existingId ?: "sg_${System.currentTimeMillis()}",
            name = name.trim(),
            target = target,
            balance = balance.coerceAtLeast(0L),
            kind = kind,
            createdAt = if (existingId != null) 1L else System.currentTimeMillis(),
        )
        dao.insertSavingsGoal(entity)
    }

    suspend fun addWallet(name: String, iconKey: String, colorKey: String) {
        val entity = WalletEntity(
            id = "w_${System.currentTimeMillis()}",
            name = name.trim(),
            iconKey = iconKey,
            colorKey = colorKey,
            createdAt = System.currentTimeMillis(),
        )
        dao.insertWallet(entity)
    }

    suspend fun deleteWallet(walletId: String, fallbackWalletId: String) {
        dao.deleteWalletAndReassign(walletId, fallbackWalletId)
    }

    suspend fun buildBackupJson(): String = withContext(Dispatchers.Default) {
        val txList = dao.getAllTransactionsOnce().map {
            BackupTransactionDto(
                id = it.id,
                type = it.type,
                amount = it.amount,
                category = it.category,
                note = it.note,
                date = it.date,
                walletId = it.walletId,
            )
        }
        val wlList = dao.getAllWishlistsOnce().map {
            BackupWishlistDto(
                id = it.id,
                name = it.name,
                target = it.target,
                saved = it.saved,
                priority = it.priority,
                deadlineDate = it.deadlineDate,
            )
        }
        val walletList = dao.getAllWalletsOnce().map {
            BackupWalletDto(
                id = it.id,
                name = it.name,
                iconKey = it.iconKey,
                colorKey = it.colorKey,
            )
        }
        val savingsList = dao.getAllSavingsGoalsOnce().map {
            BackupSavingsGoalDto(
                id = it.id,
                name = it.name,
                target = it.target,
                balance = it.balance,
                kind = it.kind,
            )
        }
        backupAdapter.toJson(
            BackupPayload(
                transactions = txList,
                wishlists = wlList,
                wallets = walletList,
                savingsGoals = savingsList,
            )
        )
    }

    suspend fun buildExportCsv(): String = withContext(Dispatchers.Default) {
        val txList = dao.getAllTransactionsOnce()
        val walletMap = dao.getAllWalletsOnce().associateBy { it.id }
        buildString {
            appendLine("Tanggal,Jenis,Dompet,Kategori,Nominal,Catatan")
            for (tx in txList) {
                val typeLabel = if (tx.type == "in") "Masuk" else "Keluar"
                val walletName = walletMap[tx.walletId]?.name ?: "Tunai"
                append(escapeCsv(tx.date))
                append(',')
                append(escapeCsv(typeLabel))
                append(',')
                append(escapeCsv(walletName))
                append(',')
                append(escapeCsv(tx.category))
                append(',')
                append(tx.amount)
                append(',')
                appendLine(escapeCsv(tx.note))
            }
        }
    }

    suspend fun restoreFromJson(rawJson: String): RestoreResult = withContext(Dispatchers.Default) {
        val payload = try {
            backupAdapter.fromJson(rawJson)
        } catch (_: Exception) {
            return@withContext RestoreResult.ReadError
        } ?: return@withContext RestoreResult.InvalidFormat

        val now = System.currentTimeMillis()
        val walletEntities = payload.wallets
            ?.mapIndexedNotNull { idx, dto ->
                if (dto.id.isBlank() || dto.name.isBlank()) return@mapIndexedNotNull null
                WalletEntity(
                    id = dto.id.trim(),
                    name = dto.name.trim(),
                    iconKey = dto.iconKey.ifBlank { "cash" },
                    colorKey = dto.colorKey.ifBlank { "emerald" },
                    createdAt = idx + 1L,
                )
            }
            ?.takeIf { it.isNotEmpty() }
            ?: AhmaDatabase.DEFAULT_WALLETS

        val savingsEntities = payload.savingsGoals
            ?.mapIndexedNotNull { idx, dto ->
                if (dto.id.isBlank() || dto.name.isBlank() || dto.target <= 0L) return@mapIndexedNotNull null
                SavingsGoalEntity(
                    id = dto.id.trim(),
                    name = dto.name.trim(),
                    target = dto.target,
                    balance = dto.balance.coerceAtLeast(0L),
                    kind = dto.kind.ifBlank { SavingsGoalEntity.KIND_REKSADANA },
                    createdAt = idx + 1L,
                )
            }
            ?.takeIf { it.isNotEmpty() }
            ?: AhmaDatabase.DEFAULT_SAVINGS_GOALS

        val validWalletIds = walletEntities.map { it.id }.toSet()
        val fallbackWalletId = walletEntities.first().id

        val txEntities = payload.transactions.mapIndexedNotNull { idx, dto ->
            val validType = when (dto.type) {
                "in", "out" -> dto.type
                else -> return@mapIndexedNotNull null
            }
            if (dto.id.isBlank() || dto.amount <= 0L || dto.date.isBlank()) {
                return@mapIndexedNotNull null
            }
            val safeWalletId = dto.walletId?.takeIf { it in validWalletIds } ?: fallbackWalletId
            TransactionEntity(
                id = dto.id.trim(),
                type = validType,
                amount = dto.amount,
                category = dto.category.trim().ifEmpty { "Lainnya" },
                note = dto.note.trim().ifEmpty { dto.category.trim().ifEmpty { "Lainnya" } },
                date = dto.date.trim(),
                walletId = safeWalletId,
                createdAt = now - idx,
            )
        }

        val wlEntities = payload.wishlists.mapIndexedNotNull { idx, dto ->
            if (dto.id.isBlank() || dto.name.isBlank() || dto.target <= 0L) {
                return@mapIndexedNotNull null
            }
            val safePriority = when (dto.priority) {
                WishlistEntity.PRIORITY_HIGH, WishlistEntity.PRIORITY_MEDIUM, WishlistEntity.PRIORITY_LOW -> dto.priority
                else -> WishlistEntity.PRIORITY_MEDIUM
            }
            WishlistEntity(
                id = dto.id.trim(),
                name = dto.name.trim(),
                target = dto.target,
                saved = dto.saved.coerceAtLeast(0L),
                priority = safePriority,
                deadlineDate = dto.deadlineDate?.takeIf { it.isNotBlank() },
                createdAt = now - idx,
            )
        }

        if (payload.transactions.isNotEmpty() && txEntities.isEmpty()) {
            return@withContext RestoreResult.InvalidFormat
        }
        if (payload.wishlists.isNotEmpty() && wlEntities.isEmpty()) {
            return@withContext RestoreResult.InvalidFormat
        }

        dao.replaceAll(txEntities, wlEntities, walletEntities, savingsEntities)
        RestoreResult.Success
    }

    private fun escapeCsv(value: String): String {
        val safe = if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            "'$value"
        } else {
            value
        }
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
