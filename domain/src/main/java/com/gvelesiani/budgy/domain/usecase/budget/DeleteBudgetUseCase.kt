package com.gvelesiani.budgy.domain.usecase.budget

import com.gvelesiani.budgy.domain.repository.BudgetRepository

class DeleteBudgetUseCase(private val repository: BudgetRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteBudget(id)
}
