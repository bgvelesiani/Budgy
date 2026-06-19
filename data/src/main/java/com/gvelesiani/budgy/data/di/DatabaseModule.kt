package com.gvelesiani.budgy.data.di

import android.content.Context
import com.gvelesiani.budgy.data.db.BudgyDatabase
import com.gvelesiani.budgy.data.db.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BudgyDatabase =
        BudgyDatabase.create(context)

    @Provides fun provideTransactionDao(db: BudgyDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideCategoryDao(db: BudgyDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideBudgetDao(db: BudgyDatabase): BudgetDao = db.budgetDao()
    @Provides fun provideSalaryDao(db: BudgyDatabase): SalaryDao = db.salaryDao()
}
