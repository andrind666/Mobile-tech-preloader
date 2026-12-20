package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CompatibilityStatus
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
import com.example.ui.theme.StatusIncompatible
import com.example.ui.theme.StatusPotential
import com.example.ui.theme.StatusVerified
import com.example.ui.viewmodel.MobileIcMasterViewModel

@Composable
fun UpgradeFinderScreen(
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val devices by viewModel.deviceConfigs.collectAsStateWithLifecycle()
    val upgradesState by viewModel.upgradeRecommendations.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedDeviceId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "IC Upgrade Finder",
                subtitle = "VERIFIED STORAGE & RAM UPGRADES",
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
                        placeholder = "Filter device, original IC, or target upgrade…",
                        testTag = "upgrade_search_input"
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
                            selected = selectedDeviceId == null,
                            onClick = { selectedDeviceId = null },
                            label = { Text("All Devices") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = CyanAccent
                            )
                        )
                        devices.forEach { dev ->
                            FilterChip(
                                selected = selectedDeviceId == dev.id,
                                onClick = {
                                    selectedDeviceId = if (selectedDeviceId == dev.id) null else dev.id
                                },
                                label = { Text(dev.modelName.substringBefore(" (")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = CyanAccent
                                )
                            )
                        }
                    }
                }

                when (val state = upgradesState) {
                    is UiState.Loading -> item { LoadingPanel() }
                    is UiState.Error -> item { ErrorStatePanel(message = state.message) }
                    is UiState.Success -> {
                        val filtered = state.data.filter { item ->
                            (selectedDeviceId == null || item.deviceConfigId == selectedDeviceId) &&
                                (query.isBlank() ||
                                    item.deviceLabel.contains(query, ignoreCase = true) ||
                                    item.originalPart.contains(query, ignoreCase = true) ||
                                    item.recommendedPart.contains(query, ignoreCase = true))
                        }

                        if (filtered.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Outlined.Upgrade,
                                    title = "No upgrade paths found",
                                    description = "Try clearing the device filter or searching another IC part number."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { rec ->
                                val status = CompatibilityStatus.fromRaw(rec.status)
                                val riskColor = when {
                                    rec.riskLevel.contains("Critical", ignoreCase = true) -> StatusIncompatible
                                    rec.riskLevel.contains("High", ignoreCase = true) -> StatusPotential
                                    else -> StatusVerified
                                }
                                TechnicalPanel(borderColor = MaterialTheme.colorScheme.outline) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CompatibilityStatusBadge(status = status)
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = riskColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "RISK: ${rec.riskLevel.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = riskColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = rec.deviceLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    SpecRow("Original IC", rec.originalPart)
                                    SpecRow("Target Upgrade", rec.recommendedPart, valueColor = CyanAccent)
                                    SpecRow("Category", rec.category)
                                    SpecRow("Prerequisites", rec.prerequisites, monoValue = false)

                                    Text(
                                        text = rec.evidenceNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
