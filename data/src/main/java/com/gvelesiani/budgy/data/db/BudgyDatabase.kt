package com.gvelesiani.budgy.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gvelesiani.budgy.data.db.dao.*
import com.gvelesiani.budgy.data.db.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class, SalaryEntity::class],
    version = 4,
    exportSchema = false
)
abstract class BudgyDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun salaryDao(): SalaryDao
    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS deposits (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        targetAmount REAL,
                        currentAmount REAL NOT NULL DEFAULT 0.0,
                        color INTEGER NOT NULL,
                        note TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE salaries ADD COLUMN payDay INTEGER DEFAULT NULL")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN emoji TEXT NOT NULL DEFAULT '💳'")
            }
        }

        fun create(context: Context): BudgyDatabase {
            return Room.databaseBuilder(context, BudgyDatabase::class.java, "budgy.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedDefaultCategories(db)
                        }
                    }
                })
                .build()
        }

        private fun seedDefaultCategories(db: SupportSQLiteDatabase) {
            val defaults = listOf(
                Triple("Food & Dining", "restaurant", 0xFFE53935),
                Triple("Transport", "directions_car", 0xFF1E88E5),
                Triple("Shopping", "shopping_bag", 0xFF8E24AA),
                Triple("Entertainment", "movie", 0xFFFF6F00),
                Triple("Health", "favorite", 0xFF43A047),
                Triple("Utilities", "bolt", 0xFF00ACC1),
                Triple("Housing", "home", 0xFF6D4C41),
                Triple("Education", "school", 0xFF3949AB),
                Triple("Travel", "flight", 0xFF00897B),
                Triple("Other", "category", 0xFF757575),
            )
            defaults.forEach { (name, icon, color) ->
                db.execSQL(
                    "INSERT INTO categories (name, iconName, color) VALUES (?, ?, ?)",
                    arrayOf(name, icon, color)
                )
            }
        }
    }
}
