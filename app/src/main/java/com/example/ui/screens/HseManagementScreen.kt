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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class HseTab(val label: BiText, val icon: ImageVector) {
    INCIDENTS(BiText("Incidents", "ລາຍງານເຫດການ"), Icons.Filled.ReportProblem),
    AUDITS(BiText("Safety Audits", "ກວດສອບຄວາມປອດໄພ"), Icons.Filled.FactCheck),
    COMPLIANCE(BiText("Compliance", "ມາດຕະຖານ & ກົດໝາຍ"), Icons.Filled.VerifiedUser),
    EMERGENCY(BiText("Emergency", "ແຜນສຸກເສີນ"), Icons.Filled.Emergency)
}

private val HSE_CATEGORIES = listOf(
    "Near Miss",
    "Electrical / Fire Hazard",
    "Environmental Spill",
    "Workplace Injury"
)

private val HSE_SEVERITIES = listOf("Critical", "High", "Medium", "Low")
private val HSE_DEPTS = listOf("OPS-IT", "HR-ADM", "PRC-FLT", "FIN-BDG", "EXEC")

/**
 * Module 09 — Health, Safety & Environment (HSE) Management Screen.
 * Features Incident Reporting & Stop-Work Workflow, Safety Audits with Score Analytics,
 * Regulatory & ISO Compliance Tracking, and Emergency Response Protocols.
 */
@Composable
fun HseManagementWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(HseTab.INCIDENTS) }
    var incidentSeverityFilter by remember { mutableStateOf("All") }
    var auditStatusFilter by remember { mutableStateOf("All") }
    var complianceFilter by remember { mutableStateOf("All") }
    var showReportIncidentForm by remember { mutableStateOf(false) }
    var showLogAuditForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != HseTab.INCIDENTS) {
        activeTab = HseTab.INCIDENTS
    }

    val openIncidentsCount = remember(state.hseIncidents) {
        state.hseIncidents.count { it.status != "Closed" }
    }
    val avgAuditScore = remember(state.hseAudits) {
        if (state.hseAudits.isEmpty()) 0 else state.hseAudits.sumOf { it.scorePct } / state.hseAudits.size
    }
    val avgCompliancePct = remember(state.hseCompliance) {
        if (state.hseCompliance.isEmpty()) 0 else state.hseCompliance.sumOf { it.compliancePct } / state.hseCompliance.size
    }
    val verifiedDrillsCount = remember(state.hseProtocols) {
        state.hseProtocols.count { it.drillStatus == "Verified" }
    }

    val filteredIncidents = remember(state.hseIncidents, incidentSeverityFilter) {
        state.hseIncidents.filter { incidentSeverityFilter == "All" || it.severity == incidentSeverityFilter }
    }
    val filteredAudits = remember(state.hseAudits, auditStatusFilter) {
        state.hseAudits.filter { auditStatusFilter == "All" || it.status == auditStatusFilter }
    }
    val filteredCompliance = remember(state.hseCompliance, complianceFilter) {
        state.hseCompliance.filter { complianceFilter == "All" || it.status == complianceFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Emerald HSE Command Header
        item {
            HseCommandHeaderCard(
                lang = lang,
                daysWithoutLti = state.hseDaysWithoutLti,
                openIncidentsCount = openIncidentsCount,
                avgAuditScore = avgAuditScore,
                avgCompliancePct = avgCompliancePct,
                verifiedDrillsCount = verifiedDrillsCount,
                totalProtocols = state.hseProtocols.size,
                onReportIncidentClick = {
                    activeTab = HseTab.INCIDENTS
                    showReportIncidentForm = true
                },
                onOpenEmergencyClick = {
                    activeTab = HseTab.EMERGENCY
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 09 HSE Incidents, Audits & ISO Compliance Pack", "PDF")
                }
            )
        }

        // 2. Scrollable 4-Tab Sovereign Navy Pill Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HseTab.entries.forEach { tab ->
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
                            .testTag("hse_tab_${tab.name.lowercase()}")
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
            // TAB 1: INCIDENT REPORTING & STOP-WORK WORKFLOW
            // =================================================================
            HseTab.INCIDENTS -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ລາຍງານເຫດການ HSE (${filteredIncidents.size})" else "HSE Incident Register (${filteredIncidents.size})",
                            subtitle = if (lang == AppLanguage.LO) "ເກືອບເກີດອຸບັດຕິເຫດ, ໄຟຟ້າ, ສິ່ງແວດລ້ອມ" else "Near misses, electrical hazards, spills & workplace safety"
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("All") + HSE_SEVERITIES).forEach { sev ->
                                FilterChip(
                                    selected = incidentSeverityFilter == sev,
                                    onClick = { incidentSeverityFilter = sev },
                                    label = { Text(if (sev == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else sev) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hse_sev_chip_${sev.lowercase()}")
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = { showReportIncidentForm = !showReportIncidentForm },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hse_toggle_report_form")
                        ) {
                            Icon(
                                imageVector = if (showReportIncidentForm) Icons.Filled.Close else Icons.Filled.AddAlert,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.LO) "ແຈ້ງເຫດ" else "New")
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showReportIncidentForm) {
                        ReportIncidentFormCard(
                            lang = lang,
                            onCancel = { showReportIncidentForm = false },
                            onSubmit = { title, cat, sev, site, dept, action ->
                                vm.reportHseIncident(title, cat, sev, site, dept, action)
                                showReportIncidentForm = false
                            }
                        )
                    }
                }

                items(filteredIncidents, key = { it.id }) { incident ->
                    HseIncidentCard(
                        incident = incident,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceHseIncidentStatus(incident) }
                    )
                }
            }

            // =================================================================
            // TAB 2: SAFETY AUDITS & SITE INSPECTION SCORECARDS
            // =================================================================
            HseTab.AUDITS -> {
                item {
                    HseAuditScoreChartCard(
                        audits = state.hseAudits,
                        avgScore = avgAuditScore,
                        lang = lang,
                        onToggleForm = { showLogAuditForm = !showLogAuditForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showLogAuditForm) {
                        LogSafetyAuditFormCard(
                            lang = lang,
                            onCancel = { showLogAuditForm = false },
                            onSubmit = { title, site, score, findings ->
                                vm.logHseSafetyAudit(title, site, score, findings)
                                showLogAuditForm = false
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ລາຍການກວດສອບຄວາມປອດໄພ (${filteredAudits.size})" else "Site Safety Inspections (${filteredAudits.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຄະແນນການກວດກາ, ຂໍ້ຄົງຄ້າງ ແລະ ລາຍການກວດສອບ" else "Inspection scores, open findings & corrective checklists"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Action Required", "In Progress", "Scheduled", "Passed").forEach { st ->
                                FilterChip(
                                    selected = auditStatusFilter == st,
                                    onClick = { auditStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hse_audit_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredAudits, key = { it.id }) { audit ->
                    HseSafetyAuditCard(
                        audit = audit,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceHseAuditStatus(audit) }
                    )
                }
            }

            // =================================================================
            // TAB 3: REGULATORY & ISO COMPLIANCE TRACKING
            // =================================================================
            HseTab.COMPLIANCE -> {
                item {
                    HseComplianceOverviewCard(
                        items = state.hseCompliance,
                        avgCompliancePct = avgCompliancePct,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ໃບຢັ້ງຢືນ ແລະ ມາດຕະຖານ HSE (${filteredCompliance.size})" else "Regulatory & ISO Certifications (${filteredCompliance.size})",
                            subtitle = if (lang == AppLanguage.LO) "ISO 45001, MoNRE, ກະຊວງແຮງງານ & ດັບເພີງ" else "ISO 45001, MoNRE Lao PDR, Labour Safety & Fire Clearance"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Non-Compliant", "Expiring Soon", "Compliant").forEach { st ->
                                FilterChip(
                                    selected = complianceFilter == st,
                                    onClick = { complianceFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hse_comp_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredCompliance, key = { it.id }) { item ->
                    HseComplianceCard(
                        item = item,
                        lang = lang,
                        onRenew = { vm.renewHseCompliance(item) }
                    )
                }
            }

            // =================================================================
            // TAB 4: EMERGENCY RESPONSE PROTOCOLS & DRILLS
            // =================================================================
            HseTab.EMERGENCY -> {
                item {
                    HseEmergencyHotlineBanner(lang = lang)
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຂັ້ນຕອນປະຕິບັດສຸກເສີນ (${state.hseProtocols.size})" else "Emergency Response Protocols (${state.hseProtocols.size})",
                        subtitle = if (lang == AppLanguage.LO) "ຈຸດລວມພົນ, ຫົວໜ້າທີມກູ້ໄພ ແລະ ການຊ້ອມແຜນ (DEMO)" else "Assembly points, floor wardens, SOP steps & safety drills (DEMO)"
                    )
                }

                items(state.hseProtocols, key = { it.id }) { protocol ->
                    HseEmergencyProtocolCard(
                        protocol = protocol,
                        lang = lang,
                        onRunDrill = { vm.triggerHseEmergencyDrill(protocol) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HseCommandHeaderCard(
    lang: AppLanguage,
    daysWithoutLti: Int,
    openIncidentsCount: Int,
    avgAuditScore: Int,
    avgCompliancePct: Int,
    verifiedDrillsCount: Int,
    totalProtocols: Int,
    onReportIncidentClick: () -> Unit,
    onOpenEmergencyClick: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF0E3A47))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 09 • ສຸຂະພາບ, ຄວາມປອດໄພ & ສິ່ງແວດລ້ອມ" else "MODULE 09 • HEALTH, SAFETY & ENVIRONMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນບັນຊາຄວາມປອດໄພ HSE" else "Zero-Harm HSE Command Hub",
                        style = MaterialTheme.typography.titleLarge,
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
                        text = "$daysWithoutLti LTI-Free",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF86EFAC),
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
                HseKpiTile(
                    label = if (lang == AppLanguage.LO) "ເຫດການເປີດ" else "Open",
                    value = "$openIncidentsCount",
                    accent = if (openIncidentsCount > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                HseKpiTile(
                    label = if (lang == AppLanguage.LO) "ກວດສອບ" else "Audit Avg",
                    value = "$avgAuditScore%",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                HseKpiTile(
                    label = if (lang == AppLanguage.LO) "ມາດຕະຖານ" else "ISO/Reg",
                    value = "$avgCompliancePct%",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                HseKpiTile(
                    label = if (lang == AppLanguage.LO) "ຊ້ອມແຜນ" else "Drills",
                    value = "$verifiedDrillsCount/$totalProtocols",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onReportIncidentClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hse_header_report_button")
                ) {
                    Icon(Icons.Filled.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ລາຍງານເຫດ" else "Report Hazard",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenEmergencyClick,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hse_header_sos_button")
                ) {
                    Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("SOP")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hse_export_pdf")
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
private fun HseKpiTile(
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
            color = Color.White.copy(alpha = 0.72f),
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
private fun ReportIncidentFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, category: String, severity: String, site: String, dept: String, action: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(HSE_CATEGORIES.first()) }
    var severity by remember { mutableStateOf("Medium") }
    var siteLocation by remember { mutableStateOf("LHSE HQ Vientiane • Floor 2") }
    var dept by remember { mutableStateOf(HSE_DEPTS.first()) }
    var immediateAction by remember { mutableStateOf("") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_report_incident_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ແບບຟອມລາຍງານເຫດການຄວາມປອດໄພ" else "Log Safety Incident or Hazard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ເຫດການ / ຄວາມສ່ຽງ" else "Incident / Hazard Title") },
                placeholder = { Text("e.g. Exposed cable near generator bay") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hse_incident_title_input")
            )
            Text(
                text = if (lang == AppLanguage.LO) "ປະເພດເຫດການ" else "Category",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HSE_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Text(
                text = if (lang == AppLanguage.LO) "ລະດັບຄວາມຮຸນແຮງ" else "Severity Level",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HSE_SEVERITIES.forEach { sev ->
                    FilterChip(
                        selected = severity == sev,
                        onClick = { severity = sev },
                        label = { Text(sev) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = siteLocation,
                onValueChange = { siteLocation = it },
                label = { Text(if (lang == AppLanguage.LO) "ສະຖານທີ່ເກີດເຫດ" else "Site / Building Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HSE_DEPTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = immediateAction,
                onValueChange = { immediateAction = it },
                label = { Text(if (lang == AppLanguage.LO) "ມາດຕະການແກ້ໄຂເບື້ອງຕົ້ນ" else "Immediate Containment / Action") },
                placeholder = { Text("e.g. Cordoned area & halted work") },
                modifier = Modifier.fillMaxWidth()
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
                    onClick = { onSubmit(title, category, severity, siteLocation, dept, immediateAction) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hse_submit_incident_button")
                ) {
                    Text(if (lang == AppLanguage.LO) "ສົ່ງລາຍງານ" else "Submit Report", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HseIncidentCard(
    incident: DemoHseIncident,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val severityColor = when (incident.severity) {
        "Critical" -> CrimsonAlert
        "High" -> Color(0xFFEA580C)
        "Medium" -> AmberWarning
        else -> SapphireInfo
    }
    val statusColor = when (incident.status) {
        "Reported" -> CrimsonAlert
        "Investigating" -> AmberWarning
        "Mitigated" -> SapphireInfo
        else -> EmeraldOperational
    }
    val nextActionLabel = when (incident.status) {
        "Reported" -> if (lang == AppLanguage.LO) "ເລີ່ມສືບສວນ" else "Investigate"
        "Investigating" -> if (lang == AppLanguage.LO) "ບັນທຶກການແກ້ໄຂ" else "Mark Mitigated"
        "Mitigated" -> if (lang == AppLanguage.LO) "ປິດລາຍງານ" else "Close Case"
        else -> null
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_incident_card_${incident.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SovereignNavy.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = incident.incidentCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = incident.severity, toneColor = severityColor)
                }
                StatusBadge(text = incident.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = incident.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${incident.category} • ${incident.siteLocation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ມາດຕະການແກ້ໄຂ:" else "Corrective Action:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = incident.correctiveAction,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${incident.reportedBy} (${incident.departmentCode})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = incident.reportedAt,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (nextActionLabel != null) {
                    Button(
                        onClick = onAdvanceStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hse_advance_incident_${incident.id}")
                    ) {
                        Text(nextActionLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HseAuditScoreChartCard(
    audits: List<DemoHseSafetyAudit>,
    avgScore: Int,
    lang: AppLanguage,
    onToggleForm: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        text = if (lang == AppLanguage.LO) "ຄະແນນການກວດສອບຄວາມປອດໄພ Q4" else "Q4 Site Safety Audit Scores",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະເລ່ຍ $avgScore% • ເປົ້າໝາຍອົງກອນ ≥ 85%" else "Enterprise Avg $avgScore% • LHSE Target ≥ 85%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = EmeraldOperational
                    )
                }
                FilledTonalButton(
                    onClick = onToggleForm,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hse_toggle_audit_form")
                ) {
                    Icon(Icons.Filled.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Log Audit")
                }
            }

            // Custom Canvas Bar Chart comparing recent safety audits
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val targetY = size.height * (1f - 0.85f)
                drawLine(
                    color = SovereignGold.copy(alpha = 0.7f),
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 2.5f
                )
                val visible = audits.take(5)
                if (visible.isNotEmpty()) {
                    val slotWidth = size.width / visible.size
                    val barWidth = (slotWidth * 0.56f).coerceAtMost(56f)
                    visible.forEachIndexed { index, audit ->
                        val frac = (audit.scorePct / 100f).coerceIn(0.08f, 1f)
                        val barH = size.height * frac
                        val left = index * slotWidth + (slotWidth - barWidth) / 2f
                        val barColor = when {
                            audit.scorePct >= 90 -> EmeraldOperational
                            audit.scorePct >= 80 -> SapphireInfo
                            else -> AmberWarning
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                audits.take(5).forEach { audit ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${audit.scorePct}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = audit.auditCode.takeLast(3),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogSafetyAuditFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, site: String, score: Int, findings: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var site by remember { mutableStateOf("LHSE HQ Vientiane") }
    var scoreText by remember { mutableStateOf("92") }
    var findingsText by remember { mutableStateOf("0") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_log_audit_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ບັນທຶກການກວດສອບຄວາມປອດໄພໃໝ່" else "File Site Safety Audit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ການກວດສອບ" else "Audit Title") },
                placeholder = { Text("e.g. Quarterly Warehouse PPE & Fire Check") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hse_audit_title_input")
            )
            OutlinedTextField(
                value = site,
                onValueChange = { site = it },
                label = { Text(if (lang == AppLanguage.LO) "ສະຖານທີ່ກວດສອບ" else "Inspected Site") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Score (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = findingsText,
                    onValueChange = { findingsText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Open Findings") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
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
                    onClick = {
                        onSubmit(
                            title,
                            site,
                            scoreText.toIntOrNull() ?: 90,
                            findingsText.toIntOrNull() ?: 0
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hse_submit_audit_button")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກຜົນ" else "Save Audit", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HseSafetyAuditCard(
    audit: DemoHseSafetyAudit,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val statusColor = when (audit.status) {
        "Passed" -> EmeraldOperational
        "Action Required" -> CrimsonAlert
        "In Progress" -> SapphireInfo
        else -> AmberWarning
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hse_audit_card_${audit.id}")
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
                    text = "${audit.siteLocation} • ${audit.inspector}",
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
                        text = if (lang == AppLanguage.LO) "ຄະແນນການປະເມີນ" else "Audit Score",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "${audit.scorePct}% • ${audit.openFindings} findings",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                LinearProgressIndicator(
                    progress = { (audit.scorePct / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                audit.checklistItems.forEach { check ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircleOutline,
                            contentDescription = null,
                            tint = EmeraldOperational,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = check,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (audit.status != "Passed") {
                Button(
                    onClick = onAdvanceStatus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hse_advance_audit_${audit.id}")
                ) {
                    Text(
                        text = if (audit.status == "Scheduled") {
                            if (lang == AppLanguage.LO) "ເລີ່ມການກວດສອບ" else "Start Inspection"
                        } else {
                            if (lang == AppLanguage.LO) "ປິດຂໍ້ຄົງຄ້າງ & ຜ່ານການກວດ" else "Verify Findings & Mark Passed"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
