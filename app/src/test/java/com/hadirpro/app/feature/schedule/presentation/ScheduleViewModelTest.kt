package com.hadirpro.app.feature.schedule.presentation

import app.cash.turbine.test
import com.hadirpro.app.core.database.AttendanceDao
import com.hadirpro.app.core.database.PendingAttendanceEntity
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dao: AttendanceDao = mockk()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState filters records matching selectedDate`() = runTest(testDispatcher) {
        val nowMillis = System.currentTimeMillis()
        val record = PendingAttendanceEntity(
            clientTransactionId = "tx-1",
            type = "CLOCK_IN",
            timestampEpochMillis = nowMillis,
            latitude = -6.2,
            longitude = 106.8,
            photoCachePath = "",
            verificationMethod = "GPS",
            syncStatus = "SYNCED"
        )
        every { dao.observeAll() } returns flowOf(listOf(record))

        val viewModel = ScheduleViewModel(dao)
        viewModel.uiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(LocalDate.now(), state.selectedDate)
            assertEquals(1, state.recordsForDate.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
