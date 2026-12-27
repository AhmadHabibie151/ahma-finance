package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WishlistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AhmaDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM wishlists ORDER BY createdAt DESC")
    fun observeWishlists(): Flow<List<WishlistEntity>>

    @Query("SELECT * FROM wallets ORDER BY createdAt ASC")
    fun observeWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM savings_goals ORDER BY createdAt ASC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM wishlists ORDER BY createdAt DESC")
    suspend fun getAllWishlistsOnce(): List<WishlistEntity>

    @Query("SELECT * FROM wallets ORDER BY createdAt ASC")
    suspend fun getAllWalletsOnce(): List<WalletEntity>

    @Query("SELECT * FROM savings_goals ORDER BY createdAt ASC")
    suspend fun getAllSavingsGoalsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: TransactionEntity)

    @Update
    suspend fun updateTransaction(item: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    @Query("UPDATE transactions SET walletId = :newWalletId WHERE walletId = :oldWalletId")
    suspend fun reassignTransactionsWallet(oldWalletId: String, newWalletId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistEntity)

    @Update
    suspend fun updateWishlist(item: WishlistEntity)

    @Query("SELECT * FROM wishlists WHERE id = :id LIMIT 1")
    suspend fun getWishlistById(id: String): WishlistEntity?

    @Query("DELETE FROM wishlists WHERE id = :id")
    suspend fun deleteWishlistById(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(item: WalletEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallets(items: List<WalletEntity>)

    @Query("DELETE FROM wallets WHERE id = :id")
    suspend fun deleteWalletById(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(item: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(items: List<SavingsGoalEntity>)

    @Update
    suspend fun updateSavingsGoal(item: SavingsGoalEntity)

    @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
    suspend fun getSavingsGoalById(id: String): SavingsGoalEntity?

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: String)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM wishlists")
    suspend fun clearWishlists()

    @Query("DELETE FROM wallets")
    suspend fun clearWallets()

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlists(items: List<WishlistEntity>)

    @Transaction
    suspend fun replaceAll(
        transactions: List<TransactionEntity>,
        wishlists: List<WishlistEntity>,
        wallets: List<WalletEntity>,
        savingsGoals: List<SavingsGoalEntity>,
    ) {
        clearTransactions()
        clearWishlists()
        clearWallets()
        clearSavingsGoals()
        insertWallets(wallets)
        insertSavingsGoals(savingsGoals)
        insertTransactions(transactions)
        insertWishlists(wishlists)
    }

    @Transaction
    suspend fun addSavingToWishlist(
        wishlistId: String,
        amount: Long,
        transactionToInsert: TransactionEntity?,
    ): WishlistEntity? {
        val existing = getWishlistById(wishlistId) ?: return null
        val updated = existing.copy(saved = existing.saved + amount)
        updateWishlist(updated)
        if (transactionToInsert != null) {
            insertTransaction(transactionToInsert)
        }
        return updated
    }

    @Transaction
    suspend fun depositToSavingsGoal(
        goalId: String,
        amount: Long,
        transactionToInsert: TransactionEntity?,
    ): SavingsGoalEntity? {
        val existing = getSavingsGoalById(goalId) ?: return null
        val updated = existing.copy(balance = existing.balance + amount)
        updateSavingsGoal(updated)
        if (transactionToInsert != null) {
            insertTransaction(transactionToInsert)
        }
        return updated
    }

    @Transaction
    suspend fun deleteWalletAndReassign(walletId: String, fallbackWalletId: String) {
        reassignTransactionsWallet(walletId, fallbackWalletId)
        deleteWalletById(walletId)
    }
}
