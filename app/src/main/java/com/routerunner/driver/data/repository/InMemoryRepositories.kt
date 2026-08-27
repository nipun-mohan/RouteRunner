package com.routerunner.driver.data.repository

import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.model.DeliveryStop
import com.routerunner.driver.domain.repository.AuthRepository
import com.routerunner.driver.domain.repository.DeliveryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryAuthRepository : AuthRepository {
    override suspend fun signIn(driverId: String, pin: String) = Result.success(Unit)
}

class InMemoryDeliveryRepository : DeliveryRepository {
    private val stops = MutableStateFlow(
        listOf(
            DeliveryStop(1, "Priya Sharma", "14 Lake View Road, Indiranagar", "9:00 – 11:00", listOf("PKG-10482", "PKG-10483"), "Call on arrival"),
            DeliveryStop(2, "Arjun Mehta", "82 12th Main, Koramangala", "11:00 – 13:00", listOf("PKG-10501")),
            DeliveryStop(3, "Neha Kapoor", "7 Residency Road, Ashok Nagar", "13:00 – 15:00", listOf("PKG-10517"), "Leave with security if unavailable"),
            DeliveryStop(4, "Rahul Nair", "31 Richmond Road, Bengaluru", "15:00 – 17:00", listOf("PKG-10544", "PKG-10545", "PKG-10546")),
            DeliveryStop(5, "Ananya Rao", "19 Church Street, Bengaluru", "17:00 – 19:00", listOf("PKG-10588")),
        )
    )

    override fun observeStops() = stops.asStateFlow()
    override suspend fun updateStatus(stopId: Int, status: DeliveryStatus) {
        stops.update { route -> route.map { if (it.id == stopId) it.copy(status = status) else it } }
    }
    override suspend fun addStops(newStops: List<DeliveryStop>) {
        stops.update { current -> current + newStops }
    }
}
