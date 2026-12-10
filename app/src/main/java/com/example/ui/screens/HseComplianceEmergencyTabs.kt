package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.model.DemoHseComplianceItem
import com.example.model.DemoHseEmergencyProtocol
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// MODULE 09 — REGULATORY & ISO COMPLIANCE TRACKING COMPOSABLES
// =============================================================================

@Composable
fun HseComplianceOverviewCard(
    items: List<DemoHseComplianceItem>,
    avgCompliancePct: Int,
    lang: AppLanguage
) {
    val compliantCount = remember(items) { items.count { it.status == "Compliant" } }
    val attentionCount = remember(items) { items.count { it.status != "Compliant" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_compliance_overview_card")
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
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (avgCompliancePct >= 85) EmeraldOperational else SovereignGoldBright,
                        startAngle = -90f,
                        sweepAngle = (avgCompliancePct / 100f) * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$avgCompliancePct%",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "ISO/REG",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ດັດຊະນີການປະຕິບັດຕາມກົດໝາຍ HSE" else "HSE Regulatory Compliance Index",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (lang == AppLanguage.LO) {
                        "$compliantCount ຜ່ານມາດຕະຖານ • $attentionCount ຕ້ອງຕໍ່ອາຍຸ/ແກ້ໄຂ"
                    } else {
                        "$compliantCount Certified Compliant • $attentionCount Requiring Renewal"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Text(
                    text = "ISO 45001 • MoNRE Lao PDR • MOLSW • Fire Dept",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignGoldBright
                )
            }
        }
    }
}

@Composable
fun HseComplianceCard(
    item: DemoHseComplianceItem,
    lang: AppLanguage,
    onRenew: () -> Unit
) {
    val statusColor = when (item.status) {
        "Compliant" -> EmeraldOperational
        "Expiring Soon" -> AmberWarning
        else -> CrimsonAlert
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_compliance_card_${item.id}")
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
                        text = item.regulationCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                StatusBadge(text = item.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = item.standardName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.authority} • Dept: ${item.ownerDept}",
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
                        text = if (lang == AppLanguage.LO) "ໝົດອາຍຸ: ${item.expiryDate}" else "Valid Until: ${item.expiryDate}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${item.compliancePct}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                LinearProgressIndicator(
                    progress = { (item.compliancePct / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            if (item.status != "Compliant") {
                Button(
                    onClick = onRenew,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hse_renew_compliance_${item.id}")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຢັ້ງຢືນ ແລະ ຕໍ່ອາຍຸມາດຕະຖານ" else "Certify & Renew Permit",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =============================================================================
// MODULE 09 — EMERGENCY RESPONSE PROTOCOLS & HOTLINES COMPOSABLES
// =============================================================================

@Composable
fun HseEmergencyHotlineBanner(lang: AppLanguage) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF450A0A)),
        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_emergency_hotline_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CrimsonAlert),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Emergency,
                        contentDescription = "Emergency Hotlines",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = if (lang == AppLanguage.LO) "ສາຍດ່ວນສຸກເສີນ ສປປ ລາວ & LHSE (24/7)" else "LAO PDR & LHSE 24/7 EMERGENCY HOTLINES",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFCA5A5)
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ກົດເບິ່ງຂັ້ນຕອນ SOP ດ້ານລຸ່ມ ຫຼື ຊ້ອມແຜນສຸກເສີນ (DEMO)" else "Follow SOP checklists below or execute DEMO readiness drills",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HotlineChip(code = "1190", label = if (lang == AppLanguage.LO) "ດັບເພີງ" else "Fire", modifier = Modifier.weight(1f))
                HotlineChip(code = "1195", label = if (lang == AppLanguage.LO) "ສຸກເສີນ" else "EMS", modifier = Modifier.weight(1f))
                HotlineChip(code = "1191", label = if (lang == AppLanguage.LO) "ຕຳຫຼວດ" else "Police", modifier = Modifier.weight(1f))
                HotlineChip(code = "Ext.911", label = "LHSE HQ", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HotlineChip(
    code: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFCA5A5),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HseEmergencyProtocolCard(
    protocol: DemoHseEmergencyProtocol,
    lang: AppLanguage,
    onRunDrill: () -> Unit
) {
    var expanded by remember { mutableStateOf(protocol.protocolCode == "ERP-01") }
    val drillColor = if (protocol.drillStatus == "Verified") EmeraldOperational else AmberWarning

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_protocol_card_${protocol.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CrimsonAlert.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = protocol.protocolCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = protocol.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = protocol.drillStatus, toneColor = drillColor)
            }

            Text(
                text = if (lang == AppLanguage.LO) protocol.titleLo else protocol.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ProtocolInfoRow(
                    icon = Icons.Filled.PhoneInTalk,
                    label = if (lang == AppLanguage.LO) "ສາຍດ່ວນ:" else "Hotline:",
                    value = protocol.hotlineNumber
                )
                ProtocolInfoRow(
                    icon = Icons.Filled.Place,
                    label = if (lang == AppLanguage.LO) "ຈຸດລວມພົນ:" else "Assembly:",
                    value = protocol.assemblyPoint
                )
                ProtocolInfoRow(
                    icon = Icons.Filled.Shield,
                    label = if (lang == AppLanguage.LO) "ຫົວໜ້າທີມ:" else "Warden:",
                    value = "${protocol.wardenName} • Last Drill: ${protocol.lastDrillDate}"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ຂັ້ນຕອນປະຕິບັດມາດຕະຖານ (SOP)" else "Standard Operating Response Steps",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy
                        )
                        protocol.steps.forEachIndexed { idx, step ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(SovereignNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SovereignGoldBright,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hse_toggle_steps_${protocol.id}")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (expanded) {
                            if (lang == AppLanguage.LO) "ເຊື່ອງ SOP" else "Hide SOP"
                        } else {
                            if (lang == AppLanguage.LO) "ເບິ່ງ SOP" else "View SOP"
                        }
                    )
                }
                Button(
                    onClick = onRunDrill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hse_run_drill_${protocol.id}")
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊ້ອມແຜນ" else "Run Drill",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProtocolInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SovereignNavy,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
