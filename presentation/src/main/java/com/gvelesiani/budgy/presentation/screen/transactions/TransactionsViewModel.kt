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

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedType: TransactionType? = null,
    val isLoading: Boolean = true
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

    private val categories = getCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val transactions: Flow<List<Transaction>> = searchQuery.flatMapLatest { q ->
        if (q.isBlank()) getTransactions() else searchTransactions(q)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        transactions,
        categories,
        searchQuery,
        selectedCategoryId,
        selectedType
    ) { txns, cats, query, catId, type ->
        val filtered = txns
            .let { list -> if (catId != null) list.filter { it.categoryId == catId } else list }
            .let { list -> if (type != null) list.filter { it.type == type } else list }
        TransactionsUiState(
            transactions = filtered,
            categories = cats,
            searchQuery = query,
            selectedCategoryId = catId,
            selectedType = type,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    fun onSearchQueryChange(query: String) { searchQuery.value = query }
    fun onCategorySelected(id: Long?) { selectedCategoryId.value = id }
    fun onTypeSelected(type: TransactionType?) { selectedType.value = type }
    fun deleteTransaction(id: Long) = viewModelScope.launch { deleteTransaction.invoke(id) }
}
