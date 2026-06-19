package com.gvelesiani.budgy.presentation.di

import com.gvelesiani.budgy.domain.repository.*
import com.gvelesiani.budgy.domain.usecase.budget.*
import com.gvelesiani.budgy.domain.usecase.category.*
import com.gvelesiani.budgy.domain.usecase.salary.*
import com.gvelesiani.budgy.domain.usecase.transaction.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides fun provideGetTransactions(r: TransactionRepository) = GetTransactionsUseCase(r)
    @Provides fun provideAddTransaction(r: TransactionRepository) = AddTransactionUseCase(r)
    @Provides fun provideUpdateTransaction(r: TransactionRepository) = UpdateTransactionUseCase(r)
    @Provides fun provideGetTransactionById(r: TransactionRepository) = GetTransactionByIdUseCase(r)
    @Provides fun provideDeleteTransaction(r: TransactionRepository) = DeleteTransactionUseCase(r)
    @Provides fun provideSearchTransactions(r: TransactionRepository) = SearchTransactionsUseCase(r)
    @Provides fun provideGetMonthlyTotals(r: TransactionRepository) = GetMonthlyTotalsUseCase(r)
    @Provides fun provideGetAllTimeTotals(r: TransactionRepository) = GetAllTimeTotalsUseCase(r)

    @Provides fun provideGetCategories(r: CategoryRepository) = GetCategoriesUseCase(r)
    @Provides fun provideAddCategory(r: CategoryRepository) = AddCategoryUseCase(r)
    @Provides fun provideDeleteCategory(r: CategoryRepository) = DeleteCategoryUseCase(r)

    @Provides fun provideGetBudgets(r: BudgetRepository) = GetBudgetsUseCase(r)
    @Provides fun provideAddBudget(r: BudgetRepository) = AddBudgetUseCase(r)
    @Provides fun provideDeleteBudget(r: BudgetRepository) = DeleteBudgetUseCase(r)

    @Provides fun provideGetSalaries(r: SalaryRepository) = GetSalariesUseCase(r)
    @Provides fun provideAddSalary(r: SalaryRepository) = AddSalaryUseCase(r)
    @Provides fun provideDeleteSalary(r: SalaryRepository) = DeleteSalaryUseCase(r)

}
