package com.gvelesiani.budgy.domain.model

data class Transaction(
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val categoryName: String = "",
    val categoryColor: Long = 0L,
    val date: Long,
    val note: String = "",
    val emoji: String = "💳"
)

enum class TransactionType { INCOME, EXPENSE }
