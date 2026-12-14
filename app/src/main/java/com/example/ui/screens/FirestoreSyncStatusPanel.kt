package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudflareEdgeConnectionStatus
import com.example.data.EnterpriseModuleKey
import com.example.model.BiText
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

/**
 * Real-Time Cloud Firestore Synchronization Status Panel displayed on the Master Dashboard.
 * Surfaces live device + Firestore network state, real SnapshotMetadata pending writes counter,
 * per-module sync status strip for all 19 LHSE modules (M01-M19), manual sync triggers,
 * and online/offline Firestore network mode toggle.
 */
@Composable
fun FirestoreSyncStatusPanel(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val totalModules = EnterpriseModuleKey.entries.size
    val syncedModulesCount = state.syncedModulesMap.size
    val syncedBlueprintsCount = state.blueprintCloudMap.size
    val pendingWrites = state.pendingWritesCount
    val progress = (syncedModulesCount.toFloat() / totalModules.toFloat()).coerceIn(0f, 1f)

    val (connectionStatusLabel, connectionSubLabel, statusAccent, statusIcon) = when {
        !state.isDeviceOnline -> Quadruple(
            BiText("OFFLINE (DEVICE)", "ອອບໄລນ໌ (ອຸປະກອນ)").get(lang),
            BiText("No Network • Local Queue", "ບໍ່ມີເຄືອຂ່າຍ • ຄິວໃນເຄື່ອງ").get(lang),
            CrimsonAlert,
            Icons.Filled.WifiOff
        )
        !state.isFirestoreNetworkEnabled -> Quadruple(
            BiText("OFFLINE (PAUSED)", "ອອບໄລນ໌ (ຢຸດຊົ່ວຄາວ)").get(lang),
            BiText("Firestore Paused • Queuing", "ຢຸດ Firestore • ລໍຖ້າຊິງຄ໌").get(lang),
            CrimsonAlert,
            Icons.Filled.CloudOff
        )
        state.isServingFromCache -> Quadruple(
            BiText("CACHED SYNC", "ຂໍ້ມູນແຄຊ໌").get(lang),
            BiText("Reconnecting to Cloud...", "ກຳລັງເຊື່ອມຕໍ່ Cloud...").get(lang),
            AmberWarning,
            Icons.Filled.CloudQueue
        )
        pendingWrites > 0 -> Quadruple(
            BiText("SYNCING LIVE", "ກຳລັງຊິງຄ໌").get(lang),
            BiText("Flushing $pendingWrites pending", "ກຳລັງສົ່ງ $pendingWrites ລາຍການ").get(lang),
            AmberWarning,
            Icons.Filled.CloudSync
        )
        else -> Quadruple(
            BiText("ONLINE", "ອອນໄລນ໌").get(lang),
            BiText("Real-Time Server Live", "ເຊື່ອມຕໍ່ Server ສົດ").get(lang),
            EmeraldOperational,
            Icons.Filled.CloudDone
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "firestore_live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firestore_sync_status_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(SovereignNavyDeep, SovereignNavy, SovereignNavyLight)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header Row: Pulsing Connection Dot + Title + Status Pill + Last Sync Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isCloudOnline || pendingWrites > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                        alpha = pulseAlpha
                                    }
                                    .clip(CircleShape)
                                    .background(statusAccent)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(statusAccent)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = BiText(
                                "Real-Time Firestore Sync",
                                "ສະຖານະຊິງຄ໌ Firestore ແບບ Real-Time"
                            ).get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BiText(
                                "Last sync: ${state.lastCloudSyncTimeLabel} • ${state.cloudSyncStatus}",
                                "ຊິງຄ໌ຫຼ້າສຸດ: ${state.lastCloudSyncTimeLabel} • ${state.cloudSyncStatus}"
                            ).get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.76f),
                            fontFamily = MonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.75f)),
                    modifier = Modifier.testTag("panel_connection_status_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = connectionStatusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily
                        )
                    }
                }
            }

            // Optional Cloud Error Banner
            if (state.cloudErrorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CrimsonAlert.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = state.cloudErrorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3-Column Telemetry Strip: Connection | Pending Writes | Synced 19 Modules
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncTelemetryMetricBox(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panel_metric_connection"),
                    value = if (state.isCloudOnline) "LIVE" else if (state.isServingFromCache) "CACHE" else "OFF",
                    label = BiText("Status", "ສະຖານະ").get(lang),
                    subLabel = connectionSubLabel,
                    accent = statusAccent
                )
                SyncTelemetryMetricBox(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panel_metric_pending_writes"),
                    value = "$pendingWrites",
                    label = BiText("Pending Writes", "ລໍຖ້າບັນທຶກ").get(lang),
                    subLabel = if (pendingWrites == 0) {
                        BiText("All Flushed", "ສົ່ງຄົບແລ້ວ").get(lang)
                    } else {
                        BiText("Queued to Cloud", "ຄິວລໍຖ້າສົ່ງ").get(lang)
                    },
                    accent = if (pendingWrites > 0) AmberWarning else EmeraldOperational
                )
                SyncTelemetryMetricBox(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panel_metric_modules_synced"),
                    value = "$syncedModulesCount/$totalModules",
                    label = BiText("LHSE Modules", "ໂມດູນ LHSE").get(lang),
                    subLabel = BiText("Phase 0: $syncedBlueprintsCount/18", "ແຜນ A–R: $syncedBlueprintsCount/18").get(lang),
                    accent = SovereignGoldBright
                )
            }

            // Progress Bar + Caption
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BiText(
                            "19-Module Cloud Coverage (Tap chip to sync)",
                            "ຄວາມຄອບຄຸມ 19 ໂມດູນ (ແຕະເພື່ອຊິງຄ໌ແຕ່ລະໂມດູນ)"
                        ).get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (pendingWrites > 0) AmberWarning else SovereignGoldBright,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }

            // Interactive 19-Module Live Status Chip Strip (M01 - M19)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("panel_19_module_status_strip"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EnterpriseModuleKey.entries.forEach { moduleKey ->
                    val isSyncing = moduleKey in state.syncingModuleKeys
                    val isPending = moduleKey in state.pendingWriteModuleKeys
                    val isCached = moduleKey in state.cachedModuleKeys
                    val isSynced = state.syncedModulesMap.containsKey(moduleKey)

                    val chipAccent = when {
                        isSyncing || isPending -> AmberWarning
                        isCached && (!state.isDeviceOnline || !state.isFirestoreNetworkEnabled) -> CrimsonAlert
                        isCached -> SapphireInfo
                        isSynced -> EmeraldOperational
                        else -> Color.White.copy(alpha = 0.45f)
                    }
                    val moduleCode = "M${moduleKey.moduleNumber.toString().padStart(2, '0')}"

                    Surface(
                        onClick = { vm.syncSingleModuleNow(moduleKey) },
                        shape = RoundedCornerShape(10.dp),
                        color = chipAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("panel_module_chip_${moduleCode.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(11.dp),
                                    strokeWidth = 1.8.dp,
                                    color = AmberWarning
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(chipAccent)
                                )
                            }
                            Column {
                                Text(
                                    text = moduleCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when {
                                        isSyncing -> "SYNC"
                                        isPending -> "PEND"
                                        isCached -> "CACHE"
                                        isSynced -> "OK"
                                        else -> "WAIT"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = chipAccent,
                                    fontFamily = MonoFontFamily
                                )
                            }
                        }
                    }
                }
            }

            // Automated Daily Backup & Data Retention Governance Strip
            val policy = state.backupRetentionPolicy
            val workInfo = state.workManagerScheduleInfo
            Surface(
                onClick = { vm.setCloudSyncSheetOpen(open = true, initialTab = 2) },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(
                    1.dp,
                    if (policy.legalHoldEnabled) CrimsonAlert.copy(alpha = 0.7f)
                    else SovereignGoldBright.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("panel_backup_retention_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (policy.legalHoldEnabled) Icons.Filled.Gavel else Icons.Filled.Backup,
                            contentDescription = null,
                            tint = if (policy.legalHoldEnabled) CrimsonAlert else SovereignGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = BiText(
                                    if (policy.dailyBackupEnabled) {
                                        "Daily Backup ${policy.formattedScheduleTime} • ${policy.backupRetentionDays}d TTL"
                                    } else {
                                        "Daily Backup Paused • ${policy.backupRetentionDays}d TTL"
                                    },
                                    if (policy.dailyBackupEnabled) {
                                        "ສຳຮອງລາຍວັນ ${policy.formattedScheduleTime} • ເກັບ ${policy.backupRetentionDays} ວັນ"
                                    } else {
                                        "ຢຸດສຳຮອງລາຍວັນ • ເກັບ ${policy.backupRetentionDays} ວັນ"
                                    }
                                ).get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (policy.legalHoldEnabled) {
                                    BiText(
                                        "LEGAL HOLD ACTIVE • ${state.cloudBackups.size} snapshots locked",
                                        "LEGAL HOLD ເປີດຢູ່ • ລັອກ ${state.cloudBackups.size} ສຳເນົາ"
                                    ).get(lang)
                                } else {
                                    "Next: ${workInfo.nextRunLabel} • ${state.cloudBackups.size} snapshots • ${policy.complianceTier}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (policy.legalHoldEnabled) AmberWarning else Color.White.copy(alpha = 0.74f),
                                fontFamily = MonoFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Configure Backup & Retention",
                        tint = SovereignGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Cloudflare Workers Edge Caching & Auth Proxy Strip
            val edge = state.cloudflareEdge
            val edgeAccent = when (edge.connectionStatus) {
                CloudflareEdgeConnectionStatus.AUTH_VERIFIED -> EmeraldOperational
                CloudflareEdgeConnectionStatus.CONNECTED -> SapphireInfo
                CloudflareEdgeConnectionStatus.CHECKING -> AmberWarning
                CloudflareEdgeConnectionStatus.ERROR -> CrimsonAlert
                CloudflareEdgeConnectionStatus.UNCONFIGURED -> SovereignGoldBright
            }
            val edgeTitle = when (edge.connectionStatus) {
                CloudflareEdgeConnectionStatus.AUTH_VERIFIED -> BiText(
                    "Cloudflare Edge Verified • PoP ${edge.edgeColo}",
                    "Cloudflare Edge ຢືນຢັນແລ້ວ • PoP ${edge.edgeColo}"
                ).get(lang)
                CloudflareEdgeConnectionStatus.CONNECTED -> BiText(
                    "Cloudflare Edge Online • PoP ${edge.edgeColo}",
                    "Cloudflare Edge ອອນໄລນ໌ • PoP ${edge.edgeColo}"
                ).get(lang)
                CloudflareEdgeConnectionStatus.CHECKING -> BiText(
                    "Probing Cloudflare Edge Gateway...",
                    "ກຳລັງກວດສອບ Cloudflare Edge..."
                ).get(lang)
                CloudflareEdgeConnectionStatus.ERROR -> BiText(
                    "Cloudflare Edge Gateway Attention Needed",
                    "Cloudflare Edge ຕ້ອງການກວດສອບ"
                ).get(lang)
                CloudflareEdgeConnectionStatus.UNCONFIGURED -> BiText(
                    "Cloudflare Workers Edge & Auth Proxy",
                    "Cloudflare Workers Edge & Auth Proxy"
                ).get(lang)
            }
            val edgeSubtitle = if (edge.isEndpointConfigured) {
                val lat = edge.lastLatencyMs?.let { "${it}ms" } ?: "--"
                "TTL ${edge.edgeTtlSeconds}s • HIT ${edge.cacheHitCount} / MISS ${edge.cacheMissCount} • $lat"
            } else {
                BiText(
                    "Deploy Worker & set CLOUDFLARE_WORKER_BASE_URL in Secrets",
                    "ຕິດຕັ້ງ Worker & ຕັ້ງຄ່າ CLOUDFLARE_WORKER_BASE_URL"
                ).get(lang)
            }
            Surface(
                onClick = { vm.setCloudSyncSheetOpen(open = true, initialTab = 3) },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, edgeAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("panel_cloudflare_edge_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = edgeAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = edgeTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = edgeSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.74f),
                                fontFamily = MonoFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open Cloudflare Edge Gateway",
                        tint = edgeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Primary Manual Sync Trigger + Secondary Controls Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.syncAllModulesAndBlueprintsNow() },
                    enabled = !state.isManualSyncingAll && state.cloudSyncConnected,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("panel_manual_sync_all_btn")
                ) {
                    if (state.isManualSyncingAll) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = SovereignNavyDeep
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText(
                                "Syncing All 19 LHSE Modules...",
                                "ກຳລັງຊິງຄ໌ທັງ 19 ໂມດູນ LHSE..."
                            ).get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText(
                                "Manual Sync All 19 Modules",
                                "ຊິງຄ໌ທັງ 19 ໂມດູນດ້ວຍຕົນເອງ"
                            ).get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { vm.toggleFirestoreNetwork(!state.isFirestoreNetworkEnabled) },
                        border = BorderStroke(
                            1.dp,
                            if (state.isFirestoreNetworkEnabled) Color.White.copy(alpha = 0.4f) else EmeraldOperational
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (state.isFirestoreNetworkEnabled) Color.White else EmeraldOperational
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("panel_toggle_firestore_network_btn")
                    ) {
                        Icon(
                            imageVector = if (state.isFirestoreNetworkEnabled) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.isFirestoreNetworkEnabled) {
                                BiText("Go Offline", "ໂໝດອອບໄລນ໌").get(lang)
                            } else {
                                BiText("Reconnect", "ເຊື່ອມຕໍ່ຄືນ").get(lang)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { vm.setCloudSyncSheetOpen(true) },
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("panel_open_sync_center_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ViewList,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("19-Module Details", "ລາຍລະອຽດ 19 ໂມດູນ").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { vm.navigateTo(com.example.model.WireframeRoute.CLOUD_AUDIT_LOGS) },
                    border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("panel_open_cloud_audit_log_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Policy,
                        contentDescription = null,
                        tint = SapphireInfo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = BiText(
                            "Centralized Cloud Audit Log (${state.cloudAuditLogs.size})",
                            "ບັນທຶກກວດສອບ Cloud ລວມສູນ (${state.cloudAuditLogs.size})"
                        ).get(lang),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncTelemetryMetricBox(
    modifier: Modifier,
    value: String,
    label: String,
    subLabel: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
