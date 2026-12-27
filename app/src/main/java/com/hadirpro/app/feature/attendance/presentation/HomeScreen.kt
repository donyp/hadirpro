package com.hadirpro.app.feature.attendance.presentation

import android.Manifest
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hadirpro.app.R
import com.hadirpro.app.core.designsystem.EmptyStateView
import com.hadirpro.app.core.designsystem.ErrorStateView
import com.hadirpro.app.core.designsystem.HadirProCard
import com.hadirpro.app.core.designsystem.HadirProTheme
import com.hadirpro.app.core.designsystem.HadirProThemeExtras
import com.hadirpro.app.core.designsystem.LoadingShimmerCard
import com.hadirpro.app.core.designsystem.PrimaryActionButton
import com.hadirpro.app.core.designsystem.StatusBadge
import com.hadirpro.app.feature.attendance.domain.GeofenceStatus
import com.hadirpro.app.feature.attendance.domain.HomeDashboardData
import com.hadirpro.app.feature.attendance.domain.MonthlySummary
import com.hadirpro.app.feature.attendance.domain.TodayAttendance
import com.hadirpro.app.feature.attendance.domain.WorkMode
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
private val shortTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale("id", "ID"))

@Composable
fun HomeRoute(
    snackbarHostState: SnackbarHostState,
    onOpenCamera: (latitude: Double, longitude: Double) -> Unit,
    onOpenFieldVisit: () -> Unit,
    capturedPhotoPath: String?,
    onCapturedPhotoConsumed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onEvent(HomeEvent.OnRefreshLocationClicked)
    }

    LaunchedEffect(capturedPhotoPath) {
        if (!capturedPhotoPath.isNullOrEmpty()) {
            viewModel.onEvent(
                HomeEvent.OnPhotoCaptured(
                    photoCachePath = capturedPhotoPath,
                    latitude = uiState.latitude,
                    longitude = uiState.longitude
                )
            )
            onCapturedPhotoConsumed()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                is HomeEffect.NavigateToCamera -> onOpenCamera(effect.latitude, effect.longitude)
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        onRequestLocationPermission = {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        },
        onOpenFieldVisit = onOpenFieldVisit,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    onRequestLocationPermission: () -> Unit = {},
    onOpenFieldVisit: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val semantic = HadirProThemeExtras.semanticColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when {
            uiState.isLoading -> {
                LoadingShimmerCard()
                LoadingShimmerCard()
            }
            uiState.errorMessage != null -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    retryLabel = stringResource(R.string.action_retry),
                    onRetry = { onEvent(HomeEvent.OnRetryClicked) }
                )
            }
            uiState.dashboard != null -> {
                val dashboard = uiState.dashboard
                GreetingHeader(
                    employeeName = dashboard.employeeName,
                    department = dashboard.department
                )

                if (uiState.needsLocationPermission) {
                    EmptyStateView(
                        message = stringResource(R.string.permission_rationale),
                        icon = Icons.Outlined.LocationOff,
                        actionLabel = "Izinkan Lokasi",
                        onActionClick = onRequestLocationPermission
                    )
                }

                if (dashboard.pendingSyncCount > 0 || uiState.geofenceStatus == GeofenceStatus.OFFLINE) {
                    StatusBadge(
                        text = stringResource(R.string.status_offline_banner),
                        containerColor = semantic.warningContainer,
                        contentColor = semantic.onWarningContainer,
                        icon = Icons.Outlined.CloudOff,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!uiState.isDeviceTrusted || uiState.geofenceStatus == GeofenceStatus.MOCK_DETECTED) {
                    HadirProCard(containerColor = semantic.dangerContainer) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = semantic.danger
                            )
                            Text(
                                text = if (!uiState.isDeviceTrusted) {
                                    "Perangkat terdeteksi tidak standar (Root/Emulator). Absensi diblokir."
                                } else {
                                    stringResource(R.string.status_mock_gps_detected)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = semantic.onDangerContainer
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.selectedWorkMode == mode,
                            onClick = { onEvent(HomeEvent.OnWorkModeSelected(mode)) },
                            label = { Text(mode.name) }
                        )
                    }
                }

                LiveAttendanceCard(
                    currentTime = uiState.currentTime,
                    currentDate = uiState.currentDate,
                    selectedWorkMode = uiState.selectedWorkMode,
                    geofenceStatus = uiState.geofenceStatus,
                    isWifiVerified = uiState.isWifiVerified,
                    isDeviceTrusted = uiState.isDeviceTrusted,
                    distanceMeters = uiState.distanceMeters,
                    todayAttendance = dashboard.todayAttendance,
                    isSubmitting = uiState.isSubmitting,
                    onRefreshLocation = { onEvent(HomeEvent.OnRefreshLocationClicked) },
                    onClockAction = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEvent(HomeEvent.OnClockActionClicked)
                    }
                )

                MonthlySummarySection(summary = dashboard.monthlySummary)

                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenFieldVisit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Catat Kunjungan Klien",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun GreetingHeader(
    employeeName: String,
    department: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "Halo, $employeeName",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = department,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LiveAttendanceCard(
    currentTime: LocalTime,
    currentDate: LocalDate,
    selectedWorkMode: WorkMode,
    geofenceStatus: GeofenceStatus,
    isWifiVerified: Boolean,
    isDeviceTrusted: Boolean,
    distanceMeters: Int,
    todayAttendance: TodayAttendance,
    isSubmitting: Boolean,
    onRefreshLocation: () -> Unit,
    onClockAction: () -> Unit
) {
    val semantic = HadirProThemeExtras.semanticColors
    val isClockedIn = todayAttendance.clockInTime != null
    val isClockedOut = todayAttendance.clockOutTime != null
    var liveTime by remember { mutableStateOf(currentTime) }

    LaunchedEffect(Unit) {
        while (true) {
            liveTime = LocalTime.now()
            kotlinx.coroutines.delay(1_000L)
        }
    }

    HadirProCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                isWifiVerified -> StatusBadge(
                    text = "Terhubung Wi-Fi Kantor",
                    containerColor = semantic.successContainer,
                    contentColor = semantic.onSuccessContainer,
                    icon = Icons.Outlined.Wifi
                )
                geofenceStatus == GeofenceStatus.IN_RADIUS -> StatusBadge(
                    text = stringResource(R.string.status_in_geofence, distanceMeters),
                    containerColor = semantic.successContainer,
                    contentColor = semantic.onSuccessContainer,
                    icon = Icons.Outlined.GpsFixed
                )
                geofenceStatus == GeofenceStatus.OUT_OF_RADIUS -> StatusBadge(
                    text = stringResource(R.string.status_out_geofence, distanceMeters),
                    containerColor = semantic.dangerContainer,
                    contentColor = semantic.onDangerContainer,
                    icon = Icons.Outlined.LocationOff
                )
                geofenceStatus == GeofenceStatus.OFFLINE -> StatusBadge(
                    text = "Mode Offline",
                    containerColor = semantic.warningContainer,
                    contentColor = semantic.onWarningContainer,
                    icon = Icons.Outlined.CloudOff
                )
                else -> StatusBadge(
                    text = "Fake GPS Terdeteksi",
                    containerColor = semantic.dangerContainer,
                    contentColor = semantic.onDangerContainer,
                    icon = Icons.Outlined.WarningAmber
                )
            }

            if (geofenceStatus == GeofenceStatus.OUT_OF_RADIUS && selectedWorkMode == WorkMode.WFO) {
                TextButton(onClick = onRefreshLocation) {
                    Text(text = stringResource(R.string.action_refresh_location))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = liveTime.format(timeFormatter),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "${currentDate.format(dateFormatter)} • Shift ${todayAttendance.shiftLabel} (${selectedWorkMode.name})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TimeSlotItem(
                label = stringResource(R.string.label_clock_in),
                value = todayAttendance.clockInTime?.format(shortTimeFormatter) ?: "--:--",
                modifier = Modifier.weight(1f)
            )
            TimeSlotItem(
                label = stringResource(R.string.label_clock_out),
                value = todayAttendance.clockOutTime?.format(shortTimeFormatter) ?: "--:--",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val requiresGeofence = selectedWorkMode == WorkMode.WFO
        val locationValid = !requiresGeofence || isWifiVerified || geofenceStatus != GeofenceStatus.OUT_OF_RADIUS
        val canSubmit = isDeviceTrusted &&
            geofenceStatus != GeofenceStatus.MOCK_DETECTED &&
            locationValid &&
            !isClockedOut &&
            !isSubmitting

        PrimaryActionButton(
            text = when {
                isClockedOut -> "Absensi Hari Ini Selesai"
                isClockedIn -> stringResource(R.string.action_clock_out)
                else -> stringResource(R.string.action_clock_in)
            },
            onClick = onClockAction,
            enabled = canSubmit,
            leadingIcon = Icons.Outlined.Fingerprint,
            containerColor = if (isClockedIn && !isClockedOut) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
    }
}

@Composable
private fun TimeSlotItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MonthlySummarySection(summary: MonthlySummary) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.label_monthly_summary),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMetricCard(
                title = stringResource(R.string.label_present),
                value = "${summary.presentDays} Hari",
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                title = stringResource(R.string.label_late),
                value = "${summary.lateCount}x (${summary.lateMinutes}m)",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMetricCard(
                title = stringResource(R.string.label_leave_balance),
                value = "${summary.remainingLeaveDays} Hari",
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                title = stringResource(R.string.label_overtime),
                value = "${summary.overtimeHours} Jam",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    HadirProCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    HadirProTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                dashboard = HomeDashboardData(
                    employeeName = "Karyawan",
                    department = "Divisi Operasional",
                    todayAttendance = TodayAttendance(),
                    monthlySummary = MonthlySummary()
                ),
                currentTime = LocalTime.of(8, 5, 12),
                currentDate = LocalDate.of(2026, 12, 27),
                distanceMeters = 12
            ),
            onEvent = {}
        )
    }
}
