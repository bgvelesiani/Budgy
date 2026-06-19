package com.gvelesiani.budgy.data.repository

import com.gvelesiani.budgy.data.db.dao.CategoryDao
import com.gvelesiani.budgy.data.db.dao.TransactionDao
import com.gvelesiani.budgy.data.mapper.toDomain
import com.gvelesiani.budgy.data.mapper.toEntity
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) : TransactionRepository {

    override fun getTransactions(): Flow<List<Transaction>> =
        combine(transactionDao.getAll(), categoryDao.getAll()) { transactions, categories ->
            val catMap = categories.associateBy { it.id }
            transactions.map { t ->
                val cat = catMap[t.categoryId]
                t.toDomain(cat?.name ?: "", cat?.color ?: 0L)
            }
        }

    override fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> =
        combine(transactionDao.getByType(type.name), categoryDao.getAll()) { transactions, categories ->
            val catMap = categories.associateBy { it.id }
            transactions.map { t ->
                val cat = catMap[t.categoryId]
                t.toDomain(cat?.name ?: "", cat?.color ?: 0L)
            }
        }

    override fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> =
        transactionDao.getByCategory(categoryId).map { list -> list.map { it.toDomain() } }

    override fun searchTransactions(query: String): Flow<List<Transaction>> =
        combine(transactionDao.search(query), categoryDao.getAll()) { transactions, categories ->
            val catMap = categories.associateBy { it.id }
            transactions.map { t ->
                val cat = catMap[t.categoryId]
                t.toDomain(cat?.name ?: "", cat?.color ?: 0L)
            }
        }

    override fun getTransactionsByCategoryAndMonth(categoryId: Long, month: Int, year: Int): Flow<List<Transaction>> =
        transactionDao.getByCategoryAndMonth(categoryId, month, year.toString())
            .map { list -> list.map { it.toDomain() } }

    override fun getTotalByTypeAndMonth(type: TransactionType, month: Int, year: Int): Flow<Double> =
        transactionDao.getTotalByTypeAndMonth(type.name, month, year.toString())

    override suspend fun addTransaction(transaction: Transaction) =
        transactionDao.insert(transaction.toEntity())

    override suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.update(transaction.toEntity())

    override suspend fun deleteTransaction(id: Long) = transactionDao.delete(id)

    override fun getTotalByType(type: TransactionType): Flow<Double> =
        transactionDao.getTotalByType(type.name)

    override suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()
}
