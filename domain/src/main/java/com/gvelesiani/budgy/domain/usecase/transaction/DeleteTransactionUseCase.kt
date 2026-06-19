package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.repository.TransactionRepository

class DeleteTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteTransaction(id)
}
