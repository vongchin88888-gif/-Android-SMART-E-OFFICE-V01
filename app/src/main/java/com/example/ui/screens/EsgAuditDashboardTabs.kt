package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DemoEnergyAudit
import com.example.model.DemoEsgReportPillar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// MODULE 10 — ENERGY EFFICIENCY AUDITING COMPOSABLES
// =============================================================================

@Composable
fun EnergySavingsOverviewCard(
    audits: List<DemoEnergyAudit>,
    avgEfficiencyPct: Int,
    lang: AppLanguage
) {
    val totalSavingsMlak = remember(audits) { audits.sumOf { it.estimatedSavingsMlak } }
    val implementedCount = remember(audits) { audits.count { it.status == "Implemented" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_energy_savings_overview")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovereignNavyDeep, Color(0xFF0C3B3E))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ແຜນປະຢັດພະລັງງານ LHSE 2026" else "LHSE 2026 ENERGY EFFICIENCY PIPELINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.1f".format(totalSavingsMlak)}M LAK / Year Projected Savings",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "Avg $avgEfficiencyPct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF86EFAC),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = if (lang == AppLanguage.LO) {
                    "$implementedCount/${audits.size} ໂຄງການປັບປຸງໄດ້ຈັດຕັ້ງປະຕິບັດແລ້ວ • ຫຼຸດການສູນເສຍພະລັງງານ"
                } else {
                    "$implementedCount of ${audits.size} retrofit audits implemented • Targeting ISO 50001 efficiency benchmarks"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
fun EnergyEfficiencyAuditCard(
    audit: DemoEnergyAudit,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val statusColor = when (audit.status) {
        "Implemented" -> EmeraldOperational
        "In Review" -> SapphireInfo
        else -> AmberWarning
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_energy_audit_card_${audit.id}")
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
                    text = "${audit.auditCode} • ${audit.scheduledDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = audit.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = audit.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${audit.facilityName} • ${audit.auditor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄະແນນປະສິດທິພາບ" else "Efficiency Rating",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "${audit.efficiencyScorePct}% • Save ${"%.1f".format(audit.estimatedSavingsMlak)}M LAK/yr",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
                LinearProgressIndicator(
                    progress = { (audit.efficiencyScorePct / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                audit.recommendedActions.forEach { rec ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = EmeraldOperational,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = rec,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (audit.status != "Implemented") {
                Button(
                    onClick = onAdvanceStatus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("esg_advance_energy_audit_${audit.id}")
                ) {
                    Text(
                        text = if (audit.status == "Scheduled") {
                            if (lang == AppLanguage.LO) "ເລີ່ມທົບທວນແຜນ" else "Move to Technical Review"
                        } else {
                            if (lang == AppLanguage.LO) "ຢືນຢັນການຈັດຕັ້ງປະຕິບັດ" else "Mark Retrofit Implemented"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =============================================================================
// MODULE 10 — EXECUTIVE ESG REPORTING DASHBOARD COMPOSABLES
// =============================================================================

@Composable
fun EsgCompositeScorecard(
    pillars: List<DemoEsgReportPillar>,
    compositeScore: Int,
    renewableSharePct: Int,
    lang: AppLanguage,
    onExportBoardPack: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_composite_scorecard")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ດັດຊະນີລາຍງານ ESG ລະດັບຜູ້ບໍລິຫານ" else "LHSE EXECUTIVE ESG SCORECARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄະແນນລວມ $compositeScore/100 • ພະລັງງານສະອາດ $renewableSharePct%" else "Composite $compositeScore/100 • $renewableSharePct% Clean Grid",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SovereignGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "GRI / ASEAN",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Three-Ring E / S / G Visual Gauge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                pillars.forEach { pillar ->
                    val ringColor = when (pillar.pillarCode) {
                        "E" -> EmeraldOperational
                        "S" -> SapphireInfo
                        else -> SovereignGoldBright
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(76.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 8.dp.toPx()
                                val diam = size.minDimension - stroke
                                val topLeft = Offset((size.width - diam) / 2f, (size.height - diam) / 2f)
                                val sz = Size(diam, diam)
                                drawArc(
                                    color = Color.White.copy(alpha = 0.14f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = sz,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = (pillar.scorePct / 100f) * 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = sz,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${pillar.scorePct}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = pillar.pillarCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ringColor
                                )
                            }
                        }
                        Text(
                            text = when (pillar.pillarCode) {
                                "E" -> if (lang == AppLanguage.LO) "ສິ່ງແວດລ້ອມ" else "Environment"
                                "S" -> if (lang == AppLanguage.LO) "ສັງຄົມ" else "Social"
                                else -> if (lang == AppLanguage.LO) "ທຳມະພິບານ" else "Governance"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Button(
                onClick = onExportBoardPack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = SovereignNavyDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("esg_export_board_pack_btn")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ສົ່ງອອກຊຸດລາຍງານ ESG ປະຈຳປີ (PDF)" else "Export Executive ESG Disclosure Pack (PDF)",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun EsgPillarReportCard(
    pillar: DemoEsgReportPillar,
    lang: AppLanguage,
    onPublish: () -> Unit
) {
    val pillarAccent = when (pillar.pillarCode) {
        "E" -> EmeraldOperational
        "S" -> SapphireInfo
        else -> SovereignGold
    }
    val statusColor = when (pillar.reportingStatus) {
        "Published" -> EmeraldOperational
        "Board Ready" -> SapphireInfo
        else -> AmberWarning
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_pillar_card_${pillar.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(pillarAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pillar.pillarCode,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = pillarAccent
                        )
                    }
                    Column {
                        Text(
                            text = if (lang == AppLanguage.LO) pillar.titleLo else pillar.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = pillar.frameworkRef,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(text = pillar.reportingStatus, toneColor = statusColor)
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = pillar.highlightMetric,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄະແນນປັດຈຸບັນທຽບເປົ້າໝາຍ" else "Score vs Board Target",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "${pillar.scorePct}% / ${pillar.targetPct}% Target",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = pillarAccent
                    )
                }
                LinearProgressIndicator(
                    progress = { (pillar.scorePct / 100f).coerceIn(0f, 1f) },
                    color = pillarAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            if (pillar.reportingStatus != "Published") {
                Button(
                    onClick = onPublish,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("esg_publish_pillar_${pillar.id}")
                ) {
                    Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ເຜີຍແຜ່ລາຍງານສູ່ສະພາບໍລິຫານ" else "Publish Disclosure to Board",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
