package com.gvelesiani.budgy.data.mapper

import com.gvelesiani.budgy.data.db.entity.BudgetEntity
import com.gvelesiani.budgy.data.db.entity.CategoryEntity
import com.gvelesiani.budgy.data.db.entity.SalaryEntity
import com.gvelesiani.budgy.data.db.entity.TransactionEntity
import com.gvelesiani.budgy.domain.model.Budget
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.domain.model.Transaction
import com.gvelesiani.budgy.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    // ── Transaction ──────────────────────────────────────────────────────────

    @Test
    fun `TransactionEntity toDomain maps all fields correctly`() {
        val entity = TransactionEntity(
            id = 1L, title = "Coffee", amount = 4.50,
            type = "EXPENSE", categoryId = 2L,
            date = 1000L, note = "Morning coffee", emoji = "☕"
        )
        val domain = entity.toDomain(categoryName = "Food", categoryColor = 0xFF123456L)

        assertEquals(1L, domain.id)
        assertEquals("Coffee", domain.title)
        assertEquals(4.50, domain.amount, 0.001)
        assertEquals(TransactionType.EXPENSE, domain.type)
        assertEquals(2L, domain.categoryId)
        assertEquals("Food", domain.categoryName)
        assertEquals(0xFF123456L, domain.categoryColor)
        assertEquals(1000L, domain.date)
        assertEquals("Morning coffee", domain.note)
        assertEquals("☕", domain.emoji)
    }

    @Test
    fun `Transaction toEntity roundtrip preserves all fields`() {
        val domain = Transaction(
            id = 5L, title = "Salary", amount = 3000.0,
            type = TransactionType.INCOME, categoryId = 1L,
            date = 2000L, note = "Monthly", emoji = "💰"
        )
        val entity = domain.toEntity()
        val restored = entity.toDomain()

        assertEquals(domain.id, restored.id)
        assertEquals(domain.title, restored.title)
        assertEquals(domain.amount, restored.amount, 0.001)
        assertEquals(domain.type, restored.type)
        assertEquals(domain.categoryId, restored.categoryId)
        assertEquals(domain.date, restored.date)
        assertEquals(domain.note, restored.note)
        assertEquals(domain.emoji, restored.emoji)
    }

    @Test
    fun `TransactionEntity toDomain defaults categoryName and categoryColor`() {
        val entity = TransactionEntity(
            id = 1L, title = "T", amount = 1.0,
            type = "INCOME", categoryId = 0L, date = 0L
        )
        val domain = entity.toDomain()
        assertEquals("", domain.categoryName)
        assertEquals(0L, domain.categoryColor)
    }

    // ── Category ─────────────────────────────────────────────────────────────

    @Test
    fun `CategoryEntity toDomain roundtrip`() {
        val entity = CategoryEntity(id = 3L, name = "Food", iconName = "🍕", color = 0xFFE53935L)
        val domain = entity.toDomain()

        assertEquals(3L, domain.id)
        assertEquals("Food", domain.name)
        assertEquals("🍕", domain.iconName)
        assertEquals(0xFFE53935L, domain.color)

        val backToEntity = domain.toEntity()
        assertEquals(entity, backToEntity)
    }

    // ── Salary ───────────────────────────────────────────────────────────────

    @Test
    fun `SalaryEntity toDomain roundtrip with payDay`() {
        val entity = SalaryEntity(
            id = 1L, source = "Job", amount = 2500.0,
            date = 5000L, isRecurring = true, payDay = 25, note = ""
        )
        val domain = entity.toDomain()

        assertEquals(25, domain.payDay)
        assertEquals(true, domain.isRecurring)

        val backToEntity = domain.toEntity()
        assertEquals(entity, backToEntity)
    }

    @Test
    fun `SalaryEntity toDomain roundtrip without payDay`() {
        val entity = SalaryEntity(
            id = 2L, source = "Freelance", amount = 500.0,
            date = 5000L, isRecurring = false, payDay = null, note = "one-time"
        )
        val domain = entity.toDomain()
        assertEquals(null, domain.payDay)
        assertEquals(false, domain.isRecurring)
    }

    // ── Budget ───────────────────────────────────────────────────────────────

    @Test
    fun `BudgetEntity toDomain roundtrip`() {
        val entity = BudgetEntity(id = 1L, categoryId = 2L, limitAmount = 500.0, month = 6, year = 2026)
        val domain = entity.toDomain(categoryName = "Food", categoryColor = 0xFFL, categoryIcon = "🍕", spentAmount = 120.0)

        assertEquals(1L, domain.id)
        assertEquals(500.0, domain.limitAmount, 0.001)
        assertEquals(120.0, domain.spentAmount, 0.001)
        assertEquals("Food", domain.categoryName)
        assertEquals(6, domain.month)
        assertEquals(2026, domain.year)

        val backToEntity = domain.toEntity()
        assertEquals(entity, backToEntity)
    }
}
