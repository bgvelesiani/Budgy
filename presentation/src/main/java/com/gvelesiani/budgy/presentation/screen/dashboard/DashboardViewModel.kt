package com.gvelesiani.budgy.presentation.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.usecase.budget.GetBudgetsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.DeleteTransactionUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetAllTimeTotalsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetMonthlyTotalsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DashboardUiState(
    val recentTransactions: List<Transaction> = emptyList(),
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val allTimeIncome: Double = 0.0,
    val allTimeExpense: Double = 0.0,
    val isLoading: Boolean = true,
    val sparklinePoints: List<Float> = emptyList()
) {
    val balance: Double get() = allTimeIncome - allTimeExpense
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getTransactions: GetTransactionsUseCase,
    getMonthlyTotals: GetMonthlyTotalsUseCase,
    getAllTimeTotals: GetAllTimeTotalsUseCase,
    getBudgets: GetBudgetsUseCase,
    private val deleteTransaction: DeleteTransactionUseCase
) : ViewModel() {

    private val now = Calendar.getInstance()
    private val month = now.get(Calendar.MONTH) + 1
    private val year = now.get(Calendar.YEAR)

    val uiState: StateFlow<DashboardUiState> = combine(
        getTransactions(),
        getMonthlyTotals.income(month, year),
        getMonthlyTotals.expense(month, year),
        getAllTimeTotals.income(),
        getAllTimeTotals.expense()
    ) { transactions, monthIncome, monthExpense, allIncome, allExpense ->
        DashboardUiState(
            recentTransactions = transactions.take(5),
            monthlyIncome = monthIncome,
            monthlyExpense = monthExpense,
            allTimeIncome = allIncome,
            allTimeExpense = allExpense,
            isLoading = false,
            sparklinePoints = buildSparkline(transactions)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    fun deleteTransaction(id: Long) = viewModelScope.launch {
        runCatching { deleteTransaction.invoke(id) }
    }

    private fun buildSparkline(transactions: List<Transaction>): List<Float> {
        val cal = Calendar.getInstance()
        return (6 downTo 0).map { daysAgo ->
            val target = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            transactions
                .filter { it.type == TransactionType.EXPENSE }
                .filter { tx ->
                    cal.timeInMillis = tx.date
                    cal.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                    cal.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
                }
                .sumOf { it.amount }
                .toFloat()
        }
    }
}
