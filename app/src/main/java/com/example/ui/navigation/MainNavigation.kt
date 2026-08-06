package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType

import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.cart.CartScreen
import com.example.ui.screens.checkout.CheckoutScreen
import com.example.ui.screens.checkout.OrderConfirmationScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.orderhistory.OrderHistoryScreen
import com.example.ui.screens.partner.PartnerScreen
import com.example.ui.screens.product.ProductDetailScreen
import com.example.ui.screens.restaurant.RestaurantScreen
import com.example.ui.screens.rider.RiderScreen
import com.example.ui.screens.tracking.LiveTrackingScreen
import com.example.ui.screens.support.ChatSupportScreen
import com.example.ui.screens.admin.AdminScreen

@Composable
fun MainNavigation(rootViewModel: RootViewModel = viewModel(factory = RootViewModel.Factory)) {
    val navController = rememberNavController()
    val isLoggedIn by rootViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val userRole by rootViewModel.userRole.collectAsStateWithLifecycle()
    
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) {
            when (userRole) {
                "partner" -> "partner_home"
                "rider" -> "rider_home"
                else -> "home" // default to customer
            }
        } else "login"
    ) {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                val dest = when (userRole) {
                    "partner" -> "partner_home"
                    "rider" -> "rider_home"
                    else -> "home"
                }
                navController.navigate(dest) {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("partner_home") {
            PartnerScreen(onLogoutClick = {
                rootViewModel.logout()
                navController.navigate("login") {
                    popUpTo("partner_home") { inclusive = true }
                }
            })
        }
        composable("rider_home") {
            RiderScreen(onLogoutClick = {
                rootViewModel.logout()
                navController.navigate("login") {
                    popUpTo("rider_home") { inclusive = true }
                }
            })
        }
        composable("home") {
            HomeScreen(
                onLogoutClick = {
                    rootViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onRestaurantClick = { restaurantId, restaurantName ->
                    navController.navigate("restaurant/$restaurantId/$restaurantName")
                },
                onCartClick = {
                    navController.navigate("cart")
                },
                onProfileClick = {
                    navController.navigate("profile")
                },
                onOrderHistoryClick = {
                    navController.navigate("order_history")
                }
            )
        }
        composable("profile") {
            com.example.ui.screens.profile.ProfileScreen(
                onNavigateUp = { navController.navigateUp() },
                onNavigateToAdmin = { navController.navigate("admin_console") }
            )
        }
        composable("admin_console") {
            AdminScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
        composable("order_history") {
            OrderHistoryScreen(
                onNavigateUp = { navController.navigateUp() },
                onNavigateToCart = { navController.navigate("cart") }
            )
        }
        composable(
            route = "restaurant/{restaurantId}/{restaurantName}",
            arguments = listOf(
                navArgument("restaurantId") { type = NavType.StringType },
                navArgument("restaurantName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val restaurantName = backStackEntry.arguments?.getString("restaurantName") ?: ""
            RestaurantScreen(
                restaurantName = restaurantName,
                onNavigateUp = { navController.navigateUp() },
                onMenuItemClick = { menuItemId ->
                    navController.navigate("product/$menuItemId")
                }
            )
        }
        composable(
            route = "product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) {
            ProductDetailScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
        composable("cart") {
            CartScreen(
                onNavigateUp = { navController.navigateUp() },
                onCheckoutSuccess = { navController.navigate("checkout") }
            )
        }
        composable("checkout") {
            CheckoutScreen(
                onNavigateUp = { navController.navigateUp() },
                onOrderSuccess = { orderId ->
                    navController.navigate("confirmation/$orderId") {
                        popUpTo("home")
                    }
                }
            )
        }
        composable(
            route = "confirmation/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderConfirmationScreen(
                orderId = orderId,
                onNavigateHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onTrackOrder = { id ->
                    navController.navigate("tracking/$id")
                }
            )
        }
        composable(
            route = "tracking/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            LiveTrackingScreen(
                orderId = orderId,
                onNavigateUp = { navController.navigateUp() },
                onChatSupport = { id -> navController.navigate("chat_support/$id") }
            )
        }
        composable(
            route = "chat_support/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            ChatSupportScreen(
                orderId = orderId,
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
