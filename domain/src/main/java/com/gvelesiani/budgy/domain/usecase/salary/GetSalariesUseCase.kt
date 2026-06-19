package com.gvelesiani.budgy.domain.usecase.salary

import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.repository.SalaryRepository
import kotlinx.coroutines.flow.Flow

class GetSalariesUseCase(private val repository: SalaryRepository) {
    operator fun invoke(): Flow<List<Salary>> = repository.getSalaries()
}
