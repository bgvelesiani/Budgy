package com.gvelesiani.budgy.presentation

import androidx.lifecycle.SavedStateHandle
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.model.TransactionType
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.AddTransactionUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.GetTransactionByIdUseCase
import com.gvelesiani.budgy.domain.usecase.transaction.UpdateTransactionUseCase
import com.gvelesiani.budgy.presentation.screen.addtransaction.AddTransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var txRepo: FakeTransactionRepository
    private lateinit var catRepo: FakeCategoryRepository

    private fun buildViewModel(id: Long = -1L): AddTransactionViewModel {
        return AddTransactionViewModel(
            addTransaction = AddTransactionUseCase(txRepo),
            updateTransaction = UpdateTransactionUseCase(txRepo),
            getTransactionById = GetTransactionByIdUseCase(txRepo),
            getCategories = GetCategoriesUseCase(catRepo),
            savedStateHandle = SavedStateHandle(mapOf("id" to id))
        )
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        txRepo = FakeTransactionRepository()
        catRepo = FakeCategoryRepository()
        catRepo.seed(Category(id = 1L, name = "Food", iconName = "🍕", color = 0xFFL))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `save with blank title sets error`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.onAmountChange("10")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.error!!.contains("Title"))
    }

    @Test
    fun `save with zero amount sets error`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.onTitleChange("Coffee")
        vm.onAmountChange("0")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.error!!.contains("amount", ignoreCase = true))
    }

    @Test
    fun `save with valid input sets isSaved true`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.onTitleChange("Coffee")
        vm.onAmountChange("4.50")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.save()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isSaved)
    }

    @Test
    fun `save failure shows error message`() = runTest {
        txRepo.shouldThrow = true
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.onTitleChange("Coffee")
        vm.onAmountChange("4.50")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun `clearError clears error state`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.save() // triggers blank title error
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)
        vm.clearError()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `editing mode loads existing transaction`() = runTest {
        val existingId = 5L
        txRepo.seed(
            com.gvelesiani.budgy.domain.model.Transaction(
                id = existingId, title = "Lunch", amount = 12.0,
                type = TransactionType.EXPENSE, categoryId = 1L, date = 1000L, emoji = "🍔"
            )
        )
        val vm = buildViewModel(id = existingId)
        advanceUntilIdle()
        assertEquals("Lunch", vm.uiState.value.title)
        assertEquals("12.0", vm.uiState.value.amount)
        assertEquals("🍔", vm.uiState.value.emoji)
        assertTrue(vm.uiState.value.isEditing)
    }

    @Test
    fun `emoji change updates state`() = runTest {
        val vm = buildViewModel()
        vm.onEmojiChange("🎮")
        assertEquals("🎮", vm.uiState.value.emoji)
    }

    @Test
    fun `type change updates state`() = runTest {
        val vm = buildViewModel()
        vm.onTypeChange(TransactionType.INCOME)
        assertEquals(TransactionType.INCOME, vm.uiState.value.type)
    }
}
