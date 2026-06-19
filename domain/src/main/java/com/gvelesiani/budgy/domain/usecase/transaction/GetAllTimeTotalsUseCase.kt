package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetAllTimeTotalsUseCase(private val repository: TransactionRepository) {
    fun income(): Flow<Double> = repository.getTotalByType(TransactionType.INCOME)
    fun expense(): Flow<Double> = repository.getTotalByType(TransactionType.EXPENSE)
}
