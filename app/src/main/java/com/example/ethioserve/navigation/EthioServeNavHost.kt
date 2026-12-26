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
import com.example.ethioserve.feature_auth.domain.model.UserRole
import com.example.ethioserve.feature_auth.presentation.AuthViewModel
import com.example.ethioserve.feature_auth.presentation.login.LoginScreen
import com.example.ethioserve.feature_auth.presentation.onboarding.OnboardingScreen
import com.example.ethioserve.feature_auth.presentation.otp.OtpVerificationScreen
import com.example.ethioserve.feature_auth.presentation.register.RegisterScreen
import com.example.ethioserve.feature_auth.presentation.splash.SplashScreen
import com.example.ethioserve.feature_customer.presentation.CustomerViewModel
import com.example.ethioserve.feature_customer.presentation.booking.BookingFormScreen
import com.example.ethioserve.feature_customer.presentation.home.HomeScreen
import com.example.ethioserve.feature_customer.presentation.my_bookings.MyBookingsScreen
import com.example.ethioserve.feature_customer.presentation.provider_detail.ProviderDetailScreen
import com.example.ethioserve.feature_customer.presentation.review.LeaveReviewScreen
import com.example.ethioserve.feature_customer.presentation.search.SearchScreen
import com.example.ethioserve.feature_provider.presentation.ProviderViewModel
import com.example.ethioserve.feature_provider.presentation.profile.EditProviderProfileScreen
import com.example.ethioserve.feature_provider.presentation.requests.IncomingRequestsScreen
import com.example.ethioserve.feature_provider.presentation.reviews.ReceivedReviewsScreen
import com.example.ethioserve.feature_settings.presentation.SettingsScreen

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
            // Auth Flow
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
                    onRegisterSuccess = { phone, _ ->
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

            // Customer Flow
            composable(Screen.Home.route) {
                val customerViewModel: CustomerViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = customerViewModel,
                    onCategoryClick = { category ->
                        navController.navigate(Screen.Search.createRoute(category = category))
                    },
                    onProviderClick = { providerId ->
                        navController.navigate(Screen.ProviderDetail.createRoute(providerId))
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    }
                )
            }
            composable(
                route = Screen.Search.route,
                arguments = listOf(
                    navArgument("town") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("category") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val town = backStackEntry.arguments?.getString("town")
                val category = backStackEntry.arguments?.getString("category")
                val customerViewModel: CustomerViewModel = hiltViewModel()
                SearchScreen(
                    viewModel = customerViewModel,
                    initialCategory = category,
                    initialTown = town,
                    onProviderClick = { providerId ->
                        navController.navigate(Screen.ProviderDetail.createRoute(providerId))
                    }
                )
            }
            composable(
                route = Screen.ProviderDetail.route,
                arguments = listOf(navArgument("providerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val providerId = backStackEntry.arguments?.getString("providerId") ?: ""
                val customerViewModel: CustomerViewModel = hiltViewModel()
                ProviderDetailScreen(
                    providerId = providerId,
                    viewModel = customerViewModel,
                    onBookClick = { pId ->
                        navController.navigate(Screen.BookingForm.createRoute(pId))
                    }
                )
            }
            composable(
                route = Screen.BookingForm.route,
                arguments = listOf(navArgument("providerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val providerId = backStackEntry.arguments?.getString("providerId") ?: ""
                val customerViewModel: CustomerViewModel = hiltViewModel()
                BookingFormScreen(
                    providerId = providerId,
                    viewModel = customerViewModel,
                    onBookingCreated = {
                        navController.navigate(Screen.MyBookings.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
            composable(Screen.MyBookings.route) {
                val customerViewModel: CustomerViewModel = hiltViewModel()
                MyBookingsScreen(
                    viewModel = customerViewModel,
                    onLeaveReviewClick = { bookingId, providerId ->
                        navController.navigate(Screen.LeaveReview.createRoute(bookingId, providerId))
                    }
                )
            }
            composable(
                route = Screen.LeaveReview.route,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                    navArgument("providerId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
                val providerId = backStackEntry.arguments?.getString("providerId") ?: ""
                val customerViewModel: CustomerViewModel = hiltViewModel()
                LeaveReviewScreen(
                    bookingId = bookingId,
                    providerId = providerId,
                    viewModel = customerViewModel,
                    onReviewSubmitted = {
                        navController.popBackStack()
                    }
                )
            }

            // Provider Flow
            composable(Screen.IncomingRequests.route) {
                val providerViewModel: ProviderViewModel = hiltViewModel()
                IncomingRequestsScreen(viewModel = providerViewModel)
            }
            composable(Screen.ReceivedReviews.route) {
                val providerViewModel: ProviderViewModel = hiltViewModel()
                ReceivedReviewsScreen(viewModel = providerViewModel)
            }
            composable(Screen.EditProviderProfile.route) {
                val providerViewModel: ProviderViewModel = hiltViewModel()
                EditProviderProfileScreen(viewModel = providerViewModel)
            }

            // Settings
            composable(Screen.Settings.route) {
                val providerViewModel: ProviderViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = providerViewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
