package com.gvelesiani.budgy.domain.usecase.budget

import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.repository.BudgetRepository

class AddBudgetUseCase(private val repository: BudgetRepository) {
    suspend operator fun invoke(budget: Budget) = repository.addBudget(budget)
}
