package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    INCOME,
    EXPENSE
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = TransactionType.INCOME.name,
    val title: String,
    val category: String = "",
    val amount: Double,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    val isIncome: Boolean
        get() = type == TransactionType.INCOME.name
}
