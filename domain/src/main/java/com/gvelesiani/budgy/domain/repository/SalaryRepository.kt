package com.gvelesiani.budgy.domain.repository

import com.gvelesiani.budgy.domain.model.Salary
import kotlinx.coroutines.flow.Flow

interface SalaryRepository {
    fun getSalaries(): Flow<List<Salary>>
    suspend fun addSalary(salary: Salary)
    suspend fun updateSalary(salary: Salary)
    suspend fun deleteSalary(id: Long)
    suspend fun getTotalSalary(): Double
}
