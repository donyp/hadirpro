package com.hadirpro.app.feature.auth.presentation

import com.hadirpro.app.core.common.AppResult
import com.hadirpro.app.feature.auth.domain.AuthRepository
import com.hadirpro.app.feature.auth.domain.UserRole
import com.hadirpro.app.feature.auth.domain.UserSession
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val authRepository: AuthRepository = mockk()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submitLogin sets errorMessage when repository returns Error`() = runTest(testDispatcher) {
        coEvery { authRepository.login(any(), any()) } returns AppResult.Error("Kredensial salah")

        val viewModel = LoginViewModel(authRepository)
        viewModel.onIdentifierChanged("user@hadirpro.id")
        viewModel.onPasswordChanged("123")
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Kredensial salah", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `submitLogin clears errorMessage when repository succeeds`() = runTest(testDispatcher) {
        val session = UserSession("1", "EMP01", "User", "Ops", UserRole.EMPLOYEE, "dev1")
        coEvery { authRepository.login(any(), any()) } returns AppResult.Success(session)

        val viewModel = LoginViewModel(authRepository)
        viewModel.onIdentifierChanged("user@hadirpro.id")
        viewModel.onPasswordChanged("secret123")
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
    }
}
