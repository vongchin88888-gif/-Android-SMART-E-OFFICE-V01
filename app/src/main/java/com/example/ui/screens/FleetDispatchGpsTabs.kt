package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DemoFleetDriver
import com.example.model.DemoFleetGpsUnit
import com.example.model.DemoFleetTripBooking
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// MODULE 08 — DRIVER DISPATCH QUEUE & ROSTER COMPOSABLES
// =============================================================================

@Composable
fun DispatchQueueCard(
    trip: DemoFleetTripBooking,
    drivers: List<DemoFleetDriver>,
    lang: AppLanguage,
    onAssignDriver: (DemoFleetDriver) -> Unit
) {
    var showDriverDialog by remember { mutableStateOf(false) }

    val statusColor = when (trip.status) {
        "Dispatched" -> SapphireInfo
        "Scheduled" -> AmberWarning
        "Completed" -> EmeraldOperational
        else -> MaterialTheme.colorScheme.outline
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dispatch_queue_card_${trip.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignNavy.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = trip.tripCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = trip.departmentCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavyDeep,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusBadge(text = trip.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = trip.destination,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${trip.plate} • ${trip.vehicleModel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${trip.dateLabel} • ${trip.timeSlot}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Route,
                        contentDescription = null,
                        tint = SovereignGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${trip.estimatedKm} km",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄົນຂັບທີ່ມອບໝາຍ" else "Assigned Driver",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = trip.driver,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (trip.status != "Completed") {
                    Button(
                        onClick = { showDriverDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dispatch_assign_btn_${trip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (trip.status == "Scheduled") {
                                if (lang == AppLanguage.LO) "ຈັດສົ່ງຄົນຂັບ" else "Dispatch Driver"
                            } else {
                                if (lang == AppLanguage.LO) "ປ່ຽນຄົນຂັບ" else "Reassign"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showDriverDialog) {
        AssignDriverDialog(
            trip = trip,
            drivers = drivers,
            lang = lang,
            onDismiss = { showDriverDialog = false },
            onSelectDriver = { driver ->
                onAssignDriver(driver)
                showDriverDialog = false
            }
        )
    }
}

@Composable
private fun AssignDriverDialog(
    trip: DemoFleetTripBooking,
    drivers: List<DemoFleetDriver>,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSelectDriver: (DemoFleetDriver) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.LocalShipping,
                contentDescription = null,
                tint = SovereignNavy
            )
        },
        title = {
            Text(
                text = if (lang == AppLanguage.LO) "ເລືອກຄົນຂັບສຳລັບ ${trip.tripCode}" else "Dispatch Driver • ${trip.tripCode}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${trip.plate} -> ${trip.destination}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                drivers.forEach { driver ->
                    val statusTint = when (driver.status) {
                        "Available" -> EmeraldOperational
                        "On Duty" -> SapphireInfo
                        else -> AmberWarning
                    }
                    Surface(
                        onClick = { onSelectDriver(driver) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (driver.status == "Available") EmeraldOperational.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("pick_driver_${driver.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${driver.fullName} (${driver.driverCode})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${driver.licenseClass} • ★ ${driver.rating}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(text = driver.status, toneColor = statusTint)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("assign_driver_cancel")
            ) {
                Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
            }
        }
    )
}

@Composable
fun FleetDriverRosterCard(
    driver: DemoFleetDriver,
    lang: AppLanguage,
    onToggleDuty: (String) -> Unit
) {
    val statusColor = when (driver.status) {
        "Available" -> EmeraldOperational
        "On Duty" -> SapphireInfo
        else -> AmberWarning
    }
    val nextDutyStatus = when (driver.status) {
        "Available" -> "Off Duty"
        "Off Duty" -> "Available"
        else -> "Available"
    }
    val actionLabel = when (driver.status) {
        "Available" -> if (lang == AppLanguage.LO) "ພັກວຽກ" else "Set Off Duty"
        "On Duty" -> if (lang == AppLanguage.LO) "ສຳເລັດວຽກ" else "Release to Pool"
        else -> if (lang == AppLanguage.LO) "ພ້ອມປະຈຳການ" else "Set Available"
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_roster_card_${driver.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SovereignNavy.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonPinCircle,
                            contentDescription = driver.fullName,
                            tint = SovereignNavy,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = driver.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${driver.driverCode} • ${driver.phone}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(text = driver.status, toneColor = statusColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriverMetaChip(
                    icon = Icons.Filled.CreditCard,
                    text = driver.licenseClass,
                    modifier = Modifier.weight(1f)
                )
                DriverMetaChip(
                    icon = Icons.Filled.DirectionsCar,
                    text = driver.assignedPlate,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (lang == AppLanguage.LO) {
                            "ໃບຂັບຂີ່ໝົດອາຍຸ: ${driver.licenseExpiry}"
                        } else {
                            "License Exp: ${driver.licenseExpiry}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) {
                            "${driver.tripsCompletedMonth} ຖ້ຽວ/ເດືອນ • ★ ${driver.rating}"
                        } else {
                            "${driver.tripsCompletedMonth} trips this month • ★ ${driver.rating}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = SovereignGold
                    )
                }
                OutlinedButton(
                    onClick = { onToggleDuty(nextDutyStatus) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("driver_toggle_duty_${driver.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun DriverMetaChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SovereignNavy,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =============================================================================
// MODULE 08 — GPS TRACKING OVERVIEW & TELEMETRY COMPOSABLES
// =============================================================================

@Composable
fun FleetGpsMapOverviewCard(
    units: List<DemoFleetGpsUnit>,
    selectedUnitId: String?,
    lang: AppLanguage,
    onSelectUnit: (DemoFleetGpsUnit) -> Unit,
    onPingAll: () -> Unit
) {
    val activeMovingCount = remember(units) { units.count { it.ignitionOn && it.speedKmh > 0 } }
    val alertCount = remember(units) { units.count { it.geofenceStatus == "Geofence Alert" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_gps_map_overview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SovereignNavyDeep, Color(0xFF0E2747))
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
                        text = if (lang == AppLanguage.LO) "ແຜນທີ່ຕິດຕາມ GPS ນະຄອນຫຼວງວຽງຈັນ" else "VIENTIANE CAPITAL GPS COMMAND MAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) {
                            "$activeMovingCount ຄັນກຳລັງເດີນທາງ • $alertCount ແຈ້ງເຕືອນຂອບເຂດ"
                        } else {
                            "$activeMovingCount Active En Route • $alertCount Geofence Alerts"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AmberWarning.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "DEMO TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Interactive Vientiane Capital Telemetry Radar Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF07162B))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle coordinate grid
                    val gridColor = Color.White.copy(alpha = 0.08f)
                    for (i in 1..5) {
                        val x = w * (i / 6f)
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    for (j in 1..3) {
                        val y = h * (j / 4f)
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }

                    // Stylized Mekong River curve along southern edge of Vientiane Capital
                    val riverPath = Path().apply {
                        moveTo(0f, h * 0.72f)
                        cubicTo(
                            w * 0.28f, h * 0.90f,
                            w * 0.62f, h * 0.88f,
                            w, h * 0.68f
                        )
                    }
                    drawPath(
                        path = riverPath,
                        color = SapphireInfo.copy(alpha = 0.35f),
                        style = Stroke(width = 16f)
                    )

                    // Major avenue corridor (Lane Xang -> That Luang)
                    val hqCenter = Offset(w * 0.50f, h * 0.54f)
                    drawLine(
                        color = SovereignGoldBright.copy(alpha = 0.28f),
                        start = hqCenter,
                        end = Offset(w * 0.78f, h * 0.22f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )

                    // LHSE HQ outer 5km authorized corridor ring & inner 50m HQ compound ring
                    drawCircle(
                        color = EmeraldOperational.copy(alpha = 0.14f),
                        radius = h * 0.36f,
                        center = hqCenter
                    )
                    drawCircle(
                        color = EmeraldOperational.copy(alpha = 0.45f),
                        radius = h * 0.36f,
                        center = hqCenter,
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    )
                    drawCircle(
                        color = SovereignGold.copy(alpha = 0.9f),
                        radius = 7f,
                        center = hqCenter
                    )

                    // Vehicle telemetry markers
                    units.forEach { unit ->
                        val pos = Offset(
                            x = (unit.mapNormX * w).coerceIn(22f, w - 22f),
                            y = (unit.mapNormY * h).coerceIn(22f, h - 22f)
                        )
                        val pinColor = when {
                            unit.geofenceStatus == "Geofence Alert" -> CrimsonAlert
                            unit.ignitionOn && unit.speedKmh > 0 -> EmeraldOperational
                            else -> SovereignGoldBright
                        }
                        val isSelected = unit.id == selectedUnitId

                        if (isSelected) {
                            drawCircle(
                                color = pinColor.copy(alpha = 0.28f),
                                radius = 24f,
                                center = pos
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 14f,
                                center = pos,
                                style = Stroke(width = 2.5f)
                            )
                        } else {
                            drawCircle(
                                color = pinColor.copy(alpha = 0.22f),
                                radius = 15f,
                                center = pos
                            )
                        }
                        drawCircle(
                            color = pinColor,
                            radius = 8.5f,
                            center = pos
                        )
                    }
                }

                // Overlay HQ tag & Mekong label
                Text(
                    text = "LHSE HQ • 17.9667°N",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignGoldBright,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                Text(
                    text = "Mekong River Corridor",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = Color(0xFF93C5FD),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                )
            }

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GpsLegendDot(
                    color = EmeraldOperational,
                    label = if (lang == AppLanguage.LO) "ກຳລັງແລ່ນ" else "En Route"
                )
                GpsLegendDot(
                    color = SovereignGoldBright,
                    label = if (lang == AppLanguage.LO) "ຈອດຢູ່ສຳນັກງານ" else "Parked HQ"
                )
                GpsLegendDot(
                    color = CrimsonAlert,
                    label = if (lang == AppLanguage.LO) "ແຈ້ງເຕືອນຂອບເຂດ" else "Geofence Alert"
                )
            }

            // Interactive vehicle focus chips (48.dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                units.forEach { unit ->
                    val selected = unit.id == selectedUnitId
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectUnit(unit) },
                        label = {
                            Text(
                                text = unit.plate.replace(" (DEMO)", ""),
                                fontFamily = MonoFontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            labelColor = Color.White,
                            selectedContainerColor = SovereignGold,
                            selectedLabelColor = SovereignNavyDeep
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gps_focus_chip_${unit.id}")
                    )
                }
            }

            Button(
                onClick = onPingAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = SovereignNavyDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("fleet_gps_ping_all_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ອັບເດດພິກັດ GPS ທັງໝົດ (DEMO)" else "Refresh All GPS Telemetry (DEMO)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GpsLegendDot(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
fun FleetGpsTelemetryCard(
    unit: DemoFleetGpsUnit,
    isSelected: Boolean,
    lang: AppLanguage,
    onSelect: () -> Unit,
    onPingUnit: () -> Unit,
    onClearGeofenceAlert: () -> Unit
) {
    val geofenceColor = when (unit.geofenceStatus) {
        "Geofence Alert" -> CrimsonAlert
        "Authorized Route" -> EmeraldOperational
        else -> SapphireInfo
    }

    Card(
        onClick = onSelect,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SovereignNavy.copy(alpha = 0.06f)
            else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gps_telemetry_card_${unit.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.plate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${unit.vehicleModel} • ${unit.driverName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = unit.geofenceStatus, toneColor = geofenceColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GpsMetricBox(
                    label = if (lang == AppLanguage.LO) "ຄວາມໄວ" else "Speed",
                    value = "${unit.speedKmh} km/h",
                    accent = if (unit.speedKmh > 0) EmeraldOperational else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                GpsMetricBox(
                    label = if (lang == AppLanguage.LO) "ທິດທາງ" else "Heading",
                    value = unit.heading,
                    accent = SovereignNavy,
                    modifier = Modifier.weight(1f)
                )
                GpsMetricBox(
                    label = if (lang == AppLanguage.LO) "ເຄື່ອງຈັກ" else "Ignition",
                    value = if (unit.ignitionOn) "ON" else "OFF",
                    accent = if (unit.ignitionOn) EmeraldOperational else AmberWarning,
                    modifier = Modifier.weight(0.8f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = SovereignGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = unit.zoneLabel,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${"%.4f".format(unit.lat)}°N, ${"%.4f".format(unit.lng)}°E • ${unit.lastPingLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPingUnit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gps_ping_single_${unit.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ກວດພິກັດ GPS" else "Ping Unit")
                }

                if (unit.geofenceStatus == "Geofence Alert") {
                    Button(
                        onClick = onClearGeofenceAlert,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAlert,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("gps_clear_alert_${unit.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ຢືນຢັນເສັ້ນທາງ" else "Authorize")
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
