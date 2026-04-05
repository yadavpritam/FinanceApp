package com.example.financeapp.data.repository

import com.example.financeapp.data.local.TransactionDao
import com.example.financeapp.data.local.TransactionEntity
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.utils.toDomain
import com.example.financeapp.utils.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val dao: TransactionDao
) {

    fun getTransactions(): Flow<List<Transaction>> {
        return dao.getAll().map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun addTransaction(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }
    suspend fun updateTransaction(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        dao.delete(transaction.toEntity())
    }
}