package com.gvelesiani.budgy.data.repository

import com.gvelesiani.budgy.data.db.dao.SalaryDao
import com.gvelesiani.budgy.data.mapper.toDomain
import com.gvelesiani.budgy.data.mapper.toEntity
import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.repository.SalaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SalaryRepositoryImpl @Inject constructor(private val dao: SalaryDao) : SalaryRepository {
    override fun getSalaries(): Flow<List<Salary>> = dao.getAll().map { it.map { e -> e.toDomain() } }
    override suspend fun addSalary(salary: Salary) = dao.insert(salary.toEntity())
    override suspend fun updateSalary(salary: Salary) = dao.update(salary.toEntity())
    override suspend fun deleteSalary(id: Long) = dao.delete(id)
    override suspend fun getTotalSalary(): Double = dao.getTotal()
}
