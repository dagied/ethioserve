package com.example.ethioserve.feature_customer.domain.model

data class Booking(
    val id: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val providerId: String,
    val providerName: String,
    val providerCategory: String,
    val providerTown: String,
    val providerPhone: String,
    val serviceDate: String,
    val address: String,
    val description: String,
    val status: BookingStatus = BookingStatus.PENDING,
    val hasReview: Boolean = false,
    val createdAt: String
)
