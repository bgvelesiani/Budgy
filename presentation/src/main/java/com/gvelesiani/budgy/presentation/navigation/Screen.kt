package com.gvelesiani.budgy.presentation.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Transactions : Screen("transactions")
    object Budgets : Screen("budgets")
    object Salary : Screen("salary")
    object Categories : Screen("categories")
    object AddTransaction : Screen("add_transaction?id={id}") {
        fun route(id: Long = -1L) = "add_transaction?id=$id"
    }
    object AddBudget : Screen("add_budget?id={id}&month={month}&year={year}") {
        fun route(id: Long = -1L, month: Int = 0, year: Int = 0) = "add_budget?id=$id&month=$month&year=$year"
    }
    object AddSalary : Screen("add_salary?id={id}") {
        fun route(id: Long = -1L) = "add_salary?id=$id"
    }
    object AddCategory : Screen("add_category")
}
