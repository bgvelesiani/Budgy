package com.gvelesiani.budgy.presentation

import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCategoryRepository : CategoryRepository {
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    var shouldThrow = false

    override fun getCategories(): Flow<List<Category>> = _categories

    override suspend fun getCategoryById(id: Long): Category? = _categories.value.find { it.id == id }

    override suspend fun addCategory(category: Category) {
        if (shouldThrow) throw Exception("DB error")
        _categories.value = _categories.value + category.copy(id = (_categories.value.size + 1).toLong())
    }

    override suspend fun updateCategory(category: Category) {
        _categories.value = _categories.value.map { if (it.id == category.id) category else it }
    }

    override suspend fun deleteCategory(id: Long) {
        _categories.value = _categories.value.filter { it.id != id }
    }

    override suspend fun getCategoryCount(): Int = _categories.value.size

    fun seed(vararg categories: Category) {
        _categories.value = categories.toList()
    }
}
