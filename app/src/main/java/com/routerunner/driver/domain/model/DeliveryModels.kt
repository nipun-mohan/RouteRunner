package com.routerunner.driver.domain.model

enum class DeliveryStatus { PENDING, DELIVERED, ATTEMPTED }
enum class StopType { DELIVERY, PICKUP }

data class DeliveryStop(
    val id: Int,
    val customer: String,
    val address: String,
    val window: String,
    val packages: List<String>,
    val instructions: String = "",
    val status: DeliveryStatus = DeliveryStatus.PENDING,
    val type: StopType = StopType.DELIVERY,
)
