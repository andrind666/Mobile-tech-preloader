package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AnalysisHistoryEntity
import com.example.data.model.CompatibilityStatus
import com.example.data.model.UiState
import com.example.ui.components.CompatibilityStatusBadge
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SpecRow
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StatusIncompatible
import com.example.ui.theme.StatusPotential
import com.example.ui.theme.StatusVerified
import com.example.ui.viewmodel.MobileIcMasterViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalysisHistoryScreen(
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit,
    onOpenAnalyzer: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val historyState by viewModel.localHistory.collectAsStateWithLifecycle()
    val cloudAnalysesState by viewModel.cloudAnalyses.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    var editingItem by remember { mutableStateOf<AnalysisHistoryEntity?>(null) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "Analysis History",
                subtitle = "ROOM LOGS & CLOUD SYNC",
                isOnline = isOnline,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.syncPendingHistory() },
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("history_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Sync pending records",
                            tint = CyanAccent
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val cloudCount = (cloudAnalysesState as? UiState.Success)?.data?.size ?: 0
                    val cloudLabel = when (cloudAnalysesState) {
                        is UiState.Loading -> "Connecting to Firestore…"
                        is UiState.Error -> "Offline / Cloud unavailable"
                        is UiState.Success -> "$cloudCount record(s) synced in Firestore"
                    }
                    TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "CLOUD SYNC STATUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent
                                )
                                Text(
                                    text = cloudLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { viewModel.syncPendingHistory() },
                                enabled = isOnline && !isSyncing
                            ) {
                                Text(if (isSyncing) "Syncing…" else "Sync Now")
                            }
                        }
                    }
                }

                when (val state = historyState) {
                    is UiState.Loading -> item { LoadingPanel() }
                    is UiState.Error -> item { ErrorStatePanel(message = state.message) }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.History,
                                    title = "No saved inspections yet",
                                    description = "Import a preloader.bin, scatter.txt, or Firmware ZIP file in the Preloader Analyzer and save its metadata report here.",
                                    actionLabel = "Open Analyzer",
                                    onAction = onOpenAnalyzer
                                )
                            }
                        } else {
                            items(state.data, key = { it.id }) { item ->
                                val syncColor = if (item.syncedToCloud) StatusVerified else StatusPotential
                                TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CompatibilityStatusBadge(
                                            status = CompatibilityStatus.fromRaw(item.compatibilityStatus),
                                            compact = true
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = syncColor.copy(alpha = 0.14f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (item.syncedToCloud) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                                    contentDescription = null,
                                                    tint = syncColor,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = if (item.syncedToCloud) "SYNCED" else "LOCAL ONLY",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = syncColor
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = item.fileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.detectedSignature,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanAccent
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    SpecRow("File Type", item.fileType)
                                    SpecRow("Size", "${item.fileSizeBytes} bytes")
                                    SpecRow("SHA-256", item.sha256Checksum.take(24) + "…")
                                    SpecRow("Inspected", dateFormatter.format(Date(item.analyzedAtMillis)), monoValue = false)

                                    if (item.notes.isNotBlank()) {
                                        Text(
                                            text = "Notes: ${item.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(
                                            onClick = { editingItem = item },
                                            modifier = Modifier.testTag("edit_history_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Edit notes",
                                                tint = CyanAccent
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteAnalysis(item) },
                                            modifier = Modifier.testTag("delete_history_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete analysis",
                                                tint = StatusIncompatible
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    editingItem?.let { item ->
        var notesText by rememberSaveable(item.id) { mutableStateOf(item.notes) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Update Notes") },
            text = {
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text(item.fileName) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateAnalysisNotes(item, notesText)
                        editingItem = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
