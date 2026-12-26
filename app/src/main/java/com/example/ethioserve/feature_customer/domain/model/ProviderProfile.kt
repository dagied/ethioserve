package com.example.ethioserve.feature_customer.domain.model

data class ProviderProfile(
    val id: String,
    val userId: String,
    val name: String,
    val phone: String,
    val town: String,
    val category: String,
    val skills: List<String>,
    val bio: String,
    val rating: Double,
    val reviewCount: Int,
    val priceRange: String,
    val hourlyRate: Double,
    val avatarUrl: String,
    val workPhotos: List<String>
)
