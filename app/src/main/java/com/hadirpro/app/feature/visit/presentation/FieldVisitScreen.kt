package com.hadirpro.app.feature.visit.presentation

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hadirpro.app.core.designsystem.EmptyStateView
import com.hadirpro.app.core.designsystem.HadirProCard
import com.hadirpro.app.core.designsystem.HadirProThemeExtras
import com.hadirpro.app.core.designsystem.PrimaryActionButton
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val visitTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun FieldVisitRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FieldVisitViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FieldVisitScreen(
        uiState = uiState,
        onRecordVisit = viewModel::recordVisit,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun FieldVisitScreen(
    uiState: FieldVisitUiState,
    onRecordVisit: (clientName: String, notes: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = HadirProThemeExtras.semanticColors
    var clientName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Text(
                text = "Kunjungan Klien",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        HadirProCard {
            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("Nama Klien atau Lokasi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Ringkasan Kunjungan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.danger
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryActionButton(
                text = if (uiState.isSubmitting) "Menyimpan..." else "Catat Check-In Kunjungan",
                enabled = clientName.isNotBlank() && !uiState.isSubmitting,
                onClick = {
                    onRecordVisit(clientName, notes)
                    clientName = ""
                    notes = ""
                }
            )
        }

        if (uiState.visits.isEmpty()) {
            EmptyStateView(
                message = "Belum ada kunjungan klien yang tercatat",
                icon = Icons.Outlined.Business
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.visits, key = { it.id }) { visit ->
                    val timeStr = Instant.ofEpochMilli(visit.visitedAtEpochMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .format(visitTimeFormatter)

                    HadirProCard {
                        Text(
                            text = visit.clientName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (visit.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = visit.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pukul $timeStr • %.5f, %.5f".format(visit.latitude, visit.longitude),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
