package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.repository.TransactionRepository

class AddTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.addTransaction(transaction)
}
