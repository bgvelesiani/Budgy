package com.gvelesiani.budgy.presentation.screen.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.usecase.budget.DeleteBudgetUseCase
import com.gvelesiani.budgy.domain.usecase.budget.GetBudgetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class BudgetsUiState(
    val budgets: List<Budget> = emptyList(),
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val isLoading: Boolean = true
) {
    val totalLimit: Double get() = budgets.sumOf { it.limitAmount }
    val totalSpent: Double get() = budgets.sumOf { it.spentAmount }
}

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val getBudgets: GetBudgetsUseCase,
    private val deleteBudget: DeleteBudgetUseCase
) : ViewModel() {

    private val _month = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)
    private val _year = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))

    val uiState: StateFlow<BudgetsUiState> = combine(_month, _year) { m, y -> m to y }
        .flatMapLatest { (m, y) -> getBudgets(m, y).map { BudgetsUiState(it, m, y, false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BudgetsUiState())

    fun previousMonth() {
        if (_month.value == 1) { _month.value = 12; _year.value-- }
        else _month.value--
    }

    fun nextMonth() {
        if (_month.value == 12) { _month.value = 1; _year.value++ }
        else _month.value++
    }

    fun jumpTo(month: Int, year: Int) { _month.value = month; _year.value = year }

    fun deleteBudget(id: Long) = viewModelScope.launch { deleteBudget.invoke(id) }
}
