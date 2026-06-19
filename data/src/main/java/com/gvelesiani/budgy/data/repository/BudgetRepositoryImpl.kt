package com.gvelesiani.budgy.data.repository

import com.gvelesiani.budgy.data.db.dao.BudgetDao
import com.gvelesiani.budgy.data.db.dao.CategoryDao
import com.gvelesiani.budgy.data.db.dao.TransactionDao
import com.gvelesiani.budgy.data.mapper.toDomain
import com.gvelesiani.budgy.data.mapper.toEntity
import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) : BudgetRepository {

    override fun getBudgets(month: Int, year: Int): Flow<List<Budget>> =
        combine(
            budgetDao.getByMonthYear(month, year),
            categoryDao.getAll(),
            transactionDao.getByType(TransactionType.EXPENSE.name)
        ) { budgets, categories, transactions ->
            val catMap = categories.associateBy { it.id }
            budgets.map { b ->
                val cat = catMap[b.categoryId]
                val spent = transactions
                    .filter { t -> t.categoryId == b.categoryId && isInMonth(t.date, month, year) }
                    .sumOf { it.amount }
                b.toDomain(
                    categoryName = cat?.name ?: "",
                    categoryColor = cat?.color ?: 0L,
                    categoryIcon = cat?.iconName ?: "",
                    spentAmount = spent
                )
            }
        }

    private fun isInMonth(timestamp: Long, month: Int, year: Int): Boolean {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(java.util.Calendar.MONTH) + 1 == month &&
                cal.get(java.util.Calendar.YEAR) == year
    }

    override suspend fun addBudget(budget: Budget) = budgetDao.insert(budget.toEntity())
    override suspend fun updateBudget(budget: Budget) = budgetDao.update(budget.toEntity())
    override suspend fun deleteBudget(id: Long) = budgetDao.delete(id)
    override suspend fun getBudgetById(id: Long): Budget? = budgetDao.getById(id)?.toDomain()
}
