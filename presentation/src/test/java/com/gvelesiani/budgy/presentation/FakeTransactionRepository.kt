package com.gvelesiani.budgy.presentation

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTransactionRepository : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    var shouldThrow = false

    override fun getTransactions(): Flow<List<Transaction>> = _transactions
    override fun getTransactionsByType(type: TransactionType) = _transactions.map { it.filter { t -> t.type == type } }
    override fun getTransactionsByCategory(categoryId: Long) = _transactions.map { it.filter { t -> t.categoryId == categoryId } }
    override fun searchTransactions(query: String) = _transactions.map { it.filter { t -> t.title.contains(query, true) } }
    override fun getTransactionsByCategoryAndMonth(categoryId: Long, month: Int, year: Int) = _transactions.map { emptyList<Transaction>() }
    override fun getTotalByTypeAndMonth(type: TransactionType, month: Int, year: Int) = _transactions.map { it.filter { t -> t.type == type }.sumOf { t -> t.amount } }
    override fun getTotalByType(type: TransactionType) = _transactions.map { it.filter { t -> t.type == type }.sumOf { t -> t.amount } }

    override suspend fun addTransaction(transaction: Transaction) {
        if (shouldThrow) throw Exception("DB error")
        _transactions.value = _transactions.value + transaction.copy(id = (_transactions.value.size + 1).toLong())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        if (shouldThrow) throw Exception("DB error")
        _transactions.value = _transactions.value.map { if (it.id == transaction.id) transaction else it }
    }

    override suspend fun deleteTransaction(id: Long) {
        _transactions.value = _transactions.value.filter { it.id != id }
    }

    override suspend fun getTransactionById(id: Long): Transaction? = _transactions.value.find { it.id == id }

    fun seed(vararg transactions: Transaction) { _transactions.value = transactions.toList() }
}
