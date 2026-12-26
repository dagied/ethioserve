package com.example.ethioserve.repository

import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.data.repository.FakeCustomerRepositoryImpl
import com.example.ethioserve.feature_customer.domain.model.BookingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeCustomerRepositoryTest {

    private val dummyUserPreferences = object : UserPreferences(null) {
        override val loggedInUserId: Flow<String?> = flowOf("usr_cust_1")
        override val loggedInUserName: Flow<String?> = flowOf("Abebe Bikila")
        override val loggedInUserPhone: Flow<String?> = flowOf("+251911234567")
    }

    private val repository = FakeCustomerRepositoryImpl(dummyUserPreferences)

    @Test
    fun getCategories_returnsNonEmptyList() = runBlocking {
        val result = repository.getCategories()

        assertTrue(result is Resource.Success)
        val categories = (result as Resource.Success).data
        assertTrue(categories.isNotEmpty())
    }

    @Test
    fun searchProviders_filtersByTownAndCategory() = runBlocking {
        val result = repository.searchProviders(
            query = "",
            town = "Adama",
            category = "Plumber"
        )

        assertTrue(result is Resource.Success)
        val providers = (result as Resource.Success).data
        assertTrue(providers.all { it.town.equals("Adama", ignoreCase = true) && it.category.equals("Plumber", ignoreCase = true) })
    }

    @Test
    fun createBooking_createsPendingBooking() = runBlocking {
        val result = repository.createBooking(
            providerId = "prov_1",
            serviceDate = "Tomorrow at 10 AM",
            address = "Bole, Addis Ababa",
            description = "Wiring fix"
        )

        assertTrue(result is Resource.Success)
        val booking = (result as Resource.Success).data
        assertEquals(BookingStatus.PENDING, booking.status)
        assertEquals("prov_1", booking.providerId)
    }

    @Test
    fun submitReview_forCompletedBooking_returnsErrorIfAlreadyReviewed() = runBlocking {
        val result = repository.submitReview(
            bookingId = "bk_102",
            providerId = "prov_2",
            rating = 5,
            comment = "Great plumbing service!"
        )

        assertTrue(result is Resource.Error)
    }
}
