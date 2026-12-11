package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudAuditLogEntry
import com.example.data.EnterpriseModuleKey
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.AuditExportFormat
import com.example.util.AuditExportScope
import com.example.util.AuditReportExportResult
import com.example.util.AuditSyncReportExporter
import com.example.util.AuditSyncReportPayload
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

enum class AuditEventCategory(
    val label: BiText,
    val badge: String,
    val accent: Color,
    val icon: ImageVector
) {
    ALL(
        BiText("All Events", "ທັງໝົດ"),
        "ALL",
        SovereignNavy,
        Icons.Filled.ListAlt
    ),
    AUTH(
        BiText("User Auth", "ການເຂົ້າລະບົບ"),
        "AUTH",
        SapphireInfo,
        Icons.Filled.VerifiedUser
    ),
    SYNC(
        BiText("Data Sync", "ຊິງຄ໌ & ສຳຮອງ"),
        "SYNC",
        EmeraldOperational,
        Icons.Filled.CloudSync
    ),
    ADMIN(
        BiText("Admin Ops", "ການບໍລິຫານ"),
        "ADMIN",
        SovereignGold,
        Icons.Filled.AdminPanelSettings
    )
}

internal fun classifyAuditEntry(entry: CloudAuditLogEntry): AuditEventCategory {
    val act = entry.action.uppercase(Locale.US)
    return when {
        act.contains("AUTH") || act.contains("SIGN") || act.contains("LOGIN") ||
            act.contains("LOGOUT") || act.contains("MFA") || act.contains("SESSION") ->
            AuditEventCategory.AUTH
        act.contains("SYNC") || act.contains("BACKUP") || act.contains("FIRESTORE_NETWORK") ||
            act.contains("RETENTION") || act.contains("SNAPSHOT") || act.contains("CHECKSUM") ->
            AuditEventCategory.SYNC
        else -> AuditEventCategory.ADMIN
    }
}

/**
 * Centralized Cloud Audit Log Viewer backed directly by the real-time append-only immutable
 * Cloud Firestore collection `/users/{uid}/auditLogs` (WORM: allow update, delete: if false).
 */
@Composable
fun CloudAuditLogViewerScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    BackHandler { vm.navigateBack() }

    val lang = state.language
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AuditEventCategory.ALL) }
    var newestFirst by remember { mutableStateOf(true) }
    var expandedLogId by remember { mutableStateOf<String?>(null) }
    var showAttestDialog by remember { mutableStateOf(false) }

    // PDF / CSV Compliance Report Export State
    var showExportDialog by remember { mutableStateOf(false) }
    var selectedExportFormat by remember { mutableStateOf(AuditExportFormat.PDF) }
    var selectedExportScope by remember { mutableStateOf(AuditExportScope.COMBINED_COMPLIANCE) }
    var isExportingReport by remember { mutableStateOf(false) }
    var lastExportResult by remember { mutableStateOf<AuditReportExportResult?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy • HH:mm:ss", Locale.US) }
    val rawCloudLogs = state.cloudAuditLogs

    val authCount = remember(rawCloudLogs) {
        rawCloudLogs.count { classifyAuditEntry(it) == AuditEventCategory.AUTH }
    }
    val syncCount = remember(rawCloudLogs) {
        rawCloudLogs.count { classifyAuditEntry(it) == AuditEventCategory.SYNC }
    }
    val adminCount = remember(rawCloudLogs) {
        rawCloudLogs.count { classifyAuditEntry(it) == AuditEventCategory.ADMIN }
    }

    val filteredLogs = remember(rawCloudLogs, searchQuery, selectedCategory, newestFirst) {
        val q = searchQuery.trim()
        val matched = rawCloudLogs.filter { entry ->
            val catMatch = selectedCategory == AuditEventCategory.ALL || classifyAuditEntry(entry) == selectedCategory
            val queryMatch = q.isBlank() ||
                entry.action.contains(q, ignoreCase = true) ||
                entry.actor.contains(q, ignoreCase = true) ||
                entry.target.contains(q, ignoreCase = true) ||
                entry.role.contains(q, ignoreCase = true) ||
                entry.scopeCheck.contains(q, ignoreCase = true) ||
                entry.id.contains(q, ignoreCase = true)
            catMatch && queryMatch
        }
        if (newestFirst) matched else matched.reversed()
    }

    fun buildExportPayload(): AuditSyncReportPayload {
        val filterDesc = buildString {
            append(selectedCategory.badge)
            if (searchQuery.isNotBlank()) append(" • q=\"${searchQuery.trim().take(24)}\"")
        }
        return AuditSyncReportPayload(
            auditLogs = filteredLogs,
            syncedModulesMap = state.syncedModulesMap,
            pendingModuleKeys = state.pendingWriteModuleKeys,
            cachedModuleKeys = state.cachedModuleKeys,
            blueprintSyncedCount = state.blueprintCloudMap.size,
            backupPolicy = state.backupRetentionPolicy,
            backupSnapshots = state.cloudBackups,
            accountEmail = state.signedInEmail ?: "executive@lhse.la",
            actorName = state.signedInName ?: state.currentRole.title.en,
            activeRole = state.currentRole.name,
            isCloudOnline = state.isCloudOnline,
            lastSyncTimeLabel = state.lastCloudSyncTimeLabel,
            filterSummary = filterDesc
        )
    }

    fun handleSaveToUri(targetUri: android.net.Uri?, format: AuditExportFormat) {
        if (targetUri == null) return
        val scopeChoice = selectedExportScope
        val payload = buildExportPayload()
        isExportingReport = true
        coroutineScope.launch {
            val result = withContext(Dispatchers.IO) {
                AuditSyncReportExporter.exportToUri(
                    context = context,
                    uri = targetUri,
                    format = format,
                    scope = scopeChoice,
                    payload = payload,
                    lang = lang
                )
            }
            isExportingReport = false
            lastExportResult = result
            showExportDialog = false
            if (result.success) {
                vm.recordAuditTrailExportEvent(
                    eventCount = result.recordCount,
                    filterLabel = selectedCategory.badge,
                    sha256Short = result.sha256Short,
                    formatLabel = format.name,
                    scopeLabel = scopeChoice.code
                )
            }
        }
    }

    val pdfSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        handleSaveToUri(uri, AuditExportFormat.PDF)
    }

    val csvSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        handleSaveToUri(uri, AuditExportFormat.CSV)
    }

    fun handleShareFile(format: AuditExportFormat, scopeChoice: AuditExportScope) {
        val payload = buildExportPayload()
        isExportingReport = true
        coroutineScope.launch {
            val result = withContext(Dispatchers.IO) {
                AuditSyncReportExporter.exportToShareFile(
                    context = context,
                    format = format,
                    scope = scopeChoice,
                    payload = payload,
                    lang = lang
                )
            }
            isExportingReport = false
            lastExportResult = result
            showExportDialog = false
            if (result.success && result.shareUri != null) {
                vm.recordAuditTrailExportEvent(
                    eventCount = result.recordCount,
                    filterLabel = selectedCategory.badge,
                    sha256Short = result.sha256Short,
                    formatLabel = format.name,
                    scopeLabel = scopeChoice.code
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = format.mimeType
                    putExtra(Intent.EXTRA_STREAM, result.shareUri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "LHSE ${format.name} Report (${scopeChoice.code}) #${result.sha256Short}"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        BiText("Share LHSE Compliance Report", "ແຊຣ໌ລາຍງານກວດສອບ LHSE").get(lang)
                    )
                )
            }
        }
    }

    if (showAttestDialog) {
        AdminAuditAttestationDialog(
            lang = lang,
            isSaving = state.isAppendingAuditLog,
            onDismiss = { showAttestDialog = false },
            onSubmit = { actionCode, target, scopeNote ->
                vm.logAdminComplianceEvent(actionCode, target, scopeNote)
                showAttestDialog = false
            }
        )
    }

    if (showExportDialog) {
        AuditReportExportDialog(
            lang = lang,
            selectedFormat = selectedExportFormat,
            selectedScope = selectedExportScope,
            filteredAuditCount = filteredLogs.size,
            syncedModulesCount = state.syncedModulesMap.size,
            backupSnapshotCount = state.cloudBackups.size,
            isExporting = isExportingReport,
            onFormatSelected = { selectedExportFormat = it },
            onScopeSelected = { selectedExportScope = it },
            onSaveToDevice = {
                val suggested = AuditSyncReportExporter.suggestedFileName(
                    selectedExportFormat,
                    selectedExportScope
                )
                when (selectedExportFormat) {
                    AuditExportFormat.PDF -> pdfSaverLauncher.launch(suggested)
                    AuditExportFormat.CSV -> csvSaverLauncher.launch(suggested)
                }
            },
            onShareFile = {
                handleShareFile(selectedExportFormat, selectedExportScope)
            },
            onDismiss = { if (!isExportingReport) showExportDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cloud_audit_log_viewer_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sovereign Navy & Gold WORM Compliance Hero Header
            item(key = "audit_hero") {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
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
                                Surface(
                                    shape = CircleShape,
                                    color = SovereignGold.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.65f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Policy,
                                            contentDescription = null,
                                            tint = SovereignGoldBright,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = BiText(
                                            "Centralized Cloud Audit Log",
                                            "ບັນທຶກກວດສອບ Cloud ລວມສູນ"
                                        ).get(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = BiText(
                                            "Firestore WORM Stream • Append-Only Immutable",
                                            "ຖານຂໍ້ມູນ Firestore WORM • ບັນທຶກຖາວອນຫ້າມແກ້ໄຂ"
                                        ).get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontFamily = MonoFontFamily
                                    )
                                }
                            }
                            StatusBadge(
                                text = if (state.isCloudOnline) "WORM LIVE" else "CACHED",
                                toneColor = if (state.isCloudOnline) EmeraldOperational else AmberWarning
                            )
                        }

                        // 4-Column Live Telemetry KPI Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AuditKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "${rawCloudLogs.size}",
                                label = BiText("Total", "ທັງໝົດ").get(lang),
                                accent = Color.White
                            )
                            AuditKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "$authCount",
                                label = BiText("Auth", "ເຂົ້າລະບົບ").get(lang),
                                accent = SapphireInfo
                            )
                            AuditKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "$syncCount",
                                label = BiText("Sync", "ຊິງຄ໌").get(lang),
                                accent = EmeraldOperational
                            )
                            AuditKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "$adminCount",
                                label = BiText("Admin", "ບໍລິຫານ").get(lang),
                                accent = SovereignGoldBright
                            )
                        }

                        // Forensic Compliance Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showAttestDialog = true },
                                enabled = state.cloudSyncConnected && !state.isAppendingAuditLog,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SovereignGold,
                                    contentColor = SovereignNavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("audit_log_attest_btn")
                            ) {
                                Icon(Icons.Filled.AddModerator, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = BiText("Log Admin Check", "ບັນທຶກກວດສອບ").get(lang),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = { showExportDialog = true },
                                enabled = !isExportingReport && (
                                    filteredLogs.isNotEmpty() ||
                                        state.syncedModulesMap.isNotEmpty() ||
                                        state.cloudBackups.isNotEmpty()
                                    ),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("audit_log_export_btn")
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = BiText("Export PDF / CSV", "ສົ່ງອອກ PDF / CSV").get(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 1B. Export Result Verification Banner (PDF / CSV)
            lastExportResult?.let { exportRes ->
                item(key = "audit_export_result_banner") {
                    AuditExportResultBanner(
                        result = exportRes,
                        lang = lang,
                        onDismiss = { lastExportResult = null }
                    )
                }
            }

            // 2. Search Bar & Sort Toggle
            item(key = "audit_search_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                BiText(
                                    "Search action, actor, role, target, or doc ID...",
                                    "ຄົ້ນຫາເຫດການ, ຜູ້ໃຊ້, ບົດບາດ ຫຼື ລະຫັດເອກະສານ..."
                                ).get(lang)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audit_log_search_input")
                    )

                    // Category Filter Chips + Sort Order Chip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuditEventCategory.entries.forEach { cat ->
                            val count = when (cat) {
                                AuditEventCategory.ALL -> rawCloudLogs.size
                                AuditEventCategory.AUTH -> authCount
                                AuditEventCategory.SYNC -> syncCount
                                AuditEventCategory.ADMIN -> adminCount
                            }
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                leadingIcon = {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "${cat.label.get(lang)} ($count)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SovereignNavy,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = SovereignGoldBright
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("audit_filter_${cat.name.lowercase()}")
                            )
                        }

                        FilterChip(
                            selected = !newestFirst,
                            onClick = { newestFirst = !newestFirst },
                            leadingIcon = {
                                Icon(Icons.Filled.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    text = if (newestFirst) {
                                        BiText("Newest", "ໃໝ່ສຸດ").get(lang)
                                    } else {
                                        BiText("Oldest", "ເກົ່າສຸດ").get(lang)
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("audit_sort_toggle")
                        )
                    }
                }
            }

            // 3. Audit Stream List or Empty State
            if (filteredLogs.isEmpty()) {
                item(key = "audit_empty_state") {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = BiText(
                                    "No matching cloud audit events",
                                    "ບໍ່ພົບບັນທຶກກວດສອບ Cloud ທີ່ກົງກັນ"
                                ).get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = BiText(
                                    "All Google authentications, 19-module syncs, backups, and admin actions appear here in real time.",
                                    "ການເຂົ້າລະບົບ Google, ການຊິງຄ໌ 19 ໂມດູນ, ການສຳຮອງຂໍ້ມູນ ແລະ ຄຳສັ່ງບໍລິຫານຈະສະແດງທີ່ນີ້ແບບ Real-Time"
                                ).get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredLogs, key = { it.id.ifBlank { "${it.action}_${it.createdAt?.seconds}" } }) { entry ->
                    CloudAuditEntryCard(
                        entry = entry,
                        lang = lang,
                        dateFormatter = dateFormatter,
                        isExpanded = expandedLogId == entry.id,
                        onToggleExpand = {
                            expandedLogId = if (expandedLogId == entry.id) null else entry.id
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun AuditKpiBox(
    modifier: Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CloudAuditEntryCard(
    entry: CloudAuditLogEntry,
    lang: AppLanguage,
    dateFormatter: SimpleDateFormat,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val category = classifyAuditEntry(entry)
    val isHighSensitivity = entry.action.contains("LEGAL_HOLD", true) ||
        entry.action.contains("DELETE", true) ||
        entry.action.contains("OFFLINE", true) ||
        entry.action.contains("SIGN_OUT", true)
    val accent = if (isHighSensitivity) CrimsonAlert else category.accent
    val tsLabel = entry.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Pending Server Timestamp..."

    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (isExpanded) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("cloud_audit_row_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = entry.action,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = MonoFontFamily
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                StatusBadge(
                    text = category.badge,
                    toneColor = accent
                )
            }

            Text(
                text = entry.target,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entry.actor} • ${entry.role}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse details" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ForensicDetailLine(
                            label = BiText("Scope Verification", "ການກວດສອບສິດທິ").get(lang),
                            value = entry.scopeCheck
                        )
                        ForensicDetailLine(
                            label = BiText("Firestore Path", "ເສັ້ນທາງ Firestore").get(lang),
                            value = "/users/${entry.userId.take(10)}.../auditLogs/${entry.id}"
                        )
                        ForensicDetailLine(
                            label = BiText("WORM Protection", "ສະຖານະ WORM").get(lang),
                            value = "IMMUTABLE (allow update, delete: if false)"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForensicDetailLine(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = MonoFontFamily
        )
    }
}

@Composable
private fun AdminAuditAttestationDialog(
    lang: AppLanguage,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val presetCodes = listOf(
        "ADMIN_COMPLIANCE_ATTESTATION",
        "RBAC_PERMISSION_REVIEW",
        "SECURITY_POSTURE_VERIFIED"
    )
    var selectedAction by remember { mutableStateOf(presetCodes.first()) }
    var targetInput by remember { mutableStateOf("LHSE 19-Module Enterprise Governance Review") }
    var scopeInput by remember { mutableStateOf("Manual Admin Sign-Off • Zero-Trust WORM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                BiText(
                    "Append Immutable Audit Event",
                    "ບັນທຶກເຫດການກວດສອບຖາວອນ (WORM)"
                ).get(lang),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = BiText(
                        "Writes an append-only compliance record to Cloud Firestore that cannot be edited or deleted.",
                        "ບັນທຶກຂໍ້ມູນລົງ Cloud Firestore ແບບຖາວອນ ບໍ່ສາມາດແກ້ໄຂ ຫຼື ລຶບໄດ້"
                    ).get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetCodes.forEach { code ->
                        FilterChip(
                            selected = selectedAction == code,
                            onClick = { selectedAction = code },
                            label = { Text(code.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it.take(160) },
                    label = { Text(BiText("Target / Audit Subject", "ເປົ້າໝາຍການກວດສອບ").get(lang)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attest_target_input")
                )
                OutlinedTextField(
                    value = scopeInput,
                    onValueChange = { scopeInput = it.take(240) },
                    label = { Text(BiText("Compliance Scope Note", "ບັນທຶກຂອບເຂດການກວດສອບ").get(lang)) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attest_scope_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedAction, targetInput, scopeInput) },
                enabled = !isSaving && targetInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("attest_submit_btn")
            ) {
                Text(BiText("Record to Firestore", "ບັນທຶກຂຶ້ນ Firestore").get(lang))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(BiText("Cancel", "ຍົກເລີກ").get(lang))
            }
        }
    )
}

@Composable
private fun AuditExportResultBanner(
    result: AuditReportExportResult,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val accent = if (result.success) EmeraldOperational else CrimsonAlert
    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_export_result_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (result.success) Icons.Filled.CheckCircle else Icons.Filled.Error,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (result.success) {
                        val dest = if (result.savedToUserStorage) {
                            BiText("Saved to Device", "ບັນທຶກລົງເຄື່ອງແລ້ວ").get(lang)
                        } else {
                            BiText("Ready to Share", "ພ້ອມແຊຣ໌ໄຟລ໌").get(lang)
                        }
                        "${result.format.name} • $dest"
                    } else {
                        BiText("Export Failed", "ການສົ່ງອອກບໍ່ສຳເລັດ").get(lang)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (result.success) {
                        "${result.fileName} • ${result.sizeKb} KB" +
                            (if (result.format == AuditExportFormat.PDF) " • ${result.pageCount}p" else "") +
                            " • SHA:#${result.sha256Short}"
                    } else {
                        result.errorMessage ?: "Unknown export error"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = MonoFontFamily,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("audit_export_banner_dismiss")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss export status",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AuditReportExportDialog(
    lang: AppLanguage,
    selectedFormat: AuditExportFormat,
    selectedScope: AuditExportScope,
    filteredAuditCount: Int,
    syncedModulesCount: Int,
    backupSnapshotCount: Int,
    isExporting: Boolean,
    onFormatSelected: (AuditExportFormat) -> Unit,
    onScopeSelected: (AuditExportScope) -> Unit,
    onSaveToDevice: () -> Unit,
    onShareFile: () -> Unit,
    onDismiss: () -> Unit
) {
    val filePreview = remember(selectedFormat, selectedScope) {
        AuditSyncReportExporter.suggestedFileName(selectedFormat, selectedScope)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (selectedFormat == AuditExportFormat.PDF) Icons.Filled.PictureAsPdf else Icons.Filled.TableChart,
                    contentDescription = null,
                    tint = SovereignNavy
                )
                Text(
                    text = BiText(
                        "Export Audit & Sync Report",
                        "ສົ່ງອອກລາຍງານ Audit & ຊິງຄ໌"
                    ).get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Step 1: Format Selector (PDF vs CSV)
                Text(
                    text = BiText("1. Report Format", "1. ຮູບແບບໄຟລ໌ລາຍງານ").get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuditExportFormat.entries.forEach { format ->
                        val isSelected = selectedFormat == format
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFormatSelected(format) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (format == AuditExportFormat.PDF) Icons.Filled.PictureAsPdf else Icons.Filled.TableChart,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = format.label.get(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SovereignNavy,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = SovereignGoldBright
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_format_${format.name.lowercase()}")
                        )
                    }
                }

                // Step 2: Report Scope Selector
                Text(
                    text = BiText("2. Included Sections", "2. ຂໍ້ມູນທີ່ຕ້ອງການສົ່ງອອກ").get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                AuditExportScope.entries.forEach { scopeItem ->
                    val isSelected = selectedScope == scopeItem
                    val countTag = when (scopeItem) {
                        AuditExportScope.COMBINED_COMPLIANCE ->
                            "$filteredAuditCount logs • $syncedModulesCount/19 mod • $backupSnapshotCount bkp"
                        AuditExportScope.AUDIT_LOGS_ONLY ->
                            "$filteredAuditCount audit events"
                        AuditExportScope.SYNC_HISTORY_ONLY ->
                            "${EnterpriseModuleKey.entries.size} modules • $backupSnapshotCount backups"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SovereignNavy.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) SovereignNavy else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isExporting) { onScopeSelected(scopeItem) }
                            .testTag("export_scope_${scopeItem.code.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onScopeSelected(scopeItem) }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = scopeItem.label.get(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = scopeItem.description.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = countTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignNavy,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Filename & Verification Preview
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = BiText("Output Filename Preview", "ຊື່ໄຟລ໌ທີ່ຈະສ້າງ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = filePreview,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isExporting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                        Text(
                            text = BiText(
                                "Generating signed ${selectedFormat.name} report...",
                                "ກຳລັງສ້າງໄຟລ໌ລາຍງານ ${selectedFormat.name}..."
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onShareFile,
                    enabled = !isExporting,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("export_share_file_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(BiText("Share", "ແຊຣ໌").get(lang))
                }
                Button(
                    onClick = onSaveToDevice,
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("export_save_device_btn")
                ) {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(BiText("Save File", "ບັນທຶກໄຟລ໌").get(lang))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isExporting,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(BiText("Cancel", "ຍົກເລີກ").get(lang))
            }
        }
    )
}
