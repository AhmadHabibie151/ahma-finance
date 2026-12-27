package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val target: Long,
    val balance: Long,
    val kind: String = KIND_REKSADANA, // "reksadana" or "tabungan"
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val KIND_REKSADANA = "reksadana"
        const val KIND_TABUNGAN = "tabungan"
    }
}
