package com.gvelesiani.budgy.presentation.screen.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.DeleteTransactionUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetTransactionsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.SearchTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PAGE_SIZE = 25

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedType: TransactionType? = null,
    val isLoading: Boolean = true,
    val canLoadMore: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val searchTransactions: SearchTransactionsUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val selectedType = MutableStateFlow<TransactionType?>(null)
    private val visibleCount = MutableStateFlow(PAGE_SIZE)

    private val categories = getCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val allTransactions: Flow<List<Transaction>> = searchQuery.flatMapLatest { q ->
        if (q.isBlank()) getTransactions() else searchTransactions(q)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        allTransactions,
        categories,
        searchQuery,
        selectedCategoryId,
        selectedType,
        visibleCount
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val txns        = args[0] as List<Transaction>
        val cats        = args[1] as List<Category>
        val query       = args[2] as String
        val catId       = args[3] as Long?
        val type        = args[4] as TransactionType?
        val count       = args[5] as Int

        val filtered = txns
            .let { list -> if (catId != null) list.filter { it.categoryId == catId } else list }
            .let { list -> if (type != null) list.filter { it.type == type } else list }

        TransactionsUiState(
            transactions = filtered.take(count),
            categories = cats,
            searchQuery = query,
            selectedCategoryId = catId,
            selectedType = type,
            isLoading = false,
            canLoadMore = filtered.size > count
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        visibleCount.value = PAGE_SIZE // reset page on new search
    }
    fun onCategorySelected(id: Long?) {
        selectedCategoryId.value = id
        visibleCount.value = PAGE_SIZE
    }
    fun onTypeSelected(type: TransactionType?) {
        selectedType.value = type
        visibleCount.value = PAGE_SIZE
    }
    fun loadMore() { visibleCount.value += PAGE_SIZE }
    fun deleteTransaction(id: Long) = viewModelScope.launch {
        runCatching { deleteTransaction.invoke(id) }
    }
}
