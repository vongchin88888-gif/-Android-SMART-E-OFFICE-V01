package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DemoEnterpriseRisk
import com.example.model.DemoRiskKriMonitor
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// MODULE 13 — RISK ASSESSMENT MATRIX (INHERENT vs RESIDUAL) COMPOSABLES
// =============================================================================

@Composable
fun RiskReductionComparisonCard(
    risks: List<DemoEnterpriseRisk>,
    lang: AppLanguage
) {
    val totalInherent = remember(risks) { risks.sumOf { it.inherentLikelihood * it.inherentImpact } }
    val totalResidual = remember(risks) { risks.sumOf { it.residualLikelihood * it.residualImpact } }
    val reductionPct = remember(totalInherent, totalResidual) {
        if (totalInherent == 0) 0 else (((totalInherent - totalResidual) * 100) / totalInherent).coerceIn(0, 100)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_reduction_comparison_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                        text = if (lang == AppLanguage.LO) "ປະສິດທິຜົນການຄວບຄຸມຄວາມສ່ຽງ" else "Control Effectiveness (Inherent -> Residual)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aggregate Risk Exposure Reduced by $reductionPct% via LHSE Controls",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = EmeraldOperational
                    )
                }
                StatusBadge(text = "-$reductionPct% Risk", toneColor = EmeraldOperational)
            }

            // Paired horizontal bars per risk
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                risks.take(5).forEach { r ->
                    val inh = r.inherentLikelihood * r.inherentImpact
                    val res = r.residualLikelihood * r.residualImpact
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${r.riskCode} • ${r.category}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Inh $inh -> Res $res",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = heatCellColor(res)
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                        ) {
                            val inhW = (inh / 25f).coerceIn(0.05f, 1f) * size.width
                            val resW = (res / 25f).coerceIn(0.05f, 1f) * size.width
                            drawRoundRect(
                                color = CrimsonAlert.copy(alpha = 0.25f),
                                topLeft = Offset.Zero,
                                size = Size(inhW, size.height),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                            drawRoundRect(
                                color = heatCellColor(res),
                                topLeft = Offset.Zero,
                                size = Size(resW, size.height),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RiskAssessmentMatrixCard(
    risk: DemoEnterpriseRisk,
    lang: AppLanguage,
    onApplyControl: () -> Unit
) {
    val inhScore = risk.inherentLikelihood * risk.inherentImpact
    val resScore = risk.residualLikelihood * risk.residualImpact
    val effectivenessPct = if (inhScore == 0) 0 else (((inhScore - resScore) * 100) / inhScore).coerceIn(0, 100)
    val resColor = heatCellColor(resScore)

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_matrix_card_${risk.id}")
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
                Text(
                    text = "${risk.riskCode} • ${risk.category}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = risk.treatmentStrategy, toneColor = SapphireInfo)
            }

            Text(
                text = risk.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatrixScorePill(
                    label = if (lang == AppLanguage.LO) "ກ່ອນຄວບຄຸມ" else "Inherent",
                    value = "$inhScore/25 (L${risk.inherentLikelihood}×I${risk.inherentImpact})",
                    accent = heatCellColor(inhScore),
                    modifier = Modifier.weight(1f)
                )
                MatrixScorePill(
                    label = if (lang == AppLanguage.LO) "ຫຼັງຄວບຄຸມ" else "Residual",
                    value = "$resScore/25 (L${risk.residualLikelihood}×I${risk.residualImpact})",
                    accent = resColor,
                    modifier = Modifier.weight(1f)
                )
                MatrixScorePill(
                    label = if (lang == AppLanguage.LO) "ຫຼຸດລົງ" else "Control",
                    value = "-$effectivenessPct%",
                    accent = EmeraldOperational,
                    modifier = Modifier.weight(0.75f)
                )
            }

            if (resScore > 2) {
                OutlinedButton(
                    onClick = onApplyControl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("erm_reassess_btn_${risk.id}")
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ປະເມີນຫຼັງເພີ່ມມາດຕະການ (-1 ລະດັບ)" else "Verify Control & Reduce Residual (-1)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MatrixScorePill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =============================================================================
// MODULE 13 — CONTINUOUS KRI MONITORING COMPOSABLES
// =============================================================================

@Composable
fun ContinuousKriCommandCard(
    monitors: List<DemoRiskKriMonitor>,
    lang: AppLanguage,
    onScanAll: () -> Unit
) {
    val breachCount = remember(monitors) { monitors.count { it.status == "Breach" } }
    val warnCount = remember(monitors) { monitors.count { it.status == "Warning" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_kri_command_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovereignNavyDeep, Color(0xFF132D4F))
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
                        text = if (lang == AppLanguage.LO) "ລະບົບຕິດຕາມຕົວຊີ້ວັດຄວາມສ່ຽງຕໍ່ເນື່ອງ" else "CONTINUOUS KRI RISK MONITORING",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$breachCount Appetite Breaches • $warnCount Early Warnings",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AmberWarning.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "DEMO FEED",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Button(
                onClick = onScanAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = SovereignNavyDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("erm_scan_all_kris_btn")
            ) {
                Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ສະແກນຕົວຊີ້ວັດ KRI ທັງໝົດ (DEMO)" else "Run Continuous KRI Telemetry Scan (DEMO)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RiskKriMonitorCard(
    kri: DemoRiskKriMonitor,
    lang: AppLanguage,
    onRefreshSingle: () -> Unit
) {
    val statusColor = when (kri.status) {
        "Breach" -> CrimsonAlert
        "Warning" -> AmberWarning
        else -> EmeraldOperational
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_kri_card_${kri.id}")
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
                Text(
                    text = "${kri.kriCode} • ${kri.linkedCategory}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = kri.status, toneColor = statusColor)
            }

            Text(
                text = kri.indicatorName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kri.currentValueLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                    Text(
                        text = "${kri.thresholdLabel} • ${kri.lastCheckedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Sparkline Trend Canvas
                Canvas(
                    modifier = Modifier
                        .width(96.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.08f))
                        .padding(6.dp)
                ) {
                    val pts = kri.trendHistory
                    if (pts.size >= 2) {
                        val minV = pts.minOrNull() ?: 0f
                        val maxV = pts.maxOrNull() ?: 1f
                        val span = (maxV - minV).coerceAtLeast(1f)
                        val stepX = size.width / (pts.size - 1)
                        val path = Path()
                        pts.forEachIndexed { idx, v ->
                            val x = idx * stepX
                            val y = size.height - ((v - minV) / span) * size.height
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = statusColor,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onRefreshSingle,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("erm_refresh_kri_${kri.id}")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ອັບເດດຄ່າ KRI (DEMO)" else "Refresh Indicator Reading (DEMO)")
            }
        }
    }
}
