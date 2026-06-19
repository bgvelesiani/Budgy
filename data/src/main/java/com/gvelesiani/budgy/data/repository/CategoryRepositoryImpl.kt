package com.gvelesiani.budgy.data.repository

import com.gvelesiani.budgy.data.db.dao.CategoryDao
import com.gvelesiani.budgy.data.mapper.toDomain
import com.gvelesiani.budgy.data.mapper.toEntity
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {
    override fun getCategories(): Flow<List<Category>> = dao.getAll().map { it.map { e -> e.toDomain() } }
    override suspend fun getCategoryById(id: Long): Category? = dao.getById(id)?.toDomain()
    override suspend fun addCategory(category: Category) = dao.insert(category.toEntity())
    override suspend fun updateCategory(category: Category) = dao.update(category.toEntity())
    override suspend fun deleteCategory(id: Long) = dao.delete(id)
    override suspend fun getCategoryCount(): Int = dao.getCount()
}
