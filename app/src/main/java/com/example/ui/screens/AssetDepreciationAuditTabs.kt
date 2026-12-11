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

private val LIFECYCLE_YEAR_LABELS = listOf("Yr 0", "Yr 1", "Yr 2", "Yr 3", "Yr 4", "Yr 5")

/**
 * Module 17 — Asset Lifecycle Depreciation Chart Card (Tab 3).
 * Sovereign Navy Deep chart displaying multi-year Book Value depreciation curve with gradient area fill,
 * optional Straight-Line benchmark overlay, Salvage Value dashed floor line, and Current Age marker.
 */
@Composable
fun AssetLifecycleDepreciationChartCard(
    lang: AppLanguage,
    curves: List<DemoAssetLifecycleCurve>
) {
    var selectedId by remember(curves) { mutableStateOf(curves.firstOrNull()?.id) }
    var showStraightLineBenchmark by remember { mutableStateOf(true) }
    val selected = curves.firstOrNull { it.id == selectedId } ?: curves.firstOrNull() ?: return

    val accumulatedDepr = (selected.acquisitionMlak - selected.currentBookMlak).coerceAtLeast(0.0)
    val deprPct = if (selected.acquisitionMlak > 0.0) {
        ((accumulatedDepr / selected.acquisitionMlak) * 100.0).toInt()
    } else 0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_depr_chart_card")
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
                        text = BiText("LIFECYCLE DEPRECIATION CURVE", "ເສັ້ນໂຄ້ງຄ່າຫຼຸ້ຍຫ້ຽນຊັບສິນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selected.assetName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(text = selected.method, toneColor = SovereignGoldBright)
            }

            // Asset selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                curves.forEach { c ->
                    val active = c.id == selected.id
                    Surface(
                        onClick = { selectedId = c.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) SovereignGold else Color.White.copy(alpha = 0.08f),
                        contentColor = if (active) SovereignNavyDeep else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (active) SovereignGoldBright else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("aia_depr_select_${c.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = c.assetTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Toggle straight-line comparison overlay + legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeprLegendDot(SovereignGoldBright, BiText("Book Value", "ມູນຄ່າບັນຊີ").get(lang))
                    DeprLegendDot(SapphireInfoContainer, BiText("SL Ref", "ເສັ້ນຊື່").get(lang))
                    DeprLegendDot(EmeraldContainer, BiText("Salvage", "ຊາກ").get(lang))
                }
                Surface(
                    onClick = { showStraightLineBenchmark = !showStraightLineBenchmark },
                    shape = RoundedCornerShape(8.dp),
                    color = if (showStraightLineBenchmark) SapphireInfo.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, SapphireInfoContainer.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .testTag("aia_depr_toggle_benchmark")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(
                            text = if (showStraightLineBenchmark) "SL Overlay: ON" else "SL Overlay: OFF",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White
                        )
                    }
                }
            }

            // Canvas Lifecycle Depreciation Chart
            val points = selected.yearlyBookValuesMlak
            if (points.size >= 2) {
                val maxVal = selected.acquisitionMlak.toFloat().coerceAtLeast(100f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    val padX = 14.dp.toPx()
                    val padTop = 14.dp.toPx()
                    val padBottom = 14.dp.toPx()
                    val usableW = size.width - padX * 2f
                    val usableH = size.height - padTop - padBottom
                    val stepX = usableW / (points.size - 1).coerceAtLeast(1)

                    // Horizontal guide lines
                    for (i in 0..3) {
                        val y = padTop + usableH * (i / 3f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f),
                            start = Offset(padX, y),
                            end = Offset(size.width - padX, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Salvage value dashed floor line
                    val salvageNorm = (selected.salvageMlak.toFloat() / maxVal).coerceIn(0f, 1f)
                    val salvageY = padTop + (1f - salvageNorm) * usableH
                    drawLine(
                        color = EmeraldContainer.copy(alpha = 0.75f),
                        start = Offset(padX, salvageY),
                        end = Offset(size.width - padX, salvageY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    // Optional Straight-Line benchmark dashed line
                    if (showStraightLineBenchmark) {
                        val slStart = Offset(padX, padTop)
                        val slEnd = Offset(padX + usableW, salvageY)
                        drawLine(
                            color = SapphireInfoContainer.copy(alpha = 0.6f),
                            start = slStart,
                            end = slEnd,
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )
                    }

                    val curveOffsets = points.mapIndexed { idx, value ->
                        val x = padX + idx * stepX
                        val norm = (value / maxVal).coerceIn(0f, 1f)
                        val y = padTop + (1f - norm) * usableH
                        Offset(x, y)
                    }

                    // Area gradient fill under book-value curve
                    val areaPath = Path().apply {
                        moveTo(curveOffsets.first().x, padTop + usableH)
                        curveOffsets.forEach { lineTo(it.x, it.y) }
                        lineTo(curveOffsets.last().x, padTop + usableH)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                SovereignGoldBright.copy(alpha = 0.35f),
                                SovereignGoldBright.copy(alpha = 0.02f)
                            ),
                            startY = padTop,
                            endY = padTop + usableH
                        )
                    )

                    // Primary curve stroke
                    val linePath = Path().apply {
                        moveTo(curveOffsets.first().x, curveOffsets.first().y)
                        for (i in 1 until curveOffsets.size) {
                            lineTo(curveOffsets[i].x, curveOffsets[i].y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = SovereignGoldBright,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Nodes + Current Age highlight ring
                    curveOffsets.forEachIndexed { idx, pt ->
                        val isCurrentAge = idx == selected.ageYears.coerceIn(0, curveOffsets.lastIndex)
                        if (isCurrentAge) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(pt.x, padTop),
                                end = Offset(pt.x, padTop + usableH),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                            )
                        }
                        drawCircle(
                            color = SovereignNavyDeep,
                            radius = if (isCurrentAge) 7.5.dp.toPx() else 4.5.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = if (isCurrentAge) Color.White else SovereignGoldBright,
                            radius = if (isCurrentAge) 5.dp.toPx() else 3.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // Year X-Axis Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LIFECYCLE_YEAR_LABELS.forEachIndexed { idx, yr ->
                        val isAge = idx == selected.ageYears
                        Text(
                            text = if (isAge) "$yr*" else yr,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = if (isAge) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAge) SovereignGoldBright else Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Valuation Summary Strip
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = BiText("Acquisition", "ມູນຄ່າຊື້").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "${selected.acquisitionMlak.toInt()}M",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = BiText("Book (Yr ${selected.ageYears})", "ປັດຈຸບັນ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "${selected.currentBookMlak.toInt()}M",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignGoldBright
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = BiText("Depr. ($deprPct%)", "ຫຼຸ້ຍຫ້ຽນ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "-${accumulatedDepr.toInt()}M",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonContainer
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = BiText("Salvage", "ມູນຄ່າຊາກ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "${selected.salvageMlak.toInt()}M",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeprLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
fun AssetLifecycleBreakdownCard(
    lang: AppLanguage,
    curve: DemoAssetLifecycleCurve
) {
    val lifeRatio = if (curve.usefulLifeYears > 0) {
        (curve.ageYears.toFloat() / curve.usefulLifeYears.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_lifecycle_card_${curve.id}")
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
                            text = curve.assetTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = curve.departmentCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavyLight
                    )
                }
                StatusBadge(
                    text = curve.method,
                    toneColor = if (curve.method == "Double-Declining") SapphireInfo else SovereignGold
                )
            }

            Text(
                text = curve.assetName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            LinearProgressIndicator(
                progress = { lifeRatio },
                color = SovereignNavy,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Age", "ອາຍຸ").get(lang)}: ${curve.ageYears}/${curve.usefulLifeYears} yrs",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Book: ${curve.currentBookMlak.toInt()}M / ${curve.acquisitionMlak.toInt()}M LAK",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
        }
    }
}

/**
 * Module 17 — Automated Audit Banner Card with Sweep CTA (Tab 4).
 */
@Composable
fun AutomatedAuditStatusBannerCard(
    lang: AppLanguage,
    logs: List<DemoAssetAutoAuditLog>,
    onRunSweep: () -> Unit
) {
    val verified = logs.count { it.verificationState == "Auto-Verified" }
    val pending = logs.count { it.verificationState == "Pending Review" }
    val escalated = logs.count { it.verificationState == "Escalated" }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Policy,
                        contentDescription = null,
                        tint = SovereignNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = BiText("Automated Telemetry Audit Engine", "ລະບົບບັນທຶກກວດສອບຊັບສິນອັດຕະໂນມັດ").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "SHA-256", toneColor = EmeraldOperational)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "Verified: $verified", toneColor = EmeraldOperational)
                StatusBadge(text = "Pending: $pending", toneColor = AmberWarning)
                StatusBadge(text = "Escalated: $escalated", toneColor = if (escalated > 0) CrimsonAlert else EmeraldOperational)
            }

            Button(
                onClick = onRunSweep,
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("aia_audit_sweep_btn")
            ) {
                Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = BiText("Run Automated RFID + IoT + GL Audit Sweep", "ກວດສອບ RFID + IoT + GL ອັດຕະໂນມັດ").get(lang),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Module 17 — Automated Asset Audit Log Entry Card (Tab 4).
 */
@Composable
fun AssetAutoAuditLogCard(
    lang: AppLanguage,
    log: DemoAssetAutoAuditLog,
    onVerify: () -> Unit,
    onEscalate: () -> Unit
) {
    val stateTone = when (log.verificationState) {
        "Auto-Verified" -> EmeraldOperational
        "Escalated" -> CrimsonAlert
        else -> AmberWarning
    }
    val sourceTone = when (log.triggerSource) {
        "RFID Gate" -> SapphireInfo
        "IoT Telemetry" -> SovereignGold
        "GL Depreciation" -> EmeraldOperational
        else -> CrimsonAlert
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (log.verificationState == "Escalated") 1.5.dp else 1.dp,
            color = if (log.verificationState == "Escalated") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_audit_card_${log.id}")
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
                            text = log.auditEventCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = log.triggerSource, toneColor = sourceTone)
                }
                StatusBadge(text = log.verificationState, toneColor = stateTone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = log.assetName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${log.assetTag} • ${log.departmentCode} • ${log.timestampLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = log.deltaSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BiText("Immutable Hash", "ລະຫັດຢືນຢັນ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = log.integrityHash,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                }
            }

            if (log.verificationState != "Auto-Verified" || log.verificationState == "Pending Review") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (log.verificationState != "Escalated") {
                        OutlinedButton(
                            onClick = onEscalate,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("aia_audit_escalate_${log.id}")
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(BiText("Escalate", "ຍົກລະດັບ").get(lang), maxLines = 1)
                        }
                    }
                    Button(
                        onClick = onVerify,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("aia_audit_verify_${log.id}")
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Verify Log", "ຢັ້ງຢືນ").get(lang), maxLines = 1)
                    }
                }
            }
        }
    }
}
