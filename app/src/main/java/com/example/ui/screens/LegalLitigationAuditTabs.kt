package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DemoComplianceChecklist
import com.example.model.DemoLitigationCase
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// MODULE 12 — LITIGATION & DISPUTE TRACKING COMPOSABLES
// =============================================================================

@Composable
fun LitigationExposureSummaryCard(
    cases: List<DemoLitigationCase>,
    lang: AppLanguage
) {
    val activeCases = remember(cases) { cases.filter { it.status == "Active" || it.status == "Mediation" } }
    val activeExposureMlak = remember(activeCases) { activeCases.sumOf { it.claimExposureMlak } }
    val settledCount = remember(cases) { cases.count { it.status == "Settled" || it.status == "Closed" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_litigation_summary_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovereignNavyDeep, Color(0xFF311B33))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ພາບລວມຄວາມສ່ຽງຄະດີຄວາມ" else "ACTIVE LITIGATION & ARBITRATION EXPOSURE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%,.0f".format(activeExposureMlak)}M LAK Active Exposure",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CrimsonAlert.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "${activeCases.size} Open",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFCA5A5),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Text(
                text = if (lang == AppLanguage.LO) {
                    "$settledCount ຄະດີໄກ່ເກ່ຍ/ປິດແລ້ວ • ຕິດຕາມໂດຍຝ່າຍກົດໝາຍ LHSE"
                } else {
                    "$settledCount resolved / settled cases • Tracked by LHSE Office of General Counsel"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
fun LitigationCaseCard(
    caseItem: DemoLitigationCase,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val statusColor = when (caseItem.status) {
        "Active" -> CrimsonAlert
        "Mediation" -> AmberWarning
        "Settled" -> SapphireInfo
        else -> EmeraldOperational
    }
    val nextAction = when (caseItem.status) {
        "Active" -> if (lang == AppLanguage.LO) "ເຂົ້າສູ່ຂັ້ນຕອນໄກ່ເກ່ຍ" else "Move to Mediation"
        "Mediation" -> if (lang == AppLanguage.LO) "ບັນທຶກການໄກ່ເກ່ຍສຳເລັດ" else "Record Settlement"
        "Settled" -> if (lang == AppLanguage.LO) "ປິດສຳນວນຄະດີ" else "Close Docket"
        else -> null
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_case_card_${caseItem.id}")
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SovereignNavy.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = caseItem.caseCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                StatusBadge(text = caseItem.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = caseItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "vs. ${caseItem.counterparty}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${caseItem.forum} • ${caseItem.leadCounsel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = caseItem.summaryNote,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Claim: ${"%,.0f".format(caseItem.claimExposureMlak)}M LAK",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                Text(
                    text = if (lang == AppLanguage.LO) "ນັດໝາຍ: ${caseItem.nextHearingDate}" else "Next: ${caseItem.nextHearingDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (nextAction != null) {
                Button(
                    onClick = onAdvanceStatus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("legal_advance_case_${caseItem.id}")
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(nextAction, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =============================================================================
// MODULE 12 — INTERACTIVE COMPLIANCE AUDIT CHECKLIST COMPOSABLES
// =============================================================================

@Composable
fun ComplianceAuditReadinessCard(
    checkedCount: Int,
    totalCount: Int,
    readinessPct: Int,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_audit_readiness_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy)
                    )
                )
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 9.dp.toPx()
                    val diam = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diam) / 2f, (size.height - diam) / 2f)
                    val sz = Size(diam, diam)
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = sz,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (readinessPct >= 85) EmeraldOperational else SovereignGoldBright,
                        startAngle = -90f,
                        sweepAngle = (readinessPct / 100f) * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = sz,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$readinessPct%",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "$checkedCount/$totalCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຄວາມພ້ອມການກວດສອບກົດໝາຍ" else "Statutory Audit Readiness",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (lang == AppLanguage.LO) {
                        "ຢັ້ງຢືນແລ້ວ $checkedCount ຈາກ $totalCount ຂໍ້ຄວບຄຸມ • ບັນທຶກ Audit Log ອັດຕະໂນມັດ"
                    } else {
                        "$checkedCount of $totalCount regulatory controls verified • All toggles recorded in immutable Audit Trail"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }
    }
}

@Composable
fun ComplianceChecklistCard(
    checklist: DemoComplianceChecklist,
    lang: AppLanguage,
    onTogglePoint: (String) -> Unit
) {
    val done = checklist.items.count { it.checked }
    val total = checklist.items.size.coerceAtLeast(1)
    val pct = (done * 100) / total
    val toneColor = if (done == total) EmeraldOperational else AmberWarning

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_checklist_card_${checklist.id}")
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
                    text = "${checklist.checklistCode} • ${checklist.ownerDept}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(
                    text = if (done == total) {
                        if (lang == AppLanguage.LO) "ຄົບຖ້ວນ 100%" else "Complete ($done/$total)"
                    } else {
                        "$done/$total ($pct%)"
                    },
                    toneColor = toneColor
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = checklist.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${checklist.regulationRef} • Updated ${checklist.lastAuditDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                color = toneColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                checklist.items.forEach { point ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onTogglePoint(point.id) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("legal_check_point_${checklist.id}_${point.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = point.checked,
                            onCheckedChange = { onTogglePoint(point.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldOperational,
                                uncheckedColor = SovereignNavy
                            )
                        )
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = if (point.checked) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (point.checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
