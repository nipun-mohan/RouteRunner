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
import com.routerunner.driver.domain.usecase.AddStopsUseCase
import com.routerunner.driver.domain.model.StopType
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
    val loadedPackages: Set<String> = emptySet(),
    val routeStarted: Boolean = false,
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
    private val addStops = AddStopsUseCase(deliveryRepository)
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

    fun importManifest() = viewModelScope.launch {
        val nextId = (_uiState.value.stops.maxOfOrNull { it.id } ?: 0) + 1
        addStops(listOf(
            DeliveryStop(nextId, "Vikram Singh", "44 MG Road, Bengaluru", "18:30 – 19:30", listOf("PKG-10620", "PKG-10621"), "Office reception"),
            DeliveryStop(nextId + 1, "City Hub Returns", "3 Brigade Road, Bengaluru", "19:30 – 20:00", listOf("RET-2091"), type = StopType.PICKUP),
        ))
    }

    fun addManualStop(name: String, address: String, pickup: Boolean) = viewModelScope.launch {
        if (name.isBlank() || address.isBlank()) return@launch
        val id = (_uiState.value.stops.maxOfOrNull { it.id } ?: 0) + 1
        addStops(listOf(DeliveryStop(id, name.trim(), address.trim(), "Flexible", listOf("PKG-${10600 + id}"), type = if (pickup) StopType.PICKUP else StopType.DELIVERY)))
    }

    fun loadNextPackage() = _uiState.update { state ->
        val next = state.stops.flatMap { it.packages }.firstOrNull { it !in state.loadedPackages }
        if (next == null) state else state.copy(loadedPackages = state.loadedPackages + next)
    }

    fun startRoute() = _uiState.update { it.copy(routeStarted = true) }

    fun undoStop(stopId: Int) = viewModelScope.launch { updateStatus(stopId, DeliveryStatus.PENDING) }
}
