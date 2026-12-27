package com.hadirpro.app.feature.approval.presentation

import com.hadirpro.app.core.database.LeaveRequestDao
import com.hadirpro.app.core.database.LeaveRequestEntity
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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ApprovalViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dao: LeaveRequestDao = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { dao.observeAll() } returns flowOf(
            listOf(
                LeaveRequestEntity("req1", "Cuti", "2026-12-28", "2026-12-28", "Keperluan keluarga", "PENDING", 100L)
            )
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `approve updates status to APPROVED`() = runTest(testDispatcher) {
        val viewModel = ApprovalViewModel(dao)
        viewModel.approve("req1")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { dao.updateStatus("req1", "APPROVED") }
    }

    @Test
    fun `reject updates status to REJECTED`() = runTest(testDispatcher) {
        val viewModel = ApprovalViewModel(dao)
        viewModel.reject("req1")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { dao.updateStatus("req1", "REJECTED") }
    }
}
