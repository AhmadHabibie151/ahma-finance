package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlists")
data class WishlistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val target: Long,
    val saved: Long,
    val priority: String = PRIORITY_MEDIUM, // "high", "medium", "low"
    val deadlineDate: String? = null, // yyyy-MM-dd optional
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val PRIORITY_HIGH = "high"
        const val PRIORITY_MEDIUM = "medium"
        const val PRIORITY_LOW = "low"
    }
}
