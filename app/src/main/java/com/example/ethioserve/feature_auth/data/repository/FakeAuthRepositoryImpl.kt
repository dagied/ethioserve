package com.example.ethioserve.feature_auth.data.repository

import com.example.ethioserve.core.data.local.TokenManager
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.core.util.PhoneFormatter
import com.example.ethioserve.feature_auth.domain.model.User
import com.example.ethioserve.feature_auth.domain.model.UserRole
import com.example.ethioserve.feature_auth.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeAuthRepositoryImpl @Inject constructor(
    private val tokenManager: TokenManager,
    private val userPreferences: UserPreferences
) : AuthRepository {

    private val fakeUsers = mutableListOf(
        User(
            id = "usr_cust_1",
            fullName = "Abebe Bikila",
            phone = "+251911234567",
            role = UserRole.CUSTOMER,
            isPhoneVerified = true,
            town = "Addis Ababa"
        ),
        User(
            id = "usr_prov_1",
            fullName = "Tadesse Alemu",
            phone = "+251912345678",
            role = UserRole.PROVIDER,
            isPhoneVerified = true,
            town = "Addis Ababa"
        )
    )

    override suspend fun login(phone: String, password: String): Resource<User> {
        delay(800)
        val formattedPhone = PhoneFormatter.formatToEthiopian(phone)

        if (!PhoneFormatter.isValidEthiopianPhone(formattedPhone)) {
            return Resource.Error("Please enter a valid Ethiopian phone number (+251 9... or 09...)")
        }
        if (password.length < 4) {
            return Resource.Error("Password must be at least 4 characters")
        }

        val existingUser = fakeUsers.find { it.phone == formattedPhone }
            ?: User(
                id = "usr_${System.currentTimeMillis()}",
                fullName = if (formattedPhone.endsWith("67")) "Abebe Bikila" else "EthioServe User",
                phone = formattedPhone,
                role = UserRole.CUSTOMER,
                isPhoneVerified = true,
                town = "Addis Ababa"
            ).also { fakeUsers.add(it) }

        tokenManager.saveTokens("fake_access_token_${existingUser.id}", "fake_refresh_token_${existingUser.id}")
        userPreferences.saveUserInfo(
            userId = existingUser.id,
            name = existingUser.fullName,
            phone = existingUser.phone,
            role = existingUser.role.name
        )

        return Resource.Success(existingUser)
    }

    override suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        role: UserRole,
        town: String?
    ): Resource<User> {
        delay(900)
        val formattedPhone = PhoneFormatter.formatToEthiopian(phone)

        if (fullName.isBlank()) {
            return Resource.Error("Full name is required")
        }
        if (!PhoneFormatter.isValidEthiopianPhone(formattedPhone)) {
            return Resource.Error("Please enter a valid Ethiopian phone number (+251 9... or 09...)")
        }
        if (password.length < 4) {
            return Resource.Error("Password must be at least 4 characters")
        }

        val newUser = User(
            id = "usr_${System.currentTimeMillis()}",
            fullName = fullName.trim(),
            phone = formattedPhone,
            role = role,
            isPhoneVerified = false,
            town = town ?: "Addis Ababa"
        )
        fakeUsers.add(newUser)

        tokenManager.saveTokens("fake_access_token_${newUser.id}", "fake_refresh_token_${newUser.id}")
        userPreferences.saveUserInfo(
            userId = newUser.id,
            name = newUser.fullName,
            phone = newUser.phone,
            role = newUser.role.name
        )

        return Resource.Success(newUser)
    }

    override suspend fun verifyOtp(phone: String, code: String): Resource<Boolean> {
        delay(800)
        if (code.length != 6) {
            return Resource.Error("Verification code must be 6 digits")
        }
        val formattedPhone = PhoneFormatter.formatToEthiopian(phone)
        val user = fakeUsers.find { it.phone == formattedPhone }
        if (user != null) {
            val index = fakeUsers.indexOf(user)
            fakeUsers[index] = user.copy(isPhoneVerified = true)
        }
        return Resource.Success(true)
    }

    override fun getCurrentUser(): Flow<User?> {
        return userPreferences.loggedInUserId.map { userId ->
            if (userId == null) null
            else {
                val name = userPreferences.loggedInUserName.firstOrNull() ?: "EthioServe User"
                val phone = userPreferences.loggedInUserPhone.firstOrNull() ?: "+251900000000"
                val roleStr = userPreferences.activeRole.firstOrNull() ?: "CUSTOMER"
                val role = if (roleStr == "PROVIDER") UserRole.PROVIDER else UserRole.CUSTOMER
                User(id = userId, fullName = name, phone = phone, role = role, isPhoneVerified = true)
            }
        }
    }

    override suspend fun logout() {
        tokenManager.clearTokens()
        userPreferences.clearSession()
    }

    override suspend fun completeOnboarding() {
        userPreferences.setOnboardingCompleted(true)
    }

    override fun isOnboardingCompleted(): Flow<Boolean> {
        return userPreferences.isOnboardingCompleted
    }
}
