package com.gvelesiani.budgy.domain.model

data class Budget(
    val id: Long = 0,
    val categoryId: Long,
    val categoryName: String = "",
    val categoryColor: Long = 0L,
    val categoryIcon: String = "",
    val limitAmount: Double,
    val spentAmount: Double = 0.0,
    val month: Int,
    val year: Int
) {
    val remaining: Double get() = limitAmount - spentAmount
    val progress: Float get() = if (limitAmount == 0.0) 0f else (spentAmount / limitAmount).toFloat().coerceIn(0f, 1f)
    val isOverBudget: Boolean get() = spentAmount > limitAmount
}
