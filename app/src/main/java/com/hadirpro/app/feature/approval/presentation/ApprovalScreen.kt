package com.hadirpro.app.feature.approval.presentation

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hadirpro.app.R
import com.hadirpro.app.core.designsystem.EmptyStateView
import com.hadirpro.app.core.designsystem.HadirProCard

@Composable
fun ApprovalRoute(
    modifier: Modifier = Modifier,
    viewModel: ApprovalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ApprovalScreen(
        uiState = uiState,
        onApprove = viewModel::approve,
        onReject = viewModel::reject,
        modifier = modifier
    )
}

@Composable
fun ApprovalScreen(
    uiState: ApprovalUiState,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var rejectingId by remember { mutableStateOf<String?>(null) }
    var rejectionNote by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_approval),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (uiState.pendingItems.isEmpty()) {
            EmptyStateView(
                message = "Tidak ada antrean persetujuan saat ini",
                icon = Icons.AutoMirrored.Outlined.FactCheck
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.pendingItems, key = { it.id }) { item ->
                    HadirProCard {
                        Text(
                            text = "${item.type} (${item.startDateIso})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    rejectionNote = ""
                                    rejectingId = item.id
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Tolak")
                            }
                            Button(
                                onClick = { onApprove(item.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Setujui")
                            }
                        }
                    }
                }
            }
        }
    }

    if (rejectingId != null) {
        AlertDialog(
            onDismissRequest = { rejectingId = null },
            title = { Text("Alasan Penolakan") },
            text = {
                OutlinedTextField(
                    value = rejectionNote,
                    onValueChange = { rejectionNote = it },
                    label = { Text("Catatan wajib diisi") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                TextButton(
                    enabled = rejectionNote.isNotBlank(),
                    onClick = {
                        rejectingId?.let(onReject)
                        rejectingId = null
                    }
                ) {
                    Text("Kirim Penolakan")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingId = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
