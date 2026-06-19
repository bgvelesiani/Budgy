package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.repository.TransactionRepository

class GetTransactionByIdUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: Long) = repository.getTransactionById(id)
}
