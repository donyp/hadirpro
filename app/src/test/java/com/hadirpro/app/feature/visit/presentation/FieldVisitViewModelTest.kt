package com.hadirpro.app.feature.visit.presentation

import app.cash.turbine.test
import com.hadirpro.app.core.database.FieldVisitDao
import com.hadirpro.app.core.location.LocationSnapshot
import com.hadirpro.app.core.location.LocationTracker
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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FieldVisitViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dao: FieldVisitDao = mockk(relaxed = true)
    private val locationTracker: LocationTracker = mockk()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { dao.observeAll() } returns flowOf(emptyList())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `recordVisit inserts entity when location is valid`() = runTest(testDispatcher) {
        coEvery { locationTracker.getCurrentLocation() } returns LocationSnapshot.Valid(-6.2, 106.8, 12f)

        val viewModel = FieldVisitViewModel(dao, locationTracker)
        viewModel.recordVisit("PT Maju Jaya", "Presentasi sistem")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.insert(match { it.clientName == "PT Maju Jaya" && it.latitude == -6.2 })
        }
    }

    @Test
    fun `recordVisit blocks insert when mock location detected`() = runTest(testDispatcher) {
        coEvery { locationTracker.getCurrentLocation() } returns LocationSnapshot.MockDetected

        val viewModel = FieldVisitViewModel(dao, locationTracker)
        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.recordVisit("PT Maju Jaya", "Presentasi")
            testDispatcher.scheduler.advanceUntilIdle()

            val updated = expectMostRecentItem()
            assertEquals("Lokasi palsu terdeteksi, kunjungan diblokir", updated.errorMessage)
            coVerify(exactly = 0) { dao.insert(any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
