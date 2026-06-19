package com.gvelesiani.budgy.domain.usecase

import app.cash.turbine.test
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.usecase.transaction.AddTransactionUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.DeleteTransactionUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetAllTimeTotalsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetTransactionByIdUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetTransactionsUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.UpdateTransactionUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class TransactionUseCaseTest {

    private lateinit var repo: FakeTransactionRepository
    private val expense = Transaction(id = 1L, title = "Coffee", amount = 5.0, type = TransactionType.EXPENSE, categoryId = 1L, date = 1000L)
    private val income  = Transaction(id = 2L, title = "Salary", amount = 3000.0, type = TransactionType.INCOME, categoryId = 2L, date = 2000L)

    @Before
    fun setup() {
        repo = FakeTransactionRepository()
        repo.seed(expense, income)
    }

    @Test
    fun `GetTransactionsUseCase emits seeded transactions`() = runTest {
        GetTransactionsUseCase(repo)().test {
            val list = awaitItem()
            assertEquals(2, list.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `AddTransactionUseCase inserts transaction`() = runTest {
        val useCase = AddTransactionUseCase(repo)
        val newTx = Transaction(title = "Lunch", amount = 12.0, type = TransactionType.EXPENSE, categoryId = 1L, date = 3000L)
        useCase(newTx)

        GetTransactionsUseCase(repo)().test {
            assertEquals(3, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `DeleteTransactionUseCase removes transaction by id`() = runTest {
        DeleteTransactionUseCase(repo)(expense.id)

        GetTransactionsUseCase(repo)().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals(income.id, list.first().id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `UpdateTransactionUseCase changes title and amount`() = runTest {
        val updated = expense.copy(title = "Espresso", amount = 3.0)
        UpdateTransactionUseCase(repo)(updated)

        val found = GetTransactionByIdUseCase(repo)(expense.id)
        assertEquals("Espresso", found?.title)
        assertEquals(3.0, found?.amount ?: 0.0, 0.001)
    }

    @Test
    fun `GetTransactionByIdUseCase returns null for missing id`() = runTest {
        val result = GetTransactionByIdUseCase(repo)(999L)
        assertNull(result)
    }

    @Test
    fun `GetAllTimeTotalsUseCase sums income and expense correctly`() = runTest {
        val totals = GetAllTimeTotalsUseCase(repo)

        totals.income().test {
            assertEquals(3000.0, awaitItem(), 0.001)
            cancelAndIgnoreRemainingEvents()
        }
        totals.expense().test {
            assertEquals(5.0, awaitItem(), 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
