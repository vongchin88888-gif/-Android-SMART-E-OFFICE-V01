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

private enum class ExecGovTab(val label: BiText, val icon: ImageVector) {
    KPI_OVERVIEW(BiText("KPI Overview", "ພາບລວມ KPI"), Icons.Filled.Insights),
    BOARD_MEETINGS(BiText("Board Schedule", "ຕາຕະລາງສະພາ"), Icons.Filled.EventNote),
    RESOLUTIONS(BiText("Resolutions", "ມະຕິຕົກລົງ"), Icons.Filled.Gavel),
    REPORTS(BiText("Exec Reports", "ລາຍງານບໍລິຫານ"), Icons.Filled.Summarize)
}

private val BOARD_COMMITTEES = listOf(
    "All",
    "Board of Directors",
    "Audit & Risk Committee",
    "Investment Committee",
    "ESG & Remuneration"
)
private val RESOLUTION_STAGES = listOf("All", "Proposed", "In Voting", "Ratified", "Enacted")
private val EXEC_REPORT_CATS = listOf("All", "Financial", "Operations", "Risk & Compliance", "ESG & Board")

/**
 * Module 01 — Executive Dashboard & Corporate Governance Screen.
 * Features Holding KPI Overview, Board & Committee Meeting Schedules,
 * Corporate Resolutions Voting Tracker, and Executive Board Reports.
 */
@Composable
fun ExecutiveGovernanceWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(ExecGovTab.KPI_OVERVIEW) }
    var committeeFilter by remember { mutableStateOf("All") }
    var showScheduleBoardForm by remember { mutableStateOf(false) }
    var resolutionStageFilter by remember { mutableStateOf("All") }
    var reportCategoryFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != ExecGovTab.KPI_OVERVIEW) {
        activeTab = ExecGovTab.KPI_OVERVIEW
    }

    val totalAllocated = remember(state.budgetLines) { state.budgetLines.sumOf { it.allocatedMlak } }
    val totalUsed = remember(state.budgetLines) { state.budgetLines.sumOf { it.reservedMlak + it.actualMlak } }
    val budgetUtilPct = remember(totalAllocated, totalUsed) {
        if (totalAllocated > 0.0) ((totalUsed / totalAllocated) * 100.0).toInt().coerceIn(0, 100) else 0
    }
    val avgKpiPct = remember(state.performanceEvals) {
        if (state.performanceEvals.isEmpty()) 88 else state.performanceEvals.map { it.finalScore }.average().toInt()
    }
    val enactedCount = remember(state.corporateResolutions) {
        state.corporateResolutions.count { it.status == "Enacted" || it.status == "Ratified" }
    }
    val pendingApprovals = remember(state.approvals) {
        state.approvals.count { it.status == "Pending" }
    }
    val governanceIndexPct = remember(state.esgRenewableSharePct, avgKpiPct, enactedCount, state.corporateResolutions.size) {
        val resRate = if (state.corporateResolutions.isEmpty()) 100 else (enactedCount * 100) / state.corporateResolutions.size
        ((state.esgRenewableSharePct * 0.35f) + (avgKpiPct * 0.35f) + (resRate * 0.30f)).toInt().coerceIn(0, 100)
    }

    val filteredMeetings = remember(state.boardMeetings, committeeFilter) {
        state.boardMeetings.filter { committeeFilter == "All" || it.committee == committeeFilter }
    }
    val filteredResolutions = remember(state.corporateResolutions, resolutionStageFilter) {
        state.corporateResolutions.filter { resolutionStageFilter == "All" || it.status == resolutionStageFilter }
    }
    val filteredReports = remember(state.executiveReports, reportCategoryFilter) {
        state.executiveReports.filter { reportCategoryFilter == "All" || it.category == reportCategoryFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Royal Sovereign Navy & Gold Boardroom Command Header
        item {
            ExecGovCommandHeaderCard(
                lang = lang,
                governanceIndexPct = governanceIndexPct,
                budgetUtilPct = budgetUtilPct,
                sessionsCount = state.boardMeetings.size,
                enactedResolutions = enactedCount,
                totalResolutions = state.corporateResolutions.size,
                pendingApprovals = pendingApprovals,
                onScheduleBoard = {
                    activeTab = ExecGovTab.BOARD_MEETINGS
                    showScheduleBoardForm = true
                },
                onOpenApprovals = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                onExportPack = {
                    vm.triggerReportExport("LHSE Module 01 Executive Boardroom & Governance Pack", "PDF")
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
                ExecGovTab.entries.forEach { tab ->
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
                            .testTag("gov_tab_${tab.name.lowercase()}")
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
            // TAB 1: EXECUTIVE KPI OVERVIEW
            // =================================================================
            ExecGovTab.KPI_OVERVIEW -> {
                item {
                    HoldingStrategicScorecardCard(
                        lang = lang,
                        budgetUtilPct = budgetUtilPct,
                        esgCleanPct = state.esgRenewableSharePct,
                        avgKpiPct = avgKpiPct,
                        cyberProtectedPct = if (state.itInfraAssets.isEmpty()) 100 else {
                            (state.itInfraAssets.count { it.edrStatus == "Protected" } * 100) / state.itInfraAssets.size
                        }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ສະຖານະອົງກອນແບບ Real-Time (Cross-Module)" else "Live Cross-Module Holding Pulse",
                        subtitle = if (lang == AppLanguage.LO) "ແຕະກາດເພື່ອເຈາະເລິກຂໍ້ມູນແຕ່ລະສາຍງານຫຼັກ" else "Tap any executive indicator to drill into its source module"
                    )
                }

                item {
                    ExecutiveCrossModulePulseGrid(
                        state = state,
                        lang = lang,
                        onNavigate = { vm.navigateTo(it) }
                    )
                }

                item {
                    ExecutiveDecisionSpotlightCard(
                        pendingApprovals = pendingApprovals,
                        upcomingMeetings = state.boardMeetings.count { it.status != "Completed" },
                        openResolutions = state.corporateResolutions.count { it.status == "In Voting" || it.status == "Proposed" },
                        lang = lang,
                        onOpenApprovals = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                        onOpenResolutions = { activeTab = ExecGovTab.RESOLUTIONS }
                    )
                }
            }

            // =================================================================
            // TAB 2: BOARD MEETING SCHEDULES
            // =================================================================
            ExecGovTab.BOARD_MEETINGS -> {
                item {
                    BoardQuorumSummaryCard(
                        meetings = state.boardMeetings,
                        lang = lang,
                        isFormOpen = showScheduleBoardForm,
                        onToggleForm = { showScheduleBoardForm = !showScheduleBoardForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showScheduleBoardForm) {
                        ScheduleBoardMeetingFormCard(
                            lang = lang,
                            onCancel = { showScheduleBoardForm = false },
                            onSubmit = { title, comm, date, time, loc, agenda ->
                                vm.scheduleBoardMeeting(title, comm, date, time, loc, agenda)
                                showScheduleBoardForm = false
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕາຕະລາງກອງປະຊຸມສະພາບໍລິຫານ (${filteredMeetings.size})" else "Board & Committee Calendar (${filteredMeetings.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຕິດຕາມອົງປະຊຸມ (Quorum), ວາລະ ແລະ ເອກະສານປະກອບ" else "Quorum verification, agendas & digital Board Pack readiness"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BOARD_COMMITTEES.forEach { comm ->
                                FilterChip(
                                    selected = committeeFilter == comm,
                                    onClick = { committeeFilter = comm },
                                    label = { Text(if (comm == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else comm) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("gov_comm_filter_${comm.lowercase().replace(" ", "_").replace("&", "")}")
                                )
                            }
                        }
                    }
                }

                items(filteredMeetings, key = { it.id }) { meeting ->
                    BoardMeetingCard(
                        meeting = meeting,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceBoardMeetingStatus(meeting) }
                    )
                }
            }

            // =================================================================
            // TAB 3: CORPORATE RESOLUTIONS TRACKER
            // =================================================================
            ExecGovTab.RESOLUTIONS -> {
                item {
                    ResolutionsLifecycleSummaryCard(
                        resolutions = state.corporateResolutions,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕິດຕາມມະຕິຕົກລົງສະພາບໍລິຫານ (${filteredResolutions.size})" else "Corporate Resolutions Tracker (${filteredResolutions.size})",
                            subtitle = if (lang == AppLanguage.LO) "ລົງຄະແນນສຽງອີເລັກໂຕຣນິກ & ຢືນຢັນການບັງຄັບໃຊ້ມະຕິ" else "Electronic Board voting tallies, ratification & enactment seal"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RESOLUTION_STAGES.forEach { st ->
                                FilterChip(
                                    selected = resolutionStageFilter == st,
                                    onClick = { resolutionStageFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("gov_res_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredResolutions, key = { it.id }) { res ->
                    CorporateResolutionCard(
                        resolution = res,
                        lang = lang,
                        onVoteFor = { vm.castResolutionVote(res, "FOR") },
                        onVoteAbstain = { vm.castResolutionVote(res, "ABSTAIN") },
                        onAdvanceStage = { vm.advanceResolutionStatus(res) }
                    )
                }
            }

            // =================================================================
            // TAB 4: EXECUTIVE REPORTS
            // =================================================================
            ExecGovTab.REPORTS -> {
                item {
                    ExecutiveReportsCommandCard(
                        reports = state.executiveReports,
                        lang = lang,
                        onExportAll = {
                            vm.triggerReportExport("LHSE Consolidated Q4 Executive Boardroom Pack", "PDF + XLSX")
                        }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ລາຍງານຜູ້ບໍລິຫານລະດັບສູງ (${filteredReports.size})" else "Executive & Board Reports (${filteredReports.size})",
                            subtitle = if (lang == AppLanguage.LO) "ລາຍງານການເງິນ, ປະຕິບັດການ, ຄວາມສ່ຽງ & ESG ພ້ອມອະນຸມັດ" else "Financial, operational, risk & ESG packs ready for Board sign-off"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EXEC_REPORT_CATS.forEach { cat ->
                                FilterChip(
                                    selected = reportCategoryFilter == cat,
                                    onClick = { reportCategoryFilter = cat },
                                    label = { Text(if (cat == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else cat) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("gov_rep_filter_${cat.lowercase().replace(" ", "_").replace("&", "")}")
                                )
                            }
                        }
                    }
                }

                items(filteredReports, key = { it.id }) { report ->
                    ExecutiveReportCard(
                        report = report,
                        lang = lang,
                        onPublishOrExport = { vm.publishExecutiveReport(report) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExecGovCommandHeaderCard(
    lang: AppLanguage,
    governanceIndexPct: Int,
    budgetUtilPct: Int,
    sessionsCount: Int,
    enactedResolutions: Int,
    totalResolutions: Int,
    pendingApprovals: Int,
    onScheduleBoard: () -> Unit,
    onOpenApprovals: () -> Unit,
    onExportPack: () -> Unit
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF3E2D12))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 01 • ບໍລິຫານລະດັບສູງ & ທຳມະພິບານ" else "MODULE 01 • EXECUTIVE & CORPORATE GOVERNANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນບັນຊາການສະພາບໍລິຫານ LHSE" else "LHSE Boardroom & Holding Command",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SovereignGold.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = "Gov $governanceIndexPct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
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
                GovKpiTile(label = "Budget", value = "$budgetUtilPct%", accent = Color(0xFF93C5FD), modifier = Modifier.weight(1f))
                GovKpiTile(label = "Boards", value = "$sessionsCount", accent = SovereignGoldBright, modifier = Modifier.weight(1f))
                GovKpiTile(label = "Resolutions", value = "$enactedResolutions/$totalResolutions", accent = Color(0xFF86EFAC), modifier = Modifier.weight(1f))
                GovKpiTile(label = "Sign-Off", value = "$pendingApprovals", accent = Color(0xFFFCD34D), modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onScheduleBoard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gov_header_schedule_board")
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ນັດປະຊຸມສະພາ" else "Schedule Board",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenApprovals,
                    border = BorderStroke(1.dp, Color(0xFF86EFAC).copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gov_header_approvals")
                ) {
                    Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$pendingApprovals")
                }
                OutlinedButton(
                    onClick = onExportPack,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gov_header_export")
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
private fun GovKpiTile(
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
private fun HoldingStrategicScorecardCard(
    lang: AppLanguage,
    budgetUtilPct: Int,
    esgCleanPct: Int,
    avgKpiPct: Int,
    cyberProtectedPct: Int
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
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
                        text = "LHSE FY2026 STRATEGIC SCORECARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຕົວຊີ້ວັດຜົນງານຫຼັກ 4 ເສົາຄ້ຳອົງກອນ" else "4-Pillar Enterprise Performance",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "LIVE AGGREGATE", toneColor = EmeraldOperational)
            }

            ScorecardBarRow(
                label = if (lang == AppLanguage.LO) "ການນຳໃຊ້ງົບປະມານ (Budget Execution)" else "Budget Execution Discipline",
                pct = budgetUtilPct,
                barColor = Color(0xFF93C5FD)
            )
            ScorecardBarRow(
                label = if (lang == AppLanguage.LO) "ພະລັງງານສະອາດ & ESG (Clean Mix)" else "Clean Energy & ESG Share",
                pct = esgCleanPct,
                barColor = Color(0xFF86EFAC)
            )
            ScorecardBarRow(
                label = if (lang == AppLanguage.LO) "ຄະແນນ KPI ບຸກຄະລາກອນສະເລ່ຍ" else "Workforce KPI Readiness",
                pct = avgKpiPct,
                barColor = SovereignGoldBright
            )
            ScorecardBarRow(
                label = if (lang == AppLanguage.LO) "ຄວາມປອດໄພໄຊເບີ EDR (SOC Posture)" else "Cyber & EDR Control Coverage",
                pct = cyberProtectedPct,
                barColor = Color(0xFFFDBA74)
            )
        }
    }
}

@Composable
private fun ScorecardBarRow(
    label: String,
    pct: Int,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.86f))
            Text("$pct%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = barColor)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            drawRoundRect(
                color = barColor,
                size = Size(w * (pct / 100f).coerceIn(0f, 1f), h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
        }
    }
}

@Composable
private fun ExecutiveCrossModulePulseGrid(
    state: SmartOfficeUiState,
    lang: AppLanguage,
    onNavigate: (WireframeRoute) -> Unit
) {
    val totalRem = state.budgetLines.sumOf { it.remainingMlak }
    val criticalRisks = state.enterpriseRisks.count { (it.residualLikelihood * it.residualImpact) >= 15 }
    val openCves = state.vulnerabilityAlerts.count { it.status != "Patched" }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExecPulseCard(
                title = if (lang == AppLanguage.LO) "ງົບປະມານຄົງເຫຼືອ" else "Budget Remaining",
                metric = "${"%.0f".format(totalRem)}M LAK",
                sub = "${state.budgetLines.size} Dept Lines",
                icon = Icons.Filled.AccountBalanceWallet,
                accent = SovereignNavy,
                onClick = { onNavigate(WireframeRoute.BUDGET) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gov_pulse_budget")
            )
            ExecPulseCard(
                title = if (lang == AppLanguage.LO) "ຄວາມສ່ຽງອົງກອນ" else "Enterprise Risk",
                metric = "$criticalRisks Critical",
                sub = "${state.enterpriseRisks.size} Tracked Risks",
                icon = Icons.Filled.GridView,
                accent = CrimsonAlert,
                onClick = { onNavigate(WireframeRoute.ENTERPRISE_RISK) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gov_pulse_erm")
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExecPulseCard(
                title = if (lang == AppLanguage.LO) "ໄພໄຊເບີ SOC" else "Cyber SOC Alerts",
                metric = "$openCves Open CVEs",
                sub = "${state.itInfraAssets.size} IT/OT Assets",
                icon = Icons.Filled.Security,
                accent = SapphireInfo,
                onClick = { onNavigate(WireframeRoute.IT_CYBER_OPS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gov_pulse_soc")
            )
            ExecPulseCard(
                title = if (lang == AppLanguage.LO) "ບຸກຄະລາກອນ & HR" else "HR & Workforce",
                metric = "${state.employees.size} Staff",
                sub = "${state.hseDaysWithoutLti}d LTI-Free",
                icon = Icons.Filled.Groups,
                accent = EmeraldOperational,
                onClick = { onNavigate(WireframeRoute.HR_PAYROLL_HUB) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gov_pulse_hrp")
            )
        }
    }
}

@Composable
private fun ExecPulseCard(
    title: String,
    metric: String,
    sub: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.heightIn(min = 112.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
                Icon(Icons.Filled.ArrowOutward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(metric, style = MaterialTheme.typography.titleMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ExecutiveDecisionSpotlightCard(
    pendingApprovals: Int,
    upcomingMeetings: Int,
    openResolutions: Int,
    lang: AppLanguage,
    onOpenApprovals: () -> Unit,
    onOpenResolutions: () -> Unit
) {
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
            Text(
                text = if (lang == AppLanguage.LO) "ວຽກດ່ວນສຳລັບຄະນະບໍລິຫານ" else "Executive Action Required",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Text(
                text = if (lang == AppLanguage.LO)
                    "ມີ $pendingApprovals ລາຍການລໍຖ້າອະນຸມັດ, $upcomingMeetings ກອງປະຊຸມສະພາ ແລະ $openResolutions ມະຕິລໍຖ້າລົງຄະແນນ."
                else
                    "$pendingApprovals workflow approvals, $upcomingMeetings active Board sessions, and $openResolutions resolutions awaiting Board vote.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenApprovals,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gov_spot_approvals")
                ) {
                    Text(if (lang == AppLanguage.LO) "ກ່ອງອະນຸມັດ" else "Approval Inbox")
                }
                OutlinedButton(
                    onClick = onOpenResolutions,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gov_spot_resolutions")
                ) {
                    Text(if (lang == AppLanguage.LO) "ລົງຄະແນນມະຕິ" else "Vote Resolutions")
                }
            }
        }
    }
}

@Composable
private fun BoardQuorumSummaryCard(
    meetings: List<DemoBoardMeeting>,
    lang: AppLanguage,
    isFormOpen: Boolean,
    onToggleForm: () -> Unit
) {
    val scheduled = meetings.count { it.status == "Scheduled" }
    val inSession = meetings.count { it.status == "In Session" }
    val completed = meetings.count { it.status == "Completed" }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.LO) "ກອງເລຂາສະພາບໍລິຫານ LHSE" else "Corporate Secretariat Calendar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                Text(
                    text = "In Session: $inSession • Upcoming: $scheduled • Completed: $completed",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onToggleForm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFormOpen) MaterialTheme.colorScheme.surfaceVariant else SovereignNavy,
                    contentColor = if (isFormOpen) MaterialTheme.colorScheme.onSurface else Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("gov_toggle_board_form")
            ) {
                Icon(if (isFormOpen) Icons.Filled.Close else Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (lang == AppLanguage.LO) "ນັດໃໝ່" else "Schedule", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ScheduleBoardMeetingFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, committee: String, date: String, time: String, location: String, agenda: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var committee by remember { mutableStateOf(BOARD_COMMITTEES[1]) }
    var dateLabel by remember { mutableStateOf("24 Dec 2026") }
    var timeWindow by remember { mutableStateOf("09:00 – 11:30") }
    var location by remember { mutableStateOf("Boardroom Mekong (Floor 5)") }
    var agenda by remember { mutableStateOf("") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gov_schedule_board_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ນັດກອງປະຊຸມສະພາບໍລິຫານ / ຄະນະກຳມະການ" else "Schedule Board or Committee Session",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ກອງປະຊຸມ" else "Session Title") },
                placeholder = { Text("e.g. Extraordinary Board Review of FY2027 Tariff") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gov_board_title_input")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BOARD_COMMITTEES.drop(1).forEach { comm ->
                    FilterChip(
                        selected = committee == comm,
                        onClick = { committee = comm },
                        label = { Text(comm) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = timeWindow, onValueChange = { timeWindow = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = agenda,
                onValueChange = { agenda = it },
                label = { Text(if (lang == AppLanguage.LO) "ວາລະສຳຄັນ (ແຍກດ້ວຍ ;)" else "Key Agenda Topics (separate with ;)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
                }
                Button(
                    onClick = { onSubmit(title, committee, dateLabel, timeWindow, location, agenda) },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gov_submit_board_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Schedule", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BoardMeetingCard(
    meeting: DemoBoardMeeting,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val stColor = when (meeting.status) {
        "In Session" -> EmeraldOperational
        "Scheduled" -> SapphireInfo
        else -> SovereignNavy
    }
    val nextAction = when (meeting.status) {
        "Scheduled" -> if (lang == AppLanguage.LO) "ເປີດກອງປະຊຸມ" else "Open Session"
        "In Session" -> if (lang == AppLanguage.LO) "ປິດບັນທຶກກອງປະຊຸມ" else "Close Minutes"
        else -> null
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (meeting.status == "In Session") EmeraldOperational.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gov_meeting_card_${meeting.id}")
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = meeting.meetingCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = meeting.committee, toneColor = SovereignGold)
                }
                StatusBadge(text = meeting.status, toneColor = stColor)
            }

            Text(
                text = meeting.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${meeting.dateLabel} • ${meeting.timeWindow} • ${meeting.location}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    meeting.keyAgendaTopics.forEach { topic ->
                        Text(
                            text = "• $topic",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quorum: ${meeting.quorumPresent}/${meeting.quorumRequired} • ${if (meeting.boardPackReady) "Board Pack Ready" else "Pack Pending"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = if (meeting.quorumPresent >= meeting.quorumRequired) EmeraldOperational else AmberWarning
                    )
                    Text(
                        text = meeting.chairperson,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (nextAction != null) {
                    Button(
                        onClick = onAdvanceStatus,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gov_advance_meeting_${meeting.id}")
                    ) {
                        Text(nextAction, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
