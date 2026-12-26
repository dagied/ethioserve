package com.example.ethioserve.feature_provider.data.repository

import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.BookingStatus
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review
import com.example.ethioserve.feature_provider.domain.repository.ProviderRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeProviderRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferences
) : ProviderRepository {

    private var currentProfile = ProviderProfile(
        id = "prov_1",
        userId = "usr_prov_1",
        name = "Tadesse Alemu",
        phone = "+251912345678",
        town = "Addis Ababa",
        category = "Electrician",
        skills = listOf("Residential Wiring", "Generator Setup", "Circuit Breakers", "Solar Panel Fitting"),
        bio = "Certified electrician with over 7 years of experience serving residential and commercial clients across Bole, CMC, and Kazanchis in Addis Ababa.",
        rating = 4.8,
        reviewCount = 28,
        priceRange = "400 - 800 ETB",
        hourlyRate = 500.0,
        avatarUrl = "https://images.unsplash.com/photo-1540569014015-19a7be504e3a?w=400",
        workPhotos = listOf(
            "https://images.unsplash.com/photo-1621905251189-08b45d6a269e?w=600",
            "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=600"
        )
    )

    private val providerBookings = mutableListOf(
        Booking(
            id = "bk_201",
            customerId = "usr_cust_2",
            customerName = "Marta Kebede",
            customerPhone = "+251922114455",
            providerId = "prov_1",
            providerName = "Tadesse Alemu",
            providerCategory = "Electrician",
            providerTown = "Addis Ababa",
            providerPhone = "+251912345678",
            serviceDate = "Today at 03:00 PM",
            address = "Kazanchis, Near ECA Building, Addis Ababa",
            description = "Short circuit in the kitchen outlets. Needs urgent diagnosis and repair.",
            status = BookingStatus.PENDING,
            createdAt = "Today"
        ),
        Booking(
            id = "bk_202",
            customerId = "usr_cust_3",
            customerName = "Getachew Zeleke",
            customerPhone = "+251933557799",
            providerId = "prov_1",
            providerName = "Tadesse Alemu",
            providerCategory = "Electrician",
            providerTown = "Addis Ababa",
            providerPhone = "+251912345678",
            serviceDate = "Tomorrow at 09:00 AM",
            address = "CMC Michael, Addis Ababa",
            description = "Install 6 new wall lights and replace main distribution box fuses.",
            status = BookingStatus.ACCEPTED,
            createdAt = "Yesterday"
        ),
        Booking(
            id = "bk_203",
            customerId = "usr_cust_1",
            customerName = "Abebe Bikila",
            customerPhone = "+251911234567",
            providerId = "prov_1",
            providerName = "Tadesse Alemu",
            providerCategory = "Electrician",
            providerTown = "Addis Ababa",
            providerPhone = "+251912345678",
            serviceDate = "2025-03-01",
            address = "Bole Atlas, Addis Ababa",
            description = "Living room rewiring and ceiling fan fitting.",
            status = BookingStatus.COMPLETED,
            hasReview = true,
            createdAt = "2025-03-01"
        )
    )

    private val providerReviews = mutableListOf(
        Review(
            id = "rev_201",
            bookingId = "bk_203",
            providerId = "prov_1",
            customerId = "usr_cust_1",
            customerName = "Abebe Bikila",
            rating = 5,
            comment = "Tadesse did an exceptional job! Very polite, brought his own tools, and finished the rewiring quickly.",
            createdAt = "2025-03-01"
        ),
        Review(
            id = "rev_202",
            bookingId = "bk_199",
            providerId = "prov_1",
            customerId = "usr_cust_4",
            customerName = "Sintayehu Girma",
            rating = 4,
            comment = "Good electrical service for generator installation in Bole. Clean work.",
            createdAt = "2025-02-25"
        )
    )

    override suspend fun getProviderProfile(userId: String): Resource<ProviderProfile> {
        delay(400)
        return Resource.Success(currentProfile)
    }

    override suspend fun updateProviderProfile(profile: ProviderProfile): Resource<ProviderProfile> {
        delay(600)
        currentProfile = profile
        userPreferences.saveUserInfo(
            userId = profile.userId,
            name = profile.name,
            phone = profile.phone,
            role = "PROVIDER"
        )
        return Resource.Success(currentProfile)
    }

    override suspend fun getIncomingRequests(providerId: String): Resource<List<Booking>> {
        delay(400)
        return Resource.Success(providerBookings.toList())
    }

    override suspend fun acceptBooking(bookingId: String): Resource<Booking> {
        delay(400)
        val index = providerBookings.indexOfFirst { it.id == bookingId }
        if (index == -1) return Resource.Error("Booking not found")

        val updated = providerBookings[index].copy(status = BookingStatus.ACCEPTED)
        providerBookings[index] = updated
        return Resource.Success(updated)
    }

    override suspend fun rejectBooking(bookingId: String): Resource<Booking> {
        delay(400)
        val index = providerBookings.indexOfFirst { it.id == bookingId }
        if (index == -1) return Resource.Error("Booking not found")

        val updated = providerBookings[index].copy(status = BookingStatus.REJECTED)
        providerBookings[index] = updated
        return Resource.Success(updated)
    }

    override suspend fun markBookingCompleted(bookingId: String): Resource<Booking> {
        delay(400)
        val index = providerBookings.indexOfFirst { it.id == bookingId }
        if (index == -1) return Resource.Error("Booking not found")

        val updated = providerBookings[index].copy(status = BookingStatus.COMPLETED)
        providerBookings[index] = updated
        return Resource.Success(updated)
    }

    override suspend fun getReceivedReviews(providerId: String): Resource<List<Review>> {
        delay(300)
        return Resource.Success(providerReviews.toList())
    }
}
