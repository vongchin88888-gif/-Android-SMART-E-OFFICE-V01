package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class WorkflowTab(val label: BiText) {
    INBOX(BiText("Inbox", "ກ່ອງອະນຸມັດ")),
    DESIGNER(BiText("Designer", "ອອກແບບ")),
    TEMPLATES(BiText("Templates", "ແມ່ແບບ"))
}

private val STEP_TYPES = listOf("Sequential", "Parallel (ALL)", "Parallel (ANY)", "Final PKI Sign")
private val RESOLVER_STRATEGIES = listOf("By Position + Department", "By Role", "Specific User")
private val AVAILABLE_APPROVER_ROLES = listOf(
    "Department Head",
    "Finance Budget Officer",
    "Legal & Compliance",
    "Procurement Officer",
    "HR Officer",
    "Document Officer",
    "Managing Director (Executive)"
)

/**
 * Wireframe #12 — Module 08 Visual Workflow Designer entry point.
 */
@Composable
fun WorkflowDesignerWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    Module08WorkflowScreen(state = state, vm = vm, initialTab = WorkflowTab.DESIGNER)
}

/**
 * Wireframe #13 — Module 08 Central Approval Inbox entry point.
 */
@Composable
fun ApprovalInboxWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    Module08WorkflowScreen(state = state, vm = vm, initialTab = WorkflowTab.INBOX)
}

@Composable
private fun Module08WorkflowScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    initialTab: WorkflowTab
) {
    val lang = state.language
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedTemplateId by remember(state.workflowTemplates) {
        mutableStateOf(state.workflowTemplates.firstOrNull()?.id ?: "wft-1")
    }
    var showAddStepForm by remember { mutableStateOf(false) }

    // Inbox filters
    var inboxQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var routingFilter by remember { mutableStateOf("All") }

    val pendingCount = remember(state.approvals) { state.approvals.count { it.status == "Pending" } }
    val approvedCount = remember(state.approvals) { state.approvals.count { it.status == "Approved" } }
    val activeTemplate = remember(state.workflowTemplates, selectedTemplateId) {
        state.workflowTemplates.firstOrNull { it.id == selectedTemplateId } ?: state.workflowTemplates.firstOrNull()
    }

    val filteredApprovals = remember(state.approvals, inboxQuery, statusFilter, routingFilter) {
        val q = inboxQuery.trim().lowercase()
        state.approvals.filter { item ->
            val stOk = statusFilter == "All" || item.status.equals(statusFilter, ignoreCase = true)
            val rtOk = routingFilter == "All" || item.routingMode.equals(routingFilter, ignoreCase = true)
            val qOk = q.isBlank() ||
                item.refCode.lowercase().contains(q) ||
                item.title.lowercase().contains(q) ||
                item.requester.lowercase().contains(q) ||
                item.moduleName.lowercase().contains(q) ||
                item.departmentCode.lowercase().contains(q)
            stOk && rtOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy Workflow Engine Vault Header
        item {
            WorkflowCommandHeaderCard(
                lang = lang,
                pendingCount = pendingCount,
                approvedCount = approvedCount,
                templateCount = state.workflowTemplates.size,
                onNewStepClick = {
                    activeTab = WorkflowTab.DESIGNER
                    showAddStepForm = true
                },
                onExportAudit = {
                    vm.triggerReportExport("LHSE Workflow Matrix & Approval Audit Log", "PDF")
                }
            )
        }

        // 2. 3-Tab Segmented Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WorkflowTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val labelText = if (tab == WorkflowTab.INBOX && pendingCount > 0) {
                        "${tab.label.get(lang)} ($pendingCount)"
                    } else {
                        tab.label.get(lang)
                    }
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SovereignNavy else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("workflow_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelLarge,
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
            // =====================================================================
            // TAB 1: CENTRAL APPROVAL INBOX
            // =====================================================================
            WorkflowTab.INBOX -> {
                item {
                    OutlinedTextField(
                        value = inboxQuery,
                        onValueChange = { inboxQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("approval_inbox_search"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search approvals") },
                        trailingIcon = {
                            if (inboxQuery.isNotBlank()) {
                                IconButton(onClick = { inboxQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                if (lang == AppLanguage.LO) "ຄົ້ນຫາລະຫັດ, ຫົວຂໍ້, ຜູ້ສະເໜີ ຫຼື ພະແນກ..."
                                else "Search ref code, subject, requester, or module..."
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Pending", "Approved", "Returned", "Rejected").forEach { st ->
                                FilterChip(
                                    selected = statusFilter == st,
                                    onClick = { statusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("inbox_status_${st.lowercase()}")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AccountTree, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(16.dp))
                            listOf("All", "Sequential", "Parallel (ALL)", "Parallel (ANY)").forEach { rt ->
                                FilterChip(
                                    selected = routingFilter == rt,
                                    onClick = { routingFilter = rt },
                                    label = { Text(if (rt == "All") (if (lang == AppLanguage.LO) "ທຸກຮູບແບບ" else "All Routing") else rt) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("inbox_routing_${rt.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ກ່ອງລໍຖ້າການອະນຸມັດລວມສູນ (${filteredApprovals.size})" else "Central Approval Inbox (${filteredApprovals.size})",
                        subtitle = if (lang == AppLanguage.LO) "ອະນຸມັດ, ສົ່ງກັບແກ້ໄຂ ຫຼື ປະຕິເສດພ້ອມປະຫວັດ Audit" else "Approve, Return for Correction, or Reject with Audit Trail"
                    )
                }

                if (filteredApprovals.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = EmeraldOperational, modifier = Modifier.size(30.dp))
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ມີລາຍການອະນຸມັດທີ່ກົງກັບຕົວກອງ" else "No approval items match the current filter",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                } else {
                    items(filteredApprovals, key = { it.id }) { item ->
                        DetailedApprovalInboxCard(item = item, lang = lang, vm = vm)
                    }
                }
            }

            // =====================================================================
            // TAB 2: VISUAL WORKFLOW DESIGNER
            // =====================================================================
            WorkflowTab.DESIGNER -> {
                // Template selector strip
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ເລືອກແມ່ແບບ Workflow" else "Select Workflow Template",
                            subtitle = if (lang == AppLanguage.LO) "ອອກແບບຂັ້ນຕອນ Sequential & Parallel ແບບບໍ່ Hard-Code" else "Configurable sequential & parallel gates • Zero hard-coding"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.workflowTemplates.forEach { tpl ->
                                FilterChip(
                                    selected = tpl.id == activeTemplate?.id,
                                    onClick = { selectedTemplateId = tpl.id },
                                    label = {
                                        Text("${tpl.code} v${tpl.version}${if (tpl.status == "Draft") " • Draft" else ""}")
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("wf_template_chip_${tpl.id}")
                                )
                            }
                        }
                    }
                }

                if (activeTemplate != null) {
                    // Active template publish + test bar
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, if (activeTemplate.status == "Draft") SovereignGold else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(activeTemplate.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${activeTemplate.moduleScope} • ${activeTemplate.steps.size} steps • ${activeTemplate.inFlightInstances} in-flight pinned to v${activeTemplate.version}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(
                                        text = "v${activeTemplate.version} ${activeTemplate.status}",
                                        toneColor = if (activeTemplate.status == "Draft") AmberWarning else EmeraldOperational
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { vm.publishWorkflowTemplateVersion(activeTemplate) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("workflow_publish_button")
                                    ) {
                                        Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Publish v${activeTemplate.version + 1}", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { showAddStepForm = !showAddStepForm },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("workflow_add_step_toggle")
                                    ) {
                                        Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (lang == AppLanguage.LO) "ເພີ່ມຂັ້ນຕອນ" else "Add Step")
                                    }
                                }
                            }
                        }
                    }

                    // Collapsible Add Step Builder
                    item {
                        AnimatedVisibility(visible = showAddStepForm) {
                            AddWorkflowStepCard(
                                lang = lang,
                                onCancel = { showAddStepForm = false },
                                onAdd = { title, stepType, roles, resolver, sla, reqSign ->
                                    vm.addWorkflowStep(
                                        templateId = activeTemplate.id,
                                        title = title,
                                        stepType = stepType,
                                        approverRoles = roles,
                                        resolverStrategy = resolver,
                                        slaHours = sla,
                                        requireSignature = reqSign
                                    )
                                    showAddStepForm = false
                                }
                            )
                        }
                    }

                    // Visual Pipeline Canvas
                    item {
                        VisualWorkflowCanvasCard(
                            template = activeTemplate,
                            lang = lang,
                            onMoveUp = { stepId -> vm.moveWorkflowStep(activeTemplate.id, stepId, moveUp = true) },
                            onMoveDown = { stepId -> vm.moveWorkflowStep(activeTemplate.id, stepId, moveUp = false) },
                            onCycleMode = { stepId -> vm.cycleWorkflowStepMode(activeTemplate.id, stepId) },
                            onRemoveStep = { stepId -> vm.removeWorkflowStep(activeTemplate.id, stepId) },
                            onLaunchTest = {
                                vm.launchWorkflowTestInstance(
                                    template = activeTemplate,
                                    subjectTitle = "${activeTemplate.name} — Live Routing Check",
                                    departmentCode = "OPS-IT"
                                )
                                activeTab = WorkflowTab.INBOX
                            }
                        )
                    }
                }
            }

            // =====================================================================
            // TAB 3: WORKFLOW TEMPLATES & VERSION REGISTRY
            // =====================================================================
            WorkflowTab.TEMPLATES -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ແມ່ແບບ Workflow ທັງໝົດ (${state.workflowTemplates.size})" else "Versioned Workflow Templates (${state.workflowTemplates.size})",
                        subtitle = if (lang == AppLanguage.LO) "ລາຍການທີ່ຄ້າງຢູ່ຈະຍຶດຕິດກັບເວີຊັ່ນເດີມສະເໝີ" else "In-flight instances stay pinned to their launch version"
                    )
                }

                items(state.workflowTemplates, key = { it.id }) { template ->
                    WorkflowTemplateSummaryCard(
                        template = template,
                        lang = lang,
                        onOpenDesigner = {
                            selectedTemplateId = template.id
                            activeTab = WorkflowTab.DESIGNER
                        },
                        onLaunchTest = {
                            vm.launchWorkflowTestInstance(
                                template = template,
                                subjectTitle = "${template.name} — Test Request",
                                departmentCode = "FIN-BDG"
                            )
                            activeTab = WorkflowTab.INBOX
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkflowCommandHeaderCard(
    lang: AppLanguage,
    pendingCount: Int,
    approvedCount: Int,
    templateCount: Int,
    onNewStepClick: () -> Unit,
    onExportAudit: () -> Unit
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF193C66))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 08 • ລະບົບ Workflow ລວມສູນ" else "MODULE 08 • CENTRAL WORKFLOW ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ອອກແບບຂັ້ນຕອນ & ກ່ອງອະນຸມັດ" else "Workflow Designer & Approvals",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SovereignGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "$pendingCount Pending",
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
                WorkflowKpiTile(
                    label = if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ" else "Pending Inbox",
                    value = "$pendingCount",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                WorkflowKpiTile(
                    label = if (lang == AppLanguage.LO) "ອະນຸມັດແລ້ວ" else "Approved",
                    value = "$approvedCount",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                WorkflowKpiTile(
                    label = if (lang == AppLanguage.LO) "ແມ່ແບບ" else "Templates",
                    value = "$templateCount Active",
                    accent = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNewStepClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("workflow_header_design_btn")
                ) {
                    Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ອອກແບບຂັ້ນຕອນ" else "Design Steps",
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onExportAudit,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("workflow_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun WorkflowKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailedApprovalInboxCard(
    item: DemoApprovalItem,
    lang: AppLanguage,
    vm: SmartOfficeViewModel
) {
    var expandedHistory by remember { mutableStateOf(false) }
    val statusTone = when (item.status) {
        "Approved" -> EmeraldOperational
        "Rejected" -> CrimsonAlert
        "Returned" -> AmberWarning
        else -> SovereignGold
    }
    val routingTone = when {
        item.routingMode.contains("ALL", ignoreCase = true) -> SovereignGold
        item.routingMode.contains("ANY", ignoreCase = true) -> SapphireInfo
        else -> SovereignNavy
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = item.refCode, toneColor = SovereignNavy)
                    StatusBadge(text = item.routingMode, toneColor = routingTone)
                }
                StatusBadge(text = item.status, toneColor = statusTone)
            }

            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${item.moduleName} • ${item.requester} (${item.departmentCode})" +
                    (item.amountLabel?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SovereignNavy.copy(alpha = 0.06f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Route, contentDescription = null, tint = SovereignNavy, modifier = Modifier.size(16.dp))
                        Text(
                            text = item.currentStep,
                            style = MaterialTheme.typography.labelMedium,
                            color = SovereignNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(
                        onClick = { expandedHistory = !expandedHistory },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("inbox_history_${item.id}")
                    ) {
                        Text(
                            text = "${item.history.size} ${if (lang == AppLanguage.LO) "ປະຫວັດ" else "Logs"}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Icon(
                            if (expandedHistory) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle history",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expandedHistory) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    item.history.forEachIndexed { idx, line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == item.history.lastIndex) EmeraldOperational else SovereignNavy)
                            )
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (item.status == "Pending") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.APPROVAL) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .testTag("approve_btn_${item.id}")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approve", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.RETURN_CORRECTION) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("return_btn_${item.id}")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ສົ່ງແກ້ໄຂ" else "Return")
                    }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.REJECTION) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("reject_btn_${item.id}")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ປະຕິເສດ" else "Reject")
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualWorkflowCanvasCard(
    template: DemoWorkflowTemplate,
    lang: AppLanguage,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onCycleMode: (String) -> Unit,
    onRemoveStep: (String) -> Unit,
    onLaunchTest: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    text = if (lang == AppLanguage.LO) "ແຜນຜັງຂັ້ນຕອນ Workflow (${template.code})" else "Visual Approval Flow (${template.code})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = "START -> END", toneColor = EmeraldOperational)
            }

            // Start Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SovereignNavy.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ເລີ່ມຕົ້ນ: ຜູ້ສະເໜີສົ່ງຄຳຮ້ອງ" else "START • Requester Submits Record",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Render each step node with flow connector arrows
            template.steps.forEachIndexed { index, step ->
                WorkflowFlowConnector(
                    label = if (step.stepType.startsWith("Parallel")) "FORK -> ${step.stepType.uppercase()}" else "NEXT GATE"
                )
                VisualWorkflowStepNodeCard(
                    step = step,
                    isFirst = index == 0,
                    isLast = index == template.steps.lastIndex,
                    lang = lang,
                    onMoveUp = { onMoveUp(step.id) },
                    onMoveDown = { onMoveDown(step.id) },
                    onCycleMode = { onCycleMode(step.id) },
                    onRemove = { onRemoveStep(step.id) }
                )
            }

            WorkflowFlowConnector(label = "COMPLETE & AUDIT")

            // End Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ສຳເລັດ: ອະນຸມັດ & ບັນທຶກ Audit ຖາວອນ" else "APPROVED • QR Seal & Immutable Audit Log",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            FilledTonalButton(
                onClick = onLaunchTest,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("workflow_launch_test_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ທົດລອງສົ່ງເຂົ້າກ່ອງອະນຸມັດ (Test Run)" else "Launch Test Instance to Approval Inbox",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WorkflowFlowConnector(label: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(10.dp)
                .background(SovereignGold.copy(alpha = 0.7f))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            Icons.Filled.ArrowDownward,
            contentDescription = null,
            tint = SovereignGold,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun VisualWorkflowStepNodeCard(
    step: DemoWorkflowStep,
    isFirst: Boolean,
    isLast: Boolean,
    lang: AppLanguage,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCycleMode: () -> Unit,
    onRemove: () -> Unit
) {
    val accent = when {
        step.stepType == "Parallel (ALL)" -> SovereignGold
        step.stepType == "Parallel (ANY)" -> SapphireInfo
        step.stepType == "Final PKI Sign" -> EmeraldOperational
        else -> SovereignNavy
    }
    val isParallel = step.stepType.startsWith("Parallel")

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.07f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = "STEP ${step.stepOrder}", toneColor = SovereignNavy)
                    StatusBadge(text = step.stepType, toneColor = accent)
                }
                Text(
                    text = "${step.slaHours}h SLA",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            // Visual Approver Lanes: Side-by-side branches for Parallel, single lane for Sequential
            if (isParallel && step.approverRoles.size >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    step.approverRoles.forEachIndexed { idx, approver ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Branch ${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = approver,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (step.requireSignature) Icons.Filled.VerifiedUser else Icons.Filled.Person,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = step.approverRoles.joinToString(" + "),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Metadata chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${if (lang == AppLanguage.LO) "ກົດເກນ" else "Resolver"}: ${step.resolverStrategy}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (step.requireSignature) {
                    Text(
                        text = "• MFA + PKI Sign",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
                if (step.allowReturn) {
                    Text(
                        text = "• Return Enabled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive node toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onCycleMode,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("wf_cycle_mode_${step.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(Icons.Filled.SyncAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ປ່ຽນຮູບແບບ" else "Switch Mode", style = MaterialTheme.typography.labelSmall)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = !isFirst,
                        modifier = Modifier.size(48.dp).testTag("wf_move_up_${step.id}")
                    ) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move step up")
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = !isLast,
                        modifier = Modifier.size(48.dp).testTag("wf_move_down_${step.id}")
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move step down")
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(48.dp).testTag("wf_remove_${step.id}")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove step", tint = CrimsonAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddWorkflowStepCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onAdd: (String, String, List<String>, String, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var stepType by remember { mutableStateOf("Parallel (ALL)") }
    var selectedRoles by remember { mutableStateOf(setOf("Finance Budget Officer", "Legal & Compliance")) }
    var resolver by remember { mutableStateOf("By Position + Department") }
    var slaHours by remember { mutableIntStateOf(24) }
    var reqSign by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lang == AppLanguage.LO) "ເພີ່ມຂັ້ນຕອນອະນຸມັດໃໝ່" else "Add Approval Step Node",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Close add step form") }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ຂັ້ນຕອນ" else "Step Gate Title") },
                placeholder = { Text("e.g. Internal Audit Pre-Check") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("wf_add_step_title")
            )

            Text(if (lang == AppLanguage.LO) "ປະເພດຂັ້ນຕອນ (Sequential / Parallel)" else "Routing Gate Type", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                STEP_TYPES.forEach { st ->
                    FilterChip(
                        selected = stepType == st,
                        onClick = { stepType = st },
                        label = { Text(st) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(if (lang == AppLanguage.LO) "ຜູ້ອະນຸມັດ (ເລືອກໄດ້ຫຼາຍບົດບາດ)" else "Assigned Approver Roles (Multi-Select)", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AVAILABLE_APPROVER_ROLES.forEach { roleName ->
                    val chosen = roleName in selectedRoles
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            selectedRoles = if (chosen && selectedRoles.size > 1) selectedRoles - roleName else selectedRoles + roleName
                        },
                        label = { Text(roleName) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(if (lang == AppLanguage.LO) "ວິທີລະບຸຜູ້ອະນຸມັດ" else "Approver Resolver Strategy", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RESOLVER_STRATEGIES.forEach { strat ->
                    FilterChip(
                        selected = resolver == strat,
                        onClick = { resolver = strat },
                        label = { Text(strat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("SLA:", style = MaterialTheme.typography.labelMedium)
                    listOf(12, 24, 48).forEach { hrs ->
                        FilterChip(
                            selected = slaHours == hrs,
                            onClick = { slaHours = hrs },
                            label = { Text("${hrs}h") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PKI", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Switch(checked = reqSign, onCheckedChange = { reqSign = it })
                }
            }

            Button(
                onClick = {
                    onAdd(title, stepType, selectedRoles.toList(), resolver, slaHours, reqSign)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("wf_add_step_submit")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ເພີ່ມເຂົ້າໃນແຜນຜັງ" else "Add Step to Flow", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkflowTemplateSummaryCard(
    template: DemoWorkflowTemplate,
    lang: AppLanguage,
    onOpenDesigner: () -> Unit,
    onLaunchTest: () -> Unit
) {
    val parallelCount = template.steps.count { it.stepType.startsWith("Parallel") }
    val sequentialCount = template.steps.size - parallelCount

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = template.code, toneColor = SovereignNavy)
                    StatusBadge(text = "v${template.version}", toneColor = SapphireInfo)
                }
                StatusBadge(
                    text = template.status,
                    toneColor = if (template.status == "Active") EmeraldOperational else AmberWarning
                )
            }

            Text(template.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${template.moduleScope} • ${sequentialCount} Sequential, $parallelCount Parallel • ${template.inFlightInstances} in-flight",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenDesigner,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tpl_edit_${template.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ແກ້ໄຂ" else "Edit Flow")
                }
                FilledTonalButton(
                    onClick = onLaunchTest,
                    modifier = Modifier.weight(1.1f).heightIn(min = 48.dp).testTag("tpl_test_${template.id}")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ທົດລອງສົ່ງ" else "Test Route")
                }
            }
        }
    }
}
