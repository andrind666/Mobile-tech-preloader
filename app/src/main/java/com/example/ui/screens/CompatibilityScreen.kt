package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.data.local.CompatibilityRecordEntity
import com.example.data.model.CompatibilityStatus
import com.example.data.model.IcCategory
import com.example.data.model.UiState
import com.example.ui.components.CompatibilityStatusBadge
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SearchFieldBar
import com.example.ui.components.SpecRow
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MobileIcMasterViewModel

@Composable
fun CompatibilityScreen(
    category: IcCategory,
    title: String,
    subtitle: String,
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val recordsState by viewModel.compatibilityRecords.collectAsStateWithLifecycle()
    val cloudNotesState by viewModel.cloudNotes.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var noteDialogRecord by remember { mutableStateOf<CompatibilityRecordEntity?>(null) }

    val cloudNotes = (cloudNotesState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = title,
                subtitle = subtitle,
                isOnline = isOnline,
                onBack = onBack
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
                    SearchFieldBar(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = "Search source/target IC, chipset, or device…",
                        testTag = "compat_search_${category.name.lowercase()}"
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = CyanAccent
                            )
                        )
                        CompatibilityStatus.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st.name,
                                onClick = {
                                    selectedStatus = if (selectedStatus == st.name) null else st.name
                                },
                                label = { Text(st.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = CyanAccent
                                )
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Strict rule: Compatibility is never assumed from matching capacity or brand. Check pinout, voltage rails, interface version, and EMI/firmware evidence below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                when (val state = recordsState) {
                    is UiState.Loading -> item { LoadingPanel() }
                    is UiState.Error -> item { ErrorStatePanel(message = state.message) }
                    is UiState.Success -> {
                        val filtered = state.data.filter { rec ->
                            rec.category == category.name &&
                                (selectedStatus == null || rec.status == selectedStatus) &&
                                (query.isBlank() ||
                                    rec.sourceIcPart.contains(query, ignoreCase = true) ||
                                    rec.targetIcPart.contains(query, ignoreCase = true) ||
                                    rec.chipsetId.contains(query, ignoreCase = true) ||
                                    rec.testedDeviceModel.contains(query, ignoreCase = true))
                        }

                        if (filtered.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.Memory,
                                    title = "No matching records",
                                    description = "No ${category.displayLabel} compatibility records matched your current filter."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { record ->
                                val matchingNotes = cloudNotes.filter { it.recordId == record.id }
                                CompatibilityCard(
                                    record = record,
                                    fieldNoteCount = matchingNotes.size,
                                    onAddNote = { noteDialogRecord = record }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    noteDialogRecord?.let { record ->
        AddFieldNoteDialog(
            record = record,
            onDismiss = { noteDialogRecord = null },
            onSave = { device, status, evidence ->
                viewModel.saveCompatibilityNote(record, device, status, evidence)
                noteDialogRecord = null
            }
        )
    }
}

@Composable
private fun CompatibilityCard(
    record: CompatibilityRecordEntity,
    fieldNoteCount: Int,
    onAddNote: () -> Unit
) {
    val status = CompatibilityStatus.fromRaw(record.status)
    TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompatibilityStatusBadge(status = status)
            Text(
                text = record.chipsetId.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = CyanAccent
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = record.sourceIcPart,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "replaced by",
                tint = CyanAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = record.targetIcPart,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = record.evidenceSummary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SpecRow("Verification Basis", record.verificationBasis, monoValue = false)
        SpecRow("Reference", record.sourceReference, monoValue = false)
        SpecRow("Device Platform", record.testedDeviceModel, monoValue = false)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = "$fieldNoteCount cloud note(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            TextButton(
                onClick = onAddNote,
                modifier = Modifier.testTag("add_note_${record.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddComment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = CyanAccent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log Evidence", color = CyanAccent)
            }
        }
    }
}

@Composable
private fun AddFieldNoteDialog(
    record: CompatibilityRecordEntity,
    onDismiss: () -> Unit,
    onSave: (String, CompatibilityStatus, String) -> Unit
) {
    var deviceModel by rememberSaveable { mutableStateOf(record.testedDeviceModel) }
    var evidence by rememberSaveable { mutableStateOf("") }
    var selectedStatus by rememberSaveable {
        mutableStateOf(CompatibilityStatus.fromRaw(record.status))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Log Bench Evidence",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Target IC: ${record.targetIcPart}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanAccent
                )
                OutlinedTextField(
                    value = deviceModel,
                    onValueChange = { deviceModel = it },
                    label = { Text("Device / Board Model") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompatibilityStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.shortLabel) }
                        )
                    }
                }
                OutlinedTextField(
                    value = evidence,
                    onValueChange = { evidence = it },
                    label = { Text("Observed Evidence (voltage, CID, boot log)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(deviceModel, selectedStatus, evidence) },
                enabled = evidence.isNotBlank()
            ) {
                Text("Save to Cloud")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
