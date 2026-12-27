package com.example.phsar_agri.navigation
// Manages screen navigation and user access.

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.phsar_agri.R
import com.example.phsar_agri.data.repository.ChatRepository
import com.example.phsar_agri.ui.components.AppMessageHost
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.screens.auth.CompleteProfileScreen
import com.example.phsar_agri.ui.screens.auth.LoginRequiredScreen
import com.example.phsar_agri.ui.screens.auth.LoginScreen
import com.example.phsar_agri.ui.screens.auth.RegisterScreen
import com.example.phsar_agri.ui.screens.auth.SignInResult
import com.example.phsar_agri.ui.screens.auth.VerifyEmailScreen
import com.example.phsar_agri.ui.screens.chat.ChatListScreen
import com.example.phsar_agri.ui.screens.chat.ConversationScreen
import com.example.phsar_agri.ui.screens.farmer.FarmerProfileScreen
import com.example.phsar_agri.ui.screens.home.HomeScreen
import com.example.phsar_agri.ui.screens.home.ProductDetailsScreen
import com.example.phsar_agri.ui.screens.market.MarketPricesScreen
import com.example.phsar_agri.ui.screens.profile.EditProfileScreen
import com.example.phsar_agri.ui.screens.profile.ProfileScreen
import com.example.phsar_agri.ui.screens.profile.SwitchRoleScreen
import com.example.phsar_agri.ui.screens.review.WriteReviewScreen
import com.example.phsar_agri.ui.screens.sell.EditProductScreen
import com.example.phsar_agri.ui.screens.sell.MyProductsScreen
import com.example.phsar_agri.ui.screens.sell.PostProductScreen
import com.example.phsar_agri.ui.screens.sell.ProductPublishedScreen
import com.example.phsar_agri.ui.screens.sell.SellScreen
import com.example.phsar_agri.ui.screens.settings.HelpScreen
import com.example.phsar_agri.ui.screens.settings.LanguageScreen
import com.example.phsar_agri.ui.screens.splash.SplashScreen
import com.example.phsar_agri.ui.session.SessionViewModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Who is logged in (null = guest). Updates live after login, logout and role switch.
    val sessionViewModel: SessionViewModel = viewModel()
    val session by sessionViewModel.state.collectAsState()

    // Bottom bar: Sell only for farmers
    val navItems = bottomNavItems(session.isFarmer)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = navItems.any { it.route == currentRoute }

    var showLogoutDialog by remember { mutableStateOf(false) }

    // Total unread chat messages → number on the Chat tab (new listener for each account)
    val unreadCount by remember(session.uid) { ChatRepository().observeUnreadTotal() }
        .collectAsState(initial = 0)

    // Goes up by 1 on every logout → the Log in form in the Profile tab starts empty again
    var loginFormKey by remember { mutableIntStateOf(0) }

    // Pop-up text (read here so it follows the app language)
    val loggedOutText = stringResource(R.string.logged_out)

    // Switch between the main tabs without piling up screens
    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // "Log In" anywhere → the Log In screen
    fun openLogin() {
        navController.navigate(Routes.LOGIN) { launchSingleTop = true }
    }

    // After signing in: close Log In (and Register above it) → back where the user was
    fun finishSignIn() {
        if (!navController.popBackStack(Routes.LOGIN, inclusive = true)) {
            navController.popBackStack()
        }
    }

    // Google or phone sign-in finished
    fun handleSocialResult(result: SignInResult) {
        finishSignIn()
        if (result == SignInResult.NEEDS_PROFILE) {
            navController.navigate(Routes.COMPLETE_PROFILE)   // first time → choose role
        }
    }

    fun goHome() {
        if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
            navController.navigate(Routes.HOME)
        }
    }

    // Log out of Firebase AND Google (so the next person sees the account picker)
    fun logout() {
        scope.launch {
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
        sessionViewModel.logout()
        loginFormKey++
    }

    // Only email + password accounts need the "Check your inbox" step
    fun needsEmailCheck(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser ?: return false
        val usesPassword = user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
        return usesPassword && !user.isEmailVerified
    }

    // If a farmer switches to buyer while on Sell, leave the Sell tab
    LaunchedEffect(session.isFarmer, currentRoute) {
        if (!session.isLoading && currentRoute == Routes.SELL && !session.isFarmer) {
            openTab(Routes.HOME)
        }
    }

    // Signed in with Google/phone but closed the app before "Complete your profile" → show it again
    val signInRoutes = setOf(
        Routes.SPLASH, Routes.LOGIN, Routes.REGISTER, Routes.VERIFY_EMAIL, Routes.COMPLETE_PROFILE
    )
    LaunchedEffect(session.isLoading, session.uid, session.user, currentRoute) {
        if (!session.isLoading && session.uid != null && session.user == null &&
            currentRoute != null && currentRoute !in signInRoutes
        ) {
            delay(1_500)   // give the profile a moment to load first
            navController.navigate(Routes.COMPLETE_PROFILE) { launchSingleTop = true }
        }
    }

    // Box = the app + the pop-up card floating on top of it
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomNavBar(
                        items = navItems,
                        currentRoute = currentRoute,
                        onItemClick = { route -> openTab(route) },
                        // Red number on the Chat tab (only when logged in)
                        badges = if (session.isLoggedIn) mapOf(Routes.CHAT to unreadCount) else emptyMap()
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
                        // Reopened the app without confirming the email → back to "Check your inbox"
                        if (needsEmailCheck()) navController.navigate(Routes.VERIFY_EMAIL)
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
                        onProductClick = { cropId -> navController.navigate(Routes.productDetails(cropId)) },
                        onWriteReview = { id ->
                            // Guests log in first and come back to this profile
                            if (session.isLoggedIn) navController.navigate(Routes.writeReview(id)) else openLogin()
                        }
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
                        ChatListScreen(
                            onOpenChat = { otherUserId -> navController.navigate(Routes.conversation(otherUserId)) },
                            // A new list for each account, so after switching accounts you never see old chats
                            viewModel = viewModel(key = "chatList-${session.uid}")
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

                // One conversation
                composable(
                    route = Routes.CONVERSATION,
                    arguments = listOf(navArgument("otherUserId") { type = NavType.StringType })
                ) { entry ->
                    val otherUserId = entry.arguments?.getString("otherUserId").orEmpty()
                    ConversationScreen(
                        otherUserId = otherUserId,
                        onBack = { navController.popBackStack() },
                        onOpenProfile = { userId -> navController.navigate(Routes.farmerProfile(userId)) }
                    )
                }

                // ---------- Reviews ----------
                composable(
                    route = Routes.WRITE_REVIEW,
                    arguments = listOf(navArgument("farmerId") { type = NavType.StringType })
                ) { entry ->
                    val farmerId = entry.arguments?.getString("farmerId").orEmpty()
                    WriteReviewScreen(
                        farmerId = farmerId,
                        onDone = { navController.popBackStack() },
                        onCancel = { navController.popBackStack() }
                    )
                }

                // ---------- Profile ----------
                composable(Routes.PROFILE) {
                    val user = session.user
                    when {
                        // Guest → the Log in screen right inside the tab
                        !session.isLoggedIn -> LoginScreen(
                            onEmailLoggedIn = {
                                // Email never confirmed → "Check your inbox". Otherwise this tab becomes the profile.
                                if (needsEmailCheck()) navController.navigate(Routes.VERIFY_EMAIL)
                            },
                            onSocialResult = { result ->
                                if (result == SignInResult.NEEDS_PROFILE) {
                                    navController.navigate(Routes.COMPLETE_PROFILE)   // first time → choose role
                                }
                            },
                            onSignUp = { navController.navigate(Routes.REGISTER) },
                            viewModel = viewModel(key = "profileLogin-$loginFormKey"),
                            phoneViewModel = viewModel(key = "profilePhone-$loginFormKey")
                        )

                        user == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }

                        else -> ProfileScreen(
                            user = user,
                            onSwitchRole = { navController.navigate(Routes.SWITCH_ROLE) },
                            onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                            // Farmers: see your own profile, products and reviews like buyers do
                            onPublicProfile = { navController.navigate(Routes.farmerProfile(user.uid)) },
                            onLanguage = { navController.navigate(Routes.LANGUAGE) },
                            onHelp = { navController.navigate(Routes.HELP) },
                            onLogout = { showLogoutDialog = true }   // ask first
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

                // ---------- Log in / sign up ----------

                // Log in page opened from Home, Chat, product, etc. (has a back button)
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onEmailLoggedIn = {
                            if (needsEmailCheck()) {
                                // Email never confirmed → "Check your inbox"
                                finishSignIn()
                                navController.navigate(Routes.VERIFY_EMAIL)
                            } else {
                                finishSignIn()
                            }
                        },
                        onSocialResult = { result -> handleSocialResult(result) },
                        onSignUp = { navController.navigate(Routes.REGISTER) },
                        onBack = { navController.popBackStack() },
                        onGuest = { finishSignIn() }
                    )
                }

                // Create account with email or phone + role
                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onRegistered = {
                            finishSignIn()
                            navController.navigate(Routes.VERIFY_EMAIL)
                        },
                        onSocialResult = { result -> handleSocialResult(result) },
                        onLogIn = {
                            // Came from Log in → go back to it. Came from the Profile tab → back to the tab.
                            if (!navController.popBackStack(Routes.LOGIN, false)) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // "Check your inbox"
                composable(Routes.VERIFY_EMAIL) {
                    VerifyEmailScreen(
                        onVerified = { navController.popBackStack() },
                        onLogout = {
                            logout()
                            goHome()
                        }
                    )
                }

                // First time with Google or phone → choose Farmer/Buyer
                composable(Routes.COMPLETE_PROFILE) {
                    CompleteProfileScreen(
                        onDone = { navController.popBackStack() },
                        onLogout = {
                            logout()
                            goHome()
                        }
                    )
                }
            }
        }

        // Pop-up messages slide down from the top of the screen
        AppMessageHost(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }

    // ----- "Log out?" confirmation -----
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_title)) },
            text = { Text(stringResource(R.string.logout_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    logout()
                    openTab(Routes.HOME)
                    AppMessages.info(loggedOutText)   // "You have logged out."
                }) {
                    Text(
                        stringResource(R.string.log_out),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}