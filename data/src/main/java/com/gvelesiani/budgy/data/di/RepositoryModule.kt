package com.gvelesiani.budgy.data.di

import com.gvelesiani.budgy.data.repository.*
import com.gvelesiani.budgy.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository
    @Binds @Singleton abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
    @Binds @Singleton abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository
    @Binds @Singleton abstract fun bindSalaryRepository(impl: SalaryRepositoryImpl): SalaryRepository
    @Binds @Singleton abstract fun bindCurrencyRepository(impl: CurrencyRepositoryImpl): CurrencyRepository
}
