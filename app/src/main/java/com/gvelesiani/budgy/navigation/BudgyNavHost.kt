package com.gvelesiani.budgy.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gvelesiani.budgy.presentation.navigation.Screen
import com.gvelesiani.budgy.presentation.screen.addeditbudget.AddEditBudgetScreen
import com.gvelesiani.budgy.presentation.screen.addtransaction.AddTransactionScreen
import com.gvelesiani.budgy.presentation.screen.budgets.BudgetsScreen
import com.gvelesiani.budgy.presentation.screen.categories.CategoriesScreen
import com.gvelesiani.budgy.presentation.screen.dashboard.DashboardScreen
import com.gvelesiani.budgy.presentation.screen.salary.SalaryScreen
import com.gvelesiani.budgy.presentation.screen.transactions.TransactionsScreen

private val tabRoutes = listOf(
    Screen.Dashboard.route,
    Screen.Transactions.route,
    Screen.Budgets.route,
    Screen.Salary.route,
    Screen.Categories.route,
)

private fun NavBackStackEntry.tabIndex() = tabRoutes.indexOf(destination.route)

// Returns +1 if navigating forward (left→right index), -1 if backward, 0 if not a tab transition
private fun tabDirection(from: NavBackStackEntry, to: NavBackStackEntry): Int {
    val a = from.tabIndex()
    val b = to.tabIndex()
    return when {
        a == -1 || b == -1 -> 0
        b > a -> 1
        b < a -> -1
        else -> 0
    }
}

@Composable
fun BudgyNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        enterTransition = {
            val dir = tabDirection(initialState, targetState)
            if (dir < 0) slideInHorizontally(tween(200)) { -it }
            else slideInHorizontally(tween(200)) { it }
        },
        exitTransition = {
            val dir = tabDirection(initialState, targetState)
            if (dir < 0) slideOutHorizontally(tween(200)) { it }
            else slideOutHorizontally(tween(200)) { -it }
        },
        popEnterTransition = {
            val dir = tabDirection(initialState, targetState)
            when {
                dir < 0 -> slideInHorizontally(tween(200)) { -it }
                dir > 0 -> slideInHorizontally(tween(200)) { it }
                else -> slideInHorizontally(tween(200)) { -it }
            }
        },
        popExitTransition = {
            val dir = tabDirection(initialState, targetState)
            when {
                dir < 0 -> slideOutHorizontally(tween(200)) { it }
                dir > 0 -> slideOutHorizontally(tween(200)) { -it }
                else -> slideOutHorizontally(tween(200)) { it }
            }
        }
    ) {

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onAddTransaction = { navController.navigate(Screen.AddTransaction.route()) },
                onTransactionClick = { id -> navController.navigate(Screen.AddTransaction.route(id)) },
                onDeleteTransaction = { /* handled inside */ }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionsScreen(
                onAddTransaction = { navController.navigate(Screen.AddTransaction.route()) },
                onTransactionClick = { id -> navController.navigate(Screen.AddTransaction.route(id)) }
            )
        }

        composable(Screen.Budgets.route) {
            BudgetsScreen(
                onAddBudget = { month, year -> navController.navigate(Screen.AddBudget.route(month = month, year = year)) }
            )
        }

        composable(Screen.Salary.route) { SalaryScreen() }
        composable(Screen.Categories.route) { CategoriesScreen() }

        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) {
            AddTransactionScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.AddBudget.route,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType; defaultValue = -1L },
                navArgument("month") { type = NavType.IntType; defaultValue = 0 },
                navArgument("year") { type = NavType.IntType; defaultValue = 0 }
            )
        ) {
            AddEditBudgetScreen(onBack = { navController.popBackStack() })
        }
    }
}
