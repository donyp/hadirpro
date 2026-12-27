package com.hadirpro.app.feature.approval.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hadirpro.app.core.database.LeaveRequestDao
import com.hadirpro.app.core.database.LeaveRequestEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ApprovalUiState(
    val pendingItems: List<LeaveRequestEntity> = emptyList()
)

@HiltViewModel
class ApprovalViewModel @Inject constructor(
    private val leaveRequestDao: LeaveRequestDao
) : ViewModel() {

    val uiState: StateFlow<ApprovalUiState> = leaveRequestDao.observeAll()
        .map { items ->
            ApprovalUiState(pendingItems = items.filter { it.status == "PENDING" })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ApprovalUiState()
        )

    fun approve(id: String) {
        viewModelScope.launch {
            leaveRequestDao.updateStatus(id, "APPROVED")
        }
    }

    fun reject(id: String) {
        viewModelScope.launch {
            leaveRequestDao.updateStatus(id, "REJECTED")
        }
    }
}
