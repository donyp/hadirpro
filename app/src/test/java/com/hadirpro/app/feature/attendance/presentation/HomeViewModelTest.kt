package com.hadirpro.app.feature.attendance.presentation

import app.cash.turbine.test
import com.hadirpro.app.core.common.AppResult
import com.hadirpro.app.core.location.GeofenceValidator
import com.hadirpro.app.core.location.LocationSnapshot
import com.hadirpro.app.core.location.LocationTracker
import com.hadirpro.app.core.security.DeviceIntegrityChecker
import com.hadirpro.app.core.security.DeviceIntegrityStatus
import com.hadirpro.app.core.security.WifiBssidChecker
import com.hadirpro.app.feature.attendance.domain.AttendanceRepository
import com.hadirpro.app.feature.attendance.domain.HomeDashboardData
import com.hadirpro.app.feature.attendance.domain.MonthlySummary
import com.hadirpro.app.feature.attendance.domain.TodayAttendance
import com.hadirpro.app.feature.attendance.domain.WorkMode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: AttendanceRepository = mockk()
    private val locationTracker: LocationTracker = mockk()
    private val geofenceValidator = GeofenceValidator()
    private val wifiBssidChecker: WifiBssidChecker = mockk()
    private val deviceIntegrityChecker: DeviceIntegrityChecker = mockk()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { deviceIntegrityChecker.check() } returns DeviceIntegrityStatus(isRooted = false, isEmulator = false)
        every { wifiBssidChecker.isConnectedToAllowedOfficeWifi(any()) } returns false
        coEvery { locationTracker.getCurrentLocation() } returns LocationSnapshot.Valid(
            latitude = -6.2088,
            longitude = 106.8456,
            accuracyMeters = 10f
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `observeDashboard emits loaded state when repository succeeds`() = runTest(testDispatcher) {
        val sampleData = HomeDashboardData(
            employeeName = "Karyawan",
            department = "Operasional",
            todayAttendance = TodayAttendance(),
            monthlySummary = MonthlySummary(presentDays = 1)
        )
        every { repository.observeDashboard() } returns flowOf(AppResult.Success(sampleData))

        val viewModel = HomeViewModel(
            repository,
            locationTracker,
            geofenceValidator,
            wifiBssidChecker,
            deviceIntegrityChecker
        )
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals("Karyawan", state.dashboard?.employeeName)
            assertEquals(1, state.dashboard?.monthlySummary?.presentDays)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onWorkModeSelected updates selectedWorkMode`() = runTest(testDispatcher) {
        every { repository.observeDashboard() } returns flowOf(
            AppResult.Success(
                HomeDashboardData("Karyawan", "Operasional", TodayAttendance(), MonthlySummary())
            )
        )

        val viewModel = HomeViewModel(
            repository,
            locationTracker,
            geofenceValidator,
            wifiBssidChecker,
            deviceIntegrityChecker
        )
        viewModel.onEvent(HomeEvent.OnWorkModeSelected(WorkMode.WFH))

        assertEquals(WorkMode.WFH, viewModel.uiState.value.selectedWorkMode)
    }

    @Test
    fun `onPhotoCaptured triggers submitClockAction`() = runTest(testDispatcher) {
        val sampleData = HomeDashboardData(
            employeeName = "Karyawan",
            department = "Operasional",
            todayAttendance = TodayAttendance(),
            monthlySummary = MonthlySummary()
        )
        every { repository.observeDashboard() } returns flowOf(AppResult.Success(sampleData))
        coEvery {
            repository.submitClockAction(any(), any(), any(), any(), any())
        } returns AppResult.Success(Unit)

        val viewModel = HomeViewModel(
            repository,
            locationTracker,
            geofenceValidator,
            wifiBssidChecker,
            deviceIntegrityChecker
        )
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onEvent(HomeEvent.OnPhotoCaptured("/cache/selfie.jpg", -6.2088, 106.8456))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.submitClockAction(
                isClockIn = true,
                latitude = -6.2088,
                longitude = 106.8456,
                photoCachePath = "/cache/selfie.jpg",
                isOnline = true
            )
        }
    }
}
