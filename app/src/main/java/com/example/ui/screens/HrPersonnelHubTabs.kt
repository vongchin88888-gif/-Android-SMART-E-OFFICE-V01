package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

enum class HrPersonnelTab(
    val label: BiText,
    val icon: ImageVector,
    val tag: String
) {
    DIRECTORY(BiText("Directory", "ບັນຊີ"), Icons.Filled.Groups, "hr_tab_directory"),
    BIOMETRIC(BiText("Biometric", "ສະແກນນິ້ວ"), Icons.Filled.Fingerprint, "hr_tab_biometric"),
    LEAVES(BiText("Leaves", "ລາພັກ"), Icons.Filled.EventNote, "hr_tab_leaves"),
    SHIFTS(BiText("Shifts", "ຕາຕະລາງກະ"), Icons.Filled.Schedule, "hr_tab_shifts")
}

private data class ShiftPresetOption(
    val name: String,
    val window: String
)

private val lhseShiftPresets = listOf(
    ShiftPresetOption("Standard Office", "08:00 – 17:00"),
    ShiftPresetOption("Early Operations", "07:30 – 16:30"),
    ShiftPresetOption("IT Standby", "08:00 – 17:00 + On-Call"),
    ShiftPresetOption("Executive Fleet", "07:00 – 18:00")
)

@Composable
fun HrPersonnelTabBar(
    activeTab: HrPersonnelTab,
    pendingLeavesCount: Int,
    lang: AppLanguage,
    onSelectTab: (HrPersonnelTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HrPersonnelTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val containerColor = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                val borderColor = if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant

                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(50),
                    color = containerColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tab.tag)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label.get(lang),
                            tint = if (selected) SovereignGoldBright else contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tab.label.get(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (tab == HrPersonnelTab.LEAVES && pendingLeavesCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) SovereignGoldBright else AmberWarning),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$pendingLeavesCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignNavyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HrPersonnelCommandHeaderCard(
    state: SmartOfficeUiState,
    onImportExcel: () -> Unit,
    onSyncK50: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val pendingLeaves = state.leaveRequests.count { it.status == "Pending" }
    val activeShifts = state.staffShifts.count { it.status == "Active" }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ໂມດູນ 03 • ບຸກຄະລາກອນ, ການມາວຽກ ແລະ ກະການເຮັດວຽກ"
                        else
                            "MODULE 03 • HR, ATTENDANCE & PERSONNEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ສູນບໍລິຫານພະນັກງານ LHSE"
                        else
                            "LHSE Personnel & Workforce Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = "DEMO DATA",
                    toneColor = SovereignGoldBright
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HrHeaderMetricTile(
                    label = if (lang == AppLanguage.LO) "ພະນັກງານ" else "Roster",
                    value = "${state.employees.size}",
                    accent = EmeraldOperational,
                    modifier = Modifier.weight(1f)
                )
                HrHeaderMetricTile(
                    label = if (lang == AppLanguage.LO) "ສະແກນນິ້ວ" else "Bio Logs",
                    value = "${state.attendanceRecords.size}",
                    accent = SapphireInfo,
                    modifier = Modifier.weight(1f)
                )
                HrHeaderMetricTile(
                    label = if (lang == AppLanguage.LO) "ລໍຖ້າລາພັກ" else "Pending",
                    value = "$pendingLeaves",
                    accent = AmberWarning,
                    modifier = Modifier.weight(1f)
                )
                HrHeaderMetricTile(
                    label = if (lang == AppLanguage.LO) "ກະເຮັດວຽກ" else "Shifts",
                    value = "$activeShifts",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onImportExcel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hr_hub_import_excel_btn")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = "Import Excel Roster", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ນຳເຂົ້າ Excel" else "Import Excel",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSyncK50,
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hr_hub_sync_k50_btn")
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = "Sync ZKTeco K50", tint = SovereignGoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊິງຄ໌ K50" else "Sync K50",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HrHeaderMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontFamily = MonoFontFamily
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =============================================================================
// TAB 2: BIOMETRIC CHECK-IN LOG (ZKTECO K50 + GPS 50M)
// =============================================================================
@Composable
fun BiometricCheckInLogPane(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var sourceFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }

    val filteredRecords = remember(state.attendanceRecords, sourceFilter, statusFilter) {
        state.attendanceRecords.filter { rec ->
            val matchSource = when (sourceFilter) {
                "ZKTeco K50" -> rec.source.contains("ZKTeco", ignoreCase = true)
                "GPS Mobile/Web" -> rec.source.contains("GPS", ignoreCase = true)
                else -> true
            }
            val matchStatus = statusFilter == "All" || rec.status.equals(statusFilter, ignoreCase = true)
            matchSource && matchStatus
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        item {
            HrPersonnelCommandHeaderCard(
                state = state,
                onImportExcel = { vm.triggerExcelImportWizard() },
                onSyncK50 = { vm.triggerZktecoSyncDemo() }
            )
        }

        // ZKTeco K50 Adapter Discovery Card (Preserves pending firmware/port/protocol status)
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Sensors, contentDescription = "ZKTeco K50 Adapter", tint = SapphireInfo)
                            Text(
                                text = if (lang == AppLanguage.LO) "ອຸປະກອນສະແກນນິ້ວ ZKTeco K50" else "ZKTeco K50 Biometric Adapter",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(text = "DISCOVERY PENDING", toneColor = AmberWarning)
                    }

                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ໂໝດ: ${state.zktecoAdapterMode} • ຊິງຄ໌ລ່າສຸດ: ${state.zktecoLastSyncLabel} • ຢືນຢັນ firmware/port/protocol ຕົວຈິງກ່ອນຂຶ້ນລະບົບ"
                        else
                            "Adapter: ${state.zktecoAdapterMode} • Last Sync: ${state.zktecoLastSyncLabel}. Firmware, TCP/HTTP port, and protocol await physical K50 audit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(
                            text = "${state.zktecoSyncedCount} Synced",
                            toneColor = EmeraldOperational
                        )
                        StatusBadge(
                            text = "${state.zktecoDuplicatesSkipped} Deduped",
                            toneColor = SapphireInfo
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { vm.triggerZktecoSyncDemo() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bio_dry_run_sync_btn")
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = "Dry-Run Sync", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ທົດລອງຊິງຄ໌" else "Dry-Run Sync")
                        }
                        OutlinedButton(
                            onClick = { vm.navigateTo(WireframeRoute.ATTENDANCE) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bio_open_gps_monitor_btn")
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = "Open GPS 50m", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "GPS 50m" else "GPS 50m Hub")
                        }
                    }
                }
            }
        }

        // Source & Status Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ບັນທຶກການສະແກນນິ້ວ ແລະ GPS" else "Biometric Check-In Log",
                    subtitle = if (lang == AppLanguage.LO)
                        "${filteredRecords.size} ລາຍການຈາກທັງໝົດ ${state.attendanceRecords.size} (DEMO)"
                    else
                        "${filteredRecords.size} of ${state.attendanceRecords.size} punch logs (DEMO)"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "ZKTeco K50", "GPS Mobile/Web").forEach { src ->
                        FilterChip(
                            selected = sourceFilter == src,
                            onClick = { sourceFilter = src },
                            label = { Text(src) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bio_source_filter_${src.lowercase().replace(" ", "_").replace("/", "_")}")
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "On Time", "Late", "Overtime").forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bio_status_filter_${st.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        items(filteredRecords, key = { it.id }) { rec ->
            val statusColor = when (rec.status) {
                "On Time" -> EmeraldOperational
                "Late" -> AmberWarning
                "Overtime" -> SapphireInfo
                else -> CrimsonAlert
            }
            val isZk = rec.source.contains("ZKTeco", ignoreCase = true)

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.empName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${rec.empCode} • ${rec.departmentCode}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(text = rec.status, toneColor = statusColor)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = if (isZk) "ZKTeco K50" else "GPS 50m",
                            toneColor = if (isZk) SovereignNavy else EmeraldOperational
                        )
                        Text(
                            text = "IN ${rec.checkIn}  →  OUT ${rec.checkOut}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (rec.distanceMeters != null)
                                "Geofence distance: ${"%.1f".format(rec.distanceMeters)} m (≤ 50m OK)"
                            else
                                "Hardware terminal punch • Deduped by PIN + Timestamp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { vm.requestAttendanceAdjustment(rec) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bio_adjust_${rec.id}")
                        ) {
                            Icon(Icons.Filled.EditCalendar, contentDescription = "Request Correction", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.LO) "ແກ້ໄຂ" else "Adjust")
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 3: LEAVE REQUEST TRACKING & QUICK SUBMISSION
// =============================================================================
@Composable
fun HrLeaveTrackingPane(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var statusFilter by remember { mutableStateOf("All") }
    var showComposer by remember { mutableStateOf(false) }

    var selectedTypeCode by remember { mutableStateOf(state.leaveBalances.firstOrNull()?.code ?: "AL") }
    var startDate by remember { mutableStateOf("18 Dec 2026") }
    var endDate by remember { mutableStateOf("19 Dec 2026") }
    var daysInput by remember { mutableStateOf("2.0") }
    var reasonInput by remember { mutableStateOf("") }

    val filteredLeaves = remember(state.leaveRequests, statusFilter) {
        if (statusFilter == "All") state.leaveRequests
        else state.leaveRequests.filter { it.status.equals(statusFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        item {
            HrPersonnelCommandHeaderCard(
                state = state,
                onImportExcel = { vm.triggerExcelImportWizard() },
                onSyncK50 = { vm.triggerZktecoSyncDemo() }
            )
        }

        // Leave Entitlement Balances Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ຍອດວັນລາພັກຄົງເຫຼືອ" else "Leave Entitlement Balances",
                    actionLabel = if (lang == AppLanguage.LO) "ເປີດ OT/HR" else "Full HR Module",
                    onActionClick = { vm.navigateTo(WireframeRoute.LEAVE_HR) },
                    actionTag = "hr_leaves_open_full_module"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.leaveBalances.forEach { bal ->
                        Card(
                            modifier = Modifier.width(168.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bal.code,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoFontFamily,
                                        color = SovereignNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${bal.remainingDays}d left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldOperational,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (lang == AppLanguage.LO) bal.nameLo else bal.nameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LinearProgressIndicator(
                                    progress = { bal.committedFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = SovereignGold,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Text(
                                    text = "Used ${bal.usedDays}d • Pending ${bal.pendingDays}d / ${bal.entitledDays}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Leave Request Composer Toggle + Form
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ຍື່ນຄຳຮ້ອງຂໍລາພັກໃໝ່" else "Submit New Leave Request",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FilledTonalButton(
                            onClick = { showComposer = !showComposer },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hr_leave_toggle_composer_btn")
                        ) {
                            Icon(
                                imageVector = if (showComposer) Icons.Filled.ExpandLess else Icons.Filled.Add,
                                contentDescription = "Toggle Leave Form",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (showComposer) (if (lang == AppLanguage.LO) "ປິດ" else "Hide") else (if (lang == AppLanguage.LO) "ສ້າງຄຳຮ້ອງ" else "New Request"))
                        }
                    }

                    AnimatedVisibility(visible = showComposer) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.leaveBalances.forEach { bal ->
                                    FilterChip(
                                        selected = selectedTypeCode == bal.code,
                                        onClick = { selectedTypeCode = bal.code },
                                        label = { Text("${bal.code} (${bal.remainingDays}d)") },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("hr_leave_type_${bal.code.lowercase()}")
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = startDate,
                                    onValueChange = { startDate = it },
                                    label = { Text(if (lang == AppLanguage.LO) "ວັນເລີ່ມ" else "Start Date") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hr_leave_start_input")
                                )
                                OutlinedTextField(
                                    value = endDate,
                                    onValueChange = { endDate = it },
                                    label = { Text(if (lang == AppLanguage.LO) "ວັນສິ້ນສຸດ" else "End Date") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hr_leave_end_input")
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = daysInput,
                                    onValueChange = { daysInput = it },
                                    label = { Text(if (lang == AppLanguage.LO) "ຈຳນວນວັນ" else "Days") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .testTag("hr_leave_days_input")
                                )
                                OutlinedTextField(
                                    value = reasonInput,
                                    onValueChange = { reasonInput = it },
                                    label = { Text(if (lang == AppLanguage.LO) "ເຫດຜົນການລາພັກ" else "Reason") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hr_leave_reason_input")
                                )
                            }

                            Button(
                                onClick = {
                                    val parsedDays = daysInput.toDoubleOrNull() ?: 0.0
                                    vm.submitLeaveRequest(
                                        leaveTypeCode = selectedTypeCode,
                                        startDate = startDate,
                                        endDate = endDate,
                                        days = parsedDays,
                                        reason = reasonInput
                                    )
                                    showComposer = false
                                    reasonInput = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("hr_leave_submit_btn")
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Submit Leave Request", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (lang == AppLanguage.LO) "ສົ່ງເຂົ້າລະບົບອະນຸມັດ Workflow" else "Submit to Approval Workflow")
                            }
                        }
                    }
                }
            }
        }

        // Status Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pending", "Approved", "Returned", "Rejected").forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(st) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hr_leave_status_${st.lowercase()}")
                    )
                }
            }
        }

        items(filteredLeaves, key = { it.id }) { req ->
            val tone = when (req.status) {
                "Approved" -> EmeraldOperational
                "Pending" -> AmberWarning
                "Returned" -> SapphireInfo
                else -> CrimsonAlert
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.empName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${req.departmentCode} • ${req.leaveType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(text = req.status, toneColor = tone)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${req.dateRange} (${req.days}d)",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = req.approverStep,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (req.status == "Pending") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { vm.processLeaveRequestDecision(req, "Approved") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hr_leave_approve_${req.id}")
                            ) {
                                Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approve")
                            }
                            OutlinedButton(
                                onClick = { vm.processLeaveRequestDecision(req, "Returned") },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hr_leave_return_${req.id}")
                            ) {
                                Text(if (lang == AppLanguage.LO) "ສົ່ງກັບ" else "Return")
                            }
                            OutlinedButton(
                                onClick = { vm.processLeaveRequestDecision(req, "Rejected") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hr_leave_reject_${req.id}")
                            ) {
                                Text(if (lang == AppLanguage.LO) "ປະຕິເສດ" else "Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 4: STAFF SHIFT SCHEDULES & REASSIGNMENT DIALOG
// =============================================================================
@Composable
fun StaffShiftSchedulesPane(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var selectedDept by remember { mutableStateOf<String?>(null) }
    var selectedShiftType by remember { mutableStateOf("All") }
    var editingShift by remember { mutableStateOf<DemoStaffShiftSchedule?>(null) }

    val shiftCounts = remember(state.staffShifts) {
        state.staffShifts.groupingBy { it.shiftName }.eachCount()
    }

    val filteredShifts = remember(state.staffShifts, selectedDept, selectedShiftType) {
        state.staffShifts.filter { sh ->
            val matchDept = selectedDept == null || sh.departmentCode == selectedDept
            val matchShift = selectedShiftType == "All" || sh.shiftName == selectedShiftType
            matchDept && matchShift
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        item {
            HrPersonnelCommandHeaderCard(
                state = state,
                onImportExcel = { vm.triggerExcelImportWizard() },
                onSyncK50 = { vm.triggerZktecoSyncDemo() }
            )
        }

        // Shift Roster Template Summary Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຕາຕະລາງກະມາດຕະຖານ LHSE (ອາທິດນີ້)" else "LHSE Weekly Shift Coverage",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lhseShiftPresets.forEach { preset ->
                            val count = shiftCounts[preset.name] ?: 0
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = preset.window,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$count staff assigned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldOperational,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Department & Shift Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ຕາຕະລາງກະພະນັກງານ" else "Staff Shift Roster",
                    subtitle = if (lang == AppLanguage.LO)
                        "ສະແດງ ${filteredShifts.size} ຈາກ ${state.staffShifts.size} ຄົນ • ເຊື່ອມຕໍ່ ZKTeco PIN"
                    else
                        "Showing ${filteredShifts.size} of ${state.staffShifts.size} staff • Linked to ZKTeco PIN"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedDept == null,
                        onClick = { selectedDept = null },
                        label = { Text(if (lang == AppLanguage.LO) "ທຸກພະແນກ" else "All Depts") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("shift_dept_all")
                    )
                    DemoRepository.departments.forEach { dept ->
                        FilterChip(
                            selected = selectedDept == dept.code,
                            onClick = { selectedDept = if (selectedDept == dept.code) null else dept.code },
                            label = { Text(dept.code) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shift_dept_${dept.code.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedShiftType == "All",
                        onClick = { selectedShiftType = "All" },
                        label = { Text(if (lang == AppLanguage.LO) "ທຸກກະ" else "All Shifts") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("shift_type_all")
                    )
                    lhseShiftPresets.forEach { preset ->
                        FilterChip(
                            selected = selectedShiftType == preset.name,
                            onClick = { selectedShiftType = preset.name },
                            label = { Text(preset.name) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shift_type_${preset.name.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        items(filteredShifts, key = { it.id }) { shift ->
            val statusColor = when (shift.status) {
                "Active" -> EmeraldOperational
                "Rotation" -> SapphireInfo
                else -> AmberWarning
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shift.empName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${shift.empCode} • ${shift.departmentCode} • ZK PIN ${shift.zkDevicePin}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(text = shift.status, toneColor = statusColor)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = shift.shiftName, toneColor = SovereignNavy)
                        Text(
                            text = shift.timeWindow,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${shift.workDays} • Grace ${shift.graceMinutes}m",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = { editingShift = shift },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shift_reassign_${shift.id}")
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Reassign Shift", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ປ່ຽນກະ" else "Reassign Shift")
                        }
                    }
                }
            }
        }
    }

    editingShift?.let { target ->
        ReassignShiftDialog(
            shift = target,
            lang = lang,
            onDismiss = { editingShift = null },
            onSave = { name, window, days, status ->
                vm.updateStaffShiftSchedule(
                    shift = target,
                    newShiftName = name,
                    newTimeWindow = window,
                    newWorkDays = days,
                    newStatus = status
                )
                editingShift = null
            }
        )
    }
}

@Composable
private fun ReassignShiftDialog(
    shift: DemoStaffShiftSchedule,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var chosenPreset by remember(shift.id) {
        mutableStateOf(
            lhseShiftPresets.firstOrNull { it.name == shift.shiftName }
                ?: ShiftPresetOption(shift.shiftName, shift.timeWindow)
        )
    }
    var chosenDays by remember(shift.id) { mutableStateOf(shift.workDays) }
    var chosenStatus by remember(shift.id) { mutableStateOf(shift.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (lang == AppLanguage.LO) "ປ່ຽນກະເຮັດວຽກ • ${shift.empName}" else "Reassign Shift • ${shift.empName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (lang == AppLanguage.LO) "ເລືອກຕາຕະລາງກະ" else "Select Shift Template",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lhseShiftPresets.forEach { preset ->
                        val selected = chosenPreset.name == preset.name
                        Surface(
                            onClick = { chosenPreset = preset },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SovereignNavy.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (selected) SovereignNavy else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("shift_dialog_preset_${preset.name.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(preset.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(preset.window, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Text(
                    text = if (lang == AppLanguage.LO) "ວັນເຮັດວຽກ" else "Work Days",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Mon–Fri", "Mon–Sat", "Tue–Sat").forEach { days ->
                        FilterChip(
                            selected = chosenDays == days,
                            onClick = { chosenDays = days },
                            label = { Text(days) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = if (lang == AppLanguage.LO) "ສະຖານະ" else "Assignment Status",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Active", "Rotation", "On Leave").forEach { st ->
                        FilterChip(
                            selected = chosenStatus == st,
                            onClick = { chosenStatus = st },
                            label = { Text(st) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(chosenPreset.name, chosenPreset.window, chosenDays, chosenStatus) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("shift_dialog_save_btn")
            ) {
                Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Save Shift")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
            }
        }
    )
}
