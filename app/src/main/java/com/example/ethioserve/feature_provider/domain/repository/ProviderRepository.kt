package com.example.ethioserve.feature_provider.domain.repository

import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review

interface ProviderRepository {
    suspend fun getProviderProfile(userId: String): Resource<ProviderProfile>
    suspend fun updateProviderProfile(profile: ProviderProfile): Resource<ProviderProfile>
    suspend fun getIncomingRequests(providerId: String): Resource<List<Booking>>
    suspend fun acceptBooking(bookingId: String): Resource<Booking>
    suspend fun rejectBooking(bookingId: String): Resource<Booking>
    suspend fun markBookingCompleted(bookingId: String): Resource<Booking>
    suspend fun getReceivedReviews(providerId: String): Resource<List<Review>>
}
