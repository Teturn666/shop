package com.example.shop.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home") {
        object Search : Screen("home/search")
        object CategoryDetail : Screen("home/category/{categoryId}") {
            fun createRoute(categoryId: String) = "home/category/$categoryId"
        }
    }
    object Discover : Screen("discover")
    object Cart : Screen("cart")
    object Profile : Screen("profile")

    object ProductDetail : Screen("product/{productId}") {
        fun createRoute(productId: String) = "product/$productId"
    }

    object Checkout : Screen("checkout")

    object OrderList : Screen("orders") {
        object Detail : Screen("orders/{orderId}") {
            fun createRoute(orderId: String) = "orders/$orderId"
        }
    }

    object AddressList : Screen("addresses")
    object AddressEdit : Screen("addresses/{addressId}?isNew={isNew}") {
        fun createRoute(addressId: String? = null, isNew: Boolean = false) =
            if (addressId != null) "addresses/$addressId?isNew=$isNew"
            else "addresses/new?isNew=$isNew"
    }

    object Settings : Screen("settings")
}
