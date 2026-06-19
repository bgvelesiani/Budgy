package com.gvelesiani.budgy.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salaries")
data class SalaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val amount: Double,
    val date: Long,
    val isRecurring: Boolean = false,
    val payDay: Int? = null,
    val note: String = ""
)
