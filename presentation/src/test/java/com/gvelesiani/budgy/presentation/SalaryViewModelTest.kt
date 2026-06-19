package com.gvelesiani.budgy.presentation

import com.gvelesiani.budgy.domain.usecase.salary.AddSalaryUseCase
import com.gvelesiani.budgy.domain.usecase.salary.DeleteSalaryUseCase
import com.gvelesiani.budgy.domain.usecase.salary.GetSalariesUseCase
import com.gvelesiani.budgy.presentation.screen.salary.SalaryViewModel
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
class SalaryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: FakeSalaryRepository

    private fun buildViewModel() = SalaryViewModel(
        getSalaries = GetSalariesUseCase(repo),
        addSalary = AddSalaryUseCase(repo),
        deleteSalary = DeleteSalaryUseCase(repo)
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = FakeSalaryRepository()
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `save with blank source sets error`() = runTest {
        val vm = buildViewModel()
        vm.onAmountChange("1000")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
        assertTrue(vm.form.value.error!!.contains("Source", ignoreCase = true))
    }

    @Test
    fun `save with invalid amount sets error`() = runTest {
        val vm = buildViewModel()
        vm.onSourceChange("Job")
        vm.onAmountChange("abc")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
        assertTrue(vm.form.value.error!!.contains("amount", ignoreCase = true))
    }

    @Test
    fun `save with zero amount sets error`() = runTest {
        val vm = buildViewModel()
        vm.onSourceChange("Job")
        vm.onAmountChange("0")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
    }

    @Test
    fun `save valid salary sets isSaved`() = runTest {
        val vm = buildViewModel()
        vm.onSourceChange("Main Job")
        vm.onAmountChange("3000")
        vm.save()
        advanceUntilIdle()
        assertTrue(vm.form.value.isSaved)
    }

    @Test
    fun `payDay cleared when recurring toggled off`() = runTest {
        val vm = buildViewModel()
        vm.onRecurringChange(true)
        vm.onPayDayChange(25)
        assertEquals(25, vm.form.value.payDay)
        vm.onRecurringChange(false)
        assertNull(vm.form.value.payDay)
    }

    @Test
    fun `payDay can be set to null to deselect`() = runTest {
        val vm = buildViewModel()
        vm.onRecurringChange(true)
        vm.onPayDayChange(25)
        assertEquals(25, vm.form.value.payDay)
        vm.onPayDayChange(null)
        assertNull(vm.form.value.payDay)
    }

    @Test
    fun `DB error surfaces as error message`() = runTest {
        repo.shouldThrow = true
        val vm = buildViewModel()
        vm.onSourceChange("Job")
        vm.onAmountChange("1000")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
    }

    @Test
    fun `resetForm clears all fields`() = runTest {
        val vm = buildViewModel()
        vm.onSourceChange("Job")
        vm.onAmountChange("1000")
        vm.resetForm()
        assertEquals("", vm.form.value.source)
        assertEquals("", vm.form.value.amount)
    }

    @Test
    fun `clearError clears error state`() = runTest {
        val vm = buildViewModel()
        vm.save() // triggers blank source error
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
        vm.clearError()
        assertNull(vm.form.value.error)
    }
}
