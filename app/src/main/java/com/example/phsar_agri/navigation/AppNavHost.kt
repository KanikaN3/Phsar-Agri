package com.example.phsar_agri.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.phsar_agri.ui.components.PlaceholderScreen
import com.example.phsar_agri.ui.screens.auth.LoginRequiredScreen
import com.example.phsar_agri.ui.screens.auth.LoginScreen
import com.example.phsar_agri.ui.screens.auth.RegisterScreen
import com.example.phsar_agri.ui.screens.farmer.FarmerProfileScreen
import com.example.phsar_agri.ui.screens.home.HomeScreen
import com.example.phsar_agri.ui.screens.home.ProductDetailsScreen
import com.example.phsar_agri.ui.screens.market.MarketPricesScreen
import com.example.phsar_agri.ui.screens.profile.EditProfileScreen
import com.example.phsar_agri.ui.screens.profile.GuestProfileScreen
import com.example.phsar_agri.ui.screens.profile.ProfileScreen
import com.example.phsar_agri.ui.screens.profile.SwitchRoleScreen
import com.example.phsar_agri.ui.screens.sell.EditProductScreen
import com.example.phsar_agri.ui.screens.sell.MyProductsScreen
import com.example.phsar_agri.ui.screens.sell.PostProductScreen
import com.example.phsar_agri.ui.screens.sell.ProductPublishedScreen
import com.example.phsar_agri.ui.screens.sell.SellScreen
import com.example.phsar_agri.ui.screens.settings.HelpScreen
import com.example.phsar_agri.ui.screens.settings.LanguageScreen
import com.example.phsar_agri.ui.screens.splash.SplashScreen
import com.example.phsar_agri.ui.session.SessionViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Who is logged in (null = guest). Updates live after login, logout and role switch.
    val sessionViewModel: SessionViewModel = viewModel()
    val session by sessionViewModel.state.collectAsState()

    // Bottom bar: Sell only for farmers
    val navItems = bottomNavItems(session.isFarmer)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = navItems.any { it.route == currentRoute }

    // Switch between the main tabs without piling up screens
    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // After login, LoginScreen pops back, so the user returns to the screen they came from
    fun openLogin() {
        navController.navigate(Routes.LOGIN)
    }

    // If a farmer switches to buyer while on Sell, leave the Sell tab
    LaunchedEffect(session.isFarmer, currentRoute) {
        if (!session.isLoading && currentRoute == Routes.SELL && !session.isFarmer) {
            openTab(Routes.HOME)
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    items = navItems,
                    currentRoute = currentRoute,
                    onItemClick = { route -> openTab(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {

            // ---------- Splash ----------
            composable(Routes.SPLASH) {
                SplashScreen {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }

            // ---------- Home ----------
            composable(Routes.HOME) {
                HomeScreen(
                    isLoggedIn = session.isLoggedIn,
                    onLoginClick = { openLogin() },
                    onProductClick = { cropId -> navController.navigate(Routes.productDetails(cropId)) }
                )
            }

            composable(
                route = Routes.PRODUCT_DETAILS,
                arguments = listOf(navArgument("cropId") { type = NavType.StringType })
            ) { entry ->
                val cropId = entry.arguments?.getString("cropId").orEmpty()
                ProductDetailsScreen(
                    cropId = cropId,
                    onBack = { navController.popBackStack() },
                    onChat = { farmerId ->
                        // Guests log in first and come back here after
                        if (session.isLoggedIn) navController.navigate(Routes.conversation(farmerId)) else openLogin()
                    },
                    onViewFarmer = { farmerId -> navController.navigate(Routes.farmerProfile(farmerId)) },
                    onEdit = { id -> navController.navigate(Routes.editProduct(id)) }
                )
            }

            composable(
                route = Routes.FARMER_PROFILE,
                arguments = listOf(navArgument("farmerId") { type = NavType.StringType })
            ) { entry ->
                val farmerId = entry.arguments?.getString("farmerId").orEmpty()
                FarmerProfileScreen(
                    farmerId = farmerId,
                    onBack = { navController.popBackStack() },
                    onChat = { otherId ->
                        if (session.isLoggedIn) navController.navigate(Routes.conversation(otherId)) else openLogin()
                    },
                    onProductClick = { cropId -> navController.navigate(Routes.productDetails(cropId)) }
                )
            }

            // ---------- Market Prices ----------
            composable(Routes.MARKET_PRICES) {
                MarketPricesScreen()
            }

            // ---------- Sell (farmers) ----------
            composable(Routes.SELL) {
                SellScreen(
                    onPostProduct = { navController.navigate(Routes.POST_PRODUCT) },
                    onMyProducts = { navController.navigate(Routes.MY_PRODUCTS) }
                )
            }

            composable(Routes.POST_PRODUCT) {
                PostProductScreen(
                    farmerName = session.user?.name.orEmpty(),
                    onPublished = { cropId ->
                        navController.navigate(Routes.productPublished(cropId)) {
                            popUpTo(Routes.POST_PRODUCT) { inclusive = true }
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.PRODUCT_PUBLISHED,
                arguments = listOf(navArgument("cropId") { type = NavType.StringType })
            ) { entry ->
                val cropId = entry.arguments?.getString("cropId").orEmpty()
                ProductPublishedScreen(
                    cropId = cropId,
                    onMyProducts = {
                        navController.navigate(Routes.MY_PRODUCTS) { popUpTo(Routes.SELL) }
                    },
                    onPostAnother = {
                        navController.navigate(Routes.POST_PRODUCT) { popUpTo(Routes.SELL) }
                    },
                    onBackToSell = { navController.popBackStack(Routes.SELL, false) }
                )
            }

            composable(Routes.MY_PRODUCTS) {
                MyProductsScreen(
                    onBack = { navController.popBackStack() },
                    onPostProduct = { navController.navigate(Routes.POST_PRODUCT) },
                    onEdit = { cropId -> navController.navigate(Routes.editProduct(cropId)) }
                )
            }

            composable(
                route = Routes.EDIT_PRODUCT,
                arguments = listOf(navArgument("cropId") { type = NavType.StringType })
            ) { entry ->
                val cropId = entry.arguments?.getString("cropId").orEmpty()
                EditProductScreen(
                    cropId = cropId,
                    onSaved = { navController.popBackStack() },
                    onCancel = { navController.popBackStack() }
                )
            }

            // ---------- Chat ----------
            composable(Routes.CHAT) {
                if (session.isLoggedIn) {
                    PlaceholderScreen(
                        title = "Chat",
                        message = "Your conversations come in Step 9."
                    )
                } else {
                    LoginRequiredScreen(
                        message = "Log in to chat with farmers and buyers.",
                        onLogIn = { openLogin() },
                        onCreateAccount = { navController.navigate(Routes.REGISTER) },
                        onKeepBrowsing = { openTab(Routes.HOME) }
                    )
                }
            }

            // One conversation (opened from Chat buttons). Real chat comes in Step 9.
            composable(
                route = Routes.CONVERSATION,
                arguments = listOf(navArgument("otherUserId") { type = NavType.StringType })
            ) {
                PlaceholderScreen(
                    title = "Chat",
                    message = "Messages coming.",
                    onBack = { navController.popBackStack() }
                )
            }

            // ---------- Profile ----------
            composable(Routes.PROFILE) {
                val user = session.user
                when {
                    !session.isLoggedIn -> GuestProfileScreen(
                        onLogIn = { openLogin() },
                        onCreateAccount = { navController.navigate(Routes.REGISTER) }
                    )

                    user == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }

                    else -> ProfileScreen(
                        user = user,
                        onSwitchRole = { navController.navigate(Routes.SWITCH_ROLE) },
                        onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                        onLanguage = { navController.navigate(Routes.LANGUAGE) },
                        onHelp = { navController.navigate(Routes.HELP) },
                        onLogout = {
                            sessionViewModel.logout()
                            openTab(Routes.HOME)
                        }
                    )
                }
            }

            composable(Routes.SWITCH_ROLE) {
                val user = session.user
                if (user != null) {
                    SwitchRoleScreen(
                        user = user,
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.EDIT_PROFILE) {
                val user = session.user
                if (user != null) {
                    EditProfileScreen(
                        user = user,
                        onSaved = { navController.popBackStack() },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.LANGUAGE) {
                LanguageScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.HELP) {
                HelpScreen(onBack = { navController.popBackStack() })
            }

            // ---------- Log In / Create Account ----------
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = { navController.popBackStack() },   // back to where the user came from
                    onCreateAccount = { navController.navigate(Routes.REGISTER) },
                    onContinueAsGuest = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.popBackStack()
                        // If we came Login → Register, also close Login
                        if (navController.currentDestination?.route == Routes.LOGIN) {
                            navController.popBackStack()
                        }
                    },
                    onLogIn = {
                        if (!navController.popBackStack(Routes.LOGIN, false)) {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.REGISTER) { inclusive = true }
                            }
                        }
                    },
                    onContinueAsGuest = { navController.popBackStack(Routes.HOME, false) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}