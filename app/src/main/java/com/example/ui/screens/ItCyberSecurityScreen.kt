package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class CyberOpsTab(val label: BiText, val icon: ImageVector) {
    ASSETS(BiText("IT Assets", "ຊັບສິນ IT"), Icons.Filled.Dns),
    VULNERABILITIES(BiText("Vuln Scan", "ຊ່ອງໂຫວ່ CVE"), Icons.Filled.BugReport),
    ACCESS_LOGS(BiText("Access Logs", "ບັນທຶກການເຂົ້າເຖິງ"), Icons.Filled.VerifiedUser),
    INCIDENTS(BiText("IR Tickets", "ແຈ້ງເຫດ SOC"), Icons.Filled.SupportAgent)
}

private val IT_ASSET_TYPES = listOf("All", "Cloud / DB", "Firewall / Net", "Server", "Biometric IoT", "Endpoint")
private val VULN_SEVERITIES = listOf("All", "Critical", "High", "Medium", "Low")
private val ACL_DECISIONS = listOf("All", "Blocked", "MFA Challenged", "Allowed")
private val IR_STAGES = listOf("All", "New", "Triaging", "Contained", "Resolved")

/**
 * Module 14 — IT & Cyber Security Operations (SOC) Screen.
 * Features IT Asset Inventory with EDR Isolation, Vulnerability Scanning Alerts (CVE/CVSS),
 * Zero-Trust Access Control Logs, and SOC Incident Response Ticketing.
 */
@Composable
fun ItCyberSecurityWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(CyberOpsTab.ASSETS) }
    var assetTypeFilter by remember { mutableStateOf("All") }
    var assetSearch by remember { mutableStateOf("") }
    var vulnSeverityFilter by remember { mutableStateOf("All") }
    var aclDecisionFilter by remember { mutableStateOf("All") }
    var ticketStageFilter by remember { mutableStateOf("All") }
    var showCreateTicketForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != CyberOpsTab.ASSETS) {
        activeTab = CyberOpsTab.ASSETS
    }

    val protectedAssets = remember(state.itInfraAssets) {
        state.itInfraAssets.count { it.edrStatus == "Protected" }
    }
    val openVulns = remember(state.vulnerabilityAlerts) {
        state.vulnerabilityAlerts.count { it.status != "Patched" }
    }
    val blockedAcls = remember(state.accessControlLogs) {
        state.accessControlLogs.count { it.decision == "Blocked" }
    }
    val openTickets = remember(state.cyberIncidentTickets) {
        state.cyberIncidentTickets.count { it.stage != "Resolved" }
    }
    val posturePct = remember(state.itInfraAssets, state.vulnerabilityAlerts) {
        val assetScore = if (state.itInfraAssets.isEmpty()) 100 else (protectedAssets * 100) / state.itInfraAssets.size
        val patched = state.vulnerabilityAlerts.count { it.status == "Patched" }
        val vulnScore = if (state.vulnerabilityAlerts.isEmpty()) 100 else (patched * 100) / state.vulnerabilityAlerts.size
        ((assetScore * 0.55f) + (vulnScore * 0.45f)).toInt().coerceIn(0, 100)
    }

    val filteredAssets = remember(state.itInfraAssets, assetTypeFilter, assetSearch) {
        val q = assetSearch.trim()
        state.itInfraAssets.filter { asset ->
            val typeOk = assetTypeFilter == "All" || asset.assetType == assetTypeFilter
            val queryOk = q.isBlank() ||
                asset.hostname.contains(q, true) ||
                asset.assetCode.contains(q, true) ||
                asset.ipAddress.contains(q, true) ||
                asset.ownerDept.contains(q, true)
            typeOk && queryOk
        }
    }
    val filteredVulns = remember(state.vulnerabilityAlerts, vulnSeverityFilter) {
        state.vulnerabilityAlerts.filter { vulnSeverityFilter == "All" || it.severity == vulnSeverityFilter }
    }
    val filteredAcls = remember(state.accessControlLogs, aclDecisionFilter) {
        state.accessControlLogs.filter { aclDecisionFilter == "All" || it.decision == aclDecisionFilter }
    }
    val filteredTickets = remember(state.cyberIncidentTickets, ticketStageFilter) {
        state.cyberIncidentTickets.filter { ticketStageFilter == "All" || it.stage == ticketStageFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Cyber Teal SOC Command Header
        item {
            CyberSocCommandHeaderCard(
                lang = lang,
                posturePct = posturePct,
                totalAssets = state.itInfraAssets.size,
                openVulns = openVulns,
                blockedAcls = blockedAcls,
                openTickets = openTickets,
                onRunScan = {
                    activeTab = CyberOpsTab.VULNERABILITIES
                    vm.runVulnerabilityScan()
                },
                onNewTicket = {
                    activeTab = CyberOpsTab.INCIDENTS
                    showCreateTicketForm = true
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 14 IT & Cyber Security Operations (SOC) Pack", "PDF")
                }
            )
        }

        // 2. Scrollable 4-Tab Pill Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CyberOpsTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) SovereignGold.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("soc_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) SovereignGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            // =================================================================
            // TAB 1: IT ASSET INVENTORY & EDR POSTURE
            // =================================================================
            CyberOpsTab.ASSETS -> {
                item {
                    ItAssetPostureBarCard(assets = state.itInfraAssets, lang = lang)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ທະບຽນຊັບສິນ IT & ໂຄງສ້າງພື້ນຖານ (${filteredAssets.size})" else "IT & OT Asset Inventory (${filteredAssets.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຕິດຕາມ EDR, ລະດັບ Patch ແລະ ການແຍກເຄືອຂ່າຍສຸກເສີນ" else "Live EDR protection, patch baseline & one-tap VLAN quarantine"
                        )
                        OutlinedTextField(
                            value = assetSearch,
                            onValueChange = { assetSearch = it },
                            placeholder = {
                                Text(if (lang == AppLanguage.LO) "ຄົ້ນຫາ Hostname, IP, ຫຼື ລະຫັດ..." else "Filter hostname, IP, code or dept...")
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("soc_asset_search_input")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IT_ASSET_TYPES.forEach { t ->
                                FilterChip(
                                    selected = assetTypeFilter == t,
                                    onClick = { assetTypeFilter = t },
                                    label = { Text(if (t == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else t) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("soc_asset_type_${t.lowercase().replace(" ", "_").replace("/", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredAssets, key = { it.id }) { asset ->
                    ItInfraAssetCard(
                        asset = asset,
                        lang = lang,
                        onToggleIsolation = { vm.toggleItAssetIsolation(asset) }
                    )
                }
            }

            // =================================================================
            // TAB 2: VULNERABILITY SCANNING ALERTS (CVE / CVSS)
            // =================================================================
            CyberOpsTab.VULNERABILITIES -> {
                item {
                    VulnerabilityScannerHeroCard(
                        alerts = state.vulnerabilityAlerts,
                        lastScanLabel = state.lastCyberScanLabel,
                        lang = lang,
                        onRunScan = { vm.runVulnerabilityScan() }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ການແຈ້ງເຕືອນຊ່ອງໂຫວ່ CVE (${filteredVulns.size})" else "Vulnerability Scanning Alerts (${filteredVulns.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຈັດລຳດັບຕາມ CVSS v3.1 & ການອັບເດດແພັດຊ໌ຄວາມປອດໄພ" else "CVSS v3.1 prioritized findings & tracked patch remediation"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VULN_SEVERITIES.forEach { sev ->
                                FilterChip(
                                    selected = vulnSeverityFilter == sev,
                                    onClick = { vulnSeverityFilter = sev },
                                    label = { Text(if (sev == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else sev) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("soc_vuln_filter_${sev.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredVulns, key = { it.id }) { alert ->
                    VulnerabilityAlertCard(
                        alert = alert,
                        lang = lang,
                        onRemediate = { vm.remediateVulnerability(alert) }
                    )
                }
            }

            // =================================================================
            // TAB 3: ACCESS CONTROL LOGS (IAM / ZERO-TRUST)
            // =================================================================
            CyberOpsTab.ACCESS_LOGS -> {
                item {
                    AccessControlTelemetryCard(logs = state.accessControlLogs, lang = lang)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນທຶກການຄວບຄຸມການເຂົ້າເຖິງ (${filteredAcls.size})" else "Zero-Trust Access Control Logs (${filteredAcls.size})",
                            subtitle = if (lang == AppLanguage.LO) "SSO, PKI Smartcard, Bastion PAM & ການບລັອກອັດຕະໂນມັດ" else "SSO/MFA, PKI Smartcard, PAM Bastion & real-time session revocation"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ACL_DECISIONS.forEach { dec ->
                                FilterChip(
                                    selected = aclDecisionFilter == dec,
                                    onClick = { aclDecisionFilter = dec },
                                    label = { Text(if (dec == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else dec) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("soc_acl_filter_${dec.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredAcls, key = { it.id }) { log ->
                    AccessControlLogCard(
                        log = log,
                        lang = lang,
                        onRevoke = { vm.revokeAccessSession(log) }
                    )
                }
            }

            // =================================================================
            // TAB 4: INCIDENT RESPONSE TICKETING (SOC IR)
            // =================================================================
            CyberOpsTab.INCIDENTS -> {
                item {
                    IncidentResponseSlaCard(
                        tickets = state.cyberIncidentTickets,
                        lang = lang,
                        onToggleCreate = { showCreateTicketForm = !showCreateTicketForm },
                        isFormOpen = showCreateTicketForm
                    )
                }

                item {
                    AnimatedVisibility(visible = showCreateTicketForm) {
                        CreateCyberTicketFormCard(
                            lang = lang,
                            onCancel = { showCreateTicketForm = false },
                            onSubmit = { title, cat, sev, sys, play ->
                                vm.createCyberIncidentTicket(title, cat, sev, sys, play)
                                showCreateTicketForm = false
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ໃບແຈ້ງເຫດຕອບໂຕ້ໄພໄຊເບີ (${filteredTickets.size})" else "SOC Incident Response Tickets (${filteredTickets.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຂັ້ນຕອນ New › Triaging › Contained › Resolved ພ້ອມ SLA" else "NIST IR lifecycle (New › Triaging › Contained › Resolved) with SLA tracking"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IR_STAGES.forEach { st ->
                                FilterChip(
                                    selected = ticketStageFilter == st,
                                    onClick = { ticketStageFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("soc_ir_filter_${st.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredTickets, key = { it.id }) { ticket ->
                    CyberIncidentTicketCard(
                        ticket = ticket,
                        lang = lang,
                        onAdvanceStage = { vm.advanceCyberIncidentTicket(ticket) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CyberSocCommandHeaderCard(
    lang: AppLanguage,
    posturePct: Int,
    totalAssets: Int,
    openVulns: Int,
    blockedAcls: Int,
    openTickets: Int,
    onRunScan: () -> Unit,
    onNewTicket: () -> Unit,
    onExportPdf: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF0E3A4A))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 14 • ປະຕິບັດການ IT & ຄວາມປອດໄພໄຊເບີ" else "MODULE 14 • IT & CYBER SECURITY OPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນປະຕິບັດການໄຊເບີ (LHSE SOC)" else "LHSE Cyber Defense & SOC Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (posturePct >= 75) EmeraldOperational.copy(alpha = 0.24f) else AmberWarning.copy(alpha = 0.26f),
                    border = BorderStroke(
                        1.dp,
                        if (posturePct >= 75) EmeraldOperational.copy(alpha = 0.75f) else AmberWarning.copy(alpha = 0.75f)
                    )
                ) {
                    Text(
                        text = "Posture $posturePct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (posturePct >= 75) Color(0xFF86EFAC) else Color(0xFFFCD34D),
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SocKpiTile(
                    label = if (lang == AppLanguage.LO) "ຊັບສິນ" else "Assets",
                    value = "$totalAssets",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                SocKpiTile(
                    label = "Open CVE",
                    value = "$openVulns",
                    accent = if (openVulns > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                SocKpiTile(
                    label = if (lang == AppLanguage.LO) "ບລັອກ ACL" else "Blocked",
                    value = "$blockedAcls",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                SocKpiTile(
                    label = "IR Open",
                    value = "$openTickets",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRunScan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("soc_header_run_scan")
                ) {
                    Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະແກນ CVE" else "Scan CVEs",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onNewTicket,
                    border = BorderStroke(1.dp, Color(0xFF93C5FD).copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBAE6FD)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("soc_header_new_ticket")
                ) {
                    Icon(Icons.Filled.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ແຈ້ງເຫດ" else "Ticket")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("soc_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun SocKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.74f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun ItAssetPostureBarCard(
    assets: List<DemoItInfraAsset>,
    lang: AppLanguage
) {
    val total = assets.size.coerceAtLeast(1)
    val protectedCount = assets.count { it.edrStatus == "Protected" }
    val pendingCount = assets.count { it.edrStatus == "Patch Pending" }
    val isolatedCount = assets.count { it.edrStatus == "Isolated" }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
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
                Text(
                    text = if (lang == AppLanguage.LO) "ສະຖານະຄວາມປອດໄພ EDR ຂອງຊັບສິນ IT" else "Endpoint & Server EDR Health",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = "DEMO EDR TELEMETRY", toneColor = SapphireInfo)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val w = size.width
                val h = size.height
                val protW = w * (protectedCount.toFloat() / total)
                val pendW = w * (pendingCount.toFloat() / total)
                val isoW = w * (isolatedCount.toFloat() / total)
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                if (protW > 0f) {
                    drawRoundRect(
                        color = EmeraldOperational,
                        topLeft = Offset.Zero,
                        size = Size(protW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }
                if (pendW > 0f) {
                    drawRect(
                        color = AmberWarning,
                        topLeft = Offset(protW, 0f),
                        size = Size(pendW, h)
                    )
                }
                if (isoW > 0f) {
                    drawRoundRect(
                        color = CrimsonAlert,
                        topLeft = Offset(protW + pendW, 0f),
                        size = Size(isoW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "● Protected: $protectedCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldOperational,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "● Patch Pending: $pendingCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarning,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "● Isolated: $isolatedCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonAlert,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ItInfraAssetCard(
    asset: DemoItInfraAsset,
    lang: AppLanguage,
    onToggleIsolation: () -> Unit
) {
    val edrColor = when (asset.edrStatus) {
        "Protected" -> EmeraldOperational
        "Patch Pending" -> AmberWarning
        else -> CrimsonAlert
    }
    val isIsolated = asset.edrStatus == "Isolated"

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (isIsolated) CrimsonAlert.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("soc_asset_card_${asset.id}")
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
                        text = "${asset.assetCode} • ${asset.ownerDept}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = asset.criticality, toneColor = if (asset.criticality == "Tier 1") SovereignGold else SapphireInfo)
                }
                StatusBadge(text = asset.edrStatus, toneColor = edrColor)
            }

            Text(
                text = asset.hostname,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${asset.assetType} • IP ${asset.ipAddress} • ${asset.osFirmware}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Patch: ${asset.patchLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = asset.lastHeartbeat,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onToggleIsolation,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isIsolated) EmeraldOperational.copy(alpha = 0.16f) else CrimsonAlert.copy(alpha = 0.14f),
                        contentColor = if (isIsolated) EmeraldOperational else CrimsonAlert
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("soc_isolate_btn_${asset.id}")
                ) {
                    Icon(
                        imageVector = if (isIsolated) Icons.Filled.LockOpen else Icons.Filled.Block,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isIsolated) {
                            if (lang == AppLanguage.LO) "ກູ້ຄືນ VLAN" else "Restore"
                        } else {
                            if (lang == AppLanguage.LO) "ແຍກອຸປະກອນ" else "Isolate"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VulnerabilityScannerHeroCard(
    alerts: List<DemoVulnerabilityAlert>,
    lastScanLabel: String,
    lang: AppLanguage,
    onRunScan: () -> Unit
) {
    val crit = alerts.count { it.severity == "Critical" && it.status != "Patched" }
    val high = alerts.count { it.severity == "High" && it.status != "Patched" }
    val patched = alerts.count { it.status == "Patched" }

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
                        text = "DEMO SCANNER • QUALYS / TENABLE ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະຖານະການສະແກນຊ່ອງໂຫວ່ CVE" else "Continuous CVE Exposure Scan",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Last run: $lastScanLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                Button(
                    onClick = onRunScan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("soc_vuln_scan_now_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ສະແກນ" else "Scan", fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SocKpiTile(label = "Crit Open", value = "$crit", accent = Color(0xFFFCA5A5), modifier = Modifier.weight(1f))
                SocKpiTile(label = "High Open", value = "$high", accent = Color(0xFFFDBA74), modifier = Modifier.weight(1f))
                SocKpiTile(label = "Patched", value = "$patched/${alerts.size}", accent = Color(0xFF86EFAC), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VulnerabilityAlertCard(
    alert: DemoVulnerabilityAlert,
    lang: AppLanguage,
    onRemediate: () -> Unit
) {
    val sevColor = when (alert.severity) {
        "Critical" -> CrimsonAlert
        "High" -> Color(0xFFEA580C)
        "Medium" -> AmberWarning
        else -> SapphireInfo
    }
    val statusColor = when (alert.status) {
        "Patched" -> EmeraldOperational
        "Patching" -> SapphireInfo
        else -> CrimsonAlert
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("soc_vuln_card_${alert.id}")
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
                        text = alert.cveId,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = "${alert.severity} • ${"%.1f".format(alert.cvssScore)}", toneColor = sevColor)
                }
                StatusBadge(text = alert.status, toneColor = statusColor)
            }

            Text(
                text = alert.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${alert.affectedAssetCode} (${alert.affectedAssetName}) • Detected ${alert.detectedAt}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = alert.remediationAction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (alert.status != "Patched") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onRemediate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (alert.status == "Open") SovereignNavy else EmeraldOperational,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("soc_patch_btn_${alert.id}")
                    ) {
                        Icon(
                            imageVector = if (alert.status == "Open") Icons.Filled.SystemUpdateAlt else Icons.Filled.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (alert.status == "Open") {
                                if (lang == AppLanguage.LO) "ເລີ່ມອັບເດດແພັດຊ໌" else "Start Patching"
                            } else {
                                if (lang == AppLanguage.LO) "ຢືນຢັນແພັດຊ໌ສຳເລັດ" else "Verify Patched"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
