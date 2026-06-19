package com.gvelesiani.budgy.domain.model

data class Salary(
    val id: Long = 0,
    val source: String,
    val amount: Double,
    val date: Long,
    val isRecurring: Boolean = false,
    val payDay: Int? = null,
    val note: String = ""
)
