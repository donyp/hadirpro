package com.hadirpro.app.feature.request.presentation

import com.hadirpro.app.core.database.LeaveRequestDao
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
class RequestViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dao: LeaveRequestDao = mockk(relaxed = true)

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
    fun `submitRequest inserts LeaveRequestEntity when reason is valid`() = runTest(testDispatcher) {
        val viewModel = RequestViewModel(dao)
        viewModel.submitRequest("Cuti", "Acara keluarga")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.insert(match { it.type == "Cuti" && it.reason == "Acara keluarga" && it.status == "PENDING" })
        }
    }

    @Test
    fun `submitRequest ignores blank reason`() = runTest(testDispatcher) {
        val viewModel = RequestViewModel(dao)
        viewModel.submitRequest("Cuti", "   ")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 0) { dao.insert(any()) }
    }
}
