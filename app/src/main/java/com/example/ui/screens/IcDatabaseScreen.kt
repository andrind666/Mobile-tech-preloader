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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SearchFieldBar
import com.example.ui.components.SpecRow
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.CyanAccent
import com.example.ui.viewmodel.MobileIcMasterViewModel

@Composable
fun IcDatabaseScreen(
    viewModel: MobileIcMasterViewModel,
    onBack: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val chipsets by viewModel.chipsets.collectAsStateWithLifecycle()
    val emmcIcs by viewModel.emmcIcs.collectAsStateWithLifecycle()
    val ufsIcs by viewModel.ufsIcs.collectAsStateWithLifecycle()
    val ramIcs by viewModel.ramIcs.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val tabs = listOf("Chipsets", "eMMC", "UFS", "RAM")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "IC Database",
                subtitle = "OFFLINE ROOM CATALOG",
                isOnline = isOnline,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = CyanAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CyanAccent
                    )
                },
                modifier = Modifier.widthIn(max = 860.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SearchFieldBar(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = "Search ${tabs[selectedTab]} part number or vendor…",
                            testTag = "database_search_input"
                        )
                    }

                    when (selectedTab) {
                        0 -> {
                            val list = chipsets.filter {
                                query.isBlank() ||
                                    it.name.contains(query, true) ||
                                    it.vendor.contains(query, true) ||
                                    it.supportedStorage.contains(query, true)
                            }
                            if (list.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Outlined.DeveloperBoard,
                                        title = "No chipsets found",
                                        description = "Adjust your search query to browse chipsets."
                                    )
                                }
                            } else {
                                items(list, key = { it.id }) { cs ->
                                    TechnicalPanel {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = cs.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TagPill(cs.vendor)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        SpecRow("Process", cs.processNode)
                                        SpecRow("Storage Support", cs.supportedStorage)
                                        SpecRow("RAM Support", cs.supportedRam)
                                        SpecRow("Boot Protocol", cs.bootProtocol, monoValue = false)
                                        Text(
                                            text = cs.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            val list = emmcIcs.filter {
                                query.isBlank() ||
                                    it.partNumber.contains(query, true) ||
                                    it.manufacturer.contains(query, true) ||
                                    it.packageBga.contains(query, true)
                            }
                            if (list.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Outlined.DeveloperBoard,
                                        title = "No eMMC ICs found",
                                        description = "Adjust your search query to browse eMMC parts."
                                    )
                                }
                            } else {
                                items(list, key = { it.partNumber }) { ic ->
                                    TechnicalPanel {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ic.partNumber,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = CyanAccent
                                            )
                                            TagPill("${ic.capacityGb}GB · ${ic.manufacturer}")
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        SpecRow("eMMC Version", "eMMC ${ic.emmcVersion} (HS400: ${if (ic.hs400Support) "Yes" else "No"})")
                                        SpecRow("Package", ic.packageBga)
                                        SpecRow("VCC / VCCQ", "${ic.vccVoltage} / ${ic.vccqVoltage}")
                                        SpecRow("RPMB Size", "${ic.rpmbSizeKb / 1024} MB")
                                        SpecRow("CID Prefix", ic.cidPrefix)
                                        Text(
                                            text = ic.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            val list = ufsIcs.filter {
                                query.isBlank() ||
                                    it.partNumber.contains(query, true) ||
                                    it.manufacturer.contains(query, true) ||
                                    it.ufsVersion.contains(query, true)
                            }
                            if (list.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Outlined.DeveloperBoard,
                                        title = "No UFS ICs found",
                                        description = "Adjust your search query to browse UFS parts."
                                    )
                                }
                            } else {
                                items(list, key = { it.partNumber }) { ic ->
                                    TechnicalPanel {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ic.partNumber,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = CyanAccent
                                            )
                                            TagPill("${ic.capacityGb}GB · UFS ${ic.ufsVersion}")
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        SpecRow("Manufacturer", ic.manufacturer, monoValue = false)
                                        SpecRow("Package", ic.packageBga)
                                        SpecRow("Link Config", ic.laneConfig)
                                        SpecRow("VCC / VCCQ / VCCQ2", "${ic.vccVoltage} / ${ic.vccqVoltage} / ${ic.vccq2Voltage}")
                                        SpecRow("Max Seq Read", "${ic.maxSeqReadMbps} MB/s")
                                        Text(
                                            text = ic.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            val list = ramIcs.filter {
                                query.isBlank() ||
                                    it.partNumber.contains(query, true) ||
                                    it.manufacturer.contains(query, true) ||
                                    it.ramType.contains(query, true)
                            }
                            if (list.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Outlined.DeveloperBoard,
                                        title = "No LPDDR RAM ICs found",
                                        description = "Adjust your search query to browse RAM parts."
                                    )
                                }
                            } else {
                                items(list, key = { it.partNumber }) { ic ->
                                    TechnicalPanel {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ic.partNumber,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = CyanAccent
                                            )
                                            TagPill("${ic.capacityGb}GB · ${ic.ramType}")
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        SpecRow("Manufacturer", ic.manufacturer, monoValue = false)
                                        SpecRow("Package", ic.packageBga)
                                        SpecRow("Data Rate / Bus", "${ic.dataRateMbps} Mbps · ${ic.busWidthBits}-bit")
                                        SpecRow("VDD1 / VDD2 / VDDQ", "${ic.vdd1Voltage} / ${ic.vdd2Voltage} / ${ic.vddqVoltage}")
                                        SpecRow("Rank Config", ic.rankConfig, monoValue = false)
                                        Text(
                                            text = ic.notes,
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
}

@Composable
private fun TagPill(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyanAccent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
