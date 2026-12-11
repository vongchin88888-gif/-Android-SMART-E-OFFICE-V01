package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.components.SweetAlertDialog
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartOfficeAppShell(vm: SmartOfficeViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lang = state.language

    // BackHandler for non-root screens and overlays
    val canHandleBack = state.globalSearchOpen ||
        state.notificationsSheetOpen ||
        state.roleSwitcherSheetOpen ||
        state.workspaceMode == WorkspaceMode.BLUEPRINT ||
        state.navigationStack.isNotEmpty() ||
        state.currentWireframe != WireframeRoute.MASTER_DASHBOARD ||
        drawerState.isOpen

    BackHandler(enabled = canHandleBack) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            vm.navigateBack()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 840.dp

            if (isExpandedScreen) {
                PermanentNavigationDrawer(
                    drawerContent = {
                        PermanentDrawerSheet(
                            modifier = Modifier.width(292.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {
                            SidebarDrawerContent(
                                state = state,
                                vm = vm,
                                onItemSelected = {}
                            )
                        }
                    }
                ) {
                    MainWorkspaceScaffold(
                        state = state,
                        vm = vm,
                        isExpandedScreen = true,
                        onOpenDrawer = {}
                    )
                }
            } else {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier.width(304.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {
                            SidebarDrawerContent(
                                state = state,
                                vm = vm,
                                onItemSelected = {
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    }
                ) {
                    MainWorkspaceScaffold(
                        state = state,
                        vm = vm,
                        isExpandedScreen = false,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
            }

            // SweetAlert2-modeled enterprise confirmation/approval/rejection/error dialog
            state.sweetAlert?.let { alert ->
                SweetAlertDialog(
                    state = alert,
                    lang = lang,
                    onDismiss = { vm.dismissSweetAlert() }
                )
            }

            // Global Search Dialog
            if (state.globalSearchOpen) {
                GlobalSearchModal(state = state, vm = vm)
            }

            // Notification Center Bottom Sheet (Module 15)
            if (state.notificationsSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { vm.setNotificationsSheetOpen(false) },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NotificationCenterSheetContent(state = state, vm = vm)
                }
            }

            // RBAC Role & Profile Switcher Sheet
            if (state.roleSwitcherSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { vm.setRoleSwitcherOpen(false) },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    RoleSwitcherSheetContent(state = state, vm = vm)
                }
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainWorkspaceScaffold(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    isExpandedScreen: Boolean,
    onOpenDrawer: () -> Unit
) {
    val lang = state.language
    val unreadNotifs = state.notifications.count { it.unread }
    val pendingApprovals = state.approvals.count { it.status == "Pending" }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SovereignNavy,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        if (!isExpandedScreen) {
                            IconButton(
                                onClick = onOpenDrawer,
                                modifier = Modifier.testTag("top_menu_drawer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = stringResource(R.string.cd_open_drawer)
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lhse_emblem_1796545730763),
                                contentDescription = stringResource(R.string.cd_lhse_emblem),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "SMART-OFFICE",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "LHSE • ${state.currentRole.defaultScope.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignGoldBright,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { vm.setGlobalSearchOpen(true) },
                            modifier = Modifier.testTag("top_global_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_global_search)
                            )
                        }
                        IconButton(
                            onClick = { vm.setNotificationsSheetOpen(true) },
                            modifier = Modifier.testTag("top_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifs > 0) {
                                        Badge(containerColor = SovereignGoldBright, contentColor = SovereignNavyDeep) {
                                            Text("$unreadNotifs")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications)
                                )
                            }
                        }
                        TextButton(
                            onClick = { vm.toggleLanguage() },
                            modifier = Modifier.testTag("top_language_switcher")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.EN) "ລາວ" else "EN",
                                color = SovereignGoldBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        IconButton(
                            onClick = { vm.setRoleSwitcherOpen(true) },
                            modifier = Modifier.testTag("top_user_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = stringResource(R.string.cd_user_profile)
                            )
                        }
                    }
                )

                // Workspace Mode Toggle + Breadcrumb Strip
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = state.workspaceMode == WorkspaceMode.PROTOTYPE,
                                onClick = { vm.setWorkspaceMode(WorkspaceMode.PROTOTYPE) },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("mode_prototype_button")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ແບບຈຳລອງ (23 ໜ້າ)" else "UX Prototype (23)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            SegmentedButton(
                                selected = state.workspaceMode == WorkspaceMode.BLUEPRINT,
                                onClick = { vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT) },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("mode_blueprint_button")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ແຜນແມ່ບົດ Phase 0 (A–R)" else "Phase 0 Blueprint (A–R)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val breadcrumb = if (state.workspaceMode == WorkspaceMode.BLUEPRINT) {
                                "LHSE › Phase 0 › ${state.selectedDeliverable.code}. ${state.selectedDeliverable.title.get(lang)}"
                            } else {
                                "LHSE › ${state.currentWireframe.sectionGroup.get(lang)} › #${state.currentWireframe.number} ${state.currentWireframe.title.get(lang)}"
                            }
                            Text(
                                text = breadcrumb,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            if (!isExpandedScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = state.workspaceMode == WorkspaceMode.PROTOTYPE && state.currentWireframe == WireframeRoute.MASTER_DASHBOARD,
                        onClick = { vm.navigateTo(WireframeRoute.MASTER_DASHBOARD) },
                        icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Master Dashboard") },
                        label = { Text(if (lang == AppLanguage.LO) "ຫຼັກ" else "Home") },
                        modifier = Modifier.testTag("nav_home")
                    )
                    NavigationBarItem(
                        selected = state.workspaceMode == WorkspaceMode.PROTOTYPE && state.currentWireframe == WireframeRoute.APPROVAL_INBOX,
                        onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                        icon = {
                            BadgedBox(badge = { if (pendingApprovals > 0) Badge { Text("$pendingApprovals") } }) {
                                Icon(Icons.Filled.FactCheck, contentDescription = "Approvals")
                            }
                        },
                        label = { Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approvals") },
                        modifier = Modifier.testTag("nav_approvals")
                    )
                    NavigationBarItem(
                        selected = state.workspaceMode == WorkspaceMode.PROTOTYPE && state.currentWireframe == WireframeRoute.ATTENDANCE,
                        onClick = { vm.navigateTo(WireframeRoute.ATTENDANCE) },
                        icon = { Icon(Icons.Filled.MyLocation, contentDescription = "GPS Attendance") },
                        label = { Text(if (lang == AppLanguage.LO) "ເຂົ້າວຽກ" else "GPS/ZK") },
                        modifier = Modifier.testTag("nav_attendance")
                    )
                    NavigationBarItem(
                        selected = state.workspaceMode == WorkspaceMode.BLUEPRINT,
                        onClick = { vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT) },
                        icon = { Icon(Icons.Filled.Architecture, contentDescription = "Phase 0 Blueprint") },
                        label = { Text(if (lang == AppLanguage.LO) "ແຜນ A–R" else "Blueprint") },
                        modifier = Modifier.testTag("nav_blueprint")
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onOpenDrawer,
                        icon = { Icon(Icons.Filled.Apps, contentDescription = "All 19 Modules") },
                        label = { Text(if (lang == AppLanguage.LO) "19 ໂມດູນ" else "Modules") },
                        modifier = Modifier.testTag("nav_all_modules")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (state.workspaceMode == WorkspaceMode.BLUEPRINT) {
                BlueprintHubScreen(
                    selectedDeliverable = state.selectedDeliverable,
                    lang = lang,
                    onSelectDeliverable = { vm.selectDeliverable(it) },
                    onOpenPrototype = { vm.navigateTo(it) }
                )
            } else {
                when (state.currentWireframe) {
                    WireframeRoute.LOGIN -> LoginWireframeScreen(state, vm)
                    WireframeRoute.MFA -> MfaWireframeScreen(state, vm)
                    WireframeRoute.MASTER_DASHBOARD -> MasterDashboardScreen(state, vm)
                    WireframeRoute.EXECUTIVE_GOVERNANCE -> ExecutiveGovernanceWireframeScreen(state, vm)
                    WireframeRoute.PROJECT_PORTFOLIO -> ProjectPortfolioWireframeScreen(state, vm)
                    WireframeRoute.FINANCIAL_MANAGEMENT -> FinancialManagementWireframeScreen(state, vm)
                    WireframeRoute.ORGANIZATION -> OrganizationWireframeScreen(state, vm)
                    WireframeRoute.EMPLOYEE_LIST -> EmployeeListWireframeScreen(state, vm)
                    WireframeRoute.EMPLOYEE_PROFILE -> EmployeeProfileWireframeScreen(state, vm)
                    WireframeRoute.ATTENDANCE -> AttendanceWireframeScreen(state, vm)
                    WireframeRoute.LEAVE_HR -> LeaveHrWireframeScreen(state, vm)
                    WireframeRoute.PAYROLL -> PayrollWireframeScreen(state, vm)
                    WireframeRoute.HR_PAYROLL_HUB -> HrPayrollHubWireframeScreen(state, vm)
                    WireframeRoute.EOFFICE_REGISTRY -> EOfficeRegistryWireframeScreen(state, vm)
                    WireframeRoute.DOCUMENT_SIGNATURE -> DocumentSignatureWireframeScreen(state, vm)
                    WireframeRoute.WORKFLOW_DESIGNER -> WorkflowDesignerWireframeScreen(state, vm)
                    WireframeRoute.APPROVAL_INBOX -> ApprovalInboxWireframeScreen(state, vm)
                    WireframeRoute.BUDGET -> BudgetWireframeScreen(state, vm)
                    WireframeRoute.PROCUREMENT -> ProcurementWireframeScreen(state, vm)
                    WireframeRoute.FLEET -> FleetWireframeScreen(state, vm)
                    WireframeRoute.MEETING_ROOMS -> MeetingRoomsWireframeScreen(state, vm)
                    WireframeRoute.ASSETS -> AssetRegistryWireframeScreen(state, vm)
                    WireframeRoute.HSE_MANAGEMENT -> HseManagementWireframeScreen(state, vm)
                    WireframeRoute.ESG_SUSTAINABILITY -> EsgSustainabilityWireframeScreen(state, vm)
                    WireframeRoute.SUPPLY_CHAIN_LOGISTICS -> SupplyChainLogisticsWireframeScreen(state, vm)
                    WireframeRoute.FLEET_AI_DISPATCH -> FleetAiDispatchWireframeScreen(state, vm)
                    WireframeRoute.SMART_BUILDING_IOT -> SmartBuildingIotWireframeScreen(state, vm)
                    WireframeRoute.TASKS_PROJECTS -> TasksProjectsWireframeScreen(state, vm)
                    WireframeRoute.REPORTS -> ReportsWireframeScreen(state, vm)
                    WireframeRoute.ASSET_INTELLIGENCE -> AssetIntelligenceWireframeScreen(state, vm)
                    WireframeRoute.AI_ASSISTANT -> AiAssistantWireframeScreen(state, vm)
                    WireframeRoute.SECURITY_RBAC -> SecurityRbacWireframeScreen(state, vm)
                    WireframeRoute.LEGAL_COMPLIANCE -> LegalComplianceWireframeScreen(state, vm)
                    WireframeRoute.ENTERPRISE_RISK -> EnterpriseRiskWireframeScreen(state, vm)
                    WireframeRoute.IT_CYBER_OPS -> ItCyberSecurityWireframeScreen(state, vm)
                    WireframeRoute.SYSTEM_ADMIN -> SystemAdminWireframeScreen(state, vm)
                }
            }
        }
    }
}

@Composable
private fun SidebarDrawerContent(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    onItemSelected: () -> Unit
) {
    val lang = state.language
    val grouped = remember { WireframeRoute.entries.groupBy { it.sectionGroup.en } }
    val expandedGroups = remember { mutableStateMapOf<String, Boolean>().apply { grouped.keys.forEach { put(it, true) } } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SovereignNavy,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("LHSE SMART-OFFICE", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = "${state.currentRole.title.get(lang)} • ${state.currentRole.defaultScope.code}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright
                    )
                    Text(
                        text = "19 Modules • 23 Wireframes • A–R Blueprint",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Direct Blueprint Entry
        item {
            NavigationDrawerItem(
                label = { Text(if (lang == AppLanguage.LO) "ແຜນແມ່ບົດ Phase 0 (A–R)" else "Phase 0 Blueprint Hub (A–R)", fontWeight = FontWeight.Bold) },
                selected = state.workspaceMode == WorkspaceMode.BLUEPRINT,
                onClick = {
                    vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT)
                    onItemSelected()
                },
                icon = { Icon(Icons.Filled.Architecture, contentDescription = null) },
                modifier = Modifier.testTag("drawer_blueprint_hub")
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
        }

        grouped.forEach { (groupKey, routes) ->
            val groupBi = routes.first().sectionGroup
            val isExpanded = expandedGroups[groupKey] ?: true
            item(key = "header_$groupKey") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expandedGroups[groupKey] = !isExpanded }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = groupBi.get(lang).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle section",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isExpanded) {
                items(routes, key = { it.routeId }) { route ->
                    val isSelected = state.workspaceMode == WorkspaceMode.PROTOTYPE && state.currentWireframe == route
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = "${route.number.toString().padStart(2, '0')}. ${route.title.get(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        badge = {
                            if (route.moduleNumber > 0) {
                                Text(
                                    text = "M${route.moduleNumber.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily
                                )
                            }
                        },
                        selected = isSelected,
                        onClick = {
                            vm.navigateTo(route)
                            onItemSelected()
                        },
                        modifier = Modifier.testTag("drawer_item_${route.routeId}")
                    )
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchModal(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val q = state.globalSearchQuery
    val matchedRoutes = remember(q) {
        WireframeRoute.entries.filter {
            q.isBlank() || it.title.en.contains(q, true) || it.title.lo.contains(q, true)
        }.take(6)
    }
    val matchedDeliverables = remember(q) {
        DeliverableId.entries.filter {
            q.isBlank() || it.title.en.contains(q, true) || it.code.equals(q, true)
        }.take(5)
    }

    AlertDialog(
        onDismissRequest = { vm.setGlobalSearchOpen(false) },
        title = { Text(if (state.language == AppLanguage.LO) "ຄົ້ນຫາທົ່ວລະບົບ" else "Global Enterprise Search") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = q,
                    onValueChange = { vm.setGlobalSearchQuery(it) },
                    placeholder = { Text("Search 19 modules, 23 wireframes, deliverables A–R...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("global_search_field")
                )
                Text("Wireframes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                matchedRoutes.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                vm.setGlobalSearchOpen(false)
                                vm.navigateTo(r)
                            }
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${r.number} ${r.title.get(state.language)}", style = MaterialTheme.typography.bodySmall)
                        Text("M${r.moduleNumber}", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                    }
                }
                Text("Phase 0 Deliverables", style = MaterialTheme.typography.labelMedium, color = SovereignGold)
                matchedDeliverables.forEach { d ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                vm.setGlobalSearchOpen(false)
                                vm.selectDeliverable(d)
                            }
                            .padding(vertical = 6.dp, horizontal = 8.dp)
                    ) {
                        Text("${d.code}. ${d.title.get(state.language)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.setGlobalSearchOpen(false) }) { Text("Close") }
        }
    )
}

@Composable
private fun NotificationCenterSheetContent(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Module 15 • Notification Center", style = MaterialTheme.typography.titleLarge)
        Text("System, Approval & Email channels (DEMO)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.notifications.forEach { n ->
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = n.channel, toneColor = SovereignNavy)
                        Text(n.timestamp, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(n.title, style = MaterialTheme.typography.titleSmall)
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RoleSwitcherSheetContent(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.LO) "ປ່ຽນບົດບາດທົດລອງ (11 RBAC Roles)" else "Switch RBAC Role Context (11 Roles)",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Test backend permission gates (e.g. Payroll confidentiality block for System Admin or HR-only Excel import).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(RbacRole.entries) { role ->
            val active = role == state.currentRole
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.switchRole(role) }
                    .testTag("switch_role_${role.id}"),
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(
                    containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(role.title.get(lang), style = MaterialTheme.typography.titleSmall)
                        Text("${role.userDemoName} • ${role.departmentDemo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(text = role.defaultScope.code, toneColor = if (active) EmeraldOperational else SovereignNavy)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
