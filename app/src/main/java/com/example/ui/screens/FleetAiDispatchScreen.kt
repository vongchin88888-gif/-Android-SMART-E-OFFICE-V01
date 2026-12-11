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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class FleetAiTab(val label: BiText, val icon: ImageVector) {
    MAINT_ROUTING(
        BiText("Predictive Routing", "ເສັ້ນທາງບຳລຸງຮັກສາ"),
        Icons.Filled.AltRoute
    ),
    AUTO_DISPATCH(
        BiText("Auto Dispatch", "ຈັດສົ່ງອັດຕະໂນມັດ"),
        Icons.Filled.AutoMode
    ),
    FUEL_ANALYTICS(
        BiText("Fuel Analytics", "ວິເຄາະນ້ຳມັນ"),
        Icons.Filled.LocalGasStation
    )
}

/**
 * Module 18 — Enterprise Fleet AI & Automated Dispatch Screen.
 * Features Predictive Maintenance Routing, Autonomous Driver Assignment Optimization,
 * and Fuel Efficiency Analytics for LHSE transport fleet operations.
 */
@Composable
fun FleetAiDispatchWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(FleetAiTab.MAINT_ROUTING) }
    var selectedRouteId by remember { mutableStateOf(state.fleetPredictiveRoutes.firstOrNull()?.id ?: "fmr-1") }
    var selectedFuelId by remember { mutableStateOf(state.fleetFuelMetrics.firstOrNull()?.id ?: "ffm-1") }

    BackHandler(enabled = activeTab != FleetAiTab.MAINT_ROUTING) {
        activeTab = FleetAiTab.MAINT_ROUTING
    }

    val avgKmL = remember(state.fleetFuelMetrics) {
        if (state.fleetFuelMetrics.isEmpty()) 0.0
        else state.fleetFuelMetrics.map { it.avgKmPerLiter }.average()
    }
    val avgMatchPct = remember(state.autoDispatchAssignments) {
        if (state.autoDispatchAssignments.isEmpty()) 0
        else state.autoDispatchAssignments.map { it.aiMatchScorePct }.average().toInt()
    }
    val pendingRoutesCount = remember(state.fleetPredictiveRoutes) {
        state.fleetPredictiveRoutes.count { it.status == "Routing Suggested" }
    }
    val queuedDispatchesCount = remember(state.autoDispatchAssignments) {
        state.autoDispatchAssignments.count { it.status == "AI Proposed" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fleet_ai_dispatch_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            FleetAiHeroHeaderCard(
                lang = lang,
                autoPilotEnabled = state.fleetAutoPilotEnabled,
                pendingRoutesCount = pendingRoutesCount,
                avgMatchPct = avgMatchPct,
                avgKmL = avgKmL,
                queuedDispatchesCount = queuedDispatchesCount,
                onToggleAutoPilot = { vm.toggleFleetAutoPilot() },
                onRunAutonomousRebalance = { vm.runAutonomousFleetRebalance() }
            )
        }

        item {
            FleetAiTabPillBar(
                lang = lang,
                activeTab = activeTab,
                onSelect = { activeTab = it }
            )
        }

        when (activeTab) {
            FleetAiTab.MAINT_ROUTING -> {
                item {
                    SectionHeaderRow(
                        title = BiText("Predictive Maintenance Routing", "ເສັ້ນທາງບຳລຸງຮັກສາຄາດຄະເນລ່ວງໜ້າ").get(lang),
                        subtitle = BiText(
                            "OBD-II telemetry reroutes vehicles to nearby certified service bays before breakdown",
                            "ເຊັນເຊີ OBD-II ແນະນຳເສັ້ນທາງເຂົ້າອູ່ມາດຕະຖານໃກ້ຄຽງກ່ອນເກີດເຫດລົດເສຍ"
                        ).get(lang)
                    )
                }

                item {
                    PredictiveServiceCorridorMapCard(
                        lang = lang,
                        routes = state.fleetPredictiveRoutes,
                        selectedRouteId = selectedRouteId,
                        onSelectRoute = { selectedRouteId = it }
                    )
                }

                items(state.fleetPredictiveRoutes, key = { it.id }) { route ->
                    PredictiveMaintRouteCard(
                        lang = lang,
                        route = route,
                        isSelected = route.id == selectedRouteId,
                        onSelect = { selectedRouteId = route.id },
                        onAction = { vm.approvePredictiveMaintRoute(route) }
                    )
                }
            }

            FleetAiTab.AUTO_DISPATCH -> {
                item {
                    SectionHeaderRow(
                        title = BiText("Autonomous Driver Assignment", "ການຈັດສັນຄົນຂັບອັດຕະໂນມັດ AI").get(lang),
                        subtitle = BiText(
                            "Multi-factor VRP matching: proximity, fatigue rest compliance & powertrain fit",
                            "ຄຳນວນຈັບຄູ່ດ້ວຍໄລຍະທາງ, ຊົ່ວໂມງພັກຜ່ອນຄົນຂັບ ແລະ ປະເພດລົດທີ່ເໝາະສົມ"
                        ).get(lang)
                    )
                }

                item {
                    AutonomousMatchingEngineCard(
                        lang = lang,
                        assignments = state.autoDispatchAssignments,
                        autoPilotEnabled = state.fleetAutoPilotEnabled,
                        onRunAutoDispatchAll = { vm.runAutonomousFleetRebalance() }
                    )
                }

                items(state.autoDispatchAssignments, key = { it.id }) { assignment ->
                    AutoDispatchAssignmentCard(
                        lang = lang,
                        assignment = assignment,
                        onAdvance = { vm.executeAutoDispatch(assignment) }
                    )
                }
            }

            FleetAiTab.FUEL_ANALYTICS -> {
                item {
                    SectionHeaderRow(
                        title = BiText("Fuel Efficiency Analytics", "ການວິເຄາະປະສິດທິພາບນ້ຳມັນເຊື້ອໄຟ").get(lang),
                        subtitle = BiText(
                            "6-month km/L benchmarking, engine idle tracking & AI eco-driving coaching",
                            "ປຽບທຽບອັດຕາສິ້ນເປືອງ 6 ເດືອນ, ຕິດຕາມເວລາຈອດຕິດເຄື່ອງ ແລະ ແນະນຳຂັບຂີ່ປະຢັດ"
                        ).get(lang)
                    )
                }

                item {
                    FleetFuelTrendChartCard(
                        lang = lang,
                        metrics = state.fleetFuelMetrics,
                        selectedMetricId = selectedFuelId,
                        onSelectMetric = { selectedFuelId = it }
                    )
                }

                items(state.fleetFuelMetrics, key = { it.id }) { metric ->
                    FleetFuelVehicleCard(
                        lang = lang,
                        metric = metric,
                        isSelected = metric.id == selectedFuelId,
                        onSelect = { selectedFuelId = metric.id },
                        onPushCoaching = { vm.applyEcoFuelCoaching(metric) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun FleetAiHeroHeaderCard(
    lang: AppLanguage,
    autoPilotEnabled: Boolean,
    pendingRoutesCount: Int,
    avgMatchPct: Int,
    avgKmL: Double,
    queuedDispatchesCount: Int,
    onToggleAutoPilot: () -> Unit,
    onRunAutonomousRebalance: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_ai_hero_card"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy, SovereignNavyLight)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SovereignGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoMode,
                            contentDescription = "Fleet AI Engine",
                            tint = SovereignGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "MODULE 18 • LHSE FLEET AI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = BiText(
                                "Enterprise Fleet AI & Auto-Dispatch",
                                "AI ຄຸ້ມຄອງກອງລົດ & ຈັດສົ່ງອັດຕະໂນມັດ"
                            ).get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusBadge(
                    text = if (autoPilotEnabled) {
                        BiText("AI AUTO", "AI ອັດຕະໂນມັດ").get(lang)
                    } else {
                        BiText("MANUAL", "ຄຸມດ້ວຍມື").get(lang)
                    },
                    toneColor = if (autoPilotEnabled) EmeraldOperational else AmberWarning
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FleetHeroMiniStat(
                    modifier = Modifier.weight(1f),
                    label = BiText("Maint Alerts", "ແຈ້ງເຕືອນສ້ອມ").get(lang),
                    value = "$pendingRoutesCount",
                    tone = if (pendingRoutesCount > 0) AmberWarning else EmeraldOperational
                )
                FleetHeroMiniStat(
                    modifier = Modifier.weight(1f),
                    label = BiText("AI Match Avg", "ຄວາມແມ່ນຍຳ AI").get(lang),
                    value = "$avgMatchPct%",
                    tone = SapphireInfo
                )
                FleetHeroMiniStat(
                    modifier = Modifier.weight(1f),
                    label = BiText("Fleet Avg", "ອັດຕາສະເລ່ຍ").get(lang),
                    value = "${"%.1f".format(avgKmL)} km/L",
                    tone = EmeraldOperational
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = autoPilotEnabled,
                        onCheckedChange = { onToggleAutoPilot() },
                        modifier = Modifier.testTag("fleet_autopilot_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SovereignNavyDeep,
                            checkedTrackColor = SovereignGold
                        )
                    )
                    Column {
                        Text(
                            text = BiText("Auto-Pilot Dispatch", "ໂໝດຈັດສົ່ງອັດຕະໂນມັດ").get(lang),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = BiText("$queuedDispatchesCount mission(s) queued", "ລໍຖ້າຈັດສົ່ງ $queuedDispatchesCount ລາຍການ").get(lang),
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.72f))
                        )
                    }
                }

                Button(
                    onClick = onRunAutonomousRebalance,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fleet_ai_rebalance_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlashOn,
                        contentDescription = "Run AI Dispatch",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText("Optimize", "ປັບອັດຕະໂນມັດ").get(lang),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FleetHeroMiniStat(
    modifier: Modifier,
    label: String,
    value: String,
    tone: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.72f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = tone,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FleetAiTabPillBar(
    lang: AppLanguage,
    activeTab: FleetAiTab,
    onSelect: (FleetAiTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FleetAiTab.entries.forEach { tab ->
            val selected = tab == activeTab
            FilterChip(
                selected = selected,
                onClick = { onSelect(tab) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fleet_ai_tab_${tab.name.lowercase()}"),
                leadingIcon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label.get(lang),
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.label.get(lang),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SovereignNavy,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = SovereignGold
                )
            )
        }
    }
}

@Composable
private fun PredictiveServiceCorridorMapCard(
    lang: AppLanguage,
    routes: List<DemoFleetPredictiveRoute>,
    selectedRouteId: String,
    onSelectRoute: (String) -> Unit
) {
    val selectedRoute = routes.firstOrNull { it.id == selectedRouteId } ?: routes.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_predictive_corridor_map"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Column {
                    Text(
                        text = BiText("Vientiane Live Service Corridor Map", "ແຜນທີ່ເສັ້ນທາງສ້ອມແປງນະຄອນຫຼວງວຽງຈັນ").get(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = selectedRoute?.let {
                            "${it.vehiclePlate} -> ${it.recommendedWorkshop} (+${it.detourKm} km)"
                        } ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = MonoFontFamily
                        )
                    )
                }
                StatusBadge(
                    text = BiText("OBD-II LIVE", "OBD-II ສົດ").get(lang),
                    toneColor = EmeraldOperational
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SovereignNavyDeep)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle telemetry coordinate grid
                    val gridColor = Color.White.copy(alpha = 0.08f)
                    for (i in 1..5) {
                        drawLine(gridColor, Offset(w * i / 6f, 0f), Offset(w * i / 6f, h), strokeWidth = 1f)
                    }
                    for (j in 1..3) {
                        drawLine(gridColor, Offset(0f, h * j / 4f), Offset(w, h * j / 4f), strokeWidth = 1f)
                    }

                    // Major Vientiane road corridor arteries
                    val roadColor = SapphireInfo.copy(alpha = 0.24f)
                    drawLine(roadColor, Offset(w * 0.08f, h * 0.65f), Offset(w * 0.92f, h * 0.35f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(roadColor, Offset(w * 0.48f, h * 0.08f), Offset(w * 0.52f, h * 0.92f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(roadColor, Offset(w * 0.16f, h * 0.24f), Offset(w * 0.84f, h * 0.72f), strokeWidth = 4f, cap = StrokeCap.Round)

                    // Draw all predictive routing vectors
                    routes.forEach { r ->
                        val isSel = r.id == selectedRouteId
                        val start = Offset(w * r.vehicleNormX, h * r.vehicleNormY)
                        val end = Offset(w * r.workshopNormX, h * r.workshopNormY)
                        val tone = when {
                            r.status == "Serviced" -> EmeraldOperational
                            r.healthRiskPct >= 80 -> CrimsonAlert
                            r.healthRiskPct >= 65 -> AmberWarning
                            else -> SapphireInfo
                        }

                        drawLine(
                            color = if (isSel) SovereignGold else tone.copy(alpha = 0.45f),
                            start = start,
                            end = end,
                            strokeWidth = if (isSel) 5f else 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            cap = StrokeCap.Round
                        )

                        // Workshop Bay Marker (Square/Ring)
                        drawCircle(
                            color = Color.White.copy(alpha = if (isSel) 0.95f else 0.55f),
                            radius = if (isSel) 10f else 7f,
                            center = end,
                            style = Stroke(width = 2.5f)
                        )
                        drawCircle(
                            color = EmeraldOperational,
                            radius = if (isSel) 5f else 3.5f,
                            center = end
                        )

                        // Vehicle Pin with halo
                        if (isSel) {
                            drawCircle(
                                color = tone.copy(alpha = 0.28f),
                                radius = 22f,
                                center = start
                            )
                        }
                        drawCircle(
                            color = tone,
                            radius = if (isSel) 10f else 7f,
                            center = start
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.5f,
                            center = start
                        )
                    }
                }

                // Legend overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapLegendDot(CrimsonAlert, BiText("Critical", "ສ່ຽງສູງ").get(lang))
                    MapLegendDot(AmberWarning, BiText("Warn", "ເຕືອນ").get(lang))
                    MapLegendDot(EmeraldOperational, BiText("Service Bay", "ອູ່ມາດຕະຖານ").get(lang))
                }
            }

            // Vehicle quick selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                routes.forEach { r ->
                    val sel = r.id == selectedRouteId
                    AssistChip(
                        onClick = { onSelectRoute(r.id) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fleet_map_chip_${r.id}"),
                        label = {
                            Text(
                                text = r.vehiclePlate.removeSuffix(" (DEMO)"),
                                fontFamily = MonoFontFamily,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (sel) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = if (sel) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
        )
    }
}

@Composable
private fun PredictiveMaintRouteCard(
    lang: AppLanguage,
    route: DemoFleetPredictiveRoute,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onAction: () -> Unit
) {
    val riskTone = when {
        route.status == "Serviced" -> EmeraldOperational
        route.healthRiskPct >= 80 -> CrimsonAlert
        route.healthRiskPct >= 65 -> AmberWarning
        else -> SapphireInfo
    }

    Card(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_maint_route_card_${route.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${route.routeCode} • ${route.vehiclePlate}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            color = SapphireInfo,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = route.vehicleModel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = route.subsystemAlert,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                StatusBadge(text = route.status, toneColor = riskTone)
            }

            // Failure Risk Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = BiText("AI Failure Risk Index", "ດັດຊະນີຄວາມສ່ຽງເສຍຫາຍ AI").get(lang),
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "${route.healthRiskPct}% • ~${route.kmToFailure} km RUL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = riskTone
                        )
                    )
                }
                LinearProgressIndicator(
                    progress = { (route.healthRiskPct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = riskTone,
                    trackColor = riskTone.copy(alpha = 0.16f)
                )
            }

            // Workshop routing details
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("Recommended Service Bay", "ອູ່ສ້ອມແປງທີ່ແນະນຳ").get(lang),
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = route.recommendedWorkshop,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = BiText(
                                "+${route.detourKm} km detour • Saves ~${route.downtimeSavedHrs}h downtime • Driver: ${route.driverName}",
                                "ອ້ອມ +${route.detourKm} ກມ • ຫຼຸດເວລາຈອດ ${route.downtimeSavedHrs} ຊມ • ຄົນຂັບ: ${route.driverName}"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }

            if (route.status != "Serviced") {
                Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fleet_maint_route_action_${route.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (route.status == "Routing Suggested") SovereignNavy else EmeraldOperational
                    )
                ) {
                    Icon(
                        imageVector = if (route.status == "Routing Suggested") Icons.Filled.Build else Icons.Filled.CheckCircle,
                        contentDescription = "Route Maintenance Action",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (route.status == "Routing Suggested") {
                            BiText("Approve Detour & Reserve Bay", "ອະນຸມັດເສັ້ນທາງ & ຈອງຊ່ອງສ້ອມ").get(lang)
                        } else {
                            BiText("Mark Preventive Service Completed", "ຢືນຢັນການບຳລຸງຮັກສາສຳເລັດ").get(lang)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
