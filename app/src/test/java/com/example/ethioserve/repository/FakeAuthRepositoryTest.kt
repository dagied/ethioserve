package com.example.ethioserve.repository

import com.example.ethioserve.core.data.local.TokenManager
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_auth.data.repository.FakeAuthRepositoryImpl
import com.example.ethioserve.feature_auth.domain.model.UserRole
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {

    private val dummyTokenManager = object : TokenManager(null) {
        override suspend fun saveTokens(accessToken: String, refreshToken: String) {}
        override suspend fun clearTokens() {}
    }

    private val dummyUserPreferences = object : UserPreferences(null) {
        override suspend fun saveUserInfo(userId: String, name: String, phone: String, role: String) {}
        override suspend fun clearSession() {}
    }

    private val repository = FakeAuthRepositoryImpl(dummyTokenManager, dummyUserPreferences)

    @Test
    fun login_withValidEthiopianPhone_returnsSuccess() = runBlocking {
        val result = repository.login("0912345678", "password123")

        assertTrue(result is Resource.Success)
        val user = (result as Resource.Success).data
        assertEquals("+251912345678", user.phone)
    }

    @Test
    fun login_withInvalidPhone_returnsError() = runBlocking {
        val result = repository.login("12345", "password123")

        assertTrue(result is Resource.Error)
    }

    @Test
    fun register_withCustomerRole_createsCustomerUser() = runBlocking {
        val result = repository.register(
            fullName = "Abebe Bikila",
            phone = "0911223344",
            password = "pass",
            role = UserRole.CUSTOMER,
            town = "Addis Ababa"
        )

        assertTrue(result is Resource.Success)
        val user = (result as Resource.Success).data
        assertEquals(UserRole.CUSTOMER, user.role)
        assertEquals("Abebe Bikila", user.fullName)
    }

    @Test
    fun verifyOtp_with6DigitCode_returnsSuccess() = runBlocking {
        val result = repository.verifyOtp("0912345678", "123456")

        assertTrue(result is Resource.Success)
    }
}
