package com.gvelesiani.budgy.presentation

import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.repository.SalaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSalaryRepository : SalaryRepository {
    private val _salaries = MutableStateFlow<List<Salary>>(emptyList())
    var shouldThrow = false

    override fun getSalaries(): Flow<List<Salary>> = _salaries

    override suspend fun addSalary(salary: Salary) {
        if (shouldThrow) throw Exception("DB error")
        _salaries.value = _salaries.value + salary.copy(id = (_salaries.value.size + 1).toLong())
    }

    override suspend fun updateSalary(salary: Salary) {
        _salaries.value = _salaries.value.map { if (it.id == salary.id) salary else it }
    }

    override suspend fun deleteSalary(id: Long) {
        _salaries.value = _salaries.value.filter { it.id != id }
    }

    override suspend fun getTotalSalary(): Double = _salaries.value.sumOf { it.amount }
}
