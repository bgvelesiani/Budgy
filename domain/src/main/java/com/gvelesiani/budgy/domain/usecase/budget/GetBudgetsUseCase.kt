package com.gvelesiani.budgy.domain.usecase.budget

import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow

class GetBudgetsUseCase(private val repository: BudgetRepository) {
    operator fun invoke(month: Int, year: Int): Flow<List<Budget>> = repository.getBudgets(month, year)
}
