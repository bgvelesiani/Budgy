package com.gvelesiani.budgy.presentation.screen.salary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.usecase.salary.AddSalaryUseCase
import com.gvelesiani.budgy.domain.usecase.salary.DeleteSalaryUseCase
import com.gvelesiani.budgy.domain.usecase.salary.GetSalariesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SalaryUiState(
    val salaries: List<Salary> = emptyList(),
    val isLoading: Boolean = true
) {
    val totalMonthly: Double get() = salaries.filter { it.isRecurring }.sumOf { it.amount }
    val totalOneTime: Double get() = salaries.filter { !it.isRecurring }.sumOf { it.amount }
}

data class AddSalaryForm(
    val source: String = "",
    val amount: String = "",
    val isRecurring: Boolean = false,
    val payDay: Int? = null,
    val note: String = "",
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SalaryViewModel @Inject constructor(
    private val getSalaries: GetSalariesUseCase,
    private val addSalary: AddSalaryUseCase,
    private val deleteSalary: DeleteSalaryUseCase
) : ViewModel() {

    val uiState: StateFlow<SalaryUiState> = getSalaries()
        .map { SalaryUiState(it, false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SalaryUiState())

    private val _form = MutableStateFlow(AddSalaryForm())
    val form: StateFlow<AddSalaryForm> = _form.asStateFlow()

    fun onSourceChange(v: String) = _form.update { it.copy(source = v) }
    fun onAmountChange(v: String) = _form.update { it.copy(amount = v) }
    fun onRecurringChange(v: Boolean) = _form.update { it.copy(isRecurring = v, payDay = if (!v) null else it.payDay) }
    fun onPayDayChange(day: Int?) = _form.update { it.copy(payDay = day) }
    fun onNoteChange(v: String) = _form.update { it.copy(note = v) }
    fun clearError() = _form.update { it.copy(error = null) }
    fun resetForm() = _form.update { AddSalaryForm() }

    fun save() {
        val f = _form.value
        val amount = f.amount.toDoubleOrNull()
        if (f.source.isBlank()) { _form.update { it.copy(error = "Source is required") }; return }
        if (amount == null || amount <= 0) { _form.update { it.copy(error = "Enter a valid amount") }; return }

        viewModelScope.launch {
            runCatching {
                addSalary(Salary(
                    source = f.source.trim(),
                    amount = amount,
                    date = System.currentTimeMillis(),
                    isRecurring = f.isRecurring,
                    payDay = if (f.isRecurring) f.payDay else null,
                    note = f.note.trim()
                ))
            }.onSuccess {
                _form.update { AddSalaryForm(isSaved = true) }
            }.onFailure { e ->
                _form.update { it.copy(error = e.message ?: "Failed to save income") }
            }
        }
    }

    fun delete(id: Long) = viewModelScope.launch {
        runCatching { deleteSalary(id) }
    }
}
