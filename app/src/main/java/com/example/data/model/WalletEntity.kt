package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String, // "cash", "bank", "ewallet", "card"
    val colorKey: String, // "emerald", "sky", "violet", "amber"
    val createdAt: Long = System.currentTimeMillis(),
)
