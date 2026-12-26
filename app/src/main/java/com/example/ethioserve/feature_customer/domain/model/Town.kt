package com.example.ethioserve.feature_customer.domain.model

data class Town(
    val id: String,
    val name: String,
    val region: String = "Ethiopia"
)
