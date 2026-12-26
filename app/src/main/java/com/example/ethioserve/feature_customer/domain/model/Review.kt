package com.example.ethioserve.feature_customer.domain.model

data class Review(
    val id: String,
    val bookingId: String,
    val providerId: String,
    val customerId: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: String
)
