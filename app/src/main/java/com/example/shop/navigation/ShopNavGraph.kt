package com.example.shop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.shop.ui.screens.splash.SplashScreen
import com.example.shop.ui.screens.onboarding.OnboardingScreen
import com.example.shop.ui.screens.auth.LoginScreen
import com.example.shop.ui.screens.auth.RegisterScreen
import com.example.shop.ui.screens.main.MainScreen
import com.example.shop.ui.screens.product.ProductDetailScreen
import com.example.shop.ui.screens.cart.CartTab
import com.example.shop.ui.screens.cart.CheckoutScreen
import com.example.shop.ui.screens.order.OrderListScreen
import com.example.shop.ui.screens.order.OrderDetailScreen
import com.example.shop.ui.screens.address.AddressListScreen
import com.example.shop.ui.screens.address.AddressEditScreen
import com.example.shop.ui.screens.settings.SettingsScreen

@Composable
fun ShopNavHost(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            MainScreen(
                onProductClick = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToCart = {
                    navController.navigate(Screen.Cart.route)
                },
                onNavigateToOrders = {
                    navController.navigate(Screen.OrderList.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailScreen(
                productId = productId,
                onBackClick = { navController.popBackStack() },
                onNavigateToCheckout = {
                    navController.navigate(Screen.Checkout.route)
                }
            )
        }

        composable(Screen.Cart.route) {
            CartTab(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                },
                onNavigateToCheckout = { _ ->
                    navController.navigate(Screen.Checkout.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Checkout.route) {
            CheckoutScreen(
                onBackClick = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(Screen.OrderList.Detail.createRoute(orderId)) {
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                },
                onSelectAddress = {
                    navController.navigate(Screen.AddressList.route)
                }
            )
        }

        composable(Screen.OrderList.route) {
            OrderListScreen(
                onOrderClick = { orderId ->
                    navController.navigate(Screen.OrderList.Detail.createRoute(orderId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.OrderList.Detail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetailScreen(
                orderId = orderId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.AddressList.route) {
            AddressListScreen(
                onAddressClick = { addressId ->
                    navController.navigate(Screen.AddressEdit.createRoute(addressId))
                },
                onAddAddress = {
                    navController.navigate(Screen.AddressEdit.createRoute(isNew = true))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddressEdit.route,
            arguments = listOf(
                navArgument("addressId") { type = NavType.StringType; defaultValue = "new" },
                navArgument("isNew") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val addressId = backStackEntry.arguments?.getString("addressId") ?: "new"
            val isNew = backStackEntry.arguments?.getBoolean("isNew") ?: false
            AddressEditScreen(
                addressId = addressId,
                isNew = isNew,
                onSave = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
