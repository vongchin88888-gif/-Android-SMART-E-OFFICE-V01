package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

private enum class AttendanceTab(val label: BiText) {
    GPS_GEOFENCE(BiText("GPS 50m", "GPS 50m")),
    ZKTECO_SYNC(BiText("ZKTeco K50", "ZKTeco K50")),
    OVERTIME(BiText("Overtime", "ຕິດຕາມ OT"))
}

/**
 * Module 04 — Attendance Management Screen.
 * Features live GPS 50m radius radar validation around LHSE HQ (17.967233, 102.615733),
 * configurable ZKTeco K50 device synchronization status (zero invented firmware/port specs),
 * daily monitoring with immutable adjustment workflow, and overtime tracking outside 08:00–16:00.
 */
@Composable
fun AttendanceWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(AttendanceTab.GPS_GEOFENCE) }
    var sliderMeters by remember { mutableFloatStateOf(18f) }
    var sourceFilter by remember { mutableStateOf("All") }

    val distance = vm.calculateDistanceFromOfficeMeters(state.simulatedGpsLat, state.simulatedGpsLng)
    val roundedDistance = (distance * 10.0).roundToInt() / 10.0
    val withinRadius = distance <= DemoRepository.GPS_PERMITTED_RADIUS_METERS

    val overtimeAttendance = remember(state.attendanceRecords) {
        state.attendanceRecords.filter { it.status == "Overtime" || parseOvertimeMinutes(it.checkOut) > 0 }
    }
    val totalTrackedOtHours = remember(overtimeAttendance) {
        val mins = overtimeAttendance.sumOf { parseOvertimeMinutes(it.checkOut) }
        (mins / 6.0).roundToInt() / 10.0
    }
    val lateCount = remember(state.attendanceRecords) {
        state.attendanceRecords.count { it.status == "Late" || it.status == "Early Out" }
    }
    val filteredLogs = remember(state.attendanceRecords, sourceFilter) {
        state.attendanceRecords.filter { rec ->
            when (sourceFilter) {
                "ZKTeco" -> rec.source.contains("ZKTeco", ignoreCase = true)
                "GPS" -> rec.source.contains("GPS", ignoreCase = true)
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Top Operational Telemetry Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "ສະຖານະ ZKTeco K50" else "ZKTeco K50 Adapter",
                    value = "${state.zktecoSyncedCount} Synced",
                    delta = "${state.zktecoDuplicatesSkipped} Dupes",
                    icon = Icons.Filled.Fingerprint,
                    accentColor = SovereignNavy,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = AttendanceTab.ZKTECO_SYNC }
                )
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "OT ສະສົມ & ມາຊ້າ" else "Tracked OT • Late/Early",
                    value = "${"%.1f".format(totalTrackedOtHours)}h • $lateCount",
                    delta = "08:00–16:00",
                    icon = Icons.Filled.Schedule,
                    accentColor = SovereignGold,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = AttendanceTab.OVERTIME }
                )
            }
        }

        // 3-Tab Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AttendanceTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(idx, AttendanceTab.entries.size),
                        modifier = Modifier.testTag("attendance_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (activeTab) {
            AttendanceTab.GPS_GEOFENCE -> {
                item {
                    GpsGeofenceValidationCard(
                        lang = lang,
                        lat = state.simulatedGpsLat,
                        lng = state.simulatedGpsLng,
                        distanceMeters = roundedDistance,
                        withinRadius = withinRadius,
                        sliderMeters = sliderMeters,
                        onDistanceChanged = { meters ->
                            sliderMeters = meters
                            vm.updateSimulatedGpsOffset(meters.toDouble())
                        },
                        onCheckIn = { vm.triggerGpsCheckIn() },
                        onCheckOut = { vm.triggerGpsCheckOut("17:45") }
                    )
                }
            }

            AttendanceTab.ZKTECO_SYNC -> {
                item {
                    ZktecoDeviceSyncStatusCard(
                        state = state,
                        vm = vm
                    )
                }
            }

            AttendanceTab.OVERTIME -> {
                item {
                    OvertimeTrackingSummaryCard(
                        lang = lang,
                        totalTrackedOtHours = totalTrackedOtHours,
                        overtimeCount = overtimeAttendance.size,
                        onOpenLeaveOvertimeClaim = { vm.navigateTo(WireframeRoute.LEAVE_HR) },
                        onExportReport = { vm.triggerReportExport("Module 04 Attendance & Overtime Report", "EXCEL") }
                    )
                }
                items(overtimeAttendance, key = { "ot_row_${it.id}" }) { rec ->
                    val otMinutes = parseOvertimeMinutes(rec.checkOut)
                    val otHours = (otMinutes / 6.0).roundToInt() / 10.0
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rec.empName} (${rec.departmentCode})", style = MaterialTheme.typography.titleSmall)
                                    Text("${rec.source} • In ${rec.checkIn} / Out ${rec.checkOut}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(text = "+${"%.1f".format(otHours)} hrs OT", toneColor = SapphireInfo)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        vm.submitOvertimeRequest(
                                            workDate = "06 Dec 2026",
                                            timeRange = "16:00 – ${rec.checkOut}",
                                            hours = otHours.coerceAtLeast(1.0),
                                            rateLabel = "1.5x Weekday",
                                            reason = "Verified attendance check-out at ${rec.checkOut} via ${rec.source}"
                                        )
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("convert_ot_claim_${rec.id}")
                                ) {
                                    Icon(Icons.Filled.MoreTime, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (lang == AppLanguage.LO) "ສົ່ງເບີກ OT" else "File OT Claim")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Unified Daily Attendance Stream (shown below GPS & ZKTeco tabs)
        if (activeTab != AttendanceTab.OVERTIME) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ບັນທຶກການເຂົ້າ-ອອກວຽກປະຈຳວັນ" else "Daily Attendance Monitor (DEMO)",
                        subtitle = "Shift: ${DemoRepository.WORK_HOURS_LABEL} • Break: ${DemoRepository.BREAK_HOURS_LABEL}",
                        actionLabel = "Export",
                        onActionClick = { vm.triggerReportExport("Daily Attendance Register", "PDF") },
                        actionTag = "attendance_export_button"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "ZKTeco", "GPS").forEach { filter ->
                            FilterChip(
                                selected = sourceFilter == filter,
                                onClick = { sourceFilter = filter },
                                label = { Text(filter) },
                                modifier = Modifier.testTag("att_source_filter_${filter.lowercase()}")
                            )
                        }
                    }
                }
            }

            items(filteredLogs, key = { it.id }) { rec ->
                val tone = when (rec.status) {
                    "On Time" -> EmeraldOperational
                    "Overtime" -> SapphireInfo
                    else -> AmberWarning
                }
                val otMins = parseOvertimeMinutes(rec.checkOut)
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.empName} • ${rec.departmentCode}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${rec.source} • In ${rec.checkIn} / Out ${rec.checkOut}" +
                                        (rec.distanceMeters?.let { " • ${it}m" } ?: "") +
                                        (if (otMins > 0) " • OT +${otMins}m" else ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(text = rec.status, toneColor = tone)
                        }
                        if (rec.status == "Late" || rec.status == "Early Out") {
                            OutlinedButton(
                                onClick = { vm.requestAttendanceAdjustment(rec) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("att_adjust_${rec.id}")
                            ) {
                                Icon(Icons.Filled.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (lang == AppLanguage.LO) "ຂໍປັບປຸງເວລາ (Workflow)" else "Request Adjustment")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsGeofenceValidationCard(
    lang: AppLanguage,
    lat: Double,
    lng: Double,
    distanceMeters: Double,
    withinRadius: Boolean,
    sliderMeters: Float,
    onDistanceChanged: (Float) -> Unit,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit
) {
    val statusColor = if (withinRadius) EmeraldOperational else CrimsonAlert

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ກວດສອບລັດສະໝີ GPS (50 ແມັດ)" else "GPS 50m Geofence Validation",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "LHSE HQ: ${DemoRepository.OFFICE_LATITUDE}, ${DemoRepository.OFFICE_LONGITUDE}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(
                    text = if (withinRadius) "VALID <= 50m" else "BLOCKED > 50m",
                    toneColor = statusColor
                )
            }

            // Custom Canvas Geofence Radar Visualization
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SovereignNavyDeep,
                modifier = Modifier.fillMaxWidth().height(156.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxVisualRadius = (minOf(size.width, size.height) * 0.43f)
                        val permittedRadiusPx = maxVisualRadius * (50f / 120f)

                        // Outer 120m range ring
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = maxVisualRadius,
                            center = center,
                            style = Stroke(width = 1.5f)
                        )
                        // 50m Permitted Geofence Zone
                        drawCircle(
                            color = EmeraldOperational.copy(alpha = 0.18f),
                            radius = permittedRadiusPx,
                            center = center
                        )
                        drawCircle(
                            color = EmeraldOperational,
                            radius = permittedRadiusPx,
                            center = center,
                            style = Stroke(
                                width = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                            )
                        )
                        // Crosshair axes
                        drawLine(Color.White.copy(alpha = 0.10f), Offset(center.x - maxVisualRadius, center.y), Offset(center.x + maxVisualRadius, center.y), 1f)
                        drawLine(Color.White.copy(alpha = 0.10f), Offset(center.x, center.y - maxVisualRadius), Offset(center.x, center.y + maxVisualRadius), 1f)

                        // HQ Center Pin
                        drawCircle(color = SovereignGoldBright, radius = 6.5f, center = center)

                        // User Position Vector & Pin
                        val clampedDist = distanceMeters.toFloat().coerceIn(0f, 120f)
                        val userOffsetPx = (clampedDist / 120f) * maxVisualRadius
                        val userPoint = Offset(center.x + userOffsetPx * 0.85f, center.y - userOffsetPx * 0.52f)
                        drawLine(color = statusColor, start = center, end = userPoint, strokeWidth = 2.5f)
                        drawCircle(color = statusColor.copy(alpha = 0.3f), radius = 14f, center = userPoint)
                        drawCircle(color = statusColor, radius = 6.5f, center = userPoint)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "User: ${"%.6f".format(lat)}, ${"%.6f".format(lng)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${distanceMeters}m / 50.0m",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (withinRadius) Color(0xFF34D399) else Color(0xFFFF8A80)
                        )
                    }
                }
            }

            // Quick Distance Presets + Slider
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(12f to "Lobby (12m)", 46f to "Gate (46m)", 85f to "Outside (85m)").forEach { (m, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(sliderMeters - m) < 3f,
                        onClick = { onDistanceChanged(m) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("gps_preset_${m.toInt()}")
                    )
                }
            }
            Slider(
                value = sliderMeters,
                onValueChange = onDistanceChanged,
                valueRange = 5f..120f,
                modifier = Modifier.testTag("gps_distance_slider")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onCheckIn,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("gps_checkin_button")
                ) {
                    Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ເຊັກອິນ GPS" else "GPS Check-In")
                }
                FilledTonalButton(
                    onClick = onCheckOut,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("gps_checkout_button")
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ເຊັກເອົາ (OT)" else "Check-Out (OT)")
                }
            }
        }
    }
}

@Composable
private fun ZktecoDeviceSyncStatusCard(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val driverOptions = listOf(
        "ADMS_HTTP_PUSH (Pending Firmware Audit)",
        "SDK_PULL_AGENT (Pending Port Spec)",
        "CSV_BRIDGE_UPLOAD (Offline Fallback)"
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະຖານະການຊິງ ZKTeco K50" else "ZKTeco K50 Sync Status",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Terminal: HQ Main Lobby • Configurable Adapter Architecture",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = "CONFIGURABLE", toneColor = SovereignGold)
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AmberWarningContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
            ) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ໝາຍເຫດ: Port, Firmware ແລະ Protocol ຂອງ ZKTeco K50 ຍັງບໍ່ທັນຢືນຢັນ — ລະບົບໃຊ້ Adapter ແບບປັບຄ່າໄດ້ໂດຍບໍ່ສົມມຸດຄ່າທາງເຕັກນິກ."
                        else
                            "Discovery Rule: ZKTeco K50 port, firmware, and retrieval protocol are NOT invented. Select any pluggable driver below once on-site IT audit completes.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnAmberWarningContainer
                    )
                }
            }

            // Telemetry Metrics
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SyncStatPill("Last Sync", state.zktecoLastSyncLabel, Modifier.weight(1.2f))
                SyncStatPill("Ingested", "${state.zktecoSyncedCount} logs", Modifier.weight(0.9f))
                SyncStatPill("Deduped", "${state.zktecoDuplicatesSkipped} skipped", Modifier.weight(0.9f))
            }

            Text(
                text = if (lang == AppLanguage.LO) "ເລືອກໂໝດ Adapter:" else "Configurable Integration Driver:",
                style = MaterialTheme.typography.labelMedium
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                driverOptions.forEach { mode ->
                    val selected = state.zktecoAdapterMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { vm.setZktecoAdapterMode(mode) },
                        label = { Text(mode, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily) },
                        modifier = Modifier.fillMaxWidth().testTag("zk_driver_${mode.take(6).lowercase()}")
                    )
                }
            }

            Button(
                onClick = { vm.triggerZktecoSyncDemo() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("zkteco_sync_button")
            ) {
                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ທົດສອບຊິງຂໍ້ມູນ ZKTeco K50" else "Run Configurable Adapter Sync")
            }
        }
    }
}

@Composable
private fun SyncStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.padding(end = 6.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun OvertimeTrackingSummaryCard(
    lang: AppLanguage,
    totalTrackedOtHours: Double,
    overtimeCount: Int,
    onOpenLeaveOvertimeClaim: () -> Unit,
    onExportReport: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຕິດຕາມເວລາລ່ວງເວລາ (OT)" else "Automated Overtime Tracking",
                    style = MaterialTheme.typography.titleMedium
                )
                StatusBadge(text = "${"%.1f".format(totalTrackedOtHours)} hrs ($overtimeCount staff)", toneColor = SapphireInfo)
            }
            Text(
                text = "Calculated automatically from punches after 16:00 (core shift ${DemoRepository.WORK_HOURS_LABEL}, break ${DemoRepository.BREAK_HOURS_LABEL}). Convert verified OT into Module 05 claims for Payroll payout.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onOpenLeaveOvertimeClaim,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ot_open_module05_button")
                ) { Text(if (lang == AppLanguage.LO) "ເປີດຟອມ OT" else "Module 05 OT") }
                OutlinedButton(
                    onClick = onExportReport,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ot_export_excel_button")
                ) { Text("Export Excel") }
            }
        }
    }
}

private fun parseOvertimeMinutes(checkOut: String): Int {
    val parts = checkOut.split(":")
    if (parts.size != 2) return 0
    val hour = parts[0].toIntOrNull() ?: return 0
    val minute = parts[1].toIntOrNull() ?: return 0
    val totalMins = hour * 60 + minute
    val endOfShiftMins = 16 * 60 // 16:00 confirmed LHSE shift end
    return (totalMins - endOfShiftMins).coerceAtLeast(0)
}
