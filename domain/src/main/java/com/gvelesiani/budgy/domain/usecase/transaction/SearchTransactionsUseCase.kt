package com.gvelesiani.budgy.domain.usecase.transaction

import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class SearchTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(query: String): Flow<List<Transaction>> = repository.searchTransactions(query)
}
