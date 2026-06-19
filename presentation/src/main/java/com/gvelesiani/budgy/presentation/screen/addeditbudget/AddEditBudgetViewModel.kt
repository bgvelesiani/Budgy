package com.gvelesiani.budgy.presentation.screen.addeditbudget

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.usecase.budget.AddBudgetUseCase
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AddBudgetUiState(
    val selectedCategoryId: Long? = null,
    val limitAmount: String = "",
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val categories: List<Category> = emptyList(),
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddEditBudgetViewModel @Inject constructor(
    private val addBudget: AddBudgetUseCase,
    getCategories: GetCategoriesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(
        AddBudgetUiState(
            month = savedStateHandle.get<Int>("month")?.takeIf { it > 0 } ?: Calendar.getInstance().get(Calendar.MONTH) + 1,
            year = savedStateHandle.get<Int>("year")?.takeIf { it > 0 } ?: Calendar.getInstance().get(Calendar.YEAR)
        )
    )
    val uiState: StateFlow<AddBudgetUiState> = _state.asStateFlow()

    init {
        getCategories().onEach { cats ->
            _state.update { it.copy(categories = cats, selectedCategoryId = it.selectedCategoryId ?: cats.firstOrNull()?.id) }
        }.launchIn(viewModelScope)
    }

    fun onCategoryChange(id: Long) = _state.update { it.copy(selectedCategoryId = id) }
    fun onAmountChange(v: String) = _state.update { it.copy(limitAmount = v) }

    fun save() {
        val s = _state.value
        val amount = s.limitAmount.toDoubleOrNull()
        if (s.selectedCategoryId == null) { _state.update { it.copy(error = "Select a category") }; return }
        if (amount == null || amount <= 0) { _state.update { it.copy(error = "Enter a valid amount") }; return }

        viewModelScope.launch {
            addBudget(Budget(categoryId = s.selectedCategoryId, limitAmount = amount, month = s.month, year = s.year))
            _state.update { it.copy(isSaved = true) }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }
}
