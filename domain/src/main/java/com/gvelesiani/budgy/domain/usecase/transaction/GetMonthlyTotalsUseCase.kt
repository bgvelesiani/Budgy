package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetMonthlyTotalsUseCase(private val repository: TransactionRepository) {
    fun income(month: Int, year: Int): Flow<Double> =
        repository.getTotalByTypeAndMonth(TransactionType.INCOME, month, year)

    fun expense(month: Int, year: Int): Flow<Double> =
        repository.getTotalByTypeAndMonth(TransactionType.EXPENSE, month, year)
}
