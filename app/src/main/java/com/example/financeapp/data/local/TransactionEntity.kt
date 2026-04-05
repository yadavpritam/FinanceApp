package com.example.financeapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: Long,
    val amount: Double,
    val type: String,
    val category: String,
    val date: LocalDate,
    val note: String?
)