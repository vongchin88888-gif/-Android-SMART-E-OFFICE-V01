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
import kotlin.math.abs

private val CASHFLOW_SCENARIOS = listOf("Base Case", "Conservative (-12%)", "Growth (+10%)")

/**
 * Module 03 — Treasury Cash Flow Forecast Executive Chart Card (Tab 3).
 * Features Scenario Stress-Testing, Canvas Grouped Inflow/Outflow Bars + Closing Cash Polyline,
 * Actual vs Forecast vertical dashed divider, and period selector summary.
 */
@Composable
fun CashFlowForecastDashboardCard(
    lang: AppLanguage,
    scenario: String,
    periods: List<DemoCashFlowPeriod>,
    onSelectScenario: (String) -> Unit
) {
    var selectedPeriodId by remember(periods) { mutableStateOf(periods.lastOrNull()?.id) }
    val selectedPeriod = periods.firstOrNull { it.id == selectedPeriodId } ?: periods.lastOrNull()
    val totalInflow = periods.sumOf { it.operatingInflowMlak }
    val totalOutflow = periods.sumOf { it.investingOutflowMlak }
    val endBalance = periods.lastOrNull()?.closingBalanceMlak ?: 0.0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fin_cashflow_chart_card")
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
                        text = BiText("TREASURY LIQUIDITY MODEL", "ແບບຈຳລອງສະພາບຄ່ອງຄັງເງິນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${String.format("%.2f", endBalance / 1000.0)}B LAK ${BiText("Projected Mar '27", "ຄາດຄະເນ ມີນາ 27").get(lang)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = scenario, toneColor = SovereignGoldBright)
            }

            // Scenario selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CASHFLOW_SCENARIOS.forEach { sc ->
                    val active = scenario == sc
                    Surface(
                        onClick = { onSelectScenario(sc) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) SovereignGold else Color.White.copy(alpha = 0.08f),
                        contentColor = if (active) SovereignNavyDeep else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (active) SovereignGoldBright else Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fin_scenario_${sc.lowercase().take(4)}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = sc,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CfLegendItem(EmeraldOperational, BiText("Inflow", "ເງິນເຂົ້າ").get(lang))
                CfLegendItem(CrimsonAlert, BiText("CAPEX Out", "ລົງທຶນອອກ").get(lang))
                CfLegendItem(SovereignGoldBright, BiText("Closing Cash", "ຍອດເງິນສົດ").get(lang))
            }

            // Canvas chart: Grouped Inflow/Outflow Bars + Closing Cash Line
            if (periods.isNotEmpty()) {
                val maxBarVal = remember(periods) {
                    periods.maxOf { maxOf(it.operatingInflowMlak, it.investingOutflowMlak) }.coerceAtLeast(1000.0)
                }
                val maxCashVal = remember(periods) {
                    periods.maxOf { it.closingBalanceMlak }.coerceAtLeast(1000.0)
                }
                val minCashVal = remember(periods) {
                    (periods.minOf { it.closingBalanceMlak } * 0.85).coerceAtLeast(0.0)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    val chartPadTop = 14.dp.toPx()
                    val chartPadBottom = 10.dp.toPx()
                    val usableH = size.height - chartPadTop - chartPadBottom
                    val colW = size.width / periods.size.toFloat()

                    // Horizontal guide lines
                    for (i in 0..3) {
                        val y = chartPadTop + (usableH * i / 3f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Dashed Actual / Forecast boundary after Dec (index 2)
                    val firstForecastIdx = periods.indexOfFirst { !it.isActual }
                    if (firstForecastIdx > 0) {
                        val divX = firstForecastIdx * colW
                        drawLine(
                            color = SovereignGoldBright.copy(alpha = 0.7f),
                            start = Offset(divX, 0f),
                            end = Offset(divX, size.height),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    val linePoints = mutableListOf<Offset>()

                    periods.forEachIndexed { idx, p ->
                        val centerX = idx * colW + colW / 2f
                        val barW = (colW * 0.24f).coerceIn(8.dp.toPx(), 18.dp.toPx())
                        val gap = 3.dp.toPx()

                        // Inflow bar (scaled to bottom 55% of chart height)
                        val inH = ((p.operatingInflowMlak / maxBarVal).toFloat() * (usableH * 0.56f)).coerceAtLeast(6f)
                        drawRoundRect(
                            color = if (p.isActual) EmeraldOperational else EmeraldOperational.copy(alpha = 0.65f),
                            topLeft = Offset(centerX - barW - gap / 2f, chartPadTop + usableH - inH),
                            size = Size(barW, inH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )

                        // Outflow bar
                        val outH = ((p.investingOutflowMlak / maxBarVal).toFloat() * (usableH * 0.56f)).coerceAtLeast(6f)
                        drawRoundRect(
                            color = if (p.isActual) CrimsonAlert else CrimsonAlert.copy(alpha = 0.65f),
                            topLeft = Offset(centerX + gap / 2f, chartPadTop + usableH - outH),
                            size = Size(barW, outH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )

                        // Closing balance polyline point (top 45% band)
                        val cashRange = (maxCashVal - minCashVal).coerceAtLeast(1.0)
                        val normCash = ((p.closingBalanceMlak - minCashVal) / cashRange).toFloat().coerceIn(0f, 1f)
                        val pointY = chartPadTop + (1f - normCash) * (usableH * 0.46f)
                        linePoints.add(Offset(centerX, pointY))
                    }

                    // Closing balance polyline
                    if (linePoints.size > 1) {
                        val path = Path().apply {
                            moveTo(linePoints.first().x, linePoints.first().y)
                            for (i in 1 until linePoints.size) {
                                lineTo(linePoints[i].x, linePoints[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = SovereignGoldBright,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Nodes
                    linePoints.forEachIndexed { idx, pt ->
                        val isSelected = periods[idx].id == selectedPeriod?.id
                        drawCircle(
                            color = SovereignNavyDeep,
                            radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = if (isSelected) Color.White else SovereignGoldBright,
                            radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // Tappable month selector strip aligned under chart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    periods.forEach { p ->
                        val sel = p.id == selectedPeriod?.id
                        Surface(
                            onClick = { selectedPeriodId = p.id },
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) SovereignGold else Color.White.copy(alpha = 0.08f),
                            contentColor = if (sel) SovereignNavyDeep else Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("fin_cf_month_${p.periodCode}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                            ) {
                                Text(
                                    text = p.monthLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (p.isActual) "ACT" else "FCST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) SovereignNavyDeep.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            }

            // Selected month spotlight strip
            if (selectedPeriod != null) {
                val netDelta = selectedPeriod.closingBalanceMlak - selectedPeriod.openingBalanceMlak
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
                        Column {
                            Text(
                                text = "${selectedPeriod.monthLabel} (${selectedPeriod.periodCode})",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MonoFontFamily,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "In +${selectedPeriod.operatingInflowMlak.toInt()}M • Out -${selectedPeriod.investingOutflowMlak.toInt()}M • Fin ${selectedPeriod.financingNetMlak.toInt()}M",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${selectedPeriod.closingBalanceMlak.toInt()}M",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${if (netDelta >= 0) "+" else ""}${netDelta.toInt()}M net",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = if (netDelta >= 0) EmeraldContainer else CrimsonContainer
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("6M Inflows", "ເງິນເຂົ້າ 6 ເດືອນ").get(lang)}: ${totalInflow.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = EmeraldContainer
                )
                Text(
                    text = "${BiText("6M CAPEX Out", "ລົງທຶນ 6 ເດືອນ").get(lang)}: ${totalOutflow.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = CrimsonContainer
                )
            }
        }
    }
}

@Composable
private fun CfLegendItem(color: Color, label: String) {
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
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
fun CashFlowPeriodRowCard(
    lang: AppLanguage,
    period: DemoCashFlowPeriod
) {
    val netChange = period.closingBalanceMlak - period.openingBalanceMlak
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${period.monthLabel} (${period.periodCode})",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(
                        text = if (period.isActual) BiText("Actual", "ຈິງ").get(lang) else BiText("Forecast", "ຄາດຄະເນ").get(lang),
                        toneColor = if (period.isActual) SapphireInfo else SovereignGold
                    )
                }
                Text(
                    text = "${if (netChange >= 0) "+" else ""}${netChange.toInt()}M LAK",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (netChange >= 0) EmeraldOperational else CrimsonAlert
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Open", "ຕົ້ນງວດ").get(lang)}: ${period.openingBalanceMlak.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Op +${period.operatingInflowMlak.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = EmeraldOperational
                )
                Text(
                    text = "Inv -${period.investingOutflowMlak.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = CrimsonAlert
                )
                Text(
                    text = "${BiText("Close", "ທ້າຍງວດ").get(lang)}: ${period.closingBalanceMlak.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Module 03 — Double-Entry Financial Ledger Audit Summary Card (Tab 4).
 */
@Composable
fun LedgerAuditSummaryCard(
    lang: AppLanguage,
    entries: List<DemoLedgerAuditEntry>
) {
    val totalDebits = entries.sumOf { it.debitMlak }
    val totalCredits = entries.sumOf { it.creditMlak }
    val diff = abs(totalDebits - totalCredits)
    val isBalanced = diff < 0.01
    val verifiedCount = entries.count { it.auditStatus == "Verified" }
    val pendingCount = entries.count { it.auditStatus == "Pending Audit" }
    val flaggedCount = entries.count { it.auditStatus == "Flagged" }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Balance,
                        contentDescription = null,
                        tint = SovereignNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = BiText("Trial Balance Verification", "ກວດສອບດຸນບັນຊີ (Trial Balance)").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = if (isBalanced) "Balanced (0.0M Diff)" else "Diff ${String.format("%.1f", diff)}M",
                    toneColor = if (isBalanced) EmeraldOperational else CrimsonAlert
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Total Debits", "ລວມໜີ້ (Debit)").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalDebits.toInt()}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SapphireInfo
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Total Credits", "ລວມມີ (Credit)").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalCredits.toInt()}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "Verified: $verifiedCount", toneColor = EmeraldOperational)
                StatusBadge(text = "Pending: $pendingCount", toneColor = AmberWarning)
                StatusBadge(text = "Flagged: $flaggedCount", toneColor = if (flaggedCount > 0) CrimsonAlert else EmeraldOperational)
            }
        }
    }
}

/**
 * Module 03 — General Ledger Double-Entry Audit Card with Verify / Flag Actions.
 */
@Composable
fun LedgerAuditEntryCard(
    lang: AppLanguage,
    entry: DemoLedgerAuditEntry,
    onVerify: () -> Unit,
    onFlag: () -> Unit
) {
    val statusTone = when (entry.auditStatus) {
        "Verified" -> EmeraldOperational
        "Flagged" -> CrimsonAlert
        else -> AmberWarning
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (entry.auditStatus == "Flagged") 1.5.dp else 1.dp,
            color = if (entry.auditStatus == "Flagged") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fin_gl_card_${entry.id}")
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
                            text = entry.voucherCode,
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
                            text = "GL ${entry.glAccountCode}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusBadge(text = entry.auditStatus, toneColor = statusTone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.glAccountName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Double-entry Debit / Credit strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = BiText("DEBIT (DR)", "ໜີ້ (DR)").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (entry.debitMlak > 0.0) "${entry.debitMlak.toInt()}M LAK" else "—",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.debitMlak > 0.0) SapphireInfo else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = BiText("CREDIT (CR)", "ມີ (CR)").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (entry.creditMlak > 0.0) "${entry.creditMlak.toInt()}M LAK" else "—",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.creditMlak > 0.0) EmeraldOperational else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "${entry.postingDate} • ${entry.departmentCode} • ${BiText("Posted by", "ບັນທຶກໂດຍ").get(lang)}: ${entry.postedBy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = entry.reconciliationNote,
                style = MaterialTheme.typography.labelSmall,
                color = statusTone,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (entry.auditStatus != "Flagged") {
                    OutlinedButton(
                        onClick = onFlag,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fin_gl_flag_${entry.id}")
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Flag Exception", "ແຈ້ງຜິດປົກກະຕິ").get(lang), maxLines = 1)
                    }
                }
                if (entry.auditStatus != "Verified") {
                    Button(
                        onClick = onVerify,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fin_gl_verify_${entry.id}")
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Verify Entry", "ຢັ້ງຢືນບັນຊີ").get(lang), maxLines = 1)
                    }
                }
            }
        }
    }
}
