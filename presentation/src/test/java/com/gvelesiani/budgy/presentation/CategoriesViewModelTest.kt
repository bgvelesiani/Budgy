package com.gvelesiani.budgy.presentation

import com.gvelesiani.budgy.domain.usecase.category.AddCategoryUseCase
import com.gvelesiani.budgy.domain.usecase.category.DeleteCategoryUseCase
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import com.gvelesiani.budgy.presentation.screen.categories.CategoriesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: FakeCategoryRepository

    private fun buildViewModel() = CategoriesViewModel(
        getCategories = GetCategoriesUseCase(repo),
        addCategory = AddCategoryUseCase(repo),
        deleteCategory = DeleteCategoryUseCase(repo)
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = FakeCategoryRepository()
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `save with blank name sets error`() = runTest {
        val vm = buildViewModel()
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
        assertTrue(vm.form.value.error!!.contains("Name", ignoreCase = true))
    }

    @Test
    fun `save valid category sets isSaved`() = runTest {
        val vm = buildViewModel()
        vm.onNameChange("Groceries")
        vm.save()
        advanceUntilIdle()
        assertTrue(vm.form.value.isSaved)
    }

    @Test
    fun `DB error surfaces as error message`() = runTest {
        repo.shouldThrow = true
        val vm = buildViewModel()
        vm.onNameChange("Groceries")
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
    }

    @Test
    fun `clearError clears error`() = runTest {
        val vm = buildViewModel()
        vm.save()
        advanceUntilIdle()
        assertNotNull(vm.form.value.error)
        vm.clearError()
        assertNull(vm.form.value.error)
    }

    @Test
    fun `color change updates selectedColor`() = runTest {
        val vm = buildViewModel()
        vm.onColorChange(0xFF123456L)
        assertTrue(vm.form.value.selectedColor == 0xFF123456L)
    }

    @Test
    fun `emoji icon change updates selectedIcon`() = runTest {
        val vm = buildViewModel()
        vm.onIconChange("🎯")
        assertTrue(vm.form.value.selectedIcon == "🎯")
    }
}
