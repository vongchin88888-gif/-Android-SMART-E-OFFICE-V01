package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudBlueprintDeliverable
import com.example.data.EnterpriseModuleKey
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.BlueprintDeliverable
import com.example.model.DeliverableId
import com.example.model.WireframeRoute
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Interactive Cloud Firestore Sync Center Bottom Sheet displaying real-time synchronization
 * status for all 19 Enterprise Modules (M01-M19) and all 18 Phase 0 Blueprint Deliverables (A-R).
 */
@Composable
fun CloudSyncCenterSheetContent(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    onDismiss: () -> Unit
) {
    val lang = state.language
    var selectedTab by remember(state.cloudSyncSheetInitialTab) {
        mutableIntStateOf(state.cloudSyncSheetInitialTab.coerceIn(0, 3))
    }
    val syncedModulesCount = state.syncedModulesMap.size
    val syncedBlueprintsCount = state.blueprintCloudMap.size
    val pendingWritesCount = state.pendingWritesCount
    val formatter = remember { SimpleDateFormat("dd MMM HH:mm:ss", Locale.US) }
    val connectionBadgeLabel = when {
        !state.isDeviceOnline -> BiText("OFFLINE (DEVICE)", "ອອບໄລນ໌ (ອຸປະກອນ)").get(lang)
        !state.isFirestoreNetworkEnabled -> BiText("OFFLINE (PAUSED)", "ອອບໄລນ໌ (ຢຸດ)").get(lang)
        state.isServingFromCache -> BiText("CACHED", "ແຄຊ໌").get(lang)
        pendingWritesCount > 0 -> BiText("SYNCING ($pendingWritesCount)", "ກຳລັງຊິງຄ໌ ($pendingWritesCount)").get(lang)
        else -> BiText("ONLINE", "ອອນໄລນ໌").get(lang)
    }
    val connectionBadgeTone = when {
        !state.isDeviceOnline || !state.isFirestoreNetworkEnabled -> CrimsonAlert
        state.isServingFromCache || pendingWritesCount > 0 || state.cloudErrorMessage != null -> AmberWarning
        else -> EmeraldOperational
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(
                                imageVector = if (state.isCloudOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = connectionBadgeTone
                            )
                            Column {
                                Text(
                                    text = BiText(
                                        "Firebase Cloud Sync Center",
                                        "ສູນຊິງຄ໌ຂໍ້ມູນ Firebase Firestore"
                                    ).get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = BiText(
                                        "Last sync: ${state.lastCloudSyncTimeLabel}",
                                        "ຊິງຄ໌ຫຼ້າສຸດ: ${state.lastCloudSyncTimeLabel}"
                                    ).get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontFamily = MonoFontFamily
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(
                            text = connectionBadgeLabel,
                            toneColor = connectionBadgeTone
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CloudMetricPill(
                            modifier = Modifier.weight(1f),
                            value = "$syncedModulesCount / 19",
                            label = BiText("Modules", "ໂມດູນ").get(lang),
                            accent = EmeraldOperational
                        )
                        CloudMetricPill(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_pending_writes_pill"),
                            value = "$pendingWritesCount",
                            label = BiText("Pending", "ລໍຖ້າສົ່ງ").get(lang),
                            accent = if (pendingWritesCount > 0) AmberWarning else EmeraldOperational
                        )
                        CloudMetricPill(
                            modifier = Modifier.weight(1f),
                            value = "$syncedBlueprintsCount / 18",
                            label = BiText("Phase 0 A–R", "ແຜນ A–R").get(lang),
                            accent = SovereignGoldBright
                        )
                    }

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
                            .testTag("cloud_sync_all_now_btn")
                    ) {
                        if (state.isManualSyncingAll) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SovereignNavyDeep
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = BiText("Synchronizing 19 Modules & A–R...", "ກຳລັງຊິງຄ໌ 19 ໂມດູນ & A–R...").get(lang),
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = BiText("Sync All 19 Modules & Blueprint A–R Now", "ຊິງຄ໌ທັງ 19 ໂມດູນ & ແຜນ A–R ດຽວນີ້").get(lang),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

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
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sheet_toggle_firestore_network_btn")
                    ) {
                        Icon(
                            imageVector = if (state.isFirestoreNetworkEnabled) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isFirestoreNetworkEnabled) {
                                BiText("Pause Cloud Network (Test Offline Queue)", "ຢຸດເຄືອຂ່າຍ Cloud (ທົດສອບອອບໄລນ໌)").get(lang)
                            } else {
                                BiText("Reconnect Firestore Network & Flush Queue", "ເຊື່ອມຕໍ່ Firestore ຄືນ & ສົ່ງຄິວ").get(lang)
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    TextButton(
                        onClick = {
                            onDismiss()
                            vm.navigateTo(WireframeRoute.CLOUD_AUDIT_LOGS)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = SovereignGoldBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sheet_open_cloud_audit_log_btn")
                    ) {
                        Icon(Icons.Filled.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText(
                                "Open Centralized Cloud Audit Log (${state.cloudAuditLogs.size})",
                                "ເປີດບັນທຶກກວດສອບ Cloud ລວມສູນ (${state.cloudAuditLogs.size})"
                            ).get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 4),
                    modifier = Modifier.testTag("cloud_sync_tab_modules")
                ) {
                    Text(
                        text = BiText("19 Mod", "19 ໂມດູນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 4),
                    modifier = Modifier.testTag("cloud_sync_tab_blueprints")
                ) {
                    Text(
                        text = BiText("A–R", "A–R").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SegmentedButton(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 4),
                    modifier = Modifier.testTag("cloud_sync_tab_backup_retention")
                ) {
                    Text(
                        text = BiText("Backup", "ສຳຮອງ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SegmentedButton(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    shape = SegmentedButtonDefaults.itemShape(3, 4),
                    modifier = Modifier.testTag("cloud_sync_tab_cloudflare_edge")
                ) {
                    Text(
                        text = BiText("Edge CF", "Edge CF").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (selectedTab == 0) {
            items(EnterpriseModuleKey.entries, key = { it.name }) { moduleKey ->
                val cloudMod = state.syncedModulesMap[moduleKey]
                val isSyncing = moduleKey in state.syncingModuleKeys
                val isPending = moduleKey in state.pendingWriteModuleKeys
                val isCached = moduleKey in state.cachedModuleKeys
                val tsLabel = cloudMod?.updatedAt?.toDate()?.let { formatter.format(it) } ?: "Pending..."

                val (badgeLabel, badgeColor) = when {
                    isSyncing -> "SYNCING" to AmberWarning
                    isPending -> "PENDING" to AmberWarning
                    isCached && (!state.isDeviceOnline || !state.isFirestoreNetworkEnabled) -> "OFFLINE" to CrimsonAlert
                    isCached -> "CACHED" to SapphireInfo
                    cloudMod != null -> "SYNCED" to EmeraldOperational
                    else -> "QUEUED" to AmberWarning
                }

                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(
                        1.dp,
                        if (isPending || isSyncing) AmberWarning.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            vm.navigateTo(routeForModuleKey(moduleKey))
                        }
                        .testTag("cloud_module_row_${moduleKey.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "M${moduleKey.moduleNumber.toString().padStart(2, '0')} • ${moduleKey.title(lang)}",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (cloudMod != null) {
                                    "${cloudMod.recordCount} records • rev v${cloudMod.revision} • $tsLabel"
                                } else {
                                    BiText("Seeding initial module snapshot...", "ກຳລັງສ້າງຂໍ້ມູນເລີ່ມຕົ້ນ...").get(lang)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = MonoFontFamily
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        StatusBadge(
                            text = badgeLabel,
                            toneColor = badgeColor
                        )
                        IconButton(
                            onClick = { vm.syncSingleModuleNow(moduleKey) },
                            enabled = !isSyncing && state.cloudSyncConnected,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sync_module_btn_${moduleKey.name.lowercase()}")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = AmberWarning
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Sync M${moduleKey.moduleNumber.toString().padStart(2, '0')}",
                                    tint = SovereignNavy
                                )
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 1) {
            items(DeliverableId.entries, key = { it.code }) { deliv ->
                val cloudDoc = state.blueprintCloudMap[deliv.code]
                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            vm.selectDeliverable(deliv)
                        }
                        .testTag("cloud_blueprint_row_${deliv.code.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (cloudDoc?.bookmarked == true) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = "Bookmarked",
                                        tint = SovereignGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${deliv.code}. ${deliv.title.get(lang)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (cloudDoc != null) {
                                    "PDF exports: ${cloudDoc.exportCount}" +
                                        (cloudDoc.lastExportSha256?.let { " • #$it" } ?: "")
                                } else {
                                    BiText("Seeding deliverable metadata...", "ກຳລັງຊິງຄ໌ຂໍ້ມູນເອກະສານ...").get(lang)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = MonoFontFamily
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val status = cloudDoc?.reviewStatus ?: "Draft"
                        StatusBadge(
                            text = status.uppercase(),
                            toneColor = when (status) {
                                "Approved" -> EmeraldOperational
                                "Exported" -> SapphireInfo
                                "In Review" -> AmberWarning
                                else -> SovereignNavy
                            }
                        )
                    }
                }
            }
        } else if (selectedTab == 2) {
            backupAndRetentionItems(
                state = state,
                vm = vm,
                formatter = formatter
            )
        } else {
            item(key = "cloudflare_edge_gateway_section") {
                CloudflareEdgeGatewaySection(
                    state = state,
                    vm = vm
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CloudMetricPill(
    modifier: Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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

/**
 * Interactive Cloud Governance Card embedded inside Phase 0 Blueprint Doc Reader.
 * Persists bookmark, review workflow status, architecture sign-off notes, and PDF export audit
 * directly to `/users/{uid}/blueprints/{code}` in Cloud Firestore.
 */
@Composable
fun BlueprintCloudGovernanceCard(
    doc: BlueprintDeliverable,
    cloudDoc: CloudBlueprintDeliverable?,
    lang: AppLanguage,
    onToggleBookmark: () -> Unit,
    onUpdateReviewStatus: (String) -> Unit,
    onSaveSignOffNotes: (String) -> Unit
) {
    val currentStatus = cloudDoc?.reviewStatus ?: "Draft"
    val isBookmarked = cloudDoc?.bookmarked ?: false
    var notesInput by remember(doc.id.code, cloudDoc?.signOffNotes) {
        mutableStateOf(cloudDoc?.signOffNotes ?: "")
    }
    val statuses = listOf("Draft", "In Review", "Approved", "Exported")

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blueprint_cloud_governance_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudSync,
                        contentDescription = null,
                        tint = EmeraldOperational,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = BiText(
                            "Cloud Architecture Governance",
                            "ການກຳກັບດູແລເອກະສານເທິງ Cloud"
                        ).get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("blueprint_bookmark_toggle_${doc.id.code.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Deliverable",
                        tint = if (isBookmarked) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { st ->
                    val selected = st == currentStatus
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateReviewStatus(st) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("blueprint_status_${st.lowercase().replace(" ", "_")}"),
                        label = { Text(st, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SovereignNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it.take(1000) },
                label = {
                    Text(
                        BiText(
                            "Architecture Sign-Off Notes (Synced to Firestore)",
                            "ບັນທຶກການຮັບຮອງສະຖາປັດຕະຍະກຳ (ຊິງຄ໌ກັບ Firestore)"
                        ).get(lang)
                    )
                },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blueprint_signoff_notes_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PDF Exports: ${cloudDoc?.exportCount ?: 0}" +
                        (cloudDoc?.lastExportSha256?.let { " • SHA #$it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = MonoFontFamily
                )
                FilledTonalButton(
                    onClick = { onSaveSignOffNotes(notesInput) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("blueprint_save_notes_btn")
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Save to Cloud", "ບັນທຶກຂຶ້ນ Cloud").get(lang))
                }
            }
        }
    }
}

private fun routeForModuleKey(key: EnterpriseModuleKey): WireframeRoute = when (key) {
    EnterpriseModuleKey.M01_EXEC_GOV -> WireframeRoute.EXECUTIVE_GOVERNANCE
    EnterpriseModuleKey.M02_PPM_ORG -> WireframeRoute.PROJECT_PORTFOLIO
    EnterpriseModuleKey.M03_FIN_MGMT -> WireframeRoute.FINANCIAL_MANAGEMENT
    EnterpriseModuleKey.M04_ATTENDANCE -> WireframeRoute.ATTENDANCE
    EnterpriseModuleKey.M05_LEAVE_HR -> WireframeRoute.LEAVE_HR
    EnterpriseModuleKey.M06_PAYROLL -> WireframeRoute.PAYROLL
    EnterpriseModuleKey.M07_EOFFICE -> WireframeRoute.EOFFICE_REGISTRY
    EnterpriseModuleKey.M08_WORKFLOW -> WireframeRoute.APPROVAL_INBOX
    EnterpriseModuleKey.M09_BUDGET_HSE -> WireframeRoute.BUDGET
    EnterpriseModuleKey.M10_PROC_ESG -> WireframeRoute.PROCUREMENT
    EnterpriseModuleKey.M11_FLEET -> WireframeRoute.FLEET
    EnterpriseModuleKey.M12_MEETINGS_LEGAL -> WireframeRoute.MEETING_ROOMS
    EnterpriseModuleKey.M13_ASSETS_ERM -> WireframeRoute.ASSETS
    EnterpriseModuleKey.M14_TASKS_CYBER -> WireframeRoute.TASKS_PROJECTS
    EnterpriseModuleKey.M15_HR_NOTIF -> WireframeRoute.HR_PAYROLL_HUB
    EnterpriseModuleKey.M16_SUPPLY_CHAIN -> WireframeRoute.SUPPLY_CHAIN_LOGISTICS
    EnterpriseModuleKey.M17_ASSET_INTEL -> WireframeRoute.ASSET_INTELLIGENCE
    EnterpriseModuleKey.M18_FLEET_AI -> WireframeRoute.FLEET_AI_DISPATCH
    EnterpriseModuleKey.M19_SMART_IOT -> WireframeRoute.SMART_BUILDING_IOT
}
