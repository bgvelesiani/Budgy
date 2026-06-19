package com.gvelesiani.budgy.domain.repository

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(): Flow<List<Transaction>>
    fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>>
    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>>
    fun searchTransactions(query: String): Flow<List<Transaction>>
    fun getTransactionsByCategoryAndMonth(categoryId: Long, month: Int, year: Int): Flow<List<Transaction>>
    fun getTotalByTypeAndMonth(type: TransactionType, month: Int, year: Int): Flow<Double>
    fun getTotalByType(type: TransactionType): Flow<Double>
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: Long)
    suspend fun getTransactionById(id: Long): Transaction?
}
