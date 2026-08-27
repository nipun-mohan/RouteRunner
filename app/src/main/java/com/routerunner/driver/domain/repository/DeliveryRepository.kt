package com.routerunner.driver.domain.repository

import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.model.DeliveryStop
import kotlinx.coroutines.flow.Flow

interface DeliveryRepository {
    fun observeStops(): Flow<List<DeliveryStop>>
    suspend fun updateStatus(stopId: Int, status: DeliveryStatus)
    suspend fun addStops(stops: List<DeliveryStop>)
}

interface AuthRepository {
    suspend fun signIn(driverId: String, pin: String): Result<Unit>
}
