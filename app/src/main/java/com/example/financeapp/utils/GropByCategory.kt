package com.example.financeapp.utils

import com.example.financeapp.data.model.Transaction
import com.example.financeapp.data.model.TransactionType

fun List<Transaction>.groupByCategory(): Map<String, Double> {
    return this.filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
}