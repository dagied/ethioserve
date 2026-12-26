package com.example.ethioserve.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.ui.components.EmptyState
import com.example.ethioserve.feature_auth.domain.model.UserRole
import com.example.ethioserve.feature_auth.presentation.AuthViewModel
import com.example.ethioserve.feature_auth.presentation.login.LoginScreen
import com.example.ethioserve.feature_auth.presentation.onboarding.OnboardingScreen
import com.example.ethioserve.feature_auth.presentation.otp.OtpVerificationScreen
import com.example.ethioserve.feature_auth.presentation.register.RegisterScreen
import com.example.ethioserve.feature_auth.presentation.splash.SplashScreen

@Composable
fun EthioServeNavHost(
    navController: NavHostController,
    userPreferences: UserPreferences,
    modifier: Modifier = Modifier
) {
    val activeRole by userPreferences.activeRole.collectAsState(initial = "CUSTOMER")
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val customerBottomItems = listOf(
        BottomNavItem.CustomerHome,
        BottomNavItem.CustomerSearch,
        BottomNavItem.CustomerBookings,
        BottomNavItem.CustomerSettings
    )

    val providerBottomItems = listOf(
        BottomNavItem.ProviderRequests,
        BottomNavItem.ProviderReviews,
        BottomNavItem.ProviderProfile,
        BottomNavItem.ProviderSettings
    )

    val currentBottomItems = if (activeRole == "PROVIDER") providerBottomItems else customerBottomItems
    val showBottomBar = currentBottomItems.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    currentBottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.titleRes)
                                )
                            },
                            label = { Text(stringResource(item.titleRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                SplashScreen(
                    viewModel = authViewModel,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Onboarding.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                OnboardingScreen(
                    viewModel = authViewModel,
                    onFinishOnboarding = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Login.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        val target = if (role == UserRole.PROVIDER) Screen.IncomingRequests.route else Screen.Home.route
                        navController.navigate(target) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            composable(Screen.Register.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { phone, role ->
                        navController.navigate(Screen.OtpVerification.createRoute(phone))
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }
            composable(
                route = Screen.OtpVerification.route,
                arguments = listOf(navArgument("phone") { type = NavType.StringType })
            ) { backStackEntry ->
                val phone = backStackEntry.arguments?.getString("phone") ?: ""
                val authViewModel: AuthViewModel = hiltViewModel()
                OtpVerificationScreen(
                    phone = phone,
                    viewModel = authViewModel,
                    onVerificationSuccess = {
                        val target = if (activeRole == "PROVIDER") Screen.IncomingRequests.route else Screen.Home.route
                        navController.navigate(target) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            // Customer
            composable(Screen.Home.route) {
                EmptyState(title = "Customer Home", message = "Categories & Top Providers")
            }
            composable(Screen.Search.route) {
                EmptyState(title = "Search & Filter", message = "Filter by Town and Category")
            }
            composable(Screen.MyBookings.route) {
                EmptyState(title = "My Bookings", message = "Active & Past Bookings")
            }

            // Provider
            composable(Screen.IncomingRequests.route) {
                EmptyState(title = "Incoming Requests", message = "Provider Requests")
            }
            composable(Screen.ReceivedReviews.route) {
                EmptyState(title = "Received Reviews", message = "Provider Reviews")
            }
            composable(Screen.EditProviderProfile.route) {
                EmptyState(title = "Edit Profile", message = "Provider Profile")
            }

            // Settings
            composable(Screen.Settings.route) {
                EmptyState(title = "Settings", message = "App Settings")
            }
        }
    }
}
