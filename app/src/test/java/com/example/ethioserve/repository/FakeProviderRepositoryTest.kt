package com.example.ethioserve.feature_provider.repository

import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.BookingStatus
import com.example.ethioserve.feature_provider.data.repository.FakeProviderRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeProviderRepositoryTest {

    private val dummyUserPreferences = object : UserPreferences(null) {
        override suspend fun saveUserInfo(userId: String, name: String, phone: String, role: String) {}
    }

    private val repository = FakeProviderRepositoryImpl(dummyUserPreferences)

    @Test
    fun getProviderProfile_returnsDefaultProfile() = runBlocking {
        val result = repository.getProviderProfile("usr_prov_1")

        assertTrue(result is Resource.Success)
        val profile = (result as Resource.Success).data
        assertEquals("Tadesse Alemu", profile.name)
        assertEquals("Electrician", profile.category)
    }

    @Test
    fun acceptBooking_updatesStatusToAccepted() = runBlocking {
        val result = repository.acceptBooking("bk_201")

        assertTrue(result is Resource.Success)
        val booking = (result as Resource.Success).data
        assertEquals(BookingStatus.ACCEPTED, booking.status)
    }

    @Test
    fun markBookingCompleted_updatesStatusToCompleted() = runBlocking {
        val result = repository.markBookingCompleted("bk_202")

        assertTrue(result is Resource.Success)
        val booking = (result as Resource.Success).data
        assertEquals(BookingStatus.COMPLETED, booking.status)
    }
}
