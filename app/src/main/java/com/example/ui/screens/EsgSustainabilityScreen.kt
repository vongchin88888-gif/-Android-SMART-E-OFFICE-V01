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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

private enum class EsgTab(val label: BiText, val icon: ImageVector) {
    SMART_METERS(BiText("Smart Meters", "ມິເຕີໄຟຟ້າ"), Icons.Filled.ElectricBolt),
    CARBON(BiText("Carbon CO₂", "ຄ່າກາກບອນ CO₂"), Icons.Filled.Co2),
    AUDITS(BiText("Energy Audits", "ກວດພະລັງງານ"), Icons.Filled.EnergySavingsLeaf),
    ESG_DASHBOARD(BiText("ESG Board", "ລາຍງານ ESG"), Icons.Filled.Public)
}

private val CARBON_SCOPES = listOf("Scope 1", "Scope 2", "Scope 3")
private val ESG_DEPTS = listOf("OPS-IT", "PRC-FLT", "HR-ADM", "FIN-BDG", "EXEC")

/**
 * Module 10 — Energy, Sustainability & ESG Management Screen.
 * Features Real-Time Smart Meter Telemetry, Scope 1/2/3 Carbon Emission Tracking,
 * Energy Efficiency Auditing, and Executive ESG Reporting Dashboards.
 */
@Composable
fun EsgSustainabilityWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(EsgTab.SMART_METERS) }
    var selectedMeterId by remember(state.smartMeters) {
        mutableStateOf(state.smartMeters.firstOrNull()?.id)
    }
    var meterStatusFilter by remember { mutableStateOf("All") }
    var carbonScopeFilter by remember { mutableStateOf("All") }
    var auditStatusFilter by remember { mutableStateOf("All") }
    var showLogCarbonForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != EsgTab.SMART_METERS) {
        activeTab = EsgTab.SMART_METERS
    }

    val totalLiveKw = remember(state.smartMeters) { state.smartMeters.sumOf { it.currentKw } }
    val totalCarbonTco2e = remember(state.carbonRecords) { state.carbonRecords.sumOf { it.emissionsTco2e } }
    val avgEfficiencyPct = remember(state.energyAudits) {
        if (state.energyAudits.isEmpty()) 0 else state.energyAudits.sumOf { it.efficiencyScorePct } / state.energyAudits.size
    }
    val compositeEsgScore = remember(state.esgPillars) {
        if (state.esgPillars.isEmpty()) 0 else state.esgPillars.sumOf { it.scorePct } / state.esgPillars.size
    }

    val selectedMeter = remember(state.smartMeters, selectedMeterId) {
        state.smartMeters.firstOrNull { it.id == selectedMeterId } ?: state.smartMeters.firstOrNull()
    }
    val filteredMeters = remember(state.smartMeters, meterStatusFilter) {
        state.smartMeters.filter { meterStatusFilter == "All" || it.status == meterStatusFilter }
    }
    val filteredCarbon = remember(state.carbonRecords, carbonScopeFilter) {
        state.carbonRecords.filter { carbonScopeFilter == "All" || it.scope == carbonScopeFilter }
    }
    val filteredEnergyAudits = remember(state.energyAudits, auditStatusFilter) {
        state.energyAudits.filter { auditStatusFilter == "All" || it.status == auditStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Emerald Energy/ESG Command Header
        item {
            EsgCommandHeaderCard(
                lang = lang,
                renewableSharePct = state.esgRenewableSharePct,
                totalLiveKw = totalLiveKw,
                totalCarbonTco2e = totalCarbonTco2e,
                avgEfficiencyPct = avgEfficiencyPct,
                compositeEsgScore = compositeEsgScore,
                onSyncMetersClick = {
                    activeTab = EsgTab.SMART_METERS
                    vm.refreshSmartMeterTelemetry(null)
                },
                onOpenEsgBoardClick = {
                    activeTab = EsgTab.ESG_DASHBOARD
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 10 Energy Telemetry, GHG Carbon & GRI ESG Report", "PDF")
                }
            )
        }

        // 2. Scrollable 4-Tab Sovereign Navy Navigation Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EsgTab.entries.forEach { tab ->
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
                            .testTag("esg_tab_${tab.name.lowercase()}")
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
            // TAB 1: REAL-TIME SMART METER MONITORING
            // =================================================================
            EsgTab.SMART_METERS -> {
                if (selectedMeter != null) {
                    item {
                        SmartMeterLoadCurveCard(
                            meters = state.smartMeters,
                            selectedMeter = selectedMeter,
                            lang = lang,
                            onSelectMeter = { selectedMeterId = it.id },
                            onSyncAll = { vm.refreshSmartMeterTelemetry(null) }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ມິເຕີໄຟຟ້າອັດສະລິຍະ (${filteredMeters.size})" else "Facility Smart Meters (${filteredMeters.size})",
                            subtitle = if (lang == AppLanguage.LO) "ໂຫຼດໄຟຟ້າປັດຈຸບັນ, ພະລັງງານແສງອາທິດ & Power Factor (DEMO)" else "Live kW load, solar offset %, daily kWh & power factor (DEMO)"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Normal", "Peak Load", "Anomaly").forEach { st ->
                                FilterChip(
                                    selected = meterStatusFilter == st,
                                    onClick = { meterStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("esg_meter_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredMeters, key = { it.id }) { meter ->
                    SmartMeterTelemetryCard(
                        meter = meter,
                        isSelected = meter.id == selectedMeter?.id,
                        lang = lang,
                        onSelect = { selectedMeterId = meter.id },
                        onPollSingle = { vm.refreshSmartMeterTelemetry(meter) }
                    )
                }
            }

            // =================================================================
            // TAB 2: CARBON EMISSION TRACKING (SCOPE 1 / 2 / 3)
            // =================================================================
            EsgTab.CARBON -> {
                item {
                    CarbonScopeBreakdownCard(
                        records = state.carbonRecords,
                        totalTco2e = totalCarbonTco2e,
                        lang = lang,
                        onToggleLogForm = { showLogCarbonForm = !showLogCarbonForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showLogCarbonForm) {
                        LogCarbonEmissionFormCard(
                            lang = lang,
                            onCancel = { showLogCarbonForm = false },
                            onSubmit = { scope, source, dept, tco2e ->
                                vm.logCarbonEmissionRecord(scope, source, dept, tco2e)
                                showLogCarbonForm = false
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນຊີການປ່ອຍອາຍພິດກາກບອນ (${filteredCarbon.size})" else "GHG Carbon Emissions Ledger (${filteredCarbon.size})",
                            subtitle = if (lang == AppLanguage.LO) "ການຕິດຕາມ Scope 1, 2, 3 ແລະ ການຢັ້ງຢືນ GHG" else "Scope 1, 2 & 3 sources vs quarterly target & audit verification"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("All") + CARBON_SCOPES).forEach { sc ->
                                FilterChip(
                                    selected = carbonScopeFilter == sc,
                                    onClick = { carbonScopeFilter = sc },
                                    label = { Text(if (sc == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else sc) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("esg_scope_filter_${sc.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredCarbon, key = { it.id }) { record ->
                    CarbonEmissionRecordCard(
                        record = record,
                        lang = lang,
                        onVerify = { vm.verifyCarbonRecord(record) }
                    )
                }
            }

            // =================================================================
            // TAB 3: ENERGY EFFICIENCY AUDITING
            // =================================================================
            EsgTab.AUDITS -> {
                item {
                    EnergySavingsOverviewCard(
                        audits = state.energyAudits,
                        avgEfficiencyPct = avgEfficiencyPct,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ການກວດສອບປະສິດທິພາບພະລັງງານ (${filteredEnergyAudits.size})" else "Energy Efficiency Audits (${filteredEnergyAudits.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຄາດຄະເນການປະຢັດຄ່າໄຟ (MLAK/ປີ) & ແຜນປັບປຸງ" else "Efficiency scores, projected MLAK/yr savings & retrofit actions"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Scheduled", "In Review", "Implemented").forEach { st ->
                                FilterChip(
                                    selected = auditStatusFilter == st,
                                    onClick = { auditStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("esg_audit_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredEnergyAudits, key = { it.id }) { audit ->
                    EnergyEfficiencyAuditCard(
                        audit = audit,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceEnergyAuditStatus(audit) }
                    )
                }
            }

            // =================================================================
            // TAB 4: EXECUTIVE ESG REPORTING DASHBOARD
            // =================================================================
            EsgTab.ESG_DASHBOARD -> {
                item {
                    EsgCompositeScorecard(
                        pillars = state.esgPillars,
                        compositeScore = compositeEsgScore,
                        renewableSharePct = state.esgRenewableSharePct,
                        lang = lang,
                        onExportBoardPack = {
                            vm.triggerReportExport("LHSE 2026 GRI & ASEAN Taxonomy Executive ESG Pack", "PDF")
                        }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລາຍງານເສົາຫຼັກ ESG ທັງ 3 ດ້ານ" else "ESG Disclosure Pillars (E • S • G)",
                        subtitle = if (lang == AppLanguage.LO) "ມາດຕະຖານ GRI, ISO & ກົດລະບຽບລັດວິສາຫະກິດ" else "GRI & ASEAN Taxonomy alignment and Board publishing controls"
                    )
                }

                items(state.esgPillars, key = { it.id }) { pillar ->
                    EsgPillarReportCard(
                        pillar = pillar,
                        lang = lang,
                        onPublish = { vm.publishEsgPillarReport(pillar) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EsgCommandHeaderCard(
    lang: AppLanguage,
    renewableSharePct: Int,
    totalLiveKw: Double,
    totalCarbonTco2e: Double,
    avgEfficiencyPct: Int,
    compositeEsgScore: Int,
    onSyncMetersClick: () -> Unit,
    onOpenEsgBoardClick: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, Color(0xFF0E374C), Color(0xFF0A473E))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 10 • ພະລັງງານ, ຄວາມຍືນຍົງ & ESG" else "MODULE 10 • ENERGY, SUSTAINABILITY & ESG",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນຄຸ້ມຄອງພະລັງງານ ແລະ ລາຍງານ ESG" else "Clean Energy & ESG Command",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = "$renewableSharePct% Clean",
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
                EsgKpiTile(
                    label = if (lang == AppLanguage.LO) "ໂຫຼດສົດ" else "Live Load",
                    value = "${"%.0f".format(totalLiveKw)} kW",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                EsgKpiTile(
                    label = if (lang == AppLanguage.LO) "ກາກບອນ Q4" else "Q4 CO₂e",
                    value = "${"%.1f".format(totalCarbonTco2e)}t",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
                EsgKpiTile(
                    label = if (lang == AppLanguage.LO) "ປະສິດທິພາບ" else "Audit Avg",
                    value = "$avgEfficiencyPct%",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                EsgKpiTile(
                    label = "ESG Index",
                    value = "$compositeEsgScore",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSyncMetersClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("esg_header_sync_meters")
                ) {
                    Icon(Icons.Filled.ElectricBolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊິງຄ໌ມິເຕີ" else "Sync Meters",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenEsgBoardClick,
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("esg_header_board_button")
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ESG")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("esg_export_pdf")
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
private fun EsgKpiTile(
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
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun SmartMeterLoadCurveCard(
    meters: List<DemoSmartMeter>,
    selectedMeter: DemoSmartMeter,
    lang: AppLanguage,
    onSelectMeter: (DemoSmartMeter) -> Unit,
    onSyncAll: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_smart_meter_chart_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SovereignNavyDeep, Color(0xFF0C2A3E))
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
                        text = "${selectedMeter.meterCode} • ${selectedMeter.tariffBand}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.1f".format(selectedMeter.currentKw)} kW Live • ${selectedMeter.solarOffsetPct}% Solar Offset",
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
                        text = "DEMO TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Real-time 8-interval kW Load Curve Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF061526))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pts = selectedMeter.loadHistoryKw
                    if (pts.size >= 2) {
                        val maxVal = (pts.maxOrNull() ?: 100f).coerceAtLeast(50f) * 1.15f
                        val w = size.width
                        val h = size.height

                        // Horizontal reference grid
                        for (i in 1..3) {
                            val y = h * (i / 4f)
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                        }

                        val stepX = w / (pts.size - 1).coerceAtLeast(1)
                        val linePath = Path()
                        val fillPath = Path()

                        pts.forEachIndexed { idx, value ->
                            val x = idx * stepX
                            val y = h - (value / maxVal).coerceIn(0.05f, 0.98f) * h
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            if (idx == pts.lastIndex) {
                                fillPath.lineTo(x, h)
                                fillPath.close()
                            }
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    EmeraldOperational.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = EmeraldOperational,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Data points
                        pts.forEachIndexed { idx, value ->
                            val x = idx * stepX
                            val y = h - (value / maxVal).coerceIn(0.05f, 0.98f) * h
                            drawCircle(
                                color = if (idx == pts.lastIndex) SovereignGoldBright else EmeraldOperational,
                                radius = if (idx == pts.lastIndex) 6.dp.toPx() else 3.5.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }

            // Meter selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                meters.forEach { m ->
                    val selected = m.id == selectedMeter.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMeter(m) },
                        label = {
                            Text(
                                text = m.zoneTag,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            labelColor = Color.White,
                            selectedContainerColor = SovereignGold,
                            selectedLabelColor = SovereignNavyDeep
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("esg_meter_focus_${m.id}")
                    )
                }
            }

            Button(
                onClick = onSyncAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = SovereignNavyDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("esg_sync_all_meters_btn")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ອັບເດດຄ່າມິເຕີໄຟຟ້າທັງໝົດ (DEMO)" else "Poll All Smart Meters (DEMO)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SmartMeterTelemetryCard(
    meter: DemoSmartMeter,
    isSelected: Boolean,
    lang: AppLanguage,
    onSelect: () -> Unit,
    onPollSingle: () -> Unit
) {
    val statusColor = when (meter.status) {
        "Normal" -> EmeraldOperational
        "Peak Load" -> AmberWarning
        else -> CrimsonAlert
    }

    Card(
        onClick = onSelect,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SovereignNavy.copy(alpha = 0.06f)
            else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_meter_card_${meter.id}")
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
                        text = "${meter.meterCode} • ${meter.zoneTag}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = meter.facilityName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(text = meter.status, toneColor = statusColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MeterMiniMetric(
                    label = if (lang == AppLanguage.LO) "ໂຫຼດປັດຈຸບັນ" else "Load",
                    value = "${"%.1f".format(meter.currentKw)} kW",
                    accent = SovereignNavy,
                    modifier = Modifier.weight(1f)
                )
                MeterMiniMetric(
                    label = if (lang == AppLanguage.LO) "ມື້ນີ້" else "Daily",
                    value = "${"%.0f".format(meter.dailyKwh)} kWh",
                    accent = SapphireInfo,
                    modifier = Modifier.weight(1f)
                )
                MeterMiniMetric(
                    label = if (lang == AppLanguage.LO) "ແສງອາທິດ" else "Solar",
                    value = "${meter.solarOffsetPct}%",
                    accent = EmeraldOperational,
                    modifier = Modifier.weight(0.85f)
                )
                MeterMiniMetric(
                    label = "PF",
                    value = "${"%.2f".format(meter.powerFactor)}",
                    accent = if (meter.powerFactor >= 0.90) EmeraldOperational else CrimsonAlert,
                    modifier = Modifier.weight(0.75f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${meter.tariffBand} • ${meter.lastSyncLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedButton(
                    onClick = onPollSingle,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("esg_poll_meter_${meter.id}")
                ) {
                    Icon(Icons.Filled.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ອ່ານຄ່າ" else "Poll")
                }
            }
        }
    }
}

@Composable
private fun MeterMiniMetric(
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
            style = MaterialTheme.typography.labelMedium,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun CarbonScopeBreakdownCard(
    records: List<DemoCarbonRecord>,
    totalTco2e: Double,
    lang: AppLanguage,
    onToggleLogForm: () -> Unit
) {
    val scope1 = remember(records) { records.filter { it.scope == "Scope 1" }.sumOf { it.emissionsTco2e } }
    val scope2 = remember(records) { records.filter { it.scope == "Scope 2" }.sumOf { it.emissionsTco2e } }
    val scope3 = remember(records) { records.filter { it.scope == "Scope 3" }.sumOf { it.emissionsTco2e } }
    val totalSafe = totalTco2e.coerceAtLeast(1.0)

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
                        text = if (lang == AppLanguage.LO) "ພາບລວມການປ່ອຍກາກບອນ (Scope 1–3)" else "GHG Carbon Footprint (Scope 1–3)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.1f".format(totalTco2e)} tCO₂e Total Q4 2026",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy
                    )
                }
                FilledTonalButton(
                    onClick = onToggleLogForm,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("esg_toggle_carbon_form")
                ) {
                    Icon(Icons.Filled.AddChart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Log CO₂")
                }
            }

            // Stacked horizontal bar Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(999.dp))
            ) {
                val w1 = (scope1 / totalSafe).toFloat() * size.width
                val w2 = (scope2 / totalSafe).toFloat() * size.width
                val w3 = (scope3 / totalSafe).toFloat() * size.width
                drawRoundRect(
                    color = AmberWarning,
                    topLeft = Offset.Zero,
                    size = Size(w1, size.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRect(
                    color = EmeraldOperational,
                    topLeft = Offset(w1, 0f),
                    size = Size(w2, size.height)
                )
                drawRect(
                    color = SapphireInfo,
                    topLeft = Offset(w1 + w2, 0f),
                    size = Size(w3, size.height)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ScopeLegendItem("Scope 1", "${"%.1f".format(scope1)}t", AmberWarning)
                ScopeLegendItem("Scope 2", "${"%.1f".format(scope2)}t", EmeraldOperational)
                ScopeLegendItem("Scope 3", "${"%.1f".format(scope3)}t", SapphireInfo)
            }
        }
    }
}

@Composable
private fun ScopeLegendItem(label: String, value: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LogCarbonEmissionFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (scope: String, source: String, dept: String, tco2e: Double) -> Unit
) {
    var scope by remember { mutableStateOf("Scope 1") }
    var source by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("OPS-IT") }
    var tco2eText by remember { mutableStateOf("12.5") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_log_carbon_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ບັນທຶກແຫຼ່ງປ່ອຍອາຍພິດກາກບອນ" else "Log Carbon Emission Entry",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CARBON_SCOPES.forEach { sc ->
                    FilterChip(
                        selected = scope == sc,
                        onClick = { scope = sc },
                        label = { Text(sc) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text(if (lang == AppLanguage.LO) "ແຫຼ່ງປ່ອຍກາກບອນ" else "Emission Source Description") },
                placeholder = { Text("e.g. Regional Substation Diesel Generator") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("esg_carbon_source_input")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ESG_DEPTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = tco2eText,
                onValueChange = { tco2eText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                label = { Text("Emissions (tCO₂e)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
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
                    onClick = { onSubmit(scope, source, dept, tco2eText.toDoubleOrNull() ?: 0.0) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("esg_submit_carbon_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ CO₂" else "Save Entry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CarbonEmissionRecordCard(
    record: DemoCarbonRecord,
    lang: AppLanguage,
    onVerify: () -> Unit
) {
    val scopeColor = when (record.scope) {
        "Scope 1" -> AmberWarning
        "Scope 2" -> EmeraldOperational
        else -> SapphireInfo
    }
    val isOverTarget = record.emissionsTco2e > record.targetTco2e
    val verifyColor = if (record.verificationStatus == "Verified") EmeraldOperational else AmberWarning

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("esg_carbon_card_${record.id}")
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
                    StatusBadge(text = record.scope, toneColor = scopeColor)
                    Text(
                        text = "${record.recordCode} • ${record.departmentCode}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = record.verificationStatus, toneColor = verifyColor)
            }

            Text(
                text = record.sourceName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${"%.1f".format(record.emissionsTco2e)} tCO₂e",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverTarget) CrimsonAlert else EmeraldOperational
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) {
                            "ເປົ້າໝາຍ: ${"%.1f".format(record.targetTco2e)} tCO₂e (${record.periodLabel})"
                        } else {
                            "Target Cap: ${"%.1f".format(record.targetTco2e)} tCO₂e (${record.periodLabel})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (record.verificationStatus != "Verified") {
                    Button(
                        onClick = onVerify,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("esg_verify_carbon_${record.id}")
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (lang == AppLanguage.LO) "ຢັ້ງຢືນ" else "Verify")
                    }
                }
            }
        }
    }
}
