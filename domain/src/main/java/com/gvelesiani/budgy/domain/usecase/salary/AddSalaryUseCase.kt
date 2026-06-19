package com.gvelesiani.budgy.domain.usecase.salary

import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.repository.SalaryRepository

class AddSalaryUseCase(private val repository: SalaryRepository) {
    suspend operator fun invoke(salary: Salary) = repository.addSalary(salary)
}
