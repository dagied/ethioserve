package com.example.ethioserve.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object OtpVerification : Screen("otp_verification/{phone}") {
        fun createRoute(phone: String) = "otp_verification/$phone"
    }

    // Customer
    data object Home : Screen("customer_home")
    data object Search : Screen("customer_search?town={town}&category={category}") {
        fun createRoute(town: String? = null, category: String? = null): String {
            val townParam = town ?: ""
            val catParam = category ?: ""
            return "customer_search?town=$townParam&category=$catParam"
        }
    }
    data object ProviderList : Screen("provider_list?category={category}&town={town}") {
        fun createRoute(category: String? = null, town: String? = null): String {
            return "provider_list?category=${category ?: ""}&town=${town ?: ""}"
        }
    }
    data object ProviderDetail : Screen("provider_detail/{providerId}") {
        fun createRoute(providerId: String) = "provider_detail/$providerId"
    }
    data object BookingForm : Screen("booking_form/{providerId}") {
        fun createRoute(providerId: String) = "booking_form/$providerId"
    }
    data object MyBookings : Screen("my_bookings")
    data object LeaveReview : Screen("leave_review/{bookingId}/{providerId}") {
        fun createRoute(bookingId: String, providerId: String) = "leave_review/$bookingId/$providerId"
    }

    // Provider
    data object IncomingRequests : Screen("provider_requests")
    data object ProviderBookingDetail : Screen("provider_booking_detail/{bookingId}") {
        fun createRoute(bookingId: String) = "provider_booking_detail/$bookingId"
    }
    data object EditProviderProfile : Screen("edit_provider_profile")
    data object ReceivedReviews : Screen("received_reviews")

    // Shared Settings
    data object Settings : Screen("settings")
}
