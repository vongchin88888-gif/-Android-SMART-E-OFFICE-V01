package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private enum class ErmTab(val label: BiText, val icon: ImageVector) {
    HEAT_MAP(BiText("Heat Map", "ແຜນທີ່ຄວາມສ່ຽງ"), Icons.Filled.GridView),
    MITIGATION(BiText("Mitigation", "ແຜນຫຼຸດຄວາມສ່ຽງ"), Icons.Filled.PlaylistAddCheck),
    MATRIX(BiText("Assessment", "ຕາຕະລາງປະເມີນ"), Icons.Filled.Tune),
    MONITORING(BiText("KRI Monitor", "ຕິດຕາມຕໍ່ເນື່ອງ"), Icons.Filled.MonitorHeart)
}

private val ERM_CATEGORIES = listOf("Financial & FX", "Operational", "Cyber & IT", "Regulatory & ESG")
private val ERM_STRATEGIES = listOf("Mitigate", "Transfer", "Avoid", "Accept")
private val ERM_DEPTS = listOf("FIN-BDG", "EXEC", "OPS-IT", "PRC-FLT", "HR-ADM")

/**
 * Module 13 — Enterprise Risk Management (ERM) Screen.
 * Features Interactive 5x5 Risk Heat Maps (Inherent vs Residual),
 * Mitigation Action Plans, Risk Assessment Matrices, and Continuous KRI Monitoring.
 */
@Composable
fun EnterpriseRiskWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(ErmTab.HEAT_MAP) }
    var useResidualOnMap by remember { mutableStateOf(true) }
    var selectedHeatCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var mitigationFilter by remember { mutableStateOf("All") }
    var matrixCategoryFilter by remember { mutableStateOf("All") }
    var kriStatusFilter by remember { mutableStateOf("All") }
    var showRegisterRiskForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != ErmTab.HEAT_MAP) {
        activeTab = ErmTab.HEAT_MAP
    }

    val criticalResidualCount = remember(state.enterpriseRisks) {
        state.enterpriseRisks.count { (it.residualLikelihood * it.residualImpact) >= 15 }
    }
    val avgResidualScore = remember(state.enterpriseRisks) {
        if (state.enterpriseRisks.isEmpty()) 0.0
        else state.enterpriseRisks.sumOf { it.residualLikelihood * it.residualImpact }.toDouble() / state.enterpriseRisks.size
    }
    val kriAlertsCount = remember(state.riskKriMonitors) {
        state.riskKriMonitors.count { it.status == "Breach" || it.status == "Warning" }
    }

    val filteredHeatRisks = remember(state.enterpriseRisks, selectedHeatCell, useResidualOnMap) {
        val cell = selectedHeatCell ?: return@remember state.enterpriseRisks
        state.enterpriseRisks.filter { r ->
            val l = if (useResidualOnMap) r.residualLikelihood else r.inherentLikelihood
            val i = if (useResidualOnMap) r.residualImpact else r.inherentImpact
            l == cell.first && i == cell.second
        }
    }
    val filteredPlans = remember(state.riskMitigationPlans, mitigationFilter) {
        state.riskMitigationPlans.filter { mitigationFilter == "All" || it.status == mitigationFilter }
    }
    val filteredMatrixRisks = remember(state.enterpriseRisks, matrixCategoryFilter) {
        state.enterpriseRisks.filter { matrixCategoryFilter == "All" || it.category == matrixCategoryFilter }
    }
    val filteredKris = remember(state.riskKriMonitors, kriStatusFilter) {
        state.riskKriMonitors.filter { kriStatusFilter == "All" || it.status == kriStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Gold ERM Command Header
        item {
            ErmCommandHeaderCard(
                lang = lang,
                totalRisks = state.enterpriseRisks.size,
                criticalCount = criticalResidualCount,
                avgResidualScore = avgResidualScore,
                plansCount = state.riskMitigationPlans.size,
                kriAlertsCount = kriAlertsCount,
                onLogRiskClick = {
                    activeTab = ErmTab.HEAT_MAP
                    showRegisterRiskForm = true
                },
                onScanKrisClick = {
                    activeTab = ErmTab.MONITORING
                    vm.refreshRiskKriMonitoring(null)
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 13 Enterprise Risk Heat Map, Matrix & KRI Pack", "PDF")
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
                ErmTab.entries.forEach { tab ->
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
                            .testTag("erm_tab_${tab.name.lowercase()}")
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
            // TAB 1: INTERACTIVE 5x5 RISK HEAT MAP & REGISTER
            // =================================================================
            ErmTab.HEAT_MAP -> {
                item {
                    InteractiveRiskHeatMapCard(
                        risks = state.enterpriseRisks,
                        useResidual = useResidualOnMap,
                        selectedCell = selectedHeatCell,
                        lang = lang,
                        onToggleMode = { residual ->
                            useResidualOnMap = residual
                            selectedHeatCell = null
                        },
                        onSelectCell = { cell ->
                            selectedHeatCell = if (selectedHeatCell == cell) null else cell
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val cellLabel = selectedHeatCell?.let { (l, i) -> " (L$l×I$i)" } ?: ""
                            SectionHeaderRow(
                                title = if (lang == AppLanguage.LO) "ທະບຽນຄວາມສ່ຽງອົງກອນ (${filteredHeatRisks.size})$cellLabel" else "Enterprise Risk Register (${filteredHeatRisks.size})$cellLabel",
                                subtitle = if (lang == AppLanguage.LO) "ແຕະຊ່ອງໃນແຜນທີ່ເພື່ອກັ່ນຕອງຄວາມສ່ຽງ" else "Tap any 5×5 heat map cell to isolate risks by Likelihood × Impact"
                            )
                        }
                        FilledTonalButton(
                            onClick = { showRegisterRiskForm = !showRegisterRiskForm },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("erm_toggle_risk_form")
                        ) {
                            Icon(
                                imageVector = if (showRegisterRiskForm) Icons.Filled.Close else Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.LO) "ເພີ່ມ" else "Log")
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showRegisterRiskForm) {
                        RegisterRiskFormCard(
                            lang = lang,
                            onCancel = { showRegisterRiskForm = false },
                            onSubmit = { title, cat, dept, l, i, strat ->
                                vm.registerEnterpriseRisk(title, cat, dept, l, i, strat)
                                showRegisterRiskForm = false
                            }
                        )
                    }
                }

                if (filteredHeatRisks.isEmpty()) {
                    item {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ມີຄວາມສ່ຽງໃນລະດັບນີ້" else "No risks mapped to this Likelihood × Impact cell.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = { selectedHeatCell = null },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (lang == AppLanguage.LO) "ສະແດງທັງໝົດ" else "Clear Cell Filter")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredHeatRisks, key = { it.id }) { risk ->
                        EnterpriseRiskSummaryCard(risk = risk, useResidual = useResidualOnMap, lang = lang)
                    }
                }
            }

            // =================================================================
            // TAB 2: MITIGATION ACTION PLANS
            // =================================================================
            ErmTab.MITIGATION -> {
                item {
                    MitigationExecutionSummaryCard(
                        plans = state.riskMitigationPlans,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ແຜນປະຕິບັດການຫຼຸດຄວາມສ່ຽງ (${filteredPlans.size})" else "Mitigation Action Plans (${filteredPlans.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຕິດຕາມຄວາມຄືບໜ້າ, ງົບປະມານ ແລະ ການຫຼຸດຄະແນນຄວາມສ່ຽງ" else "Track milestones, budgets & automatic residual risk reduction"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Planned", "In Progress", "Completed").forEach { st ->
                                FilterChip(
                                    selected = mitigationFilter == st,
                                    onClick = { mitigationFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("erm_mit_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredPlans, key = { it.id }) { plan ->
                    RiskMitigationPlanCard(
                        plan = plan,
                        lang = lang,
                        onAdvance = { vm.advanceMitigationPlan(plan) }
                    )
                }
            }

            // =================================================================
            // TAB 3: RISK ASSESSMENT MATRIX (INHERENT vs RESIDUAL)
            // =================================================================
            ErmTab.MATRIX -> {
                item {
                    RiskReductionComparisonCard(
                        risks = state.enterpriseRisks,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕາຕະລາງປະເມີນຄວາມສ່ຽງ (${filteredMatrixRisks.size})" else "Inherent vs Residual Matrix (${filteredMatrixRisks.size})",
                            subtitle = if (lang == AppLanguage.LO) "ປຽບທຽບຄະແນນກ່ອນ-ຫຼັງການຄວບຄຸມ & ຍຸດທະສາດຈັດການ" else "Control effectiveness, treatment strategy & live reassessment"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("All") + ERM_CATEGORIES).forEach { cat ->
                                FilterChip(
                                    selected = matrixCategoryFilter == cat,
                                    onClick = { matrixCategoryFilter = cat },
                                    label = { Text(if (cat == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else cat) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("erm_cat_filter_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredMatrixRisks, key = { "mtx_${it.id}" }) { risk ->
                    RiskAssessmentMatrixCard(
                        risk = risk,
                        lang = lang,
                        onApplyControl = {
                            val nextL = if (risk.residualLikelihood >= risk.residualImpact) {
                                (risk.residualLikelihood - 1).coerceAtLeast(1)
                            } else risk.residualLikelihood
                            val nextI = if (risk.residualImpact > risk.residualLikelihood) {
                                (risk.residualImpact - 1).coerceAtLeast(1)
                            } else risk.residualImpact
                            vm.reassessRiskResidual(risk, nextL, nextI)
                        }
                    )
                }
            }

            // =================================================================
            // TAB 4: CONTINUOUS KRI MONITORING
            // =================================================================
            ErmTab.MONITORING -> {
                item {
                    ContinuousKriCommandCard(
                        monitors = state.riskKriMonitors,
                        lang = lang,
                        onScanAll = { vm.refreshRiskKriMonitoring(null) }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕົວຊີ້ວັດຄວາມສ່ຽງຫຼັກ KRI (${filteredKris.size})" else "Key Risk Indicators (KRIs) (${filteredKris.size})",
                            subtitle = if (lang == AppLanguage.LO) "ແນວໂນ້ມ, ຄ່າເພດານຍອມຮັບ ແລະ ການແຈ້ງເຕືອນ (DEMO)" else "Continuous telemetry trends vs Board risk appetite thresholds (DEMO)"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Breach", "Warning", "Within Appetite").forEach { st ->
                                FilterChip(
                                    selected = kriStatusFilter == st,
                                    onClick = { kriStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("erm_kri_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredKris, key = { it.id }) { kri ->
                    RiskKriMonitorCard(
                        kri = kri,
                        lang = lang,
                        onRefreshSingle = { vm.refreshRiskKriMonitoring(kri) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ErmCommandHeaderCard(
    lang: AppLanguage,
    totalRisks: Int,
    criticalCount: Int,
    avgResidualScore: Double,
    plansCount: Int,
    kriAlertsCount: Int,
    onLogRiskClick: () -> Unit,
    onScanKrisClick: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF3A1D2E))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 13 • ບໍລິຫານຄວາມສ່ຽງອົງກອນ (ERM)" else "MODULE 13 • ENTERPRISE RISK MANAGEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນປະເມີນ ແລະ ຕິດຕາມຄວາມສ່ຽງ LHSE" else "COSO / ISO 31000 Risk Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (criticalCount > 0) CrimsonAlert.copy(alpha = 0.26f) else EmeraldOperational.copy(alpha = 0.24f),
                    border = BorderStroke(
                        1.dp,
                        if (criticalCount > 0) CrimsonAlert.copy(alpha = 0.75f) else EmeraldOperational.copy(alpha = 0.75f)
                    )
                ) {
                    Text(
                        text = "$totalRisks Risks",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (criticalCount > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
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
                ErmKpiTile(
                    label = if (lang == AppLanguage.LO) "ວິກິດ" else "Critical",
                    value = "$criticalCount",
                    accent = if (criticalCount > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                ErmKpiTile(
                    label = if (lang == AppLanguage.LO) "ຄ່າສະເລ່ຍ" else "Avg Score",
                    value = "${"%.1f".format(avgResidualScore)}",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                ErmKpiTile(
                    label = if (lang == AppLanguage.LO) "ແຜນແກ້ໄຂ" else "Plans",
                    value = "$plansCount",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                ErmKpiTile(
                    label = "KRI Alert",
                    value = "$kriAlertsCount",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLogRiskClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("erm_header_log_risk")
                ) {
                    Icon(Icons.Filled.AddModerator, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ເພີ່ມຄວາມສ່ຽງ" else "Log Risk",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onScanKrisClick,
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("erm_header_scan_kris")
                ) {
                    Icon(Icons.Filled.MonitorHeart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("KRI")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("erm_export_pdf")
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
private fun ErmKpiTile(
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
private fun InteractiveRiskHeatMapCard(
    risks: List<DemoEnterpriseRisk>,
    useResidual: Boolean,
    selectedCell: Pair<Int, Int>?,
    lang: AppLanguage,
    onToggleMode: (Boolean) -> Unit,
    onSelectCell: (Pair<Int, Int>) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_heat_map_card")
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
                        text = if (lang == AppLanguage.LO) "ແຜນທີ່ຄວາມສ່ຽງ 5×5 (ໂອກາດ × ຜົນກະທົບ)" else "5×5 ENTERPRISE RISK HEAT MAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (useResidual) {
                            if (lang == AppLanguage.LO) "ຄວາມສ່ຽງຄົງເຫຼືອ (Residual Risk)" else "Residual Risk Exposure"
                        } else {
                            if (lang == AppLanguage.LO) "ຄວາມສ່ຽງດັ້ງເດີມ (Inherent Risk)" else "Inherent Risk Exposure"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Inherent vs Residual Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeatModeButton(
                    label = if (lang == AppLanguage.LO) "ຄວາມສ່ຽງຄົງເຫຼືອ (Residual)" else "Residual Risk",
                    selected = useResidual,
                    onClick = { onToggleMode(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("erm_mode_residual")
                )
                HeatModeButton(
                    label = if (lang == AppLanguage.LO) "ຄວາມສ່ຽງດັ້ງເດີມ (Inherent)" else "Inherent Risk",
                    selected = !useResidual,
                    onClick = { onToggleMode(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("erm_mode_inherent")
                )
            }

            // 5x5 Grid (Likelihood 5..1 rows, Impact 1..5 cols)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (likelihood in 5 downTo 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "L$likelihood",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.width(24.dp)
                        )
                        for (impact in 1..5) {
                            val score = likelihood * impact
                            val countInCell = risks.count { r ->
                                val l = if (useResidual) r.residualLikelihood else r.inherentLikelihood
                                val i = if (useResidual) r.residualImpact else r.inherentImpact
                                l == likelihood && i == impact
                            }
                            val isSelected = selectedCell == (likelihood to impact)
                            val cellColor = heatCellColor(score)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellColor.copy(alpha = if (countInCell > 0) 0.92f else 0.32f))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else cellColor.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onSelectCell(likelihood to impact) }
                                    .testTag("erm_cell_${likelihood}_$impact"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (countInCell > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(SovereignNavyDeep.copy(alpha = 0.85f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$countInCell",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "$score",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = Color.White.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Impact Axis labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Spacer(Modifier.width(24.dp))
                    for (impact in 1..5) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(
                                text = "I$impact",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatModeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) SovereignGold else Color.White.copy(alpha = 0.08f),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) SovereignNavyDeep else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun heatCellColor(score: Int): Color = when {
    score >= 15 -> CrimsonAlert
    score >= 10 -> Color(0xFFEA580C)
    score >= 5 -> AmberWarning
    else -> EmeraldOperational
}

@Composable
private fun RegisterRiskFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, category: String, dept: String, likelihood: Int, impact: Int, strategy: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ERM_CATEGORIES.first()) }
    var dept by remember { mutableStateOf(ERM_DEPTS.first()) }
    var likelihood by remember { mutableIntStateOf(3) }
    var impact by remember { mutableIntStateOf(4) }
    var strategy by remember { mutableStateOf(ERM_STRATEGIES.first()) }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_register_risk_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ລົງທະບຽນຄວາມສ່ຽງໃໝ່" else "Register Enterprise Risk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ຄວາມສ່ຽງ" else "Risk Description") },
                placeholder = { Text("e.g. Transmission Line Transformer Supply Delay") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("erm_risk_title_input")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ERM_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ERM_DEPTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Text(
                text = "Likelihood: $likelihood/5  •  Impact: $impact/5  •  Inherent Score: ${likelihood * impact}/25",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = heatCellColor(likelihood * impact)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..5).forEach { lvl ->
                    FilterChip(
                        selected = likelihood == lvl,
                        onClick = { likelihood = lvl },
                        label = { Text("L$lvl", fontFamily = MonoFontFamily) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..5).forEach { imp ->
                    FilterChip(
                        selected = impact == imp,
                        onClick = { impact = imp },
                        label = { Text("I$imp", fontFamily = MonoFontFamily) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ERM_STRATEGIES.forEach { st ->
                    FilterChip(
                        selected = strategy == st,
                        onClick = { strategy = st },
                        label = { Text(st) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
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
                    onClick = { onSubmit(title, category, dept, likelihood, impact, strategy) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("erm_submit_risk_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Register", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EnterpriseRiskSummaryCard(
    risk: DemoEnterpriseRisk,
    useResidual: Boolean,
    lang: AppLanguage
) {
    val l = if (useResidual) risk.residualLikelihood else risk.inherentLikelihood
    val i = if (useResidual) risk.residualImpact else risk.inherentImpact
    val score = l * i
    val scoreColor = heatCellColor(score)

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_risk_card_${risk.id}")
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
                        text = "${risk.riskCode} • ${risk.ownerDept}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = risk.treatmentStrategy, toneColor = SapphireInfo)
                }
                StatusBadge(text = "Score $score/25 (L$l×I$i)", toneColor = scoreColor)
            }

            Text(
                text = risk.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${risk.category} • ${risk.riskOwner}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (lang == AppLanguage.LO) "ສະຖານະ: ${risk.status}" else risk.status,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
            }
        }
    }
}

@Composable
private fun MitigationExecutionSummaryCard(
    plans: List<DemoRiskMitigationPlan>,
    lang: AppLanguage
) {
    val avgProgress = remember(plans) {
        if (plans.isEmpty()) 0 else plans.sumOf { it.progressPct } / plans.size
    }
    val totalBudgetMlak = remember(plans) { plans.sumOf { it.budgetMlak } }
    val completedCount = remember(plans) { plans.count { it.status == "Completed" } }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                    text = if (lang == AppLanguage.LO) "ຄວາມຄືບໜ້າແຜນຫຼຸດຄວາມສ່ຽງລວມ" else "Mitigation Portfolio Execution",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$avgProgress%",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldOperational
                )
            }
            LinearProgressIndicator(
                progress = { (avgProgress / 100f).coerceIn(0f, 1f) },
                color = EmeraldOperational,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Text(
                text = "$completedCount/${plans.size} Completed • Total Allocation ${"%,.0f".format(totalBudgetMlak)}M LAK",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RiskMitigationPlanCard(
    plan: DemoRiskMitigationPlan,
    lang: AppLanguage,
    onAdvance: () -> Unit
) {
    val statusColor = when (plan.status) {
        "Completed" -> EmeraldOperational
        "In Progress" -> SapphireInfo
        else -> AmberWarning
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("erm_plan_card_${plan.id}")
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
                    Text(
                        text = plan.planCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SovereignGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = plan.linkedRiskCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavyDeep,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                StatusBadge(text = plan.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${plan.ownerName} (${plan.departmentCode}) • Due ${plan.targetDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Budget: ${"%,.0f".format(plan.budgetMlak)}M LAK",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${plan.progressPct}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                LinearProgressIndicator(
                    progress = { (plan.progressPct / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            if (plan.status != "Completed") {
                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("erm_advance_plan_${plan.id}")
                ) {
                    Icon(Icons.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ອັບເດດຄວາມຄືບໜ້າ (+25%)" else "Advance Milestone (+25%)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
