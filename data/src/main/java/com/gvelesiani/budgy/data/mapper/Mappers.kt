package com.gvelesiani.budgy.data.mapper

import com.gvelesiani.budgy.data.db.entity.*
import com.gvelesiani.budgy.domain.model.*

fun TransactionEntity.toDomain(categoryName: String = "", categoryColor: Long = 0L) = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = TransactionType.valueOf(type),
    categoryId = categoryId,
    categoryName = categoryName,
    categoryColor = categoryColor,
    date = date,
    note = note,
    emoji = emoji
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    type = type.name,
    categoryId = categoryId,
    date = date,
    note = note,
    emoji = emoji
)

fun CategoryEntity.toDomain() = Category(id = id, name = name, iconName = iconName, color = color)
fun Category.toEntity() = CategoryEntity(id = id, name = name, iconName = iconName, color = color)

fun BudgetEntity.toDomain(
    categoryName: String = "",
    categoryColor: Long = 0L,
    categoryIcon: String = "",
    spentAmount: Double = 0.0
) = Budget(
    id = id,
    categoryId = categoryId,
    categoryName = categoryName,
    categoryColor = categoryColor,
    categoryIcon = categoryIcon,
    limitAmount = limitAmount,
    spentAmount = spentAmount,
    month = month,
    year = year
)

fun Budget.toEntity() = BudgetEntity(
    id = id,
    categoryId = categoryId,
    limitAmount = limitAmount,
    month = month,
    year = year
)

fun SalaryEntity.toDomain() = Salary(
    id = id, source = source, amount = amount, date = date,
    isRecurring = isRecurring, payDay = payDay, note = note
)

fun Salary.toEntity() = SalaryEntity(
    id = id, source = source, amount = amount, date = date,
    isRecurring = isRecurring, payDay = payDay, note = note
)

