package com.hadirpro.app.feature.attendance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hadirpro.app.core.common.AppResult
import com.hadirpro.app.core.location.LocationSnapshot
import com.hadirpro.app.core.location.LocationTracker
import com.hadirpro.app.core.security.DeviceIntegrityChecker
import com.hadirpro.app.feature.attendance.domain.AttendanceRepository
import com.hadirpro.app.feature.attendance.domain.GeofenceStatus
import com.hadirpro.app.feature.attendance.domain.HomeDashboardData
import com.hadirpro.app.feature.attendance.domain.WorkMode
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val dashboard: HomeDashboardData? = null,
    val currentTime: LocalTime = LocalTime.now(),
    val currentDate: LocalDate = LocalDate.now(),
    val selectedWorkMode: WorkMode = WorkMode.WFO,
    val geofenceStatus: GeofenceStatus = GeofenceStatus.IN_RADIUS,
    val isDeviceTrusted: Boolean = true,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val needsLocationPermission: Boolean = false,
    val isCheckingLocation: Boolean = false,
    val isSubmitting: Boolean = false
)

sealed interface HomeEvent {
    data object OnClockActionClicked : HomeEvent
    data object OnRefreshLocationClicked : HomeEvent
    data object OnRetryClicked : HomeEvent
    data class OnWorkModeSelected(val workMode: WorkMode) : HomeEvent
    data class OnPhotoCaptured(val photoCachePath: String, val latitude: Double, val longitude: Double) : HomeEvent
}

sealed interface HomeEffect {
    data class ShowMessage(val message: String) : HomeEffect
    data class NavigateToCamera(val latitude: Double, val longitude: Double) : HomeEffect
    data object RequestLocationPermission : HomeEffect
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val locationTracker: LocationTracker,
    private val deviceIntegrityChecker: DeviceIntegrityChecker
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        checkDeviceIntegrity()
        observeDashboard()
    }

    private fun checkDeviceIntegrity() {
        val status = deviceIntegrityChecker.check()
        _uiState.update { it.copy(isDeviceTrusted = status.isTrusted) }
    }

    private fun observeDashboard() {
        viewModelScope.launch {
            attendanceRepository.observeDashboard().collect { result ->
                when (result) {
                    is AppResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                dashboard = result.data
                            )
                        }
                    }
                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestLocationAndProceedToCamera() {
        val currentState = _uiState.value
        if (!currentState.isDeviceTrusted || currentState.isSubmitting || currentState.isCheckingLocation) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLocation = true) }
            when (val snapshot = locationTracker.getCurrentLocation()) {
                is LocationSnapshot.Valid -> {
                    _uiState.update {
                        it.copy(
                            isCheckingLocation = false,
                            needsLocationPermission = false,
                            latitude = snapshot.latitude,
                            longitude = snapshot.longitude,
                            geofenceStatus = GeofenceStatus.IN_RADIUS
                        )
                    }
                    _effects.send(HomeEffect.NavigateToCamera(snapshot.latitude, snapshot.longitude))
                }
                LocationSnapshot.MockDetected -> {
                    _uiState.update {
                        it.copy(
                            isCheckingLocation = false,
                            needsLocationPermission = false,
                            geofenceStatus = GeofenceStatus.MOCK_DETECTED
                        )
                    }
                }
                LocationSnapshot.PermissionDenied -> {
                    _uiState.update {
                        it.copy(
                            isCheckingLocation = false,
                            needsLocationPermission = true
                        )
                    }
                    _effects.send(HomeEffect.RequestLocationPermission)
                }
                is LocationSnapshot.Unavailable -> {
                    _uiState.update {
                        it.copy(
                            isCheckingLocation = false,
                            geofenceStatus = GeofenceStatus.OFFLINE
                        )
                    }
                    _effects.send(HomeEffect.NavigateToCamera(0.0, 0.0))
                }
            }
        }
    }

    private fun refreshLocationStatusOnly() {
        viewModelScope.launch {
            when (val snapshot = locationTracker.getCurrentLocation()) {
                is LocationSnapshot.Valid -> {
                    _uiState.update {
                        it.copy(
                            needsLocationPermission = false,
                            latitude = snapshot.latitude,
                            longitude = snapshot.longitude,
                            geofenceStatus = GeofenceStatus.IN_RADIUS
                        )
                    }
                }
                LocationSnapshot.MockDetected -> {
                    _uiState.update {
                        it.copy(
                            needsLocationPermission = false,
                            geofenceStatus = GeofenceStatus.MOCK_DETECTED
                        )
                    }
                }
                LocationSnapshot.PermissionDenied -> {
                    _uiState.update { it.copy(needsLocationPermission = true) }
                }
                is LocationSnapshot.Unavailable -> {
                    _uiState.update { it.copy(geofenceStatus = GeofenceStatus.OFFLINE) }
                }
            }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OnClockActionClicked -> requestLocationAndProceedToCamera()
            HomeEvent.OnRefreshLocationClicked -> refreshLocationStatusOnly()
            HomeEvent.OnRetryClicked -> {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                observeDashboard()
            }
            is HomeEvent.OnWorkModeSelected -> {
                _uiState.update { it.copy(selectedWorkMode = event.workMode) }
            }
            is HomeEvent.OnPhotoCaptured -> {
                submitClockAction(event.photoCachePath, event.latitude, event.longitude)
            }
        }
    }

    private fun submitClockAction(photoCachePath: String, lat: Double, lng: Double) {
        val currentState = _uiState.value
        val today = currentState.dashboard?.todayAttendance ?: return
        if (currentState.isSubmitting) return

        val isClockIn = today.clockInTime == null
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = attendanceRepository.submitClockAction(
                isClockIn = isClockIn,
                latitude = lat,
                longitude = lng,
                photoCachePath = photoCachePath,
                isOnline = currentState.geofenceStatus != GeofenceStatus.OFFLINE
            )
            _uiState.update { it.copy(isSubmitting = false) }
            when (result) {
                is AppResult.Success -> {
                    val label = if (isClockIn) "Clock In tercatat" else "Clock Out tercatat"
                    _effects.send(HomeEffect.ShowMessage(label))
                }
                is AppResult.Error -> {
                    _effects.send(HomeEffect.ShowMessage(result.message))
                }
            }
        }
    }
}
