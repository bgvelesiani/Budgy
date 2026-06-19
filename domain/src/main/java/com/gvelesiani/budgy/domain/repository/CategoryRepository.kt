package com.gvelesiani.budgy.domain.repository

import com.gvelesiani.budgy.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    suspend fun getCategoryById(id: Long): Category?
    suspend fun addCategory(category: Category)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(id: Long)
    suspend fun getCategoryCount(): Int
}
