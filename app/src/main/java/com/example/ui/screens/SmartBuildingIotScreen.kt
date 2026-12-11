package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class SmartBldgTab(val label: BiText, val icon: ImageVector) {
    OCCUPANCY(BiText("Occupancy Map", "ແຜນທີ່ຄວາມໜາແໜ້ນ"), Icons.Filled.Layers),
    CLIMATE(BiText("Climate HVAC", "ຄວບຄຸມອຸນຫະພູມ"), Icons.Filled.Thermostat),
    LIGHTING(BiText("Smart Lighting", "ໄຟຟ້າອັດສະລິຍະ"), Icons.Filled.Lightbulb),
    MAINT_ALERTS(BiText("BMS Alerts", "ແຈ້ງເຕືອນສ້ອມແປງ"), Icons.Filled.NotificationImportant)
}

private val IOT_ALERT_FILTERS = listOf("All", "Triggered", "Dispatched", "Resolved")

/**
 * Module 19 — Smart Building IoT Integration Screen.
 * Features Live Floor-by-Floor Occupancy Mapping, Ambient Climate Control Automation,
 * Intelligent DALI-2 Lighting Scheduling, and Automated BMS Maintenance Alert Dispatching.
 */
@Composable
fun SmartBuildingIotWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(SmartBldgTab.OCCUPANCY) }
    var alertFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != SmartBldgTab.OCCUPANCY) {
        activeTab = SmartBldgTab.OCCUPANCY
    }

    val totalOccupied = remember(state.buildingFloorZones) {
        state.buildingFloorZones.sumOf { it.occupiedCount }
    }
    val totalCapacity = remember(state.buildingFloorZones) {
        state.buildingFloorZones.sumOf { it.capacityCount }.coerceAtLeast(1)
    }
    val occupancyPct = ((totalOccupied.toDouble() / totalCapacity) * 100.0).toInt().coerceIn(0, 100)
    val avgTempC = remember(state.hvacClimateZones) {
        if (state.hvacClimateZones.isNotEmpty()) state.hvacClimateZones.map { it.currentTempC }.average() else 23.5
    }
    val totalLightingKw = remember(state.smartLightingSchedules) {
        state.smartLightingSchedules.sumOf { it.powerWatts } / 1000.0
    }
    val openAlerts = remember(state.iotMaintenanceAlerts) {
        state.iotMaintenanceAlerts.count { it.status != "Resolved" }
    }

    val filteredAlerts = remember(state.iotMaintenanceAlerts, alertFilter) {
        if (alertFilter == "All") state.iotMaintenanceAlerts
        else state.iotMaintenanceAlerts.filter { it.status == alertFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("iot_bldg_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            SmartBuildingHeaderCard(
                lang = lang,
                totalOccupied = totalOccupied,
                totalCapacity = totalCapacity,
                occupancyPct = occupancyPct,
                avgTempC = avgTempC,
                totalLightingKw = totalLightingKw,
                openAlerts = openAlerts,
                ecoModeEnabled = state.bmsEcoModeEnabled,
                onToggleEcoMaster = { vm.toggleBuildingEcoMasterMode() },
                onOpenAlerts = { activeTab = SmartBldgTab.MAINT_ALERTS },
                onExportPack = {
                    vm.triggerReportExport("M19 LHSE Smart Building BMS & IoT Telemetry Pack", "PDF")
                }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartBldgTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("iot_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                modifier = Modifier.size(18.dp),
                                tint = if (selected) SovereignGoldBright else SovereignNavyLight
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            SmartBldgTab.OCCUPANCY -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Live Floor-by-Floor Occupancy Map",
                            "ແຜນທີ່ຄວາມໜາແໜ້ນແຕ່ລະຊັ້ນແບບ Real-Time"
                        ).get(lang),
                        subtitle = BiText(
                            "BLE/mmWave occupancy beacons & indoor CO₂ air quality across Floors 1–5",
                            "ເຊັນເຊີນັບຈຳນວນຄົນ BLE/mmWave ແລະ ຄຸນນະພາບອາກາດ CO₂ ຊັ້ນ 1–5"
                        ).get(lang)
                    )
                }

                item {
                    FloorOccupancyBlueprintCard(
                        lang = lang,
                        zones = state.buildingFloorZones
                    )
                }

                items(state.buildingFloorZones, key = { it.id }) { zone ->
                    BuildingFloorZoneCard(lang = lang, zone = zone)
                }
            }

            SmartBldgTab.CLIMATE -> {
                item {
                    ClimateAutomationSummaryCard(
                        lang = lang,
                        zones = state.hvacClimateZones
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Ambient Climate Control Zones (${state.hvacClimateZones.size})",
                            "ໂຊນຄວບຄຸມອຸນຫະພູມອັດຕະໂນມັດ (${state.hvacClimateZones.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Adjust BACnet AHU/VRF setpoints & toggle Eco Automation per floor",
                            "ປັບອຸນຫະພູມເປົ້າໝາຍ AHU/VRF ແລະ ເປີດ-ປິດໂໝດປະຢັດພະລັງງານແຕ່ລະຊັ້ນ"
                        ).get(lang)
                    )
                }

                items(state.hvacClimateZones, key = { it.id }) { zone ->
                    HvacClimateZoneCard(
                        lang = lang,
                        zone = zone,
                        onAdjustTemp = { delta -> vm.adjustHvacTargetTemp(zone, delta) },
                        onToggleEco = { vm.toggleHvacEcoAutomation(zone) }
                    )
                }
            }

            SmartBldgTab.LIGHTING -> {
                item {
                    LightingEnergyOverviewCard(
                        lang = lang,
                        circuits = state.smartLightingSchedules
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Intelligent DALI-2 Lighting Circuits (${state.smartLightingSchedules.size})",
                            "ວົງຈອນໄຟຟ້າອັດສະລິຍະ DALI-2 (${state.smartLightingSchedules.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Automated schedules, daylight harvesting & adaptive scene dimming",
                            "ຕາຕະລາງເປີດ-ປິດອັດຕະໂນມັດ, ປັບແສງຕາມທຳມະຊາດ & ປ່ຽນໂໝດແສງ"
                        ).get(lang)
                    )
                }

                items(state.smartLightingSchedules, key = { it.id }) { circuit ->
                    SmartLightingCircuitCard(
                        lang = lang,
                        circuit = circuit,
                        onTogglePower = { vm.toggleSmartLightingCircuit(circuit) },
                        onCycleScene = { vm.cycleLightingBrightness(circuit) }
                    )
                }
            }

            SmartBldgTab.MAINT_ALERTS -> {
                item {
                    IotAlertDispatchSummaryCard(
                        lang = lang,
                        alerts = state.iotMaintenanceAlerts
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Automated BMS Maintenance Alerts (${filteredAlerts.size})",
                            "ແຈ້ງເຕືອນສ້ອມແປງອັດຕະໂນມັດ BMS (${filteredAlerts.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Rule-triggered equipment faults routed to LHSE engineering technicians",
                            "ລະບົບແຈ້ງເຕືອນອຸປະກອນຂັດຂ້ອງອັດຕະໂນມັດ ແລະ ສົ່ງຊ່າງເຂົ້າແກ້ໄຂ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IOT_ALERT_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = alertFilter == flt,
                                onClick = { alertFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("iot_alert_filter_${flt.lowercase()}")
                            )
                        }
                    }
                }

                items(filteredAlerts, key = { it.id }) { alert ->
                    IotMaintenanceAlertCard(
                        lang = lang,
                        alert = alert,
                        onDispatch = { vm.dispatchIotMaintenanceAlert(alert) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SmartBuildingHeaderCard(
    lang: AppLanguage,
    totalOccupied: Int,
    totalCapacity: Int,
    occupancyPct: Int,
    avgTempC: Double,
    totalLightingKw: Double,
    openAlerts: Int,
    ecoModeEnabled: Boolean,
    onToggleEcoMaster: () -> Unit,
    onOpenAlerts: () -> Unit,
    onExportPack: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF0E3B4C))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("MODULE 19 • SMART BUILDING IoT & BMS", "ໂມດູນ 19 • ອາຄານອັດສະລິຍະ IoT & BMS").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BiText("LHSE HQ Digital Twin", "ສູນຄວບຄຸມອາຄານອັດສະລິຍະ LHSE").get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BiText(
                                "BACnet/IP + DALI-2 + 82 BLE Beacons • ${if (ecoModeEnabled) "Eco Master ON" else "Standard Comfort"}",
                                "BACnet/IP + DALI-2 + 82 ເຊັນເຊີ • ${if (ecoModeEnabled) "ໂໝດປະຢັດເປີດຢູ່" else "ໂໝດມາດຕະຖານ"}"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldOperational.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, EmeraldOperational)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$occupancyPct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = BiText("Occupied", "ມີຄົນຢູ່").get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IotHeroKpiTile(
                        label = BiText("People", "ຈຳນວນຄົນ").get(lang),
                        value = "$totalOccupied/$totalCapacity",
                        accent = SapphireInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IotHeroKpiTile(
                        label = BiText("Avg Temp", "ອຸນຫະພູມ").get(lang),
                        value = "${String.format("%.1f", avgTempC)}°C",
                        accent = EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IotHeroKpiTile(
                        label = BiText("Lighting", "ໄຟຟ້າ").get(lang),
                        value = "${String.format("%.1f", totalLightingKw)}kW",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    IotHeroKpiTile(
                        label = BiText("Alerts", "ແຈ້ງເຕືອນ").get(lang),
                        value = "$openAlerts",
                        accent = if (openAlerts > 0) CrimsonContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleEcoMaster,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (ecoModeEnabled) EmeraldOperational else SovereignGold,
                            contentColor = if (ecoModeEnabled) Color.White else SovereignNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .testTag("iot_eco_master_cta")
                    ) {
                        Icon(Icons.Filled.Eco, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (ecoModeEnabled) {
                                BiText("Eco Active", "Eco ເປີດຢູ່").get(lang)
                            } else {
                                BiText("Eco Mode", "ໂໝດປະຢັດ").get(lang)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAlerts,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("iot_alerts_cta")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Alerts", "ແຈ້ງເຕືອນ").get(lang), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onExportPack,
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("iot_export_pdf_cta")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export BMS Telemetry PDF", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun IotHeroKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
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
private fun FloorOccupancyBlueprintCard(
    lang: AppLanguage,
    zones: List<DemoBuildingFloorZone>
) {
    var selectedId by remember(zones) { mutableStateOf(zones.firstOrNull { it.status == "High Density" }?.id ?: zones.firstOrNull()?.id) }
    val selected = zones.firstOrNull { it.id == selectedId } ?: zones.firstOrNull()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iot_occupancy_blueprint_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = BiText("ARCHITECTURAL BMS BLUEPRINT", "ແຜນຜັງອາຄານ BMS ອັດສະລິຍະ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = BiText("LHSE HQ Tower • Floors 1–5", "ອາຄານສຳນັກງານໃຫຍ່ LHSE • ຊັ້ນ 1–5").get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "LIVE IoT", toneColor = EmeraldOperational)
            }

            // Interactive Canvas architectural blueprint grid with occupancy density polygons & BLE beacon dots
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF061324))
            ) {
                // Subtle CAD blueprint grid lines
                val gridStep = 22.dp.toPx()
                var gx = gridStep
                while (gx < size.width) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f
                    )
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f
                    )
                    gy += gridStep
                }

                // Draw each floor zone polygon
                zones.forEach { z ->
                    val isSel = z.id == selected?.id
                    val zoneColor = floorDensityColor(z.status)
                    val left = size.width * z.mapNormX
                    val top = size.height * z.mapNormY
                    val width = size.width * z.mapNormW
                    val height = size.height * z.mapNormH
                    val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                    drawRoundRect(
                        color = zoneColor.copy(alpha = if (isSel) 0.42f else 0.22f),
                        topLeft = Offset(left, top),
                        size = Size(width, height),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = if (isSel) SovereignGoldBright else zoneColor.copy(alpha = 0.85f),
                        topLeft = Offset(left, top),
                        size = Size(width, height),
                        cornerRadius = corner,
                        style = Stroke(width = if (isSel) 2.5.dp.toPx() else 1.2.dp.toPx())
                    )

                    // Draw simulated BLE beacon telemetry dots inside zone
                    val dotCount = (z.occupiedCount / 14).coerceIn(2, 4)
                    for (i in 0 until dotCount) {
                        val dx = left + width * (0.22f + (i * 0.2f).coerceAtMost(0.6f))
                        val dy = top + height * (if (i % 2 == 0) 0.36f else 0.66f)
                        drawCircle(color = zoneColor.copy(alpha = 0.45f), radius = 6.dp.toPx(), center = Offset(dx, dy))
                        drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = Offset(dx, dy))
                    }
                }
            }

            // Floor selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                zones.forEach { z ->
                    val active = z.id == selected?.id
                    Surface(
                        onClick = { selectedId = z.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) SovereignGold else Color.White.copy(alpha = 0.08f),
                        contentColor = if (active) SovereignNavyDeep else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (active) SovereignGoldBright else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("iot_floor_pill_${z.floorCode.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${z.floorCode} • ${z.occupiedCount}/${z.capacityCount}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Selected floor inspector strip
            if (selected != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selected.floorName,
                                style = MaterialTheme.typography.labelLarge,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${selected.zoneLabel} • CO₂ ${selected.co2Ppm} ppm • ${selected.activeBeacons} beacons",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                        StatusBadge(text = selected.status, toneColor = floorDensityColor(selected.status))
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildingFloorZoneCard(
    lang: AppLanguage,
    zone: DemoBuildingFloorZone
) {
    val ratio = (zone.occupiedCount.toFloat() / zone.capacityCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val pct = (ratio * 100f).toInt()
    val tone = floorDensityColor(zone.status)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iot_floor_card_${zone.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignNavyContainer
                    ) {
                        Text(
                            text = zone.floorCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = zone.floorName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = zone.status, toneColor = tone)
            }

            Text(
                text = zone.zoneLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LinearProgressIndicator(
                progress = { ratio },
                color = tone,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Occupancy", "ຄວາມໜາແໜ້ນ").get(lang)}: ${zone.occupiedCount}/${zone.capacityCount} ($pct%)",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = tone
                )
                Text(
                    text = "CO₂ ${zone.co2Ppm} ppm • ${zone.activeBeacons} BLE",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ClimateAutomationSummaryCard(
    lang: AppLanguage,
    zones: List<DemoHvacClimateZone>
) {
    val totalKw = zones.sumOf { it.powerDrawKw }
    val avgTemp = if (zones.isNotEmpty()) zones.map { it.currentTempC }.average() else 23.5
    val avgHum = if (zones.isNotEmpty()) zones.map { it.humidityPct }.average().toInt() else 50
    val ecoCount = zones.count { it.ecoAutomationEnabled }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText("Tower HVAC Telemetry Overview", "ພາບລວມລະບົບປັບອາກາດອາຄານ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "$ecoCount/${zones.size} Auto Eco",
                    toneColor = EmeraldOperational
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Avg Temp", "ອຸນຫະພູມສະເລ່ຍ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%.1f", avgTemp)}°C",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SapphireInfo
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Humidity", "ຄວາມຊຸ່ມ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$avgHum%",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("HVAC Load", "ພະລັງງານ HVAC").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%.1f", totalKw)} kW",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun HvacClimateZoneCard(
    lang: AppLanguage,
    zone: DemoHvacClimateZone,
    onAdjustTemp: (Double) -> Unit,
    onToggleEco: () -> Unit
) {
    val tone = when (zone.status) {
        "Eco Saving" -> EmeraldOperational
        "Thermal Alert" -> CrimsonAlert
        else -> SapphireInfo
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (zone.status == "Thermal Alert") 1.5.dp else 1.dp,
            color = if (zone.status == "Thermal Alert") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iot_hvac_card_${zone.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignNavyContainer
                    ) {
                        Text(
                            text = zone.hvacCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${zone.floorCode} • ${zone.airflowMode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignNavyLight
                    )
                }
                StatusBadge(text = zone.status, toneColor = tone)
            }

            Text(
                text = zone.zoneName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Live Current vs Target + Eco Switch row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = BiText("Ambient / Target", "ປັດຈຸບັນ / ເປົ້າໝາຍ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${String.format("%.1f", zone.currentTempC)}°C → ${String.format("%.1f", zone.targetTempC)}°C",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = tone
                        )
                        Text(
                            text = "RH ${zone.humidityPct}% • ${String.format("%.1f", zone.powerDrawKw)} kW",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Eco",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = zone.ecoAutomationEnabled,
                            onCheckedChange = { onToggleEco() },
                            modifier = Modifier.testTag("iot_hvac_eco_switch_${zone.id}")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onAdjustTemp(-0.5) },
                    enabled = zone.targetTempC > 19.0,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("iot_hvac_cooler_${zone.id}")
                ) {
                    Icon(Icons.Filled.AcUnit, contentDescription = "Decrease target temp", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("-0.5°C")
                }
                Button(
                    onClick = { onAdjustTemp(0.5) },
                    enabled = zone.targetTempC < 27.0,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("iot_hvac_warmer_${zone.id}")
                ) {
                    Icon(Icons.Filled.WbSunny, contentDescription = "Increase target temp", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("+0.5°C")
                }
            }
        }
    }
}

internal fun floorDensityColor(status: String): Color = when (status) {
    "High Density" -> CrimsonAlert
    "Optimal" -> EmeraldOperational
    else -> SapphireInfo
}
