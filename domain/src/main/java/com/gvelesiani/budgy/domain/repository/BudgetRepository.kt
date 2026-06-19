package com.gvelesiani.budgy.domain.repository

import com.gvelesiani.budgy.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getBudgets(month: Int, year: Int): Flow<List<Budget>>
    suspend fun addBudget(budget: Budget)
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudget(id: Long)
    suspend fun getBudgetById(id: Long): Budget?
}
