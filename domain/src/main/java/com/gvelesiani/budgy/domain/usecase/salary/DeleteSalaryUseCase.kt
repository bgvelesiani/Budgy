package com.gvelesiani.budgy.domain.usecase.salary

import com.gvelesiani.budgy.domain.repository.SalaryRepository

class DeleteSalaryUseCase(private val repository: SalaryRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteSalary(id)
}
