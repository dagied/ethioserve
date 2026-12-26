package com.example.ethioserve.feature_auth.domain.model

data class AuthToken(
    val accessToken: String,
    val refreshToken: String
)
