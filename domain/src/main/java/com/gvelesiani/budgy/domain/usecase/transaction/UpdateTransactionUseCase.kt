package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.repository.TransactionRepository

class UpdateTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.updateTransaction(transaction)
}
