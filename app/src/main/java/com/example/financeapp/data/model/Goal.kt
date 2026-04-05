package com.example.financeapp.data.model

data class Goal(
    val id: Int = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double
)