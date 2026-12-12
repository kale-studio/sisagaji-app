package com.sisagaji.app.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun insert(transaction: TransactionEntity) = dao.insertTransaction(transaction)

    suspend fun update(transaction: TransactionEntity) = dao.updateTransaction(transaction)

    suspend fun delete(transaction: TransactionEntity) = dao.deleteTransaction(transaction)
}
