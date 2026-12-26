package com.example.ethioserve.feature_auth.domain.model

data class User(
    val id: String,
    val fullName: String,
    val phone: String,
    val role: UserRole,
    val isPhoneVerified: Boolean = false,
    val town: String? = "Addis Ababa"
)
