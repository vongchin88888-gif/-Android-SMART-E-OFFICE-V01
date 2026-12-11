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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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

private val TURNOVER_MONTHS = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/**
 * Module 16 — Logistics Dispatch Schedule Overview Card (Tab 3).
 */
@Composable
fun DispatchScheduleOverviewCard(
    lang: AppLanguage,
    dispatches: List<DemoLogisticsDispatch>
) {
    val enRoute = dispatches.count { it.status == "En Route" }
    val loading = dispatches.count { it.status == "Loading" }
    val scheduled = dispatches.count { it.status == "Scheduled" }
    val totalKg = dispatches.filter { it.status != "Completed" }.sumOf { it.cargoWeightKg }
    val totalTons = totalKg / 1000.0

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
                    text = BiText("Active Freight Payload", "ນ້ຳໜັກສິນຄ້າກຳລັງຂົນສົ່ງ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SovereignNavyContainer
                ) {
                    Text(
                        text = "${String.format("%.1f", totalTons)} Tons",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = OnSovereignNavyContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "En Route: $enRoute", toneColor = EmeraldOperational)
                StatusBadge(text = "Loading: $loading", toneColor = AmberWarning)
                StatusBadge(text = "Scheduled: $scheduled", toneColor = SapphireInfo)
            }
        }
    }
}

/**
 * Module 16 — Logistics Dispatch Card with Route Corridor & Lifecycle CTA (Tab 3).
 */
@Composable
fun LogisticsDispatchCard(
    lang: AppLanguage,
    dispatch: DemoLogisticsDispatch,
    onAdvance: () -> Unit
) {
    val statusTone = when (dispatch.status) {
        "Completed" -> EmeraldOperational
        "En Route" -> SapphireInfo
        "Loading" -> AmberWarning
        else -> SovereignNavyLight
    }
    val nextAction = when (dispatch.status) {
        "Scheduled" -> BiText("Start Bay Loading", "ເລີ່ມໂຫຼດສິນຄ້າຂຶ້ນລົດ").get(lang)
        "Loading" -> BiText("Dispatch Truck En Route", "ສັ່ງປ່ອຍລົດອອກເດີນທາງ").get(lang)
        "En Route" -> BiText("Confirm Site Arrival & POD", "ຢືນຢັນລົດເຖິງຈຸດໝາຍ (POD)").get(lang)
        else -> null
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (dispatch.priority == "Urgent" && dispatch.status != "Completed") 1.5.dp else 1.dp,
            color = if (dispatch.priority == "Urgent" && dispatch.status != "Completed") SovereignGold
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_dispatch_card_${dispatch.id}")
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
                            text = dispatch.dispatchCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (dispatch.priority == "Urgent") {
                        StatusBadge(text = "Urgent", toneColor = CrimsonAlert)
                    }
                }
                StatusBadge(text = dispatch.status, toneColor = statusTone)
            }

            Text(
                text = dispatch.routeTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${BiText("Vehicle", "ພາຫະນະ").get(lang)}: ${dispatch.carrierVehicle}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${dispatch.cargoWeightKg} kg",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${BiText("Driver", "ຄົນຂັບ").get(lang)}: ${dispatch.driverName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dispatch.departureWindow,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignNavyLight
                        )
                    }
                }
            }

            if (nextAction != null) {
                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dispatch.status == "En Route") EmeraldOperational else SovereignNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("scm_dispatch_advance_${dispatch.id}")
                ) {
                    Icon(
                        imageVector = if (dispatch.status == "En Route") Icons.Filled.TaskAlt else Icons.Filled.DirectionsBus,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(nextAction, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Module 16 — Executive Inventory Turnover & Velocity Analytics Card (Tab 4).
 * Sovereign Navy Deep card displaying Actual vs Target Turnover Ratio horizontal bars
 * and a 6-month velocity polyline for the selected inventory category.
 */
@Composable
fun InventoryTurnoverChartCard(
    lang: AppLanguage,
    metrics: List<DemoInventoryTurnoverMetric>
) {
    var selectedId by remember(metrics) { mutableStateOf(metrics.firstOrNull()?.id) }
    val selected = metrics.firstOrNull { it.id == selectedId } ?: metrics.firstOrNull()
    val totalInvMlak = metrics.sumOf { it.avgInventoryMlak }
    val avgDoh = if (metrics.isNotEmpty()) metrics.map { it.daysOnHand }.average().toInt() else 0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_turnover_chart_card")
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
                        text = BiText("INVENTORY VELOCITY & TURNOVER", "ການວິເຄາະອັດຕາໝູນວຽນສາງ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${totalInvMlak.toInt()}M LAK • ${avgDoh}d ${BiText("Avg DOH", "ສະເລ່ຍຄ້າງສາງ").get(lang)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldOperational.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, EmeraldOperational)
                ) {
                    Text(
                        text = "6M Trend",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Category comparison bars (Actual Turnover vs Target vertical tick)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val maxRatio = (metrics.maxOfOrNull { maxOf(it.turnoverRatio, it.targetRatio) } ?: 10.0)
                    .coerceAtLeast(10.0)
                metrics.forEach { m ->
                    val isSel = m.id == selected?.id
                    val barTone = turnoverRiskColor(m.stockoutRisk)
                    Surface(
                        onClick = { selectedId = m.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(
                            1.dp,
                            if (isSel) SovereignGoldBright else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("scm_turnover_row_${m.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${m.categoryCode} • ${m.categoryName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) SovereignGoldBright else Color.White,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${String.format("%.1f", m.turnoverRatio)}x / ${String.format("%.1f", m.targetRatio)}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = Color.White
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                            ) {
                                val barH = 8.dp.toPx()
                                val topY = (size.height - barH) / 2f
                                val actW = size.width * (m.turnoverRatio / maxRatio).toFloat().coerceIn(0f, 1f)
                                val tgtX = size.width * (m.targetRatio / maxRatio).toFloat().coerceIn(0f, 1f)

                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.12f),
                                    topLeft = Offset(0f, topY),
                                    size = Size(size.width, barH),
                                    cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                                )
                                drawRoundRect(
                                    color = barTone,
                                    topLeft = Offset(0f, topY),
                                    size = Size(actW, barH),
                                    cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                                )
                                // Target benchmark vertical tick
                                drawLine(
                                    color = SovereignGoldBright,
                                    start = Offset(tgtX, 0f),
                                    end = Offset(tgtX, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }
                }
            }

            // Selected Category 6-Month Velocity Polyline
            if (selected != null && selected.monthlyTurnoverTrend.size >= 2) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selected.categoryName} (6M Trend)",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "DOH: ${selected.daysOnHand}d",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color.White
                    )
                }

                val trend = selected.monthlyTurnoverTrend
                val minVal = (trend.minOrNull() ?: 0f) - 0.6f
                val maxVal = (trend.maxOrNull() ?: 10f) + 0.6f
                val span = (maxVal - minVal).coerceAtLeast(1f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                ) {
                    val padX = 12.dp.toPx()
                    val padY = 10.dp.toPx()
                    val usableW = size.width - padX * 2f
                    val usableH = size.height - padY * 2f
                    val stepX = usableW / (trend.size - 1).coerceAtLeast(1)

                    val pts = trend.mapIndexed { idx, value ->
                        val x = padX + idx * stepX
                        val norm = ((value - minVal) / span).coerceIn(0f, 1f)
                        val y = padY + (1f - norm) * usableH
                        Offset(x, y)
                    }

                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = SovereignGoldBright,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    pts.forEach { pt ->
                        drawCircle(color = SovereignNavyDeep, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = EmeraldContainer, radius = 3.5.dp.toPx(), center = pt)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TURNOVER_MONTHS.forEach { m ->
                        Text(
                            text = m,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Module 16 — Category Inventory Turnover Breakdown Card (Tab 4).
 */
@Composable
fun InventoryTurnoverCategoryCard(
    lang: AppLanguage,
    metric: DemoInventoryTurnoverMetric
) {
    val riskTone = turnoverRiskColor(metric.stockoutRisk)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_turnover_card_${metric.id}")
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
                            text = metric.categoryCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = metric.categoryName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(text = metric.stockoutRisk, toneColor = riskTone)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Turnover", "ອັດຕາໝູນວຽນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%.1f", metric.turnoverRatio)}x / yr",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = riskTone
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Days on Hand", "ວັນຄ້າງສາງ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${metric.daysOnHand} days",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Avg Stock / COGS", "ສາງ / ຕົ້ນທຶນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${metric.avgInventoryMlak.toInt()}M / ${metric.annualCogsMlak.toInt()}M",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = SovereignNavy
                    )
                }
            }
        }
    }
}

private fun turnoverRiskColor(risk: String): Color = when (risk) {
    "Optimal" -> EmeraldOperational
    "Low Buffer" -> CrimsonAlert
    "Slow-Moving" -> AmberWarning
    else -> SapphireInfo
}
