package com.example.financeapp.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.data.model.TransactionType
import com.example.financeapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repo: TransactionRepository
) : ViewModel() {

    val transactions = repo.getTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val totalIncome = transactions.map { list ->
        list.filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
    }

    val totalExpense = transactions.map { list ->
        list.filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
    }

    val balance = combine(totalIncome, totalExpense) { income, expense ->
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0.0)

    @RequiresApi(Build.VERSION_CODES.O)
    val weeklyData = transactions
        .map { list ->

            val days = MutableList(7) { 0.0 }

            list.filter { it.type == TransactionType.EXPENSE }
                .forEach { transaction ->

                    val index = (transaction.date.dayOfWeek.value % 7).coerceIn(0, 6)

                    days[index] += transaction.amount
                }

            days.map { it.toFloat() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val savingsProgress = combine(totalIncome, totalExpense) { income, expense ->
        val savings = income - expense
        val goal = 5000.0

        (savings / goal).coerceIn(0.0, 1.0).toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0f)

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repo.addTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repo.updateTransaction(transaction)
        }
    }

    fun getTransactionById(id: Long): Transaction?{
        return  transactions.value.find { it.id==id }


    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repo.deleteTransaction(transaction)
        }
    }

}