package com.example.financeapp.utils

import com.example.financeapp.data.local.TransactionEntity
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.data.model.TransactionType

fun TransactionEntity.toDomain(): Transaction{
    return Transaction(
        id =id,
        amount =amount,
        type = TransactionType.valueOf(type),
        category = category,
        date = date,
        note = note
    )
   

}
fun Transaction.toEntity(): TransactionEntity{
    return TransactionEntity(
        id = id,
        amount = amount,
        type = type.name,
        category = category,
        date = date,
        note = note
    )
}