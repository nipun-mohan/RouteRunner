package com.routerunner.driver.domain.usecase

import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.repository.AuthRepository
import com.routerunner.driver.domain.repository.DeliveryRepository
import com.routerunner.driver.domain.model.DeliveryStop

class ObserveRouteUseCase(private val repository: DeliveryRepository) {
    operator fun invoke() = repository.observeStops()
}

class UpdateDeliveryStatusUseCase(private val repository: DeliveryRepository) {
    suspend operator fun invoke(stopId: Int, status: DeliveryStatus) = repository.updateStatus(stopId, status)
}

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(driverId: String, pin: String): Result<Unit> {
        if (driverId.isBlank() || pin.length < 4) return Result.failure(IllegalArgumentException("Invalid credentials"))
        return repository.signIn(driverId.trim(), pin)
    }
}

class AddStopsUseCase(private val repository: DeliveryRepository) {
    suspend operator fun invoke(stops: List<DeliveryStop>) = repository.addStops(stops)
}
