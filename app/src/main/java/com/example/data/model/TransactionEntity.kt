package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String, // "in" or "out"
    val amount: Long,
    val category: String,
    val note: String,
    val date: String, // yyyy-MM-dd
    val walletId: String = DEFAULT_WALLET_ID,
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val DEFAULT_WALLET_ID = "w_tunai"
    }
}
