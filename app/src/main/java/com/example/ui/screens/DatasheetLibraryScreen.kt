package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.IcCategory
import com.example.data.model.UiState
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SearchFieldBar
import com.example.ui.components.SpecRow
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.StatusPotential
import com.example.ui.viewmodel.MobileIcMasterViewModel

@Composable
fun DatasheetLibraryScreen(
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val datasheetsState by viewModel.datasheets.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "Datasheet Library",
                subtitle = "FIREBASE STORAGE REGISTRY",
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_datasheet_blueprint),
                            contentDescription = "BGA ball grid array blueprint illustration",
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
                                text = "BGA PINOUT & TIMING SPECS",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent
                            )
                            Text(
                                text = "Technical Datasheets",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Bookmark critical ICs to sync across bench devices",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Clear Storage setup status
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, StatusPotential.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudQueue,
                                contentDescription = null,
                                tint = StatusPotential,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Firebase Storage Manual Setup",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StatusPotential
                                )
                                Text(
                                    text = "PDF streaming is wired to bucket ${viewModel.storageBucketName}. Enable Firebase Storage in the Firebase Console and upload PDFs to the paths listed below to activate live downloads.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    SearchFieldBar(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = "Search datasheet by part number or manufacturer…",
                        testTag = "datasheet_search_input"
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
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = CyanAccent
                            )
                        )
                        IcCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.name,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat.name) null else cat.name
                                },
                                label = { Text(cat.displayLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = CyanAccent
                                )
                            )
                        }
                    }
                }

                when (val state = datasheetsState) {
                    is UiState.Loading -> item { LoadingPanel() }
                    is UiState.Error -> item { ErrorStatePanel(message = state.message) }
                    is UiState.Success -> {
                        val filtered = state.data.filter { doc ->
                            (selectedCategory == null || doc.category == selectedCategory) &&
                                (query.isBlank() ||
                                    doc.partNumber.contains(query, true) ||
                                    doc.title.contains(query, true) ||
                                    doc.manufacturer.contains(query, true))
                        }

                        if (filtered.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.Description,
                                    title = "No datasheets found",
                                    description = "Try clearing the filter to browse all registered datasheets."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { doc ->
                                TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = doc.partNumber,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = CyanAccent
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Text(
                                                        text = doc.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CyanAccent,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = doc.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.toggleDatasheetBookmark(doc) },
                                            modifier = Modifier.testTag("bookmark_${doc.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (doc.bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = if (doc.bookmarked) "Remove bookmark" else "Bookmark datasheet",
                                                tint = if (doc.bookmarked) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Text(
                                        text = doc.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    SpecRow("Manufacturer", doc.manufacturer, monoValue = false)
                                    SpecRow("Package", doc.packageBga)
                                    SpecRow("Revision / Size", "${doc.revision} · ${doc.fileSizeLabel}")
                                    SpecRow("Storage Path", viewModel.buildStorageUri(doc.storageBucketPath))
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
