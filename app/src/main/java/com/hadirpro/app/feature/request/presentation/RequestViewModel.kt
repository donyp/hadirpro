package com.hadirpro.app.feature.request.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hadirpro.app.core.database.LeaveRequestDao
import com.hadirpro.app.core.database.LeaveRequestEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RequestUiState(
    val selectedFilter: String = "Semua",
    val items: List<LeaveRequestEntity> = emptyList(),
    val isSheetOpen: Boolean = false
)

@HiltViewModel
class RequestViewModel @Inject constructor(
    private val leaveRequestDao: LeaveRequestDao
) : ViewModel() {

    private val selectedFilter = MutableStateFlow("Semua")
    private val isSheetOpen = MutableStateFlow(false)

    val uiState: StateFlow<RequestUiState> = combine(
        selectedFilter,
        leaveRequestDao.observeAll(),
        isSheetOpen
    ) { filter, allItems, sheetOpen ->
        val filtered = when (filter) {
            "Menunggu" -> allItems.filter { it.status == "PENDING" }
            "Disetujui" -> allItems.filter { it.status == "APPROVED" }
            "Ditolak" -> allItems.filter { it.status == "REJECTED" }
            else -> allItems
        }
        RequestUiState(
            selectedFilter = filter,
            items = filtered,
            isSheetOpen = sheetOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RequestUiState()
    )

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
    }

    fun onOpenSheet(open: Boolean) {
        isSheetOpen.value = open
    }

    fun submitRequest(type: String, reason: String) {
        if (reason.isBlank()) return
        val today = LocalDate.now().toString()
        viewModelScope.launch {
            leaveRequestDao.insert(
                LeaveRequestEntity(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    startDateIso = today,
                    endDateIso = today,
                    reason = reason.trim(),
                    status = "PENDING",
                    createdAtEpochMillis = System.currentTimeMillis()
                )
            )
            isSheetOpen.value = false
        }
    }
}
