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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

private val IR_CATEGORIES = listOf("Phishing / BEC", "Malware / EDR", "Unauthorized Access", "DDoS / Network")
private val IR_SEVERITIES = listOf("P1 Critical", "P2 High", "P3 Medium")

@Composable
internal fun AccessControlTelemetryCard(
    logs: List<DemoAccessControlLog>,
    lang: AppLanguage
) {
    val total = logs.size.coerceAtLeast(1)
    val allowed = logs.count { it.decision == "Allowed" }
    val challenged = logs.count { it.decision == "MFA Challenged" }
    val blocked = logs.count { it.decision == "Blocked" }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEMO SIEM • ZERO-TRUST IAM & PAM",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະຫຼຸບການກວດສອບສິດເຂົ້າເຖິງລະບົບ" else "Access Policy Decisions",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "${logs.size} Events", toneColor = SapphireInfo)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val w = size.width
                val h = size.height
                val allowW = w * (allowed.toFloat() / total)
                val challW = w * (challenged.toFloat() / total)
                val blockW = w * (blocked.toFloat() / total)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                if (allowW > 0f) {
                    drawRoundRect(
                        color = EmeraldOperational,
                        topLeft = Offset.Zero,
                        size = Size(allowW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }
                if (challW > 0f) {
                    drawRect(
                        color = AmberWarning,
                        topLeft = Offset(allowW, 0f),
                        size = Size(challW, h)
                    )
                }
                if (blockW > 0f) {
                    drawRoundRect(
                        color = CrimsonAlert,
                        topLeft = Offset(allowW + challW, 0f),
                        size = Size(blockW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Allowed: $allowed",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF86EFAC),
                    fontFamily = MonoFontFamily
                )
                Text(
                    text = "MFA Step-Up: $challenged",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFCD34D),
                    fontFamily = MonoFontFamily
                )
                Text(
                    text = "Blocked: $blocked",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFCA5A5),
                    fontFamily = MonoFontFamily
                )
            }
        }
    }
}

@Composable
internal fun AccessControlLogCard(
    log: DemoAccessControlLog,
    lang: AppLanguage,
    onRevoke: () -> Unit
) {
    val decColor = when (log.decision) {
        "Allowed" -> EmeraldOperational
        "MFA Challenged" -> AmberWarning
        else -> CrimsonAlert
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (log.decision == "Blocked") CrimsonAlert.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("soc_acl_card_${log.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${log.logCode} • ${log.timestamp}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = log.decision, toneColor = decColor)
            }

            Text(
                text = "${log.actorName} (${log.roleLabel})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${log.resourceTarget}\nIP: ${log.sourceIp} • ${log.authMethod}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = decColor.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = log.anomalyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (log.decision != "Blocked") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    FilledTonalButton(
                        onClick = onRevoke,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CrimsonAlert.copy(alpha = 0.14f),
                            contentColor = CrimsonAlert
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("soc_revoke_acl_btn_${log.id}")
                    ) {
                        Icon(Icons.Filled.GppBad, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.LO) "ຍົກເລີກເຊສຊັນ" else "Revoke Session",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun IncidentResponseSlaCard(
    tickets: List<DemoCyberIncidentTicket>,
    lang: AppLanguage,
    isFormOpen: Boolean,
    onToggleCreate: () -> Unit
) {
    val activeP1 = tickets.count { it.severity == "P1 Critical" && it.stage != "Resolved" }
    val contained = tickets.count { it.stage == "Contained" }
    val resolved = tickets.count { it.stage == "Resolved" }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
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
                        text = if (lang == AppLanguage.LO) "ສູນຕອບໂຕ້ເຫດສຸກເສີນໄຊເບີ (CSIRT)" else "CSIRT Incident Response Queue",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = "P1 Active: $activeP1 • Contained: $contained • Resolved: $resolved",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onToggleCreate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormOpen) MaterialTheme.colorScheme.surfaceVariant else SovereignNavy,
                        contentColor = if (isFormOpen) MaterialTheme.colorScheme.onSurface else Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("soc_toggle_ticket_form")
                ) {
                    Icon(
                        imageVector = if (isFormOpen) Icons.Filled.Close else Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isFormOpen) {
                            if (lang == AppLanguage.LO) "ປິດ" else "Close"
                        } else {
                            if (lang == AppLanguage.LO) "ເປີດໃບແຈ້ງເຫດ" else "New Ticket"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
internal fun CreateCyberTicketFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, category: String, severity: String, system: String, playbook: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(IR_CATEGORIES.first()) }
    var severity by remember { mutableStateOf(IR_SEVERITIES[1]) }
    var affectedSystem by remember { mutableStateOf("") }
    var playbook by remember { mutableStateOf("") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("soc_create_ticket_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ເປີດໃບແຈ້ງເຫດໄຊເບີໃໝ່ (SOC Ticket)" else "Open SOC Incident Response Ticket",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ເຫດການ" else "Incident Summary") },
                placeholder = { Text("e.g. Suspicious PowerShell Execution on Finance PC") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("soc_ticket_title_input")
            )
            OutlinedTextField(
                value = affectedSystem,
                onValueChange = { affectedSystem = it },
                label = { Text(if (lang == AppLanguage.LO) "ລະບົບ ຫຼື ອຸປະກອນທີ່ກະທົບ" else "Affected Host / Service") },
                placeholder = { Text("e.g. exec-mbp-fin07.lhse (IT-END-118)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("soc_ticket_system_input")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IR_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IR_SEVERITIES.forEach { sev ->
                    FilterChip(
                        selected = severity == sev,
                        onClick = { severity = sev },
                        label = { Text(sev, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = playbook,
                onValueChange = { playbook = it },
                label = { Text(if (lang == AppLanguage.LO) "ບັນທຶກການຮັບມືເບື້ອງຕົ້ນ" else "Initial Containment Note (Optional)") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("soc_ticket_playbook_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
                }
                Button(
                    onClick = { onSubmit(title, category, severity, affectedSystem, playbook) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("soc_submit_ticket_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ສົ່ງເຂົ້າ SOC" else "Open Ticket", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun CyberIncidentTicketCard(
    ticket: DemoCyberIncidentTicket,
    lang: AppLanguage,
    onAdvanceStage: () -> Unit
) {
    val sevColor = when (ticket.severity) {
        "P1 Critical" -> CrimsonAlert
        "P2 High" -> AmberWarning
        else -> SapphireInfo
    }
    val stageColor = when (ticket.stage) {
        "Resolved" -> EmeraldOperational
        "Contained" -> SapphireInfo
        "Triaging" -> AmberWarning
        else -> CrimsonAlert
    }
    val stageIdx = when (ticket.stage) {
        "New" -> 1
        "Triaging" -> 2
        "Contained" -> 3
        else -> 4
    }
    val nextActionLabel = when (ticket.stage) {
        "New" -> if (lang == AppLanguage.LO) "ເລີ່ມກວດສອບ (Triage)" else "Begin Triage"
        "Triaging" -> if (lang == AppLanguage.LO) "ຢືນຢັນການກັກກັນ (Contain)" else "Mark Contained"
        "Contained" -> if (lang == AppLanguage.LO) "ປິດເຫດການ (Resolve)" else "Resolve Ticket"
        else -> null
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (ticket.severity == "P1 Critical" && ticket.stage != "Resolved") CrimsonAlert.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("soc_ticket_card_${ticket.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ticket.ticketCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = ticket.severity, toneColor = sevColor)
                }
                StatusBadge(text = ticket.stage, toneColor = stageColor)
            }

            Text(
                text = ticket.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${ticket.category} • ${ticket.affectedSystem}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 4-step IR lifecycle progress strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..4).forEach { step ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (step <= stageIdx) stageColor else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = ticket.playbookSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.assignedAnalyst,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${ticket.slaTarget} • ${ticket.openedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (nextActionLabel != null) {
                    Button(
                        onClick = onAdvanceStage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("soc_advance_ticket_${ticket.id}")
                    ) {
                        Text(nextActionLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
