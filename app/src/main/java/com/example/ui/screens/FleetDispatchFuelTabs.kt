package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

/**
 * Tab 2 & Tab 3 components for Module 18 — Enterprise Fleet AI & Automated Dispatch:
 * - Autonomous Driver Assignment Optimization (VRP solver cards & weights)
 * - Fuel Efficiency Analytics (6-month km/L Canvas benchmark chart & eco-coaching)
 */
@Composable
fun AutonomousMatchingEngineCard(
    lang: AppLanguage,
    assignments: List<DemoAutoDispatchAssignment>,
    autoPilotEnabled: Boolean,
    onRunAutoDispatchAll: () -> Unit
) {
    val proposedCount = assignments.count { it.status == "AI Proposed" }
    val totalCo2Saved = assignments.sumOf { it.co2SavedKg }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_matching_engine_card"),
        shape = RoundedCornerShape(16.dp),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Hub,
                        contentDescription = "Autonomous Matching Solver",
                        tint = SapphireInfo
                    )
                    Text(
                        text = BiText("AI VRP Scoring Weights", "ນ້ຳໜັກການຄຳນວນຈັບຄູ່ AI").get(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                StatusBadge(
                    text = BiText("-${"%.1f".format(totalCo2Saved)} kg CO2", "-${"%.1f".format(totalCo2Saved)} kg CO2").get(lang),
                    toneColor = EmeraldOperational
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SolverWeightPill(Modifier.weight(1f), BiText("Proximity", "ໄລຍະໃກ້").get(lang), "35%", SapphireInfo)
                SolverWeightPill(Modifier.weight(1f), BiText("Driver Rest", "ເວລາພັກ").get(lang), "30%", EmeraldOperational)
                SolverWeightPill(Modifier.weight(1f), BiText("Fuel Fit", "ປະຢັດນ້ຳມັນ").get(lang), "20%", SovereignGold)
                SolverWeightPill(Modifier.weight(1f), BiText("SLA Priority", "ບຸລິມະສິດ").get(lang), "15%", SovereignNavyLight)
            }

            if (proposedCount > 0) {
                Button(
                    onClick = onRunAutoDispatchAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fleet_auto_dispatch_all_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoMode,
                        contentDescription = "Auto-Dispatch All",
                        tint = SovereignGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = BiText(
                            "Auto-Dispatch All $proposedCount Queued Missions",
                            "ປ່ອຍລົດອັດຕະໂນມັດທັງໝົດ $proposedCount ລາຍການ"
                        ).get(lang),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = BiText(
                        if (autoPilotEnabled) "Auto-Pilot Active • All queued transport missions dispatched." else "All current missions dispatched.",
                        if (autoPilotEnabled) "ໂໝດອັດຕະໂນມັດເປີດຢູ່ • ຈັດສົ່ງທຸກລາຍການແລ້ວ." else "ຈັດສົ່ງທຸກລາຍການປັດຈຸບັນແລ້ວ."
                    ).get(lang),
                    style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOperational, fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
private fun SolverWeightPill(
    modifier: Modifier,
    label: String,
    weightPct: String,
    tone: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = tone.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weightPct,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = tone
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AutoDispatchAssignmentCard(
    lang: AppLanguage,
    assignment: DemoAutoDispatchAssignment,
    onAdvance: () -> Unit
) {
    val statusTone = when (assignment.status) {
        "Completed" -> EmeraldOperational
        "In Transit" -> SapphireInfo
        "Auto-Dispatched" -> SovereignGold
        else -> AmberWarning
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_dispatch_card_${assignment.id}"),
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${assignment.dispatchCode} • ${assignment.departmentCode}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = SapphireInfo,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmeraldOperational.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${assignment.aiMatchScorePct}% AI MATCH",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldOperational
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = assignment.tripTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${assignment.originLabel} -> ${assignment.destinationLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                StatusBadge(text = assignment.status, toneColor = statusTone)
            }

            // Driver & Vehicle Assignment Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonPinCircle,
                                contentDescription = "Assigned Driver",
                                tint = SovereignNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${assignment.recommendedDriver} • ${assignment.assignedPlate}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                        Text(
                            text = "${assignment.distanceKm} km",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = BiText("Rest: ${assignment.restHoursVerified}h", "ພັກ: ${assignment.restHoursVerified}ຊມ").get(lang),
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOperational, fontFamily = MonoFontFamily)
                        )
                        Text(
                            text = BiText("Deadhead: ${assignment.driverProximityKm} km", "ໄລຍະຮັບ: ${assignment.driverProximityKm} ກມ").get(lang),
                            style = MaterialTheme.typography.labelSmall.copy(color = SapphireInfo, fontFamily = MonoFontFamily)
                        )
                        Text(
                            text = BiText("Est. ${assignment.estimatedFuelLiters}L", "ຄາດຄະເນ ${assignment.estimatedFuelLiters}L").get(lang),
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = MonoFontFamily)
                        )
                    }

                    Text(
                        text = assignment.optimizationReason,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            if (assignment.status != "Completed") {
                val buttonLabel = when (assignment.status) {
                    "AI Proposed" -> BiText("Confirm Autonomous Dispatch", "ຢືນຢັນຈັດສົ່ງອັດຕະໂນມັດ").get(lang)
                    "Auto-Dispatched" -> BiText("Start Live Transit Telemetry", "ເລີ່ມຕິດຕາມການເດີນທາງ").get(lang)
                    else -> BiText("Complete Trip & Log Fuel", "ສຳເລັດພາລະກິດ & ບັນທຶກນ້ຳມັນ").get(lang)
                }
                Button(
                    onClick = onAdvance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fleet_dispatch_action_${assignment.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (assignment.status) {
                            "AI Proposed" -> SovereignNavy
                            "Auto-Dispatched" -> SapphireInfo
                            else -> EmeraldOperational
                        }
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = buttonLabel,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = buttonLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FleetFuelTrendChartCard(
    lang: AppLanguage,
    metrics: List<DemoFleetFuelMetric>,
    selectedMetricId: String,
    onSelectMetric: (String) -> Unit
) {
    val selected = metrics.firstOrNull { it.id == selectedMetricId } ?: metrics.firstOrNull()
    val totalMonthlySpend = metrics.sumOf { it.monthlyFuelCostMlak }
    val totalMonthlyLiters = metrics.sumOf { it.monthlyFuelLiters }
    val monthLabels = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_fuel_trend_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = BiText("6-Month Fuel Economy Trend (km/L)", "ທ່າອ່ຽງການປະຢັດນ້ຳມັນ 6 ເດືອນ (km/L)").get(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = BiText(
                            "Total Spend: ${"%.2f".format(totalMonthlySpend)}M LAK • ${"%.0f".format(totalMonthlyLiters)} L/mo",
                            "ຄ່ານ້ຳມັນລວມ: ${"%.2f".format(totalMonthlySpend)}M ກີບ • ${"%.0f".format(totalMonthlyLiters)} ລິດ/ເດືອນ"
                        ).get(lang),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = MonoFontFamily
                        )
                    )
                }
                selected?.let {
                    StatusBadge(
                        text = "${"%.1f".format(it.avgKmPerLiter)} km/L",
                        toneColor = if (it.avgKmPerLiter >= it.targetKmPerLiter) EmeraldOperational else AmberWarning
                    )
                }
            }

            if (selected != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SovereignNavyDeep)
                        .padding(14.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val values = selected.monthlyTrendKmL
                        if (values.size >= 2) {
                            val minVal = (minOf(values.min(), selected.targetKmPerLiter.toFloat()) - 1.5f).coerceAtLeast(4f)
                            val maxVal = maxOf(values.max(), selected.targetKmPerLiter.toFloat()) + 1.5f
                            val range = (maxVal - minVal).coerceAtLeast(1f)
                            val w = size.width
                            val h = size.height - 16f

                            // Horizontal guides
                            for (i in 0..3) {
                                val y = h * i / 3f
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1f
                                )
                            }

                            // Target benchmark dashed line
                            val targetY = h * (1f - (selected.targetKmPerLiter.toFloat() - minVal) / range)
                            drawLine(
                                color = SovereignGold,
                                start = Offset(0f, targetY),
                                end = Offset(w, targetY),
                                strokeWidth = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )

                            // Trend path
                            val path = Path()
                            val points = values.mapIndexed { idx, v ->
                                val x = w * idx / (values.size - 1).toFloat()
                                val y = h * (1f - (v - minVal) / range)
                                Offset(x, y)
                            }
                            points.forEachIndexed { idx, pt ->
                                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                            }
                            drawPath(
                                path = path,
                                color = EmeraldOperational,
                                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            points.forEach { pt ->
                                drawCircle(color = SovereignNavyDeep, radius = 8f, center = pt)
                                drawCircle(color = EmeraldOperational, radius = 5.5f, center = pt)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "— Target ${selected.targetKmPerLiter} km/L",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SovereignGold,
                                fontFamily = MonoFontFamily
                            )
                        )
                    }
                }

                // Month labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    monthLabels.forEach { m ->
                        Text(
                            text = m,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Vehicle filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                metrics.forEach { m ->
                    val sel = m.id == selectedMetricId
                    AssistChip(
                        onClick = { onSelectMetric(m.id) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fleet_fuel_chip_${m.id}"),
                        label = {
                            Text(
                                text = m.vehiclePlate.removeSuffix(" (DEMO)"),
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
fun FleetFuelVehicleCard(
    lang: AppLanguage,
    metric: DemoFleetFuelMetric,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPushCoaching: () -> Unit
) {
    val meetsTarget = metric.avgKmPerLiter >= metric.targetKmPerLiter
    val ecoTone = when {
        metric.ecoDrivingScore >= 90 -> EmeraldOperational
        metric.ecoDrivingScore >= 80 -> SapphireInfo
        else -> AmberWarning
    }

    Card(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fleet_fuel_card_${metric.id}"),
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
                        text = "${metric.vehiclePlate} • ${metric.powertrain}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            color = SapphireInfo,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = metric.vehicleModel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                StatusBadge(
                    text = "ECO ${metric.ecoDrivingScore}/100",
                    toneColor = ecoTone
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FuelStatBox(
                    modifier = Modifier.weight(1f),
                    label = BiText("Economy", "ອັດຕາສິ້ນເປືອງ").get(lang),
                    value = "${metric.avgKmPerLiter} km/L",
                    tone = if (meetsTarget) EmeraldOperational else AmberWarning
                )
                FuelStatBox(
                    modifier = Modifier.weight(1f),
                    label = BiText("Idle Time", "ຈອດຕິດເຄື່ອງ").get(lang),
                    value = "${metric.idleTimePct}%",
                    tone = if (metric.idleTimePct <= 10) EmeraldOperational else CrimsonAlert
                )
                FuelStatBox(
                    modifier = Modifier.weight(1f),
                    label = BiText("Monthly Cost", "ຄ່ານ້ຳມັນ/ເດືອນ").get(lang),
                    value = "${"%.2f".format(metric.monthlyFuelCostMlak)}M",
                    tone = SovereignNavy
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText(
                        "Target: ${metric.targetKmPerLiter} km/L • ${metric.co2GramsPerKm} g CO2/km",
                        "ເປົ້າໝາຍ: ${metric.targetKmPerLiter} km/L • ${metric.co2GramsPerKm} g CO2/km"
                    ).get(lang),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = MonoFontFamily
                    )
                )

                if (metric.coachingApplied) {
                    StatusBadge(
                        text = BiText("Eco Coached", "ແນະນຳແລ້ວ").get(lang),
                        toneColor = EmeraldOperational
                    )
                }
            }

            if (!metric.coachingApplied) {
                OutlinedButton(
                    onClick = onPushCoaching,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fleet_eco_coach_btn_${metric.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldOperational)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EnergySavingsLeaf,
                        contentDescription = "Push AI Eco-Coaching",
                        tint = EmeraldOperational,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = BiText(
                            "Push AI Idle-Reduction & Eco-Route Coaching",
                            "ສົ່ງຄຳແນະນຳຫຼຸດການຈອດຕິດເຄື່ອງ & ເສັ້ນທາງປະຢັດ"
                        ).get(lang),
                        color = EmeraldOperational,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun FuelStatBox(
    modifier: Modifier,
    label: String,
    value: String,
    tone: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = tone
                ),
                maxLines = 1
            )
        }
    }
}
