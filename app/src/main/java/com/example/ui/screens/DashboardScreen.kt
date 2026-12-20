package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.DiagnosticTopBar
import com.example.ui.components.SearchFieldBar
import com.example.ui.components.TechnicalPanel
import com.example.ui.navigation.NavRoutes
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.NavyVoid
import com.example.ui.viewmodel.MobileIcMasterViewModel

private data class DashboardFeature(
    val title: String,
    val subtitle: String,
    val badge: String,
    val route: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
fun DashboardScreen(
    viewModel: MobileIcMasterViewModel,
    userEmail: String?,
    onNavigate: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var accountMenuOpen by remember { mutableStateOf(false) }

    val searchMatches = remember(searchQuery, summary) {
        viewModel.searchGlobal(searchQuery)
    }

    val features = remember(summary) {
        listOf(
            DashboardFeature(
                title = "Preloader Analyzer",
                subtitle = "Inspect .bin, scatter.txt & firmware ZIP metadata",
                badge = "PHASE 1",
                route = NavRoutes.ROUTE_PRELOADER,
                icon = Icons.Outlined.Code,
                accent = CyanAccent,
                tag = "card_preloader"
            ),
            DashboardFeature(
                title = "eMMC Compatibility",
                subtitle = "BGA221 / BGA153 pinout & EMI evidence matrix",
                badge = "${summary.emmcCount} ICs",
                route = NavRoutes.ROUTE_EMMC,
                icon = Icons.Outlined.SdStorage,
                accent = ElectricBlueBright,
                tag = "card_emmc"
            ),
            DashboardFeature(
                title = "UFS Compatibility",
                subtitle = "HS-Gear3/4/5 rails, LUN & uMCP checks",
                badge = "${summary.ufsCount} ICs",
                route = NavRoutes.ROUTE_UFS,
                icon = Icons.Outlined.Storage,
                accent = AccentTeal,
                tag = "card_ufs"
            ),
            DashboardFeature(
                title = "RAM Compatibility",
                subtitle = "LPDDR4X / LPDDR5 VDDQ & rank verification",
                badge = "${summary.ramCount} ICs",
                route = NavRoutes.ROUTE_RAM,
                icon = Icons.Outlined.Memory,
                accent = AccentIndigo,
                tag = "card_ram"
            ),
            DashboardFeature(
                title = "IC Upgrade Finder",
                subtitle = "Evidence-backed device storage & RAM upgrades",
                badge = "${summary.deviceCount} BOARDS",
                route = NavRoutes.ROUTE_UPGRADE,
                icon = Icons.Outlined.Upgrade,
                accent = AccentEmerald,
                tag = "card_upgrade"
            ),
            DashboardFeature(
                title = "IC Database",
                subtitle = "Chipsets, eMMC, UFS & LPDDR part catalog",
                badge = "${summary.chipsetCount + summary.emmcCount + summary.ufsCount + summary.ramCount} PARTS",
                route = NavRoutes.ROUTE_DATABASE,
                icon = Icons.Outlined.DeveloperBoard,
                accent = AccentSky,
                tag = "card_database"
            ),
            DashboardFeature(
                title = "Datasheet Library",
                subtitle = "BGA pinout docs & Storage bucket registry",
                badge = "${summary.datasheetCount} DOCS",
                route = NavRoutes.ROUTE_DATASHEETS,
                icon = Icons.Outlined.Description,
                accent = AccentAmber,
                tag = "card_datasheets"
            ),
            DashboardFeature(
                title = "Analysis History",
                subtitle = "Saved inspections & Firestore cloud sync",
                badge = "${summary.historyCount} LOGS",
                route = NavRoutes.ROUTE_HISTORY,
                icon = Icons.Outlined.History,
                accent = AccentViolet,
                tag = "card_history"
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DiagnosticTopBar(
                title = "MOBILE IC MASTER",
                subtitle = "SMART PRELOADER & IC DATABASE",
                isOnline = isOnline,
                actions = {
                    IconButton(
                        onClick = { viewModel.syncPendingHistory() },
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = stringResource(R.string.cd_sync),
                            tint = CyanAccent
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { accountMenuOpen = true },
                            modifier = Modifier.testTag("account_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = stringResource(R.string.cd_account),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = accountMenuOpen,
                            onDismissRequest = { accountMenuOpen = false }
                        ) {
                            if (!userEmail.isNullOrBlank()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = userEmail,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sign_out)) },
                                leadingIcon = {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                },
                                onClick = {
                                    accountMenuOpen = false
                                    onSignOut()
                                }
                            )
                        }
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
                    .widthIn(max = 960.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero PCB Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pcb_hero),
                            contentDescription = "PCB storage chip hero artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            NavyVoid.copy(alpha = 0.94f),
                                            NavyVoid.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                .fillMaxWidth(0.72f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CyanAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (isOnline) "ROOM + CLOUD READY" else "OFFLINE ROOM MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Evidence-Based\nIC Diagnostics",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${summary.compatibilityCount} compatibility records · ${summary.verifiedCount} verified",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Telemetry Summary Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            label = "VERIFIED",
                            value = "${summary.verifiedCount}",
                            accent = AccentEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "CHIPSETS",
                            value = "${summary.chipsetCount}",
                            accent = CyanAccent,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "MEMORY ICs",
                            value = "${summary.emmcCount + summary.ufsCount + summary.ramCount}",
                            accent = ElectricBlueBright,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "ANALYSES",
                            value = "${summary.historyCount}",
                            accent = AccentViolet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Quick IC Part Search
                item {
                    SearchFieldBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(R.string.search_ic_hint),
                        testTag = "dashboard_search_input"
                    )
                }

                if (searchQuery.isNotBlank()) {
                    item {
                        TechnicalPanel(borderColor = CyanAccent.copy(alpha = 0.45f)) {
                            Text(
                                text = "SEARCH RESULTS (${searchMatches.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent
                            )
                            if (searchMatches.isEmpty()) {
                                Text(
                                    text = "No matching IC part number, chipset, or device found for \"$searchQuery\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                searchMatches.forEach { match ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onNavigate(match.targetRoute) }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = match.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = match.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = match.categoryLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanAccent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DIAGNOSTIC MODULES",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent
                        )
                        Text(
                            text = "8 TOOLS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Adaptive 2/4-Column Feature Grid
                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = when {
                            maxWidth >= 780.dp -> 4
                            maxWidth >= 520.dp -> 3
                            else -> 2
                        }
                        val rows = features.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { feature ->
                                        FeatureCard(
                                            feature = feature,
                                            onClick = { onNavigate(feature.route) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer note enforcing evidence-based rule
                item {
                    TechnicalPanel(borderColor = MaterialTheme.colorScheme.outlineVariant) {
                        Text(
                            text = "COMPATIBILITY STANDARD",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                        Text(
                            text = "No IC is marked compatible based on capacity or brand alone. Every verdict requires pinout, voltage rail, interface version, and firmware/EMI evidence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeatureCard(
    feature: DashboardFeature,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(152.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(feature.tag),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(feature.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = feature.icon,
                        contentDescription = feature.title,
                        tint = feature.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = feature.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = feature.accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        maxLines = 1
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = feature.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
