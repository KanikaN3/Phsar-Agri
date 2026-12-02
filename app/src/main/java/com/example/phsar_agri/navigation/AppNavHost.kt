package com.example.phsar_agri.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.phsar_agri.ui.components.PlaceholderScreen
import com.example.phsar_agri.ui.screens.home.HomeScreen
import com.example.phsar_agri.ui.screens.splash.SplashScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Which screen is showing right now? (updates automatically)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // TEMPORARY: everyone is a guest. Step 3 replaces this with the user's real active role.
    val isFarmer = false
    val navItems = bottomNavItems(isFarmer)

    // Show the bottom bar only on the main tabs (not on Splash, Login, Product details...).
    val showBottomBar = navItems.any { it.route == currentRoute }

    // Switch tabs without stacking up history (tapping Home 10 times ≠ 10 back presses).
    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(items = navItems, currentRoute = currentRoute, onItemClick = ::openTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            // Remove Splash so the Back button never returns to it.
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(onLoginClick = { openTab(Routes.PROFILE) })
            }
            composable(Routes.MARKET_PRICES) {
                PlaceholderScreen(
                    title = "Market Prices",
                    message = "Crop reference prices will be built in Step 6."
                )
            }
            composable(Routes.SELL) {
                PlaceholderScreen(
                    title = "Sell",
                    message = "Post New Product and My Products will be built in Step 4."
                )
            }
            composable(Routes.CHAT) {
                PlaceholderScreen(
                    title = "Chat",
                    message = "Log in to chat with farmers. Login will be built in Step 3."
                )
            }
            composable(Routes.PROFILE) {
                PlaceholderScreen(
                    title = "Profile",
                    message = "Guests will see Log In and Create Account here (Step 3)."
                )
            }
        }
    }
}