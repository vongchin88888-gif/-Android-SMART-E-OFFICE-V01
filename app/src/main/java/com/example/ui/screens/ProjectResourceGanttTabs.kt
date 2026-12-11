package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

private val GANTT_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private enum class GanttViewMode(val label: BiText) {
    CHARTERS_ANNUAL(BiText("Charters (Jan–Dec)", "ໂຄງການ (ມ.ກ.–ທ.ວ.)")),
    CRITICAL_WEEKS(BiText("Milestones (W1–W24)", "ໄລຍະສຳຄັນ (W1–W24)"))
}

/**
 * Module 02 — Resource Allocation Overview Card (Tab 3).
 */
@Composable
fun ResourceCapacityOverviewCard(
    lang: AppLanguage,
    allocations: List<DemoResourceAllocation>
) {
    val avgUtil = remember(allocations) {
        if (allocations.isNotEmpty()) allocations.map { it.allocatedPct }.average().toInt() else 0
    }
    val overloadedCount = allocations.count { it.allocatedPct > 100 }
    val optimalCount = allocations.count { it.allocatedPct in 70..100 }
    val availableCount = allocations.count { it.allocatedPct < 70 }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Column {
                    Text(
                        text = BiText("Enterprise Capacity Balance", "ຄວາມສົມດຸນກຳລັງຄົນອົງກອນ").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = BiText(
                            "Threshold: 100% FTE • Leveling adjusts in ±10% increments",
                            "ເພດານ: 100% FTE • ປັບສົມດຸນເທື່ອລະ ±10%"
                        ).get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (avgUtil > 100) CrimsonContainer else SovereignNavyContainer
                ) {
                    Text(
                        text = "$avgUtil% Avg",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (avgUtil > 100) CrimsonAlert else OnSovereignNavyContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResourceStatPill(
                    label = BiText("Overloaded", "ເກີນກຳລັງ").get(lang),
                    count = overloadedCount,
                    tone = CrimsonAlert,
                    modifier = Modifier.weight(1f)
                )
                ResourceStatPill(
                    label = BiText("Optimal", "ເໝາະສົມ").get(lang),
                    count = optimalCount,
                    tone = EmeraldOperational,
                    modifier = Modifier.weight(1f)
                )
                ResourceStatPill(
                    label = BiText("Available", "ວ່າງພ້ອມໃຊ້").get(lang),
                    count = availableCount,
                    tone = SapphireInfo,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResourceStatPill(
    label: String,
    count: Int,
    tone: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tone.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = tone
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Module 02 — Resource Allocation Card with Canvas 100% Threshold Gauge and ±10% Leveling Controls.
 */
@Composable
fun ResourceAllocationCard(
    lang: AppLanguage,
    allocation: DemoResourceAllocation,
    onAdjust: (Int) -> Unit
) {
    val tone = when {
        allocation.allocatedPct > 100 -> CrimsonAlert
        allocation.allocatedPct < 70 -> SapphireInfo
        else -> EmeraldOperational
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val markerColor = MaterialTheme.colorScheme.onSurface

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (allocation.allocatedPct > 100) 1.5.dp else 1.dp,
            color = if (allocation.allocatedPct > 100) CrimsonAlert.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_resource_card_${allocation.id}")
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
                            text = allocation.allocationCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = allocation.departmentCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusBadge(text = allocation.status, toneColor = tone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = allocation.resourceName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = allocation.roleTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${BiText("Assigned", "ມອບໝາຍໃຫ້").get(lang)}: ${allocation.assignedProjectCode} • ${allocation.assignedProjectTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SovereignNavyLight
                )
            }

            // Canvas utilization meter scaled 0..120% with 100% threshold marker
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = BiText("Allocation vs 100% FTE Ceiling", "ການຈັດສັນທຽບເພດານ 100% FTE").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${allocation.allocatedPct}% / ${allocation.capacityPct}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = tone
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                ) {
                    val barHeight = 10.dp.toPx()
                    val topY = (size.height - barHeight) / 2f
                    val maxScale = 120f
                    val thresholdX = size.width * (100f / maxScale)
                    val fillWidth = (size.width * (allocation.allocatedPct.coerceIn(0, 120) / maxScale))

                    // Track
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(0f, topY),
                        size = Size(size.width, barHeight),
                        cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)
                    )
                    // Utilization fill
                    if (fillWidth > 0f) {
                        drawRoundRect(
                            color = tone,
                            topLeft = Offset(0f, topY),
                            size = Size(fillWidth, barHeight),
                            cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)
                        )
                    }
                    // 100% vertical threshold marker
                    drawLine(
                        color = markerColor,
                        start = Offset(thresholdX, 0f),
                        end = Offset(thresholdX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onAdjust(-10) },
                    enabled = allocation.allocatedPct > 20,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ppm_res_minus_${allocation.id}")
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Reduce load 10%", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(BiText("-10% Offload", "ຫຼຸດ -10%").get(lang))
                }
                Button(
                    onClick = { onAdjust(10) },
                    enabled = allocation.allocatedPct < 120,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ppm_res_plus_${allocation.id}")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase load 10%", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(BiText("+10% Assign", "ເພີ່ມ +10%").get(lang))
                }
            }
        }
    }
}

/**
 * Module 02 — Executive Gantt Chart Card (Tab 4).
 * Supports Annual Charters (Jan–Dec) and Critical-Path Milestones (W1–W24)
 * with horizontally scrollable Canvas timeline, Today marker, and interactive row inspector.
 */
@Composable
fun PortfolioGanttChartCard(
    lang: AppLanguage,
    charters: List<DemoProjectCharter>,
    milestones: List<DemoProjectMilestone>,
    onApproveCharter: (DemoProjectCharter) -> Unit,
    onAdvanceMilestone: (DemoProjectMilestone) -> Unit
) {
    var mode by remember { mutableStateOf(GanttViewMode.CHARTERS_ANNUAL) }
    var selectedCharterId by remember(charters) { mutableStateOf(charters.firstOrNull()?.id) }
    var selectedMilestoneId by remember(milestones) { mutableStateOf(milestones.firstOrNull()?.id) }

    val selectedCharter = charters.firstOrNull { it.id == selectedCharterId } ?: charters.firstOrNull()
    val selectedMilestone = milestones.firstOrNull { it.id == selectedMilestoneId } ?: milestones.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Dark executive Gantt panel
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SovereignNavyDeep,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ppm_gantt_card")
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
                            text = BiText("MASTER GANTT SCHEDULE", "ຕາຕະລາງ GANTT ແຜນແມ່ບົດ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText("FY2026 Portfolio Roadmap", "ແຜນທີ່ໂຄງການປີ 2026").get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AmberWarning.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (mode == GanttViewMode.CHARTERS_ANNUAL) "Today: Dec" else "Now: W12",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Mode Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GanttViewMode.entries.forEach { entry ->
                        val active = mode == entry
                        Surface(
                            onClick = { mode = entry },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SovereignGold else Color.White.copy(alpha = 0.08f),
                            contentColor = if (active) SovereignNavyDeep else Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (active) SovereignGoldBright else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ppm_gantt_mode_${entry.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = entry.label.get(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Legend row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GanttLegendDot(color = EmeraldOperational, label = BiText("Completed", "ສຳເລັດ").get(lang))
                    GanttLegendDot(color = SapphireInfo, label = BiText("On Track", "ຕາມແຜນ").get(lang))
                    GanttLegendDot(color = AmberWarning, label = BiText("At Risk", "ສ່ຽງ").get(lang))
                    GanttLegendDot(color = CrimsonAlert, label = BiText("Delayed / Critical", "ລ່າຊ້າ/ວິກິດ").get(lang))
                }

                // Horizontally scrollable Gantt chart area
                val scrollState = rememberScrollState()
                val timelineWidth = if (mode == GanttViewMode.CHARTERS_ANNUAL) 560.dp else 640.dp

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                ) {
                    // Time axis header
                    Row(
                        modifier = Modifier
                            .width(126.dp + timelineWidth)
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (mode == GanttViewMode.CHARTERS_ANNUAL) {
                                BiText("PROJECT", "ໂຄງການ").get(lang)
                            } else {
                                BiText("MILESTONE", "ໄລຍະສຳຄັນ").get(lang)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.width(126.dp)
                        )
                        if (mode == GanttViewMode.CHARTERS_ANNUAL) {
                            Row(modifier = Modifier.width(timelineWidth)) {
                                GANTT_MONTHS.forEach { m ->
                                    Text(
                                        text = m,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = if (m == "Dec") SovereignGoldBright else Color.White.copy(alpha = 0.7f),
                                        fontWeight = if (m == "Dec") FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Row(modifier = Modifier.width(timelineWidth)) {
                                (1..24 step 2).forEach { w ->
                                    Text(
                                        text = "W$w",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = if (w == 11) SovereignGoldBright else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.width(126.dp + timelineWidth)
                    )

                    Spacer(Modifier.height(6.dp))

                    if (mode == GanttViewMode.CHARTERS_ANNUAL) {
                        charters.forEach { charter ->
                            val isSelected = charter.id == selectedCharter?.id
                            val barColor = ppmHealthColor(charter.healthStatus)
                            val startFrac = (charter.startMonthIdx.coerceIn(0, 11) / 12f)
                            val endFrac = ((charter.endMonthIdx.coerceIn(charter.startMonthIdx, 11) + 1) / 12f)
                            val todayFrac = 11.35f / 12f

                            GanttTimelineRow(
                                code = charter.projectCode,
                                subtitle = charter.departmentCode,
                                progressPct = charter.progressPct,
                                barColor = barColor,
                                startFraction = startFrac,
                                endFraction = endFrac,
                                todayFraction = todayFrac,
                                gridDivisions = 12,
                                highlightCritical = !charter.charterApproved,
                                isSelected = isSelected,
                                timelineWidth = timelineWidth,
                                testTagName = "ppm_gantt_charter_row_${charter.id}",
                                onClick = { selectedCharterId = charter.id }
                            )
                        }
                    } else {
                        milestones.forEach { ms ->
                            val isSelected = ms.id == selectedMilestone?.id
                            val barColor = ppmMilestoneColor(ms.status)
                            val startFrac = ((ms.startWeek - 1).coerceIn(0, 23) / 24f)
                            val endFrac = ((ms.startWeek - 1 + ms.durationWeeks).coerceIn(ms.startWeek, 24) / 24f)
                            val todayFrac = 11.5f / 24f

                            GanttTimelineRow(
                                code = ms.milestoneCode,
                                subtitle = ms.projectCode.takeLast(3),
                                progressPct = ms.progressPct,
                                barColor = barColor,
                                startFraction = startFrac,
                                endFraction = endFrac,
                                todayFraction = todayFrac,
                                gridDivisions = 12,
                                highlightCritical = ms.isCriticalPath,
                                isSelected = isSelected,
                                timelineWidth = timelineWidth,
                                testTagName = "ppm_gantt_ms_row_${ms.id}",
                                onClick = { selectedMilestoneId = ms.id }
                            )
                        }
                    }
                }
            }
        }

        // Interactive Selected Row Executive Inspector Card
        if (mode == GanttViewMode.CHARTERS_ANNUAL && selectedCharter != null) {
            SelectedGanttCharterInspector(
                lang = lang,
                charter = selectedCharter,
                onApprove = { onApproveCharter(selectedCharter) }
            )
        } else if (mode == GanttViewMode.CRITICAL_WEEKS && selectedMilestone != null) {
            SelectedGanttMilestoneInspector(
                lang = lang,
                milestone = selectedMilestone,
                onAdvance = { onAdvanceMilestone(selectedMilestone) }
            )
        }
    }
}

@Composable
private fun GanttTimelineRow(
    code: String,
    subtitle: String,
    progressPct: Int,
    barColor: Color,
    startFraction: Float,
    endFraction: Float,
    todayFraction: Float,
    gridDivisions: Int,
    highlightCritical: Boolean,
    isSelected: Boolean,
    timelineWidth: androidx.compose.ui.unit.Dp,
    testTagName: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .width(126.dp + timelineWidth)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.width(122.dp)) {
            Text(
                text = code,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) SovereignGoldBright else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$subtitle • $progressPct%",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1
            )
        }

        Canvas(
            modifier = Modifier
                .width(timelineWidth)
                .height(32.dp)
        ) {
            // Vertical grid lines
            val step = size.width / gridDivisions.toFloat()
            for (i in 0..gridDivisions) {
                val x = i * step
                drawLine(
                    color = Color.White.copy(alpha = 0.1f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Bar bounds
            val barLeft = size.width * startFraction
            val barWidth = (size.width * (endFraction - startFraction)).coerceAtLeast(18.dp.toPx())
            val barHeight = 20.dp.toPx()
            val barTop = (size.height - barHeight) / 2f
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            // Base translucent duration bar
            drawRoundRect(
                color = barColor.copy(alpha = 0.34f),
                topLeft = Offset(barLeft, barTop),
                size = Size(barWidth, barHeight),
                cornerRadius = corner
            )

            // Progress fill inside duration bar
            val fillWidth = (barWidth * (progressPct / 100f).coerceIn(0f, 1f))
            if (fillWidth > 2f) {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(barLeft, barTop),
                    size = Size(fillWidth, barHeight),
                    cornerRadius = corner
                )
            }

            // Critical-path or selected highlight outline
            if (highlightCritical || isSelected) {
                drawRoundRect(
                    color = if (isSelected) SovereignGoldBright else CrimsonAlert,
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Today reference marker line
            val todayX = size.width * todayFraction
            drawLine(
                color = SovereignGoldBright,
                start = Offset(todayX, 0f),
                end = Offset(todayX, size.height),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
        }
    }
}

@Composable
private fun GanttLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun SelectedGanttCharterInspector(
    lang: AppLanguage,
    charter: DemoProjectCharter,
    onApprove: () -> Unit
) {
    val startM = GANTT_MONTHS.getOrElse(charter.startMonthIdx.coerceIn(0, 11)) { "Jan" }
    val endM = GANTT_MONTHS.getOrElse(charter.endMonthIdx.coerceIn(0, 11)) { "Dec" }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignNavy),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_gantt_selected_charter")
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
                Text(
                    text = "${charter.projectCode} • $startM – $endM 2026",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = charter.healthStatus, toneColor = ppmHealthColor(charter.healthStatus))
            }
            Text(
                text = charter.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = charter.objectiveSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "PM: ${charter.projectManager}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "CAPEX: ${charter.spentMlak.toInt()}/${charter.budgetMlak.toInt()}M LAK • ${charter.progressPct}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SapphireInfo
                )
            }
            if (!charter.charterApproved) {
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ppm_gantt_approve_charter_btn")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Approve Charter from Gantt", "ອະນຸມັດ Charter ຈາກຕາຕະລາງ Gantt").get(lang))
                }
            }
        }
    }
}

@Composable
private fun SelectedGanttMilestoneInspector(
    lang: AppLanguage,
    milestone: DemoProjectMilestone,
    onAdvance: () -> Unit
) {
    val endWeek = milestone.startWeek + milestone.durationWeeks - 1

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (milestone.isCriticalPath) CrimsonAlert else SovereignNavy),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_gantt_selected_milestone")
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
                Text(
                    text = "${milestone.milestoneCode} • W${milestone.startWeek}–W$endWeek (${milestone.durationWeeks}w)",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = milestone.status, toneColor = ppmMilestoneColor(milestone.status))
            }
            Text(
                text = milestone.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${milestone.projectCode} • ${milestone.projectTitle} • Owner: ${milestone.ownerName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (milestone.progressPct < 100 && milestone.status != "Completed") {
                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ppm_gantt_advance_ms_btn")
                ) {
                    Icon(Icons.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText(
                            "Advance Progress (${milestone.progressPct}% → ${(milestone.progressPct + 25).coerceAtMost(100)}%)",
                            "ອັບເດດຄວາມຄືບໜ້າ (${milestone.progressPct}% → ${(milestone.progressPct + 25).coerceAtMost(100)}%)"
                        ).get(lang)
                    )
                }
            }
        }
    }
}
