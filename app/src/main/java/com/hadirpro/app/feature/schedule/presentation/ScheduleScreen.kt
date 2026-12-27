package com.hadirpro.app.feature.schedule.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hadirpro.app.R
import com.hadirpro.app.core.designsystem.EmptyStateView
import com.hadirpro.app.core.designsystem.HadirProCard
import com.hadirpro.app.core.designsystem.HadirProThemeExtras
import com.hadirpro.app.core.designsystem.StatusBadge
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayShortFormatter = DateTimeFormatter.ofPattern("EEE", Locale("id", "ID"))
private val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

@Composable
fun ScheduleRoute(
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScheduleScreen(
        uiState = uiState,
        onDateSelected = viewModel::onDateSelected,
        modifier = modifier
    )
}

@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = HadirProThemeExtras.semanticColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_schedule),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.weekDates.forEach { date ->
                val isSelected = date == uiState.selectedDate
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onDateSelected(date) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = date.format(dayShortFormatter),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        if (uiState.recordsForDate.isEmpty()) {
            EmptyStateView(
                message = stringResource(R.string.empty_schedule),
                icon = Icons.Outlined.CalendarMonth
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.recordsForDate, key = { it.clientTransactionId }) { item ->
                    val timeStr = Instant.ofEpochMilli(item.timestampEpochMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .format(timeOnlyFormatter)

                    HadirProCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (item.type == "CLOCK_IN") "Clock In" else "Clock Out",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(
                                text = if (item.syncStatus == "SYNCED") "Tersinkron" else "Menunggu Sync",
                                containerColor = if (item.syncStatus == "SYNCED") {
                                    semantic.successContainer
                                } else {
                                    semantic.warningContainer
                                },
                                contentColor = if (item.syncStatus == "SYNCED") {
                                    semantic.onSuccessContainer
                                } else {
                                    semantic.onWarningContainer
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pukul $timeStr • Metode: ${item.verificationMethod}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
