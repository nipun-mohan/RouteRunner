package com.routerunner.driver.domain.model

enum class DeliveryStatus { PENDING, DELIVERED, ATTEMPTED }

data class DeliveryStop(
    val id: Int,
    val customer: String,
    val address: String,
    val window: String,
    val packages: List<String>,
    val instructions: String = "",
    val status: DeliveryStatus = DeliveryStatus.PENDING,
)
