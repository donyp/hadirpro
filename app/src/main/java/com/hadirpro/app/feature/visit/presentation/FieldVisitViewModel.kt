package com.hadirpro.app.feature.visit.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hadirpro.app.core.database.FieldVisitDao
import com.hadirpro.app.core.database.FieldVisitEntity
import com.hadirpro.app.core.location.LocationSnapshot
import com.hadirpro.app.core.location.LocationTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FieldVisitUiState(
    val visits: List<FieldVisitEntity> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class FieldVisitViewModel @Inject constructor(
    private val fieldVisitDao: FieldVisitDao,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val isSubmitting = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FieldVisitUiState> = combine(
        fieldVisitDao.observeAll(),
        isSubmitting,
        errorMessage
    ) { visits, submitting, error ->
        FieldVisitUiState(
            visits = visits,
            isSubmitting = submitting,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FieldVisitUiState()
    )

    fun recordVisit(clientName: String, notes: String) {
        if (clientName.isBlank() || isSubmitting.value) return
        viewModelScope.launch {
            isSubmitting.value = true
            errorMessage.value = null
            val location = locationTracker.getCurrentLocation()
            val (lat, lng) = when (location) {
                is LocationSnapshot.Valid -> location.latitude to location.longitude
                LocationSnapshot.MockDetected -> {
                    isSubmitting.value = false
                    errorMessage.value = "Lokasi palsu terdeteksi, kunjungan diblokir"
                    return@launch
                }
                else -> 0.0 to 0.0
            }

            fieldVisitDao.insert(
                FieldVisitEntity(
                    id = UUID.randomUUID().toString(),
                    clientName = clientName.trim(),
                    notes = notes.trim(),
                    latitude = lat,
                    longitude = lng,
                    visitedAtEpochMillis = System.currentTimeMillis()
                )
            )
            isSubmitting.value = false
        }
    }
}
