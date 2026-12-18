package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String = "",
    val tenantName: String,
    val phone: String = "",
    val monthlyRent: Double,
    val dueAmount: Double = 0.0,
    val advanceAmount: Double = 0.0,
    val photoPath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
