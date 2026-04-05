package com.example.financeapp.data.model

import java.time.LocalDate

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: LocalDate,
    val note: String? = null
)

enum class TransactionType {
    INCOME,
    EXPENSE
}