package com.hastakala.shop

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.hastakala.shop.ui.MainPagerScreen
import com.hastakala.shop.ui.saledetail.SaleDetailScreen
import com.hastakala.shop.ui.addproduct.AddProductScreen
import com.hastakala.shop.ui.logsale.LogSaleScreen

import com.google.firebase.auth.FirebaseAuth
import com.hastakala.shop.ui.auth.LoginScreen
import com.hastakala.shop.ui.auth.SignUpScreen
import com.hastakala.shop.ui.settings.SettingsScreen
import com.hastakala.shop.ui.productmanagement.ProductManagementScreen

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDest = if (currentUser != null) "main_pager" else "login"

    NavHost(
        navController = navController,
        startDestination = startDest
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("main_pager") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate("signup")
                }
            )
        }
        composable("signup") {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate("main_pager") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate("login")
                }
            )
        }
        composable("main_pager") {
            MainPagerScreen(navController = navController)
        }
        composable(
            route = "log_sale?saleId={saleId}",
            arguments = listOf(navArgument("saleId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            LogSaleScreen(
                navController = navController,
                saleId = backStackEntry.arguments?.getString("saleId")?.toLongOrNull(),
                onSaved = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "add_product?productId={productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            AddProductScreen(
                navController = navController,
                productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull()
            )
        }
        composable("sale_detail/{saleId}") {
            val saleId = it.arguments?.getString("saleId")?.toLongOrNull() ?: 0L
            SaleDetailScreen(navController = navController, saleId = saleId)
        }
        composable("product_management") {
            ProductManagementScreen(navController = navController)
        }
    }
}
