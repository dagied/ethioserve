package com.example.ethioserve.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ethioserve.R

sealed class BottomNavItem(
    val route: String,
    val titleRes: Int,
    val icon: ImageVector
) {
    data object CustomerHome : BottomNavItem(Screen.Home.route, R.string.nav_home, Icons.Default.Home)
    data object CustomerSearch : BottomNavItem(Screen.Search.route, R.string.nav_search, Icons.Default.Search)
    data object CustomerBookings : BottomNavItem(Screen.MyBookings.route, R.string.nav_my_bookings, Icons.Default.Assignment)
    data object CustomerSettings : BottomNavItem(Screen.Settings.route, R.string.nav_settings, Icons.Default.Settings)

    data object ProviderRequests : BottomNavItem(Screen.IncomingRequests.route, R.string.nav_requests, Icons.Default.Assignment)
    data object ProviderReviews : BottomNavItem(Screen.ReceivedReviews.route, R.string.nav_reviews, Icons.Default.Star)
    data object ProviderProfile : BottomNavItem(Screen.EditProviderProfile.route, R.string.nav_profile, Icons.Default.Person)
    data object ProviderSettings : BottomNavItem(Screen.Settings.route, R.string.nav_settings, Icons.Default.Settings)
}
