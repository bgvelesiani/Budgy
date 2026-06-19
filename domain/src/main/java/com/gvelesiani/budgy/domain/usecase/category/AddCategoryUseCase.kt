package com.gvelesiani.budgy.domain.usecase.category

import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.repository.CategoryRepository

class AddCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(category: Category) = repository.addCategory(category)
}
