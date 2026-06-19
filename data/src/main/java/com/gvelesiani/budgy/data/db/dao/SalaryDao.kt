package com.gvelesiani.budgy.data.db.dao

import androidx.room.*
import com.gvelesiani.budgy.data.db.entity.SalaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryDao {
    @Query("SELECT * FROM salaries ORDER BY date DESC")
    fun getAll(): Flow<List<SalaryEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM salaries")
    suspend fun getTotal(): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SalaryEntity)

    @Update
    suspend fun update(entity: SalaryEntity)

    @Query("DELETE FROM salaries WHERE id = :id")
    suspend fun delete(id: Long)
}
