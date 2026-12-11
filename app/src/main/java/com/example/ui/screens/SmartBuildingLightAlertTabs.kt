package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

/**
 * Module 19 — Intelligent Lighting Energy Overview Card (Tab 3).
 */
@Composable
fun LightingEnergyOverviewCard(
    lang: AppLanguage,
    circuits: List<DemoSmartLightingSchedule>
) {
    val activeCount = circuits.count { it.isOn }
    val totalWatts = circuits.sumOf { it.powerWatts }
    val daylightCount = circuits.count { it.daylightHarvesting }
    val maxWatts = (circuits.size * 2400).coerceAtLeast(1)
    val loadRatio = (totalWatts.toFloat() / maxWatts.toFloat()).coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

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
                    text = BiText("DALI-2 Tower Lighting Load", "ພະລັງງານແສງສະຫວ່າງ DALI-2 ທັງໝົດ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "${String.format("%.2f", totalWatts / 1000.0)} kW",
                    toneColor = SovereignGold
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = SovereignGoldBright,
                    size = Size(size.width * loadRatio, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "Active: $activeCount/${circuits.size}", toneColor = EmeraldOperational)
                StatusBadge(text = "Daylight Auto: $daylightCount", toneColor = SapphireInfo)
            }
        }
    }
}

/**
 * Module 19 — Intelligent Lighting Circuit Card with Power Switch & Scene/Dimming CTA (Tab 3).
 */
@Composable
fun SmartLightingCircuitCard(
    lang: AppLanguage,
    circuit: DemoSmartLightingSchedule,
    onTogglePower: () -> Unit,
    onCycleScene: () -> Unit
) {
    val activeTone = if (circuit.isOn) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (circuit.isOn) 1.2.dp else 1.dp,
            color = if (circuit.isOn) SovereignGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iot_light_card_${circuit.id}")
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
                            text = circuit.circuitCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (circuit.daylightHarvesting) {
                        StatusBadge(
                            text = BiText("Daylight Auto", "ແສງທຳມະຊາດ").get(lang),
                            toneColor = SapphireInfo
                        )
                    }
                }
                Switch(
                    checked = circuit.isOn,
                    onCheckedChange = { onTogglePower() },
                    modifier = Modifier.testTag("iot_light_switch_${circuit.id}")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = circuit.zoneName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${circuit.floorCode} • ${BiText("Schedule", "ຕາຕະລາງ").get(lang)}: ${circuit.scheduleWindow}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${circuit.scenePreset} (${if (circuit.isOn) "${circuit.brightnessPct}%" else "OFF"})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = activeTone
                )
                Text(
                    text = "${circuit.powerWatts} W",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (circuit.isOn) SovereignNavy else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { if (circuit.isOn) (circuit.brightnessPct / 100f).coerceIn(0f, 1f) else 0f },
                color = SovereignGoldBright,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            OutlinedButton(
                onClick = onCycleScene,
                border = BorderStroke(1.dp, SovereignNavy),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("iot_light_scene_${circuit.id}")
            ) {
                Icon(Icons.Filled.Brightness6, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = BiText("Cycle Scene & Dimming Preset", "ປ່ຽນໂໝດແສງ ແລະ ລະດັບຄວາມສະຫວ່າງ").get(lang),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Module 19 — Automated BMS Maintenance Alert Dispatch Summary Card (Tab 4).
 */
@Composable
fun IotAlertDispatchSummaryCard(
    lang: AppLanguage,
    alerts: List<DemoIotMaintenanceAlert>
) {
    val triggered = alerts.count { it.status == "Triggered" }
    val dispatched = alerts.count { it.status == "Dispatched" }
    val resolved = alerts.count { it.status == "Resolved" }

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
                        imageVector = Icons.Filled.Router,
                        contentDescription = null,
                        tint = SovereignNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = BiText("BACnet / MQTT Auto-Dispatch Rules", "ກົດສົ່ງຊ່າງອັດຕະໂນມັດ BACnet / MQTT").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "Online", toneColor = EmeraldOperational)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "Triggered: $triggered", toneColor = if (triggered > 0) CrimsonAlert else EmeraldOperational)
                StatusBadge(text = "Dispatched: $dispatched", toneColor = AmberWarning)
                StatusBadge(text = "Resolved: $resolved", toneColor = EmeraldOperational)
            }
        }
    }
}

/**
 * Module 19 — Automated BMS Maintenance Alert Card with Dispatch / Resolve CTA (Tab 4).
 */
@Composable
fun IotMaintenanceAlertCard(
    lang: AppLanguage,
    alert: DemoIotMaintenanceAlert,
    onDispatch: () -> Unit
) {
    val severityTone = when (alert.severity) {
        "Critical" -> CrimsonAlert
        "High" -> AmberWarning
        else -> SapphireInfo
    }
    val statusTone = when (alert.status) {
        "Resolved" -> EmeraldOperational
        "Dispatched" -> SapphireInfo
        else -> CrimsonAlert
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (alert.status == "Triggered" && alert.severity == "Critical") 1.5.dp else 1.dp,
            color = if (alert.status == "Triggered" && alert.severity == "Critical") CrimsonAlert.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iot_alert_card_${alert.id}")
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
                            text = alert.alertCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = alert.severity, toneColor = severityTone)
                }
                StatusBadge(text = alert.status, toneColor = statusTone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = alert.equipmentName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${alert.sensorId} • ${alert.floorCode} • ${alert.faultCategory} • ${alert.detectedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = severityTone.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, severityTone.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = severityTone,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = alert.autoRuleTriggered,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "${BiText("Assigned Technician", "ຊ່າງຮັບຜິດຊອບ").get(lang)}: ${alert.assignedTechnician}",
                style = MaterialTheme.typography.labelSmall,
                color = SovereignNavyLight,
                fontWeight = FontWeight.SemiBold
            )

            if (alert.status != "Resolved") {
                val isDispatched = alert.status == "Dispatched"
                Button(
                    onClick = onDispatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDispatched) EmeraldOperational else SovereignNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("iot_alert_action_${alert.id}")
                ) {
                    Icon(
                        imageVector = if (isDispatched) Icons.Filled.TaskAlt else Icons.Filled.Engineering,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isDispatched) {
                            BiText("Confirm Technician Repair & Resolve", "ຢືນຢັນການສ້ອມແປງສຳເລັດ").get(lang)
                        } else {
                            BiText("Auto-Dispatch BMS Maintenance Crew", "ສົ່ງທີມຊ່າງ BMS ເຂົ້າແກ້ໄຂ").get(lang)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
