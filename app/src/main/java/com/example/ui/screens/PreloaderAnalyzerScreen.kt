package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AnalyzedFileType
import com.example.data.model.UiState
import com.example.ui.components.CompatibilityStatusBadge
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SpecRow
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyVoid
import com.example.ui.viewmodel.MobileIcMasterViewModel

@Composable
fun PreloaderAnalyzerScreen(
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val analyzerState by viewModel.analyzerState.collectAsStateWithLifecycle()
    var pendingHint by rememberSaveable { mutableStateOf<AnalyzedFileType?>(null) }
    var technicianNotes by rememberSaveable { mutableStateOf("") }

    // Zero-permission Android Storage Access Framework document picker.
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.inspectSelectedFile(uri, pendingHint)
            technicianNotes = ""
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "Preloader Analyzer",
                subtitle = "METADATA & HEADER INSPECTOR",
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
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_preloader_binary),
                            contentDescription = "Binary firmware architecture illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NavyVoid.copy(alpha = 0.92f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Phase 1 · Safe Metadata Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent
                            )
                            Text(
                                text = "Import Firmware File",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Computes real SHA-256, header hex, & literal tags",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Import action grid
                item {
                    TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
                        Text(
                            text = "SELECT FILE TYPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ImportActionButton(
                                label = "preloader.bin",
                                icon = Icons.Outlined.Memory,
                                tag = "import_preloader_btn",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    pendingHint = AnalyzedFileType.PRELOADER_BIN
                                    filePicker.launch(arrayOf("application/octet-stream", "*/*"))
                                }
                            )
                            ImportActionButton(
                                label = "scatter.txt",
                                icon = Icons.Outlined.Description,
                                tag = "import_scatter_btn",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    pendingHint = AnalyzedFileType.SCATTER_TXT
                                    filePicker.launch(arrayOf("text/plain", "*/*"))
                                }
                            )
                            ImportActionButton(
                                label = "Firmware ZIP",
                                icon = Icons.Outlined.Archive,
                                tag = "import_zip_btn",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    pendingHint = AnalyzedFileType.FIRMWARE_ZIP
                                    filePicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "*/*"))
                                }
                            )
                        }
                    }
                }

                // Evidence-based policy banner
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Phase 1 never fabricates hardware analysis results. Only verifiable file metadata, SHA-256 checksums, literal header bytes, and ZIP entry listings are reported. Modular parser hooks are prepared for Phase 2.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                when (val state = analyzerState) {
                    is UiState.Loading -> item {
                        LoadingPanel("Reading stream & computing SHA-256 digest…")
                    }

                    is UiState.Error -> item {
                        ErrorStatePanel(
                            message = state.message,
                            onRetry = { viewModel.clearAnalyzerResult() }
                        )
                    }

                    is UiState.Success -> {
                        val result = state.data
                        if (result == null) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.UploadFile,
                                    title = "No file imported yet",
                                    description = "Pick a preloader.bin, scatter.txt, or Firmware ZIP file using the Android system picker above."
                                )
                            }
                        } else {
                            item {
                                TechnicalPanel(borderColor = CyanAccent.copy(alpha = 0.5f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = result.fileType.displayLabel.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanAccent
                                        )
                                        CompatibilityStatusBadge(status = result.compatibilityStatus)
                                    }

                                    Text(
                                        text = result.fileName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = result.detectedSignature,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanAccent
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    result.metadataEntries.forEach { (k, v) ->
                                        SpecRow(label = k, value = v)
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    Text(
                                        text = "SHA-256 CHECKSUM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = result.sha256Checksum,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = CyanAccent,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    Text(
                                        text = "HEADER HEX PREVIEW (FIRST 32 BYTES)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = result.headerHexPreview,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    Text(
                                        text = result.parserNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = technicianNotes,
                                        onValueChange = { technicianNotes = it },
                                        label = { Text("Technician Bench Notes (optional)") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("analyzer_notes_input"),
                                        minLines = 2,
                                        maxLines = 4
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { viewModel.clearAnalyzerResult() },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Clear")
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.saveInspectionToHistory(result, technicianNotes)
                                                onNavigateToHistory()
                                            },
                                            modifier = Modifier
                                                .weight(1.4f)
                                                .testTag("save_analysis_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Save,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Save to History")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Modular parser pipeline architecture info
                item {
                    TechnicalPanel {
                        Text(
                            text = "MODULAR PARSER PIPELINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                        SpecRow("PreloaderBinaryParser", "MMM magic · Phase 2 EMI Hook")
                        SpecRow("ScatterTextParser", "Literal platform/partition scan")
                        SpecRow("FirmwareZipParser", "ZipInputStream header scan")
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ImportActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(78.dp)
            .clip(MaterialTheme.shapes.small)
            .testTag(tag),
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = CyanAccent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
