package com.gvelesiani.budgy.domain.usecase.category

import com.gvelesiani.budgy.domain.repository.CategoryRepository

class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteCategory(id)
}
