package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupWalletDto(
    val id: String,
    val name: String,
    val iconKey: String = "cash",
    val colorKey: String = "emerald",
)

@JsonClass(generateAdapter = true)
data class BackupSavingsGoalDto(
    val id: String,
    val name: String,
    val target: Long,
    val balance: Long,
    val kind: String = "reksadana",
)

@JsonClass(generateAdapter = true)
data class BackupTransactionDto(
    val id: String,
    val type: String,
    val amount: Long,
    val category: String,
    val note: String,
    val date: String,
    val walletId: String? = null,
)

@JsonClass(generateAdapter = true)
data class BackupWishlistDto(
    val id: String,
    val name: String,
    val target: Long,
    val saved: Long,
    val priority: String? = null,
    val deadlineDate: String? = null,
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val transactions: List<BackupTransactionDto>,
    val wishlists: List<BackupWishlistDto>,
    val wallets: List<BackupWalletDto>? = null,
    val savingsGoals: List<BackupSavingsGoalDto>? = null,
)
