package com.example.ethioserve.feature_customer.domain.repository

import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.Category
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review

interface CustomerRepository {
    suspend fun getCategories(): Resource<List<Category>>
    suspend fun getTowns(): List<String>
    suspend fun getTopProviders(limit: Int = 5): Resource<List<ProviderProfile>>
    suspend fun searchProviders(
        query: String?,
        town: String?,
        category: String?,
        page: Int = 1,
        pageSize: Int = 10
    ): Resource<List<ProviderProfile>>
    suspend fun getProviderDetails(providerId: String): Resource<ProviderProfile>
    suspend fun getProviderReviews(providerId: String): Resource<List<Review>>
    suspend fun createBooking(
        providerId: String,
        serviceDate: String,
        address: String,
        description: String
    ): Resource<Booking>
    suspend fun getCustomerBookings(customerId: String): Resource<List<Booking>>
    suspend fun cancelBooking(bookingId: String): Resource<Booking>
    suspend fun submitReview(
        bookingId: String,
        providerId: String,
        rating: Int,
        comment: String
    ): Resource<Review>
}
