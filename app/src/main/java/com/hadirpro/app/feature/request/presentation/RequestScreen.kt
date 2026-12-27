package com.hadirpro.app.feature.request.presentation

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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.hadirpro.app.core.designsystem.PrimaryActionButton
import com.hadirpro.app.core.designsystem.StatusBadge

@Composable
fun RequestRoute(
    modifier: Modifier = Modifier,
    viewModel: RequestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RequestScreen(
        uiState = uiState,
        onFilterSelected = viewModel::onFilterSelected,
        onOpenCreateSheet = { viewModel.onOpenSheet(true) },
        onDismissSheet = { viewModel.onOpenSheet(false) },
        onSubmitRequest = viewModel::submitRequest,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestScreen(
    uiState: RequestUiState,
    onFilterSelected: (String) -> Unit,
    onOpenCreateSheet: () -> Unit,
    onDismissSheet: () -> Unit,
    onSubmitRequest: (type: String, reason: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("Semua", "Menunggu", "Disetujui", "Ditolak")
    val semantic = HadirProThemeExtras.semanticColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.nav_request),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { label ->
                FilterChip(
                    selected = uiState.selectedFilter == label,
                    onClick = { onFilterSelected(label) },
                    label = { Text(text = label) }
                )
            }
        }

        if (uiState.items.isEmpty()) {
            EmptyStateView(
                message = "${stringResource(R.string.empty_requests)} (${uiState.selectedFilter})",
                icon = Icons.Outlined.Description,
                actionLabel = stringResource(R.string.action_create_request),
                onActionClick = onOpenCreateSheet
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.items, key = { it.id }) { item ->
                    HadirProCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.type,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(
                                text = when (item.status) {
                                    "APPROVED" -> "Disetujui"
                                    "REJECTED" -> "Ditolak"
                                    else -> "Menunggu"
                                },
                                containerColor = semantic.warningContainer,
                                contentColor = semantic.onWarningContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            PrimaryActionButton(
                text = stringResource(R.string.action_create_request),
                onClick = onOpenCreateSheet
            )
        }
    }

    if (uiState.isSheetOpen) {
        val types = listOf("Cuti", "Sakit/Izin", "Lembur", "Koreksi Absen")
        var selectedType by remember { mutableStateOf(types.first()) }
        var reason by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = onDismissSheet) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_create_request),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    types.take(2).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    types.drop(2).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan pengajuan") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                PrimaryActionButton(
                    text = "Kirim Pengajuan",
                    enabled = reason.isNotBlank(),
                    onClick = { onSubmitRequest(selectedType, reason) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
