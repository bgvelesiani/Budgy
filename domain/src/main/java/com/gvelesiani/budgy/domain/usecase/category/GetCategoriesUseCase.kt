package com.gvelesiani.budgy.domain.usecase.category

import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase(private val repository: CategoryRepository) {
    operator fun invoke(): Flow<List<Category>> = repository.getCategories()
}
