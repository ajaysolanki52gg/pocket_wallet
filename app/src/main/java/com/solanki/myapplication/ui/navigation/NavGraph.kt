package com.solanki.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.solanki.myapplication.ui.screen.AnalyticsScreen
import com.solanki.myapplication.ui.screen.AddEditAccountScreen
import com.solanki.myapplication.ui.screen.AddEditTransactionScreen
import com.solanki.myapplication.ui.screen.AddEditTemplateScreen
import com.solanki.myapplication.ui.screen.HomeScreen
import com.solanki.myapplication.ui.screen.AccountListScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToAccountDetail = { accountIds ->
                    navController.navigate(Screen.Analytics.createRoute(accountIds, 0))
                },
                onNavigateToAddAccount = {
                    navController.navigate(Screen.AddEditAccount.createRoute())
                },
                onNavigateToAccountList = {
                    navController.navigate(Screen.AccountList.route)
                },
                onNavigateToAddTransaction = { accountId, transactionId ->
                    navController.navigate(Screen.AddEditTransaction.createRoute(accountId, transactionId))
                },
                onNavigateToCategorySpending = { accountIds ->
                    navController.navigate(Screen.Analytics.createRoute(accountIds, 1))
                },
                onNavigateToAnalytics = { accountIds, initialPage ->
                    navController.navigate(Screen.Analytics.createRoute(accountIds, initialPage))
                }
            )
        }
        composable(Screen.AccountList.route) {
            AccountListScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditAccount = { accountId ->
                    navController.navigate(Screen.AddEditAccount.createRoute(accountId))
                }
            )
        }
        composable(
            route = Screen.Analytics.route,
            arguments = listOf(
                navArgument("accountIds") { type = NavType.StringType },
                navArgument("initialPage") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val accountIdsArg = backStackEntry.arguments?.getString("accountIds") ?: "all"
            val initialPage = backStackEntry.arguments?.getInt("initialPage") ?: 0
            val firstAccountId = accountIdsArg.split(",").firstOrNull()?.toLongOrNull() ?: -1L
            AnalyticsScreen(
                accountId = firstAccountId,
                initialPage = initialPage,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditTransaction = { accId, transId ->
                    navController.navigate(Screen.AddEditTransaction.createRoute(accId, transId))
                }
            )
        }
        composable(
            route = Screen.AddEditAccount.route,
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getLong("accountId") ?: -1L
            AddEditAccountScreen(
                accountId = accountId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AddEditTransaction.route,
            arguments = listOf(
                navArgument("accountId") { type = NavType.LongType },
                navArgument("transactionId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getLong("accountId") ?: -1L
            val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
            AddEditTransactionScreen(
                accountId = accountId,
                transactionId = transactionId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddTemplate = {
                    navController.navigate(Screen.AddEditTemplate.createRoute())
                }
            )
        }
        composable(
            route = Screen.AddEditTemplate.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val templateId = backStackEntry.arguments?.getLong("templateId") ?: -1L
            AddEditTemplateScreen(
                templateId = templateId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
