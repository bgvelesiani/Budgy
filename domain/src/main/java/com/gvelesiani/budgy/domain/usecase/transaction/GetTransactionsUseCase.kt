package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.getTransactions()
}
