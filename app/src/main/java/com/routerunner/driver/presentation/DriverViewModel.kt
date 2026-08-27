package com.routerunner.driver.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routerunner.driver.data.repository.InMemoryAuthRepository
import com.routerunner.driver.data.repository.InMemoryDeliveryRepository
import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.model.DeliveryStop
import com.routerunner.driver.domain.usecase.ObserveRouteUseCase
import com.routerunner.driver.domain.usecase.SignInUseCase
import com.routerunner.driver.domain.usecase.UpdateDeliveryStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DriverUiState(
    val signedIn: Boolean = false,
    val loginError: Boolean = false,
    val stops: List<DeliveryStop> = emptyList(),
    val selectedStopId: Int? = null,
    val scannedPackages: Set<String> = emptySet(),
) {
    val selectedStop get() = stops.firstOrNull { it.id == selectedStopId }
}

class DriverViewModel(
    private val deliveryRepository: InMemoryDeliveryRepository = InMemoryDeliveryRepository(),
    private val authRepository: InMemoryAuthRepository = InMemoryAuthRepository(),
) : ViewModel() {
    private val observeRoute = ObserveRouteUseCase(deliveryRepository)
    private val updateStatus = UpdateDeliveryStatusUseCase(deliveryRepository)
    private val signIn = SignInUseCase(authRepository)
    private val _uiState = MutableStateFlow(DriverUiState())
    val uiState: StateFlow<DriverUiState> = _uiState.asStateFlow()

    init { viewModelScope.launch { observeRoute().collect { stops -> _uiState.update { it.copy(stops = stops) } } } }

    fun onSignIn(driverId: String, pin: String) = viewModelScope.launch {
        val result = signIn(driverId, pin)
        _uiState.update { it.copy(signedIn = result.isSuccess, loginError = result.isFailure) }
    }

    fun selectStop(id: Int) = _uiState.update { it.copy(selectedStopId = id, scannedPackages = emptySet()) }

    fun scanNext() = _uiState.update { state ->
        val next = state.selectedStop?.packages?.firstOrNull { it !in state.scannedPackages }
        if (next == null) state else state.copy(scannedPackages = state.scannedPackages + next)
    }

    fun complete(status: DeliveryStatus) = viewModelScope.launch {
        _uiState.value.selectedStopId?.let { updateStatus(it, status) }
    }
}
