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

private enum class PpmTab(val label: BiText, val icon: ImageVector) {
    CHARTERS(BiText("Charters", "Charter ໂຄງການ"), Icons.Filled.Description),
    MILESTONES(BiText("Milestones", "ໄລຍະສຳຄັນ"), Icons.Filled.Flag),
    RESOURCES(BiText("Resources", "ຊັບພະຍາກອນ"), Icons.Filled.Groups),
    GANTT(BiText("Gantt Chart", "ຕາຕະລາງ Gantt"), Icons.Filled.Timeline)
}

private val PORTFOLIO_CATEGORIES = listOf(
    "All",
    "Energy Infrastructure",
    "Digital Transformation",
    "Corporate Governance",
    "ESG & Facilities"
)

private val MILESTONE_FILTERS = listOf(
    "All",
    "Critical Path",
    "In Progress",
    "Delayed",
    "Not Started",
    "Completed"
)

private val RESOURCE_STATUS_FILTERS = listOf(
    "All",
    "Overallocated",
    "Optimal",
    "Available"
)

private val PPM_DEPARTMENTS = listOf("EXEC", "OPS-IT", "FIN-BDG", "PRC-FLT", "HR-ADM")

/**
 * Module 02 — Enterprise Project & Portfolio Management (PPM) Screen.
 * Features Project Charters, Milestone Tracking, Resource Allocation Leveling,
 * and Executive Gantt Charts (Annual Charters & Critical-Path Milestones).
 */
@Composable
fun ProjectPortfolioWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(PpmTab.CHARTERS) }
    var categoryFilter by remember { mutableStateOf("All") }
    var showCreateCharterForm by remember { mutableStateOf(false) }
    var milestoneFilter by remember { mutableStateOf("All") }
    var resourceFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != PpmTab.CHARTERS) {
        activeTab = PpmTab.CHARTERS
    }

    val totalBudgetMlak = remember(state.projectCharters) {
        state.projectCharters.sumOf { it.budgetMlak }
    }
    val totalSpentMlak = remember(state.projectCharters) {
        state.projectCharters.sumOf { it.spentMlak }
    }
    val avgProgressPct = remember(state.projectCharters) {
        if (state.projectCharters.isNotEmpty()) {
            state.projectCharters.map { it.progressPct }.average().toInt().coerceIn(0, 100)
        } else 0
    }
    val onTrackCount = remember(state.projectCharters) {
        state.projectCharters.count { it.healthStatus == "On Track" || it.healthStatus == "Completed" }
    }
    val portfolioHealthPct = remember(state.projectCharters, onTrackCount) {
        if (state.projectCharters.isNotEmpty()) {
            ((onTrackCount.toDouble() / state.projectCharters.size) * 100.0).toInt()
        } else 100
    }
    val completedMilestones = remember(state.projectMilestones) {
        state.projectMilestones.count { it.status == "Completed" }
    }
    val overloadedResources = remember(state.resourceAllocations) {
        state.resourceAllocations.count { it.allocatedPct > 100 }
    }

    val filteredCharters = remember(state.projectCharters, categoryFilter) {
        if (categoryFilter == "All") state.projectCharters
        else state.projectCharters.filter { it.portfolioCategory == categoryFilter }
    }

    val filteredMilestones = remember(state.projectMilestones, milestoneFilter) {
        when (milestoneFilter) {
            "All" -> state.projectMilestones
            "Critical Path" -> state.projectMilestones.filter { it.isCriticalPath }
            else -> state.projectMilestones.filter { it.status == milestoneFilter }
        }
    }

    val filteredResources = remember(state.resourceAllocations, resourceFilter) {
        if (resourceFilter == "All") state.resourceAllocations
        else state.resourceAllocations.filter { it.status == resourceFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ppm_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            PpmCommandHeaderCard(
                lang = lang,
                totalProjects = state.projectCharters.size,
                totalBudgetMlak = totalBudgetMlak,
                completedMilestones = completedMilestones,
                totalMilestones = state.projectMilestones.size,
                overloadedCount = overloadedResources,
                portfolioHealthPct = portfolioHealthPct,
                avgProgressPct = avgProgressPct,
                onNewCharter = {
                    activeTab = PpmTab.CHARTERS
                    showCreateCharterForm = !showCreateCharterForm
                },
                onOpenGantt = { activeTab = PpmTab.GANTT },
                onExportPack = {
                    vm.triggerReportExport("M02 LHSE Enterprise Portfolio & Gantt Pack", "PDF")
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
                PpmTab.entries.forEach { tab ->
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
                            .testTag("ppm_tab_${tab.name.lowercase()}")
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
            PpmTab.CHARTERS -> {
                item {
                    PortfolioBudgetSummaryCard(
                        lang = lang,
                        totalBudgetMlak = totalBudgetMlak,
                        totalSpentMlak = totalSpentMlak,
                        approvedCount = state.projectCharters.count { it.charterApproved },
                        totalCount = state.projectCharters.size
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Strategic Project Charters (${filteredCharters.size})",
                            "Charter ໂຄງການຍຸດທະສາດ (${filteredCharters.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Stage-Gate authorized LHSE holding initiatives & CAPEX tracking",
                            "ໂຄງການລົງທຶນພາຍໃຕ້ PMO Stage-Gate ແລະ ການຕິດຕາມງົບປະມານ CAPEX"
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
                        PORTFOLIO_CATEGORIES.forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ppm_cat_filter_${cat.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showCreateCharterForm) {
                        CreateProjectCharterFormCard(
                            lang = lang,
                            onDismiss = { showCreateCharterForm = false },
                            onSubmit = { title, cat, dept, budget, objective ->
                                vm.createProjectCharter(title, cat, dept, budget, objective)
                                showCreateCharterForm = false
                            }
                        )
                    }
                }

                items(filteredCharters, key = { it.id }) { charter ->
                    ProjectCharterCard(
                        lang = lang,
                        charter = charter,
                        onApprove = { vm.approveProjectCharter(charter) }
                    )
                }
            }

            PpmTab.MILESTONES -> {
                item {
                    MilestoneCompletionSummaryCard(
                        lang = lang,
                        milestones = state.projectMilestones
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Portfolio Milestone Tracker (${filteredMilestones.size})",
                            "ຕິດຕາມໄລຍະສຳຄັນໂຄງການ (${filteredMilestones.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Critical-path deliverables synced with parent project health",
                            "ໜ້າວຽກສຳຄັນເສັ້ນທາງວິກິດທີ່ເຊື່ອມໂຍງກັບຄວາມຄືບໜ້າໂຄງການ"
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
                        MILESTONE_FILTERS.forEach { filter ->
                            FilterChip(
                                selected = milestoneFilter == filter,
                                onClick = { milestoneFilter = filter },
                                label = { Text(filter, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ppm_ms_filter_${filter.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredMilestones, key = { it.id }) { milestone ->
                    ProjectMilestoneCard(
                        lang = lang,
                        milestone = milestone,
                        onAdvance = { vm.advanceProjectMilestone(milestone) }
                    )
                }
            }

            PpmTab.RESOURCES -> {
                item {
                    ResourceCapacityOverviewCard(
                        lang = lang,
                        allocations = state.resourceAllocations
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Resource Allocation & Leveling (${filteredResources.size})",
                            "ການຈັດສັນ ແລະ ປັບສົມດຸນຊັບພະຍາກອນ (${filteredResources.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Monitor team capacity vs 100% ceiling and rebalance overloaded leads",
                            "ຕິດຕາມພາລະວຽກທຽບກັບເພດານ 100% ແລະ ປັບສົມດຸນບຸກຄະລາກອນ"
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
                        RESOURCE_STATUS_FILTERS.forEach { filter ->
                            FilterChip(
                                selected = resourceFilter == filter,
                                onClick = { resourceFilter = filter },
                                label = { Text(filter, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ppm_res_filter_${filter.lowercase()}")
                            )
                        }
                    }
                }

                items(filteredResources, key = { it.id }) { alloc ->
                    ResourceAllocationCard(
                        lang = lang,
                        allocation = alloc,
                        onAdjust = { delta -> vm.rebalanceResourceAllocation(alloc, delta) }
                    )
                }
            }

            PpmTab.GANTT -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Executive Portfolio Gantt Schedule",
                            "ຕາຕະລາງ Gantt ພອດໂຟລິໂອຜູ້ບໍລິຫານ"
                        ).get(lang),
                        subtitle = BiText(
                            "Tap any bar to inspect CAPEX, critical-path status, or advance progress",
                            "ກົດແຖບໂຄງການ ຫຼື ໄລຍະສຳຄັນເພື່ອກວດສອບລາຍລະອຽດ ແລະ ອັບເດດສະຖານະ"
                        ).get(lang)
                    )
                }

                item {
                    PortfolioGanttChartCard(
                        lang = lang,
                        charters = state.projectCharters,
                        milestones = state.projectMilestones,
                        onApproveCharter = { vm.approveProjectCharter(it) },
                        onAdvanceMilestone = { vm.advanceProjectMilestone(it) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PpmCommandHeaderCard(
    lang: AppLanguage,
    totalProjects: Int,
    totalBudgetMlak: Double,
    completedMilestones: Int,
    totalMilestones: Int,
    overloadedCount: Int,
    portfolioHealthPct: Int,
    avgProgressPct: Int,
    onNewCharter: () -> Unit,
    onOpenGantt: () -> Unit,
    onExportPack: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(SovereignNavyDeep, SovereignNavy, SovereignNavyLight)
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
                            text = BiText("MODULE 02 • ENTERPRISE PPM", "ໂມດູນ 02 • ຄຸ້ມຄອງໂຄງການ & ພອດໂຟລິໂອ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BiText(
                                "Project & Portfolio Command",
                                "ສູນບັນຊາໂຄງການ & ພອດໂຟລິໂອ"
                            ).get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BiText(
                                "Avg Portfolio Progress: $avgProgressPct% • PMO Stage-Gate Active",
                                "ຄວາມຄືບໜ້າສະເລ່ຍ: $avgProgressPct% • ລະບົບ PMO Stage-Gate"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldOperational.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, EmeraldOperational)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$portfolioHealthPct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = BiText("Health", "ສຸຂະພາບ").get(lang),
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
                    PpmHeroKpiTile(
                        label = BiText("Projects", "ໂຄງການ").get(lang),
                        value = "$totalProjects",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    PpmHeroKpiTile(
                        label = BiText("CAPEX", "ງົບ CAPEX").get(lang),
                        value = "${String.format("%.1f", totalBudgetMlak / 1000.0)}B",
                        accent = SapphireInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    PpmHeroKpiTile(
                        label = BiText("Milestones", "ໄລຍະສຳຄັນ").get(lang),
                        value = "$completedMilestones/$totalMilestones",
                        accent = EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    PpmHeroKpiTile(
                        label = BiText("Overload", "ເກີນກຳລັງ").get(lang),
                        value = "$overloadedCount",
                        accent = if (overloadedCount > 0) CrimsonContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onNewCharter,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = SovereignNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("ppm_new_charter_cta")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = BiText("New Charter", "ສ້າງ Charter").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenGantt,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ppm_open_gantt_cta")
                    ) {
                        Icon(Icons.Filled.Timeline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = BiText("Gantt", "Gantt").get(lang),
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onExportPack,
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ppm_export_pdf_cta")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export Portfolio PDF", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun PpmHeroKpiTile(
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
private fun PortfolioBudgetSummaryCard(
    lang: AppLanguage,
    totalBudgetMlak: Double,
    totalSpentMlak: Double,
    approvedCount: Int,
    totalCount: Int
) {
    val remainingMlak = (totalBudgetMlak - totalSpentMlak).coerceAtLeast(0.0)
    val burnRatio = if (totalBudgetMlak > 0.0) (totalSpentMlak / totalBudgetMlak).toFloat().coerceIn(0f, 1f) else 0f
    val burnPct = (burnRatio * 100f).toInt()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = SovereignNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = BiText("Portfolio CAPEX Execution", "ການເບີກຈ່າຍງົບປະມານ CAPEX ພອດໂຟລິໂອ").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = "$approvedCount/$totalCount Chartered",
                    toneColor = if (approvedCount == totalCount) EmeraldOperational else SovereignGold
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
                val spentWidth = size.width * burnRatio
                if (spentWidth > 0f) {
                    drawRoundRect(
                        color = EmeraldOperational,
                        size = Size(spentWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
                val commitWidth = (size.width * (burnRatio + 0.12f).coerceAtMost(1f)) - spentWidth
                if (commitWidth > 4f) {
                    drawRect(
                        color = SovereignGold.copy(alpha = 0.45f),
                        topLeft = Offset(spentWidth, 0f),
                        size = Size(commitWidth, size.height)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Disbursed ($burnPct%)", "ເບີກຈ່າຍແລ້ວ ($burnPct%)").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalSpentMlak.toInt()} M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Remaining", "ຍອດຄົງເຫຼືອ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${remainingMlak.toInt()} M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignGold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Total CAPEX", "ງົບປະມານລວມ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totalBudgetMlak.toInt()} M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateProjectCharterFormCard(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (title: String, category: String, dept: String, budgetMlak: Double, objective: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Energy Infrastructure") }
    var selectedDept by remember { mutableStateOf("OPS-IT") }
    var budgetText by remember { mutableStateOf("650") }
    var objective by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_create_charter_form")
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
                    text = BiText("Register New Project Charter", "ລົງທະບຽນ Charter ໂຄງການໃໝ່").get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close charter form")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(BiText("Project Title", "ຊື່ໂຄງການ").get(lang)) },
                placeholder = { Text("e.g. Luang Prabang Substation Digital Twin") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ppm_charter_title_input")
            )

            Text(
                text = BiText("Portfolio Category", "ໝວດໝູ່ພອດໂຟລິໂອ").get(lang),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PORTFOLIO_CATEGORIES.filter { it != "All" }.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(
                text = BiText("Lead Department", "ພະແນກຮັບຜິດຊອບ").get(lang),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PPM_DEPARTMENTS.forEach { dept ->
                    FilterChip(
                        selected = selectedDept == dept,
                        onClick = { selectedDept = dept },
                        label = { Text(dept, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(BiText("Proposed CAPEX Budget (M LAK)", "ງົບປະມານ CAPEX (ລ້ານກີບ)").get(lang)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ppm_charter_budget_input")
            )

            OutlinedTextField(
                value = objective,
                onValueChange = { objective = it },
                label = { Text(BiText("Strategic Objective & Scope", "ເປົ້າໝາຍຍຸດທະສາດ ແລະ ຂອບເຂດ").get(lang)) },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ppm_charter_objective_input")
            )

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
                            selectedCategory,
                            selectedDept,
                            budgetText.toDoubleOrNull() ?: 500.0,
                            objective
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("ppm_submit_charter_btn")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Register Charter", "ບັນທຶກ Charter").get(lang))
                }
            }
        }
    }
}

@Composable
private fun ProjectCharterCard(
    lang: AppLanguage,
    charter: DemoProjectCharter,
    onApprove: () -> Unit
) {
    val healthTone = ppmHealthColor(charter.healthStatus)
    val spentRatio = if (charter.budgetMlak > 0.0) {
        (charter.spentMlak / charter.budgetMlak).toFloat().coerceIn(0f, 1f)
    } else 0f
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val startLabel = months.getOrElse(charter.startMonthIdx.coerceIn(0, 11)) { "Jan" }
    val endLabel = months.getOrElse(charter.endMonthIdx.coerceIn(0, 11)) { "Dec" }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_charter_card_${charter.id}")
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
                            text = charter.projectCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(
                        text = if (charter.charterApproved) {
                            BiText("Charter Approved", "ອະນຸມັດແລ້ວ").get(lang)
                        } else {
                            BiText("Pending Sign-Off", "ລໍຖ້າອະນຸມັດ").get(lang)
                        },
                        toneColor = if (charter.charterApproved) EmeraldOperational else AmberWarning
                    )
                }
                StatusBadge(text = charter.healthStatus, toneColor = healthTone)
            }

            Text(
                text = charter.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = charter.objectiveSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PpmMetaChip(
                    icon = Icons.Filled.Category,
                    text = charter.portfolioCategory,
                    modifier = Modifier.weight(1f)
                )
                PpmMetaChip(
                    icon = Icons.Filled.DateRange,
                    text = "$startLabel – $endLabel 2026"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Sponsor", "ຜູ້ສະໜັບສະໜູນ").get(lang)}: ${charter.sponsorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${charter.departmentCode} • PM: ${charter.projectManager}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Progress & CAPEX meters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = BiText("Delivery", "ຄວາມຄືບໜ້າ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${charter.progressPct}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = healthTone
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (charter.progressPct / 100f).coerceIn(0f, 1f) },
                        color = healthTone,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = BiText("CAPEX Burn", "ໃຊ້ງົບ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${charter.spentMlak.toInt()}/${charter.budgetMlak.toInt()}M",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SapphireInfo
                        )
                    }
                    LinearProgressIndicator(
                        progress = { spentRatio },
                        color = SapphireInfo,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            if (!charter.charterApproved) {
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ppm_approve_charter_${charter.id}")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText("Approve Official Project Charter", "ອະນຸມັດ Charter ໂຄງການທາງການ").get(lang),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneCompletionSummaryCard(
    lang: AppLanguage,
    milestones: List<DemoProjectMilestone>
) {
    val total = milestones.size.coerceAtLeast(1)
    val completed = milestones.count { it.status == "Completed" }
    val critical = milestones.count { it.isCriticalPath }
    val delayed = milestones.count { it.status == "Delayed" }
    val avgPct = milestones.map { it.progressPct }.average().toInt().coerceIn(0, 100)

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
                    text = BiText("Milestone Execution Velocity", "ຄວາມໄວການສຳເລັດໄລຍະສຳຄັນ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$avgPct%",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
            LinearProgressIndicator(
                progress = { avgPct / 100f },
                color = EmeraldOperational,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(
                    text = "${BiText("Completed", "ສຳເລັດ").get(lang)}: $completed/$total",
                    toneColor = EmeraldOperational
                )
                StatusBadge(
                    text = "${BiText("Critical Path", "ເສັ້ນທາງວິກິດ").get(lang)}: $critical",
                    toneColor = SovereignGold
                )
                StatusBadge(
                    text = "${BiText("Delayed", "ລ່າຊ້າ").get(lang)}: $delayed",
                    toneColor = if (delayed > 0) CrimsonAlert else EmeraldOperational
                )
            }
        }
    }
}

@Composable
private fun ProjectMilestoneCard(
    lang: AppLanguage,
    milestone: DemoProjectMilestone,
    onAdvance: () -> Unit
) {
    val tone = ppmMilestoneColor(milestone.status)
    val endWeek = milestone.startWeek + milestone.durationWeeks - 1

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (milestone.isCriticalPath && milestone.status == "Delayed") 1.5.dp else 1.dp,
            color = if (milestone.isCriticalPath && milestone.status == "Delayed") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ppm_milestone_card_${milestone.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SapphireInfoContainer
                    ) {
                        Text(
                            text = milestone.milestoneCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SapphireInfo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (milestone.isCriticalPath) {
                        StatusBadge(
                            text = BiText("Critical Path", "ວິກິດ").get(lang),
                            toneColor = CrimsonAlert
                        )
                    }
                }
                StatusBadge(text = milestone.status, toneColor = tone)
            }

            Text(
                text = milestone.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${milestone.projectCode} • ${milestone.projectTitle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Owner", "ຜູ້ຮັບຜິດຊອບ").get(lang)}: ${milestone.ownerName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "W${milestone.startWeek}–W$endWeek • Due ${milestone.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavyLight
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = BiText("Deliverable Progress", "ຄວາມຄືບໜ້າໜ້າວຽກ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${milestone.progressPct}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = tone
                    )
                }
                LinearProgressIndicator(
                    progress = { (milestone.progressPct / 100f).coerceIn(0f, 1f) },
                    color = tone,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            if (milestone.progressPct < 100 && milestone.status != "Completed") {
                val isFinalStep = milestone.progressPct >= 75
                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFinalStep) EmeraldOperational else SovereignNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ppm_advance_milestone_${milestone.id}")
                ) {
                    Icon(
                        imageVector = if (isFinalStep) Icons.Filled.TaskAlt else Icons.Filled.TrendingUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isFinalStep) {
                            BiText("Complete Milestone (100%)", "ປິດໄລຍະສຳຄັນ (100%)").get(lang)
                        } else {
                            BiText("Log +25% Milestone Progress", "ບັນທຶກຄວາມຄືບໜ້າ +25%").get(lang)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PpmMetaChip(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SovereignNavyLight,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun ppmHealthColor(status: String): Color = when (status) {
    "Completed" -> EmeraldOperational
    "On Track" -> SapphireInfo
    "At Risk" -> AmberWarning
    "Delayed" -> CrimsonAlert
    else -> SovereignNavyLight
}

internal fun ppmMilestoneColor(status: String): Color = when (status) {
    "Completed" -> EmeraldOperational
    "In Progress" -> SapphireInfo
    "Delayed" -> CrimsonAlert
    else -> AmberWarning
}
