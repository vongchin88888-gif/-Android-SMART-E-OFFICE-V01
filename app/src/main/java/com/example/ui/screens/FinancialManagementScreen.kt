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

private enum class FinMgmtTab(val label: BiText, val icon: ImageVector) {
    CAPEX(BiText("CAPEX Plan", "ແຜນລົງທຶນ CAPEX"), Icons.Filled.AccountBalance),
    OPEX(BiText("OPEX Monitor", "ຕິດຕາມ OPEX"), Icons.Filled.ReceiptLong),
    CASH_FLOW(BiText("Cash Flow", "ກະແສເງິນສົດ"), Icons.Filled.ShowChart),
    LEDGER_AUDIT(BiText("GL Audit", "ກວດສອບບັນຊີ GL"), Icons.Filled.FactCheck)
}

private val CAPEX_STAGE_FILTERS = listOf("All", "Business Case", "CFO Review", "Board Approved", "Disbursing")
private val CAPEX_CATEGORIES = listOf("Grid & Energy", "Digital & Cloud", "Facilities & ESG", "Fleet & Logistics")
private val FIN_DEPARTMENTS = listOf("EXEC", "OPS-IT", "FIN-BDG", "PRC-FLT", "HR-ADM")
private val OPEX_ALERT_FILTERS = listOf("All", "Overrun", "Watchlist", "On Budget")
private val LEDGER_STATUS_FILTERS = listOf("All", "Flagged", "Pending Audit", "Verified")

/**
 * Module 03 — Financial Management & Budgeting Screen.
 * Features Capital Expenditure (CAPEX) Planning, OPEX Cost-Center Monitoring,
 * Treasury Cash Flow Forecasting, and Double-Entry Financial Ledger Auditing.
 */
@Composable
fun FinancialManagementWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(FinMgmtTab.CAPEX) }
    var capexStageFilter by remember { mutableStateOf("All") }
    var showNewCapexForm by remember { mutableStateOf(false) }
    var opexAlertFilter by remember { mutableStateOf("All") }
    var ledgerStatusFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != FinMgmtTab.CAPEX) {
        activeTab = FinMgmtTab.CAPEX
    }

    val totalCapexRequested = remember(state.capexProposals) {
        state.capexProposals.sumOf { it.requestedMlak }
    }
    val totalCapexApproved = remember(state.capexProposals) {
        state.capexProposals.sumOf { it.approvedMlak }
    }
    val totalCapexCommitted = remember(state.capexProposals) {
        state.capexProposals.sumOf { it.committedMlak }
    }
    val totalOpexBudget = remember(state.opexCostCenters) {
        state.opexCostCenters.sumOf { it.annualBudgetMlak }
    }
    val totalOpexActual = remember(state.opexCostCenters) {
        state.opexCostCenters.sumOf { it.ytdActualMlak }
    }
    val opexUtilPct = remember(totalOpexBudget, totalOpexActual) {
        if (totalOpexBudget > 0.0) ((totalOpexActual / totalOpexBudget) * 100.0).toInt().coerceIn(0, 150) else 0
    }
    val closingCashDec = remember(state.cashFlowPeriods) {
        state.cashFlowPeriods.lastOrNull { it.isActual }?.closingBalanceMlak ?: 0.0
    }
    val forecastCashEnd = remember(state.cashFlowPeriods) {
        state.cashFlowPeriods.lastOrNull()?.closingBalanceMlak ?: 0.0
    }
    val verifiedLedgerCount = remember(state.ledgerAuditEntries) {
        state.ledgerAuditEntries.count { it.auditStatus == "Verified" }
    }
    val flaggedLedgerCount = remember(state.ledgerAuditEntries) {
        state.ledgerAuditEntries.count { it.auditStatus == "Flagged" }
    }

    val filteredCapex = remember(state.capexProposals, capexStageFilter) {
        if (capexStageFilter == "All") state.capexProposals
        else state.capexProposals.filter { it.stage == capexStageFilter }
    }
    val filteredOpex = remember(state.opexCostCenters, opexAlertFilter) {
        if (opexAlertFilter == "All") state.opexCostCenters
        else state.opexCostCenters.filter { it.alertLevel == opexAlertFilter }
    }
    val filteredLedger = remember(state.ledgerAuditEntries, ledgerStatusFilter) {
        if (ledgerStatusFilter == "All") state.ledgerAuditEntries
        else state.ledgerAuditEntries.filter { it.auditStatus == ledgerStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fin_mgmt_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            FinanceCommandHeaderCard(
                lang = lang,
                closingCashMlak = closingCashDec,
                forecastCashMlak = forecastCashEnd,
                totalCapexApprovedMlak = totalCapexApproved,
                opexUtilPct = opexUtilPct,
                verifiedLedger = verifiedLedgerCount,
                totalLedger = state.ledgerAuditEntries.size,
                flaggedLedger = flaggedLedgerCount,
                onNewCapex = {
                    activeTab = FinMgmtTab.CAPEX
                    showNewCapexForm = !showNewCapexForm
                },
                onOpenCashFlow = { activeTab = FinMgmtTab.CASH_FLOW },
                onExportPack = {
                    vm.triggerReportExport("M03 LHSE Consolidated CFO Financial Pack", "PDF + XLSX")
                }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinMgmtTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fin_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                modifier = Modifier.size(18.dp),
                                tint = if (selected) SovereignGoldBright else SovereignNavyLight
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            FinMgmtTab.CAPEX -> {
                item {
                    CapexPortfolioSummaryCard(
                        lang = lang,
                        requestedMlak = totalCapexRequested,
                        approvedMlak = totalCapexApproved,
                        committedMlak = totalCapexCommitted,
                        avgIrrPct = state.capexProposals.map { it.irrPct }.average()
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Capital Expenditure Pipeline (${filteredCapex.size})",
                            "ແຜນການລົງທຶນ CAPEX (${filteredCapex.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "NPV / IRR hurdle-rate screening & Board stage-gate disbursement",
                            "ການປະເມີນ NPV / IRR ແລະ ຂັ້ນຕອນການອະນຸມັດຈ່າຍງົບສະພາບໍລິຫານ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CAPEX_STAGE_FILTERS.forEach { st ->
                            FilterChip(
                                selected = capexStageFilter == st,
                                onClick = { capexStageFilter = st },
                                label = { Text(st, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("fin_capex_filter_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showNewCapexForm) {
                        SubmitCapexProposalFormCard(
                            lang = lang,
                            onDismiss = { showNewCapexForm = false },
                            onSubmit = { title, cat, dept, reqMlak, irr ->
                                vm.submitCapexProposal(title, cat, dept, reqMlak, irr)
                                showNewCapexForm = false
                            }
                        )
                    }
                }

                items(filteredCapex, key = { it.id }) { proposal ->
                    CapexProposalCard(
                        lang = lang,
                        proposal = proposal,
                        onAdvanceStage = { vm.advanceCapexStage(proposal) }
                    )
                }
            }

            FinMgmtTab.OPEX -> {
                item {
                    OpexVarianceOverviewCard(
                        lang = lang,
                        costCenters = state.opexCostCenters
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Department OPEX Cost Centers (${filteredOpex.size})",
                            "ສູນຕົ້ນທຶນ OPEX ຕາມພະແນກ (${filteredOpex.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Real-time burn rate, encumbrances & ceiling variance controls",
                            "ອັດຕາການໃຊ້ຈ່າຍປະຈຳເດືອນ, ງົບຜູກພັນ ແລະ ການຄວບຄຸມເພດານງົບ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OPEX_ALERT_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = opexAlertFilter == flt,
                                onClick = { opexAlertFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("fin_opex_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredOpex, key = { it.id }) { cc ->
                    OpexCostCenterCard(
                        lang = lang,
                        costCenter = cc,
                        onApproveSupplement = { vm.approveOpexSupplement(cc, 150.0) }
                    )
                }
            }

            FinMgmtTab.CASH_FLOW -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Treasury Cash Flow Forecast (6-Month Horizon)",
                            "ການຄາດຄະເນກະແສເງິນສົດຄັງເງິນ (6 ເດືອນ)"
                        ).get(lang),
                        subtitle = BiText(
                            "Switch liquidity stress scenarios to model Q1 2027 cash reserves",
                            "ປ່ຽນສະຖານະການຄາດຄະເນເພື່ອວິເຄາະສະພາບຄ່ອງເງິນສົດໄຕມາດ 1 ປີ 2027"
                        ).get(lang)
                    )
                }

                item {
                    CashFlowForecastDashboardCard(
                        lang = lang,
                        scenario = state.cashFlowScenario,
                        periods = state.cashFlowPeriods,
                        onSelectScenario = { vm.setCashFlowScenario(it) }
                    )
                }

                items(state.cashFlowPeriods, key = { it.id }) { period ->
                    CashFlowPeriodRowCard(lang = lang, period = period)
                }
            }

            FinMgmtTab.LEDGER_AUDIT -> {
                item {
                    LedgerAuditSummaryCard(
                        lang = lang,
                        entries = state.ledgerAuditEntries
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "General Ledger Audit Trail (${filteredLedger.size})",
                            "ກວດສອບບັນຊີແຍກປະເພດ GL (${filteredLedger.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Double-entry voucher reconciliation & statutory audit sign-off",
                            "ກະທົບຍອດໃບສຳຄັນບັນຊີຄູ່ ແລະ ການຢັ້ງຢືນການກວດສອບຕາມກົດໝາຍ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LEDGER_STATUS_FILTERS.forEach { st ->
                            FilterChip(
                                selected = ledgerStatusFilter == st,
                                onClick = { ledgerStatusFilter = st },
                                label = { Text(st, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("fin_gl_filter_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredLedger, key = { it.id }) { entry ->
                    LedgerAuditEntryCard(
                        lang = lang,
                        entry = entry,
                        onVerify = { vm.auditLedgerEntry(entry, "Verified") },
                        onFlag = { vm.auditLedgerEntry(entry, "Flagged") }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FinanceCommandHeaderCard(
    lang: AppLanguage,
    closingCashMlak: Double,
    forecastCashMlak: Double,
    totalCapexApprovedMlak: Double,
    opexUtilPct: Int,
    verifiedLedger: Int,
    totalLedger: Int,
    flaggedLedger: Int,
    onNewCapex: () -> Unit,
    onOpenCashFlow: () -> Unit,
    onExportPack: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF14365C))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("MODULE 03 • CFO TREASURY & BUDGETING", "ໂມດູນ 03 • ການເງິນ & ງົບປະມານ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BiText("Financial Command Center", "ສູນບໍລິຫານການເງິນອົງກອນ").get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BiText(
                                "Treasury Cash: ${String.format("%.2f", closingCashMlak / 1000.0)}B LAK • Q1 Proj: ${String.format("%.2f", forecastCashMlak / 1000.0)}B",
                                "ເງິນສົດຄັງ: ${String.format("%.2f", closingCashMlak / 1000.0)}B ກີບ • ຄາດຄະເນ Q1: ${String.format("%.2f", forecastCashMlak / 1000.0)}B"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (flaggedLedger == 0) EmeraldOperational.copy(alpha = 0.25f) else AmberWarning.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, if (flaggedLedger == 0) EmeraldOperational else SovereignGoldBright)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "AA+",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = BiText("Liquidity", "ສະພາບຄ່ອງ").get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FinHeroKpiTile(
                        label = BiText("CAPEX Appr.", "CAPEX ອະນຸມັດ").get(lang),
                        value = "${String.format("%.1f", totalCapexApprovedMlak / 1000.0)}B",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    FinHeroKpiTile(
                        label = BiText("OPEX YTD", "OPEX ສະສົມ").get(lang),
                        value = "$opexUtilPct%",
                        accent = if (opexUtilPct > 90) AmberWarningContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    FinHeroKpiTile(
                        label = BiText("Net Cash", "ເງິນສົດສຸດທິ").get(lang),
                        value = "${String.format("%.1f", closingCashMlak / 1000.0)}B",
                        accent = SapphireInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    FinHeroKpiTile(
                        label = BiText("GL Verified", "ກວດ GL").get(lang),
                        value = "$verifiedLedger/$totalLedger",
                        accent = if (flaggedLedger > 0) CrimsonContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onNewCapex,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = SovereignNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("fin_new_capex_cta")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = BiText("New CAPEX", "ສະເໜີ CAPEX").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenCashFlow,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fin_cashflow_cta")
                    ) {
                        Icon(Icons.Filled.ShowChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Forecast", "ຄາດຄະເນ").get(lang), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onExportPack,
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fin_export_pdf_cta")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export CFO Pack", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinHeroKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CapexPortfolioSummaryCard(
    lang: AppLanguage,
    requestedMlak: Double,
    approvedMlak: Double,
    committedMlak: Double,
    avgIrrPct: Double
) {
    val approvedRatio = if (requestedMlak > 0.0) (approvedMlak / requestedMlak).toFloat().coerceIn(0f, 1f) else 0f
    val committedRatio = if (requestedMlak > 0.0) (committedMlak / requestedMlak).toFloat().coerceIn(0f, 1f) else 0f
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
                    text = BiText("CAPEX Capital Allocation", "ການຈັດສັນທຶນລົງທຶນ CAPEX").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "Avg IRR ${String.format("%.1f", avgIrrPct)}%",
                    toneColor = EmeraldOperational
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
            ) {
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
                val apprW = size.width * approvedRatio
                if (apprW > 0f) {
                    drawRoundRect(
                        color = SovereignGold.copy(alpha = 0.65f),
                        size = Size(apprW, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
                val commW = size.width * committedRatio
                if (commW > 0f) {
                    drawRoundRect(
                        color = EmeraldOperational,
                        size = Size(commW, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Committed", "ຜູກພັນຈ່າຍ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${committedMlak.toInt()}M",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Board Approved", "ສະພາອະນຸມັດ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${approvedMlak.toInt()}M",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignGold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Total Pipeline", "ແຜນລວມທັງໝົດ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${requestedMlak.toInt()}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmitCapexProposalFormCard(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (title: String, category: String, dept: String, requestedMlak: Double, irrPct: Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Grid & Energy") }
    var dept by remember { mutableStateOf("OPS-IT") }
    var requestedText by remember { mutableStateOf("1200") }
    var irrText by remember { mutableStateOf("16.5") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fin_capex_form")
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
                Text(
                    text = BiText("New Capital Expenditure Request", "ສະເໜີແຜນງົບລົງທຶນ CAPEX ໃໝ່").get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close CAPEX form")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(BiText("Investment Initiative Title", "ຊື່ໂຄງການລົງທຶນ").get(lang)) },
                placeholder = { Text("e.g. Pakse Micro-Hydro SCADA Telemetry Upgrade") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fin_capex_title_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CAPEX_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FIN_DEPARTMENTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = requestedText,
                    onValueChange = { requestedText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(BiText("Budget (M LAK)", "ງົບ (ລ້ານກີບ)").get(lang)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("fin_capex_amount_input")
                )
                OutlinedTextField(
                    value = irrText,
                    onValueChange = { irrText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Est. IRR (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fin_capex_irr_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(BiText("Cancel", "ຍົກເລີກ").get(lang))
                }
                Button(
                    onClick = {
                        onSubmit(
                            title,
                            category,
                            dept,
                            requestedText.toDoubleOrNull() ?: 800.0,
                            irrText.toDoubleOrNull() ?: 15.0
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("fin_capex_submit_btn")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Submit CAPEX", "ສົ່ງແຜນ CAPEX").get(lang))
                }
            }
        }
    }
}

@Composable
private fun CapexProposalCard(
    lang: AppLanguage,
    proposal: DemoCapexProposal,
    onAdvanceStage: () -> Unit
) {
    val stageTone = when (proposal.stage) {
        "Disbursing" -> EmeraldOperational
        "Board Approved" -> SapphireInfo
        "CFO Review" -> SovereignGold
        else -> AmberWarning
    }
    val nextActionLabel = when (proposal.stage) {
        "Business Case" -> BiText("Advance to CFO Review", "ສົ່ງຕໍ່ CFO ກວດສອບ").get(lang)
        "CFO Review" -> BiText("Grant Board CAPEX Approval", "ອະນຸມັດງົບ CAPEX ສະພາ").get(lang)
        "Board Approved" -> BiText("Release First Disbursement", "ເລີ່ມເບີກຈ່າຍງວດທຳອິດ").get(lang)
        else -> null
    }
    val commitRatio = if (proposal.approvedMlak > 0.0) {
        (proposal.committedMlak / proposal.approvedMlak).toFloat().coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fin_capex_card_${proposal.id}")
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
                            text = proposal.capexCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${proposal.departmentCode} • ${proposal.fiscalYear}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusBadge(text = proposal.stage, toneColor = stageTone)
            }

            Text(
                text = proposal.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${proposal.assetCategory} • Sponsor: ${proposal.sponsorName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CapexMetricChip(
                    label = BiText("Requested", "ສະເໜີ").get(lang),
                    value = "${proposal.requestedMlak.toInt()}M",
                    accent = SovereignNavy,
                    modifier = Modifier.weight(1f)
                )
                CapexMetricChip(
                    label = "NPV",
                    value = "+${proposal.npvMlak.toInt()}M",
                    accent = EmeraldOperational,
                    modifier = Modifier.weight(1f)
                )
                CapexMetricChip(
                    label = "IRR",
                    value = "${String.format("%.1f", proposal.irrPct)}%",
                    accent = SapphireInfo,
                    modifier = Modifier.weight(1f)
                )
            }

            if (proposal.approvedMlak > 0.0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = BiText("Disbursed / Committed", "ເບີກຈ່າຍແລ້ວ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${proposal.committedMlak.toInt()} / ${proposal.approvedMlak.toInt()}M LAK (${(commitRatio * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOperational
                        )
                    }
                    LinearProgressIndicator(
                        progress = { commitRatio },
                        color = EmeraldOperational,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            if (nextActionLabel != null) {
                Button(
                    onClick = onAdvanceStage,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fin_capex_advance_${proposal.id}")
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(nextActionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CapexMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun OpexVarianceOverviewCard(
    lang: AppLanguage,
    costCenters: List<DemoOpexCostCenter>
) {
    val totalBudget = costCenters.sumOf { it.annualBudgetMlak }
    val totalActual = costCenters.sumOf { it.ytdActualMlak }
    val totalCommitted = costCenters.sumOf { it.committedMlak }
    val overrunCount = costCenters.count { it.alertLevel == "Overrun" }
    val watchlistCount = costCenters.count { it.alertLevel == "Watchlist" }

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
                    text = BiText("OPEX YTD Execution & Alerts", "ການໃຊ້ຈ່າຍ OPEX ສະສົມ & ແຈ້ງເຕືອນ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = if (overrunCount > 0) "$overrunCount Overrun" else "Within Ceiling",
                    toneColor = if (overrunCount > 0) CrimsonAlert else EmeraldOperational
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("YTD Actual", "ຈ່າຍຈິງ YTD").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalActual.toInt()}M",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Committed", "ຜູກພັນ PO").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalCommitted.toInt()}M",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignGold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Annual OPEX", "ງົບປະຈຳປີ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalBudget.toInt()}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = BiText(
                    "Watchlist: $watchlistCount cost centers • Overrun: $overrunCount cost centers",
                    "ເຝົ້າລະວັງ: $watchlistCount ສູນຕົ້ນທຶນ • ເກີນເພດານ: $overrunCount ສູນຕົ້ນທຶນ"
                ).get(lang),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OpexCostCenterCard(
    lang: AppLanguage,
    costCenter: DemoOpexCostCenter,
    onApproveSupplement: () -> Unit
) {
    val alertTone = when (costCenter.alertLevel) {
        "Overrun" -> CrimsonAlert
        "Watchlist" -> AmberWarning
        else -> EmeraldOperational
    }
    val actualRatio = if (costCenter.annualBudgetMlak > 0.0) {
        (costCenter.ytdActualMlak / costCenter.annualBudgetMlak).toFloat().coerceIn(0f, 1.15f)
    } else 0f
    val totalRatio = if (costCenter.annualBudgetMlak > 0.0) {
        ((costCenter.ytdActualMlak + costCenter.committedMlak) / costCenter.annualBudgetMlak).toFloat().coerceIn(0f, 1.15f)
    } else 0f
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val markerColor = MaterialTheme.colorScheme.onSurface

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (costCenter.alertLevel == "Overrun") 1.5.dp else 1.dp,
            color = if (costCenter.alertLevel == "Overrun") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fin_opex_card_${costCenter.id}")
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
                            text = costCenter.costCenterCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = costCenter.departmentCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = SovereignNavyLight
                    )
                }
                StatusBadge(text = costCenter.alertLevel, toneColor = alertTone)
            }

            Text(
                text = costCenter.categoryName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Burn Rate", "ຈ່າຍຕໍ່ເດືອນ").get(lang)}: ${costCenter.monthlyRunRateMlak.toInt()}M / mo",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val sign = if (costCenter.variancePct > 0) "+" else ""
                Text(
                    text = "${BiText("Variance", "ສ່ວນຕ່າງ").get(lang)}: $sign${String.format("%.1f", costCenter.variancePct)}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = alertTone
                )
            }

            // Dual-segment Actual + Committed Canvas bar with 100% budget ceiling line
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            ) {
                val barH = 10.dp.toPx()
                val topY = (size.height - barH) / 2f
                val maxScale = 1.15f
                val ceilingX = size.width * (1.0f / maxScale)
                val totalW = size.width * (totalRatio / maxScale)
                val actW = size.width * (actualRatio / maxScale)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, barH),
                    cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                )
                if (totalW > 0f) {
                    drawRoundRect(
                        color = SovereignGold.copy(alpha = 0.65f),
                        topLeft = Offset(0f, topY),
                        size = Size(totalW, barH),
                        cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                    )
                }
                if (actW > 0f) {
                    drawRoundRect(
                        color = alertTone,
                        topLeft = Offset(0f, topY),
                        size = Size(actW, barH),
                        cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                    )
                }
                drawLine(
                    color = markerColor,
                    start = Offset(ceilingX, 0f),
                    end = Offset(ceilingX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Act: ${costCenter.ytdActualMlak.toInt()}M + Com: ${costCenter.committedMlak.toInt()}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Budget: ${costCenter.annualBudgetMlak.toInt()}M LAK",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }

            if (costCenter.alertLevel != "On Budget") {
                OutlinedButton(
                    onClick = onApproveSupplement,
                    border = BorderStroke(1.dp, alertTone),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = alertTone),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fin_opex_supplement_${costCenter.id}")
                ) {
                    Icon(Icons.Filled.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText("Authorize +150M OPEX Ceiling Supplement", "ອະນຸມັດເພີ່ມເພດານ OPEX +150M").get(lang),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
