package com.gvelesiani.budgy.presentation.screen.addtransaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTransactionUiState(
    val title: String = "",
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val selectedCategoryId: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val categories: List<Category> = emptyList(),
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransaction: AddTransactionUseCase,
    getCategories: GetCategoriesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _state.asStateFlow()

    init {
        getCategories().onEach { cats ->
            _state.update { it.copy(categories = cats, selectedCategoryId = it.selectedCategoryId ?: cats.firstOrNull()?.id) }
        }.launchIn(viewModelScope)
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v) }
    fun onAmountChange(v: String) = _state.update { it.copy(amount = v) }
    fun onTypeChange(v: TransactionType) = _state.update { it.copy(type = v) }
    fun onCategoryChange(id: Long) = _state.update { it.copy(selectedCategoryId = id) }
    fun onDateChange(v: Long) = _state.update { it.copy(date = v) }
    fun onNoteChange(v: String) = _state.update { it.copy(note = v) }

    fun save() {
        val s = _state.value
        val amount = s.amount.toDoubleOrNull()
        if (s.title.isBlank()) { _state.update { it.copy(error = "Title is required") }; return }
        if (amount == null || amount <= 0) { _state.update { it.copy(error = "Enter a valid amount") }; return }
        if (s.selectedCategoryId == null) { _state.update { it.copy(error = "Select a category") }; return }

        viewModelScope.launch {
            addTransaction(Transaction(
                title = s.title.trim(),
                amount = amount,
                type = s.type,
                categoryId = s.selectedCategoryId,
                date = s.date,
                note = s.note.trim()
            ))
            _state.update { it.copy(isSaved = true) }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }
}
