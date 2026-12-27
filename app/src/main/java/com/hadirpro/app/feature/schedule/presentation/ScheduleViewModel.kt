package com.hadirpro.app.feature.schedule.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hadirpro.app.core.database.AttendanceDao
import com.hadirpro.app.core.database.PendingAttendanceEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ScheduleUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val weekDates: List<LocalDate> = (0..6).map { LocalDate.now().minusDays(3L - it) },
    val recordsForDate: List<PendingAttendanceEntity> = emptyList()
)

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    attendanceDao: AttendanceDao
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val weekDates = (0..6).map { LocalDate.now().minusDays(3L - it) }

    val uiState: StateFlow<ScheduleUiState> = combine(
        selectedDate,
        attendanceDao.observeAll()
    ) { date, allRecords ->
        val filtered = allRecords.filter { record ->
            val recordDate = Instant.ofEpochMilli(record.timestampEpochMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            recordDate == date
        }
        ScheduleUiState(
            selectedDate = date,
            weekDates = weekDates,
            recordsForDate = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScheduleUiState(weekDates = weekDates)
    )

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
    }
}
