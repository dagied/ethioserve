package com.example.ethioserve.feature_auth.domain.repository

import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_auth.domain.model.User
import com.example.ethioserve.feature_auth.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(phone: String, password: String): Resource<User>
    suspend fun register(fullName: String, phone: String, password: String, role: UserRole, town: String?): Resource<User>
    suspend fun verifyOtp(phone: String, code: String): Resource<Boolean>
    fun getCurrentUser(): Flow<User?>
    suspend fun logout()
    suspend fun completeOnboarding()
    fun isOnboardingCompleted(): Flow<Boolean>
}
