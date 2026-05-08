package com.bukuwarung.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Product
import com.bukuwarung.app.ui.screens.dashboard.DashboardScreen
import com.bukuwarung.app.ui.screens.pos.PosScreen
import com.bukuwarung.app.ui.screens.receipt.ReceiptScreen
import com.bukuwarung.app.ui.screens.report.ReportScreen
import com.bukuwarung.app.ui.screens.settings.SettingsScreen
import com.bukuwarung.app.ui.screens.setup.SetupScreen
import com.bukuwarung.app.ui.screens.stock.AddEditProductScreen
import com.bukuwarung.app.ui.screens.stock.StockScreen

sealed class Screen(val route: String) {
    object Setup : Screen("setup")
    object Dashboard : Screen("dashboard")
    object Pos : Screen("pos")
    object Stock : Screen("stock")
    object Report : Screen("report")
    object Settings : Screen("settings")
    object AddProduct : Screen("product/add")
    object EditProduct : Screen("product/edit/{productId}") {
        fun route(id: Long) = "product/edit/$id"
    }
    object Receipt : Screen("receipt/{transactionId}") {
        fun route(txId: Long) = "receipt/$txId"
    }
}

@Composable
fun AppNavigation(navController: NavHostController, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Setup.route) {
            SetupScreen(onSetupComplete = {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Setup.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToPos = { navController.navigate(Screen.Pos.route) },
                onNavigateToStock = { navController.navigate(Screen.Stock.route) },
                onNavigateToReport = { navController.navigate(Screen.Report.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Pos.route) {
            PosScreen(
                onTransactionComplete = { txId ->
                    navController.navigate(Screen.Receipt.route(txId)) {
                        popUpTo(Screen.Pos.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Stock.route) {
            StockScreen(
                onBack = { navController.popBackStack() },
                onAddProduct = { navController.navigate(Screen.AddProduct.route) },
                onEditProduct = { id -> navController.navigate(Screen.EditProduct.route(id)) }
            )
        }
        composable(Screen.Report.route) {
            ReportScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AddProduct.route) {
            AddEditProductScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStack ->
            val productId = backStack.arguments?.getLong("productId") ?: return@composable
            val context = LocalContext.current
            val app = context.applicationContext as BukuWarungApp
            var product by remember { mutableStateOf<Product?>(null) }
            var loading by remember { mutableStateOf(true) }
            LaunchedEffect(productId) {
                product = app.productRepository.getProductById(productId)
                loading = false
            }
            if (!loading) {
                AddEditProductScreen(
                    existingProduct = product,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Screen.Receipt.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.LongType })
        ) { backStack ->
            val txId = backStack.arguments?.getLong("transactionId") ?: 0L
            ReceiptScreen(
                transactionId = txId,
                onDone = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
