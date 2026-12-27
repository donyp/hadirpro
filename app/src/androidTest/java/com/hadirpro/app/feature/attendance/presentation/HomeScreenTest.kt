package com.hadirpro.app.feature.attendance.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.hadirpro.app.core.designsystem.HadirProTheme
import com.hadirpro.app.feature.attendance.domain.GeofenceStatus
import com.hadirpro.app.feature.attendance.domain.HomeDashboardData
import com.hadirpro.app.feature.attendance.domain.MonthlySummary
import com.hadirpro.app.feature.attendance.domain.TodayAttendance
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun clockInButton_isDisplayed_whenInRadius() {
        composeRule.setContent {
            HadirProTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        isLoading = false,
                        dashboard = HomeDashboardData(
                            employeeName = "Karyawan",
                            department = "Operasional",
                            todayAttendance = TodayAttendance(),
                            monthlySummary = MonthlySummary()
                        ),
                        currentTime = LocalTime.of(8, 0, 0),
                        currentDate = LocalDate.of(2026, 12, 27),
                        geofenceStatus = GeofenceStatus.IN_RADIUS,
                        distanceMeters = 10
                    ),
                    onEvent = {}
                )
            }
        }

        composeRule.onNodeWithText("Clock In Sekarang").assertIsDisplayed()
    }

    @Test
    fun clockInButton_isDisabled_whenMockGpsDetected() {
        composeRule.setContent {
            HadirProTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        isLoading = false,
                        dashboard = HomeDashboardData(
                            employeeName = "Karyawan",
                            department = "Operasional",
                            todayAttendance = TodayAttendance(),
                            monthlySummary = MonthlySummary()
                        ),
                        currentTime = LocalTime.of(8, 0, 0),
                        currentDate = LocalDate.of(2026, 12, 27),
                        geofenceStatus = GeofenceStatus.MOCK_DETECTED
                    ),
                    onEvent = {}
                )
            }
        }

        composeRule.onNodeWithText("Fake GPS Terdeteksi").assertIsDisplayed()
        composeRule.onNodeWithText("Clock In Sekarang").assertIsNotEnabled()
    }
}
