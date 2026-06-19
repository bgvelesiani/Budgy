package com.gvelesiani.budgy.domain.usecase

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTransactionRepository : TransactionRepository {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())

    override fun getTransactions(): Flow<List<Transaction>> = _transactions

    override fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> =
        _transactions.map { list -> list.filter { it.type == type } }

    override fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> =
        _transactions.map { list -> list.filter { it.categoryId == categoryId } }

    override fun searchTransactions(query: String): Flow<List<Transaction>> =
        _transactions.map { list -> list.filter { it.title.contains(query, ignoreCase = true) } }

    override fun getTransactionsByCategoryAndMonth(categoryId: Long, month: Int, year: Int): Flow<List<Transaction>> =
        _transactions.map { emptyList() }

    override fun getTotalByTypeAndMonth(type: TransactionType, month: Int, year: Int): Flow<Double> =
        _transactions.map { list -> list.filter { it.type == type }.sumOf { it.amount } }

    override fun getTotalByType(type: TransactionType): Flow<Double> =
        _transactions.map { list -> list.filter { it.type == type }.sumOf { it.amount } }

    override suspend fun addTransaction(transaction: Transaction) {
        _transactions.value = _transactions.value + transaction.copy(id = (_transactions.value.size + 1).toLong())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        _transactions.value = _transactions.value.map { if (it.id == transaction.id) transaction else it }
    }

    override suspend fun deleteTransaction(id: Long) {
        _transactions.value = _transactions.value.filter { it.id != id }
    }

    override suspend fun getTransactionById(id: Long): Transaction? =
        _transactions.value.find { it.id == id }

    fun seed(vararg transactions: Transaction) {
        _transactions.value = transactions.toList()
    }
}
