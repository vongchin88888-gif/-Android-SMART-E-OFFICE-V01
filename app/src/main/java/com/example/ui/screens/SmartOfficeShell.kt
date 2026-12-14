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
import com.example.data.RbacAccessEvaluator
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.components.SweetAlertDialog
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartOfficeAppShell(
    vm: SmartOfficeViewModel,
    onSignOut: () -> Unit = {}
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lang = state.language

    // BackHandler for non-root screens and overlays
    val canHandleBack = state.globalSearchOpen ||
        state.notificationsSheetOpen ||
        state.roleSwitcherSheetOpen ||
        state.cloudSyncSheetOpen ||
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
                    RoleSwitcherSheetContent(
                        state = state,
                        vm = vm,
                        onSignOut = {
                            vm.setRoleSwitcherOpen(false)
                            onSignOut()
                        }
                    )
                }
            }

            // Firebase Firestore 19-Module & Phase 0 Blueprint Cloud Sync Center Sheet
            if (state.cloudSyncSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { vm.setCloudSyncSheetOpen(false) },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    CloudSyncCenterSheetContent(
                        state = state,
                        vm = vm,
                        onDismiss = { vm.setCloudSyncSheetOpen(false) }
                    )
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
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_lhse_official_logo_1796970305696),
                                    contentDescription = stringResource(R.string.cd_lhse_emblem),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(1.5.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Fit
                                )
                            }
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
                            onClick = { vm.navigateTo(WireframeRoute.EA_AI_ARCHITECT) },
                            modifier = Modifier.testTag("top_ea_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Enterprise Architecture AI Studio",
                                tint = SovereignGoldBright
                            )
                        }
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
                            if (state.cloudSyncConnected) {
                                Spacer(Modifier.width(8.dp))
                                val syncedMods = state.syncedModulesMap.size
                                val pendingCount = state.pendingWritesCount
                                val (badgeLabel, badgeColor) = when {
                                    !state.isDeviceOnline || !state.isFirestoreNetworkEnabled ->
                                        (if (pendingCount > 0) "OFFLINE • ${pendingCount}P" else "OFFLINE") to CrimsonAlert
                                    pendingCount > 0 -> "$pendingCount PENDING" to AmberWarning
                                    state.isServingFromCache -> "CACHED $syncedMods/19" to AmberWarning
                                    state.cloudErrorMessage != null -> "SYNC WARN" to AmberWarning
                                    syncedMods > 0 -> "ONLINE • $syncedMods/19" to EmeraldOperational
                                    else -> "ONLINE LIVE" to EmeraldOperational
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { vm.setCloudSyncSheetOpen(true) }
                                        .testTag("cloud_sync_center_pill")
                                ) {
                                    StatusBadge(
                                        text = badgeLabel,
                                        toneColor = badgeColor
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                com.example.ui.components.FirestoreBulkSyncProgressBanner(
                    banner = state.bulkSyncBanner,
                    language = lang,
                    onOpenSyncCenter = { vm.setCloudSyncSheetOpen(true) }
                )
            }
        },
        bottomBar = {
            if (!isExpandedScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val isHome = state.workspaceMode == WorkspaceMode.PROTOTYPE &&
                        state.currentWireframe == WireframeRoute.MASTER_DASHBOARD
                    val isApprovals = state.workspaceMode == WorkspaceMode.PROTOTYPE &&
                        state.currentWireframe == WireframeRoute.APPROVAL_INBOX
                    val isEaAi = state.workspaceMode == WorkspaceMode.PROTOTYPE &&
                        state.currentWireframe == WireframeRoute.EA_AI_ARCHITECT
                    val isBlueprint = state.workspaceMode == WorkspaceMode.BLUEPRINT

                    NavigationBarItem(
                        selected = isHome,
                        onClick = { vm.navigateTo(WireframeRoute.MASTER_DASHBOARD) },
                        icon = {
                            Icon(
                                imageVector = if (isHome) Icons.Filled.SpaceDashboard else Icons.Outlined.SpaceDashboard,
                                contentDescription = "Master Dashboard"
                            )
                        },
                        label = { Text(if (lang == AppLanguage.LO) "ຫຼັກ" else "Home", maxLines = 1) },
                        modifier = Modifier.testTag("nav_home")
                    )
                    NavigationBarItem(
                        selected = isApprovals,
                        onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                        icon = {
                            BadgedBox(badge = { if (pendingApprovals > 0) Badge { Text("$pendingApprovals") } }) {
                                Icon(
                                    imageVector = if (isApprovals) Icons.Filled.FactCheck else Icons.Outlined.FactCheck,
                                    contentDescription = "Approvals"
                                )
                            }
                        },
                        label = { Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approvals", maxLines = 1) },
                        modifier = Modifier.testTag("nav_approvals")
                    )
                    NavigationBarItem(
                        selected = isEaAi,
                        onClick = { vm.navigateTo(WireframeRoute.EA_AI_ARCHITECT) },
                        icon = {
                            Icon(
                                imageVector = if (isEaAi) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                contentDescription = "Enterprise Architecture AI",
                                tint = if (isEaAi) SovereignGold else LocalContentColor.current
                            )
                        },
                        label = { Text(if (lang == AppLanguage.LO) "EA AI" else "EA AI", maxLines = 1) },
                        modifier = Modifier.testTag("nav_ea_ai")
                    )
                    NavigationBarItem(
                        selected = isBlueprint,
                        onClick = { vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT) },
                        icon = {
                            Icon(
                                imageVector = if (isBlueprint) Icons.Filled.Architecture else Icons.Outlined.Architecture,
                                contentDescription = "Phase 0 Blueprint"
                            )
                        },
                        label = { Text(if (lang == AppLanguage.LO) "ແຜນ A–R" else "Blueprint", maxLines = 1) },
                        modifier = Modifier.testTag("nav_blueprint")
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onOpenDrawer,
                        icon = { Icon(Icons.Filled.Apps, contentDescription = "All 19 Modules") },
                        label = { Text(if (lang == AppLanguage.LO) "19 ໂມດູນ" else "Modules", maxLines = 1) },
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
                BlueprintHubScreen(state = state, vm = vm)
            } else {
                val gatedModuleKey = RbacAccessEvaluator.moduleKeyForRoute(state.currentWireframe)
                val accessDecision = gatedModuleKey?.let {
                    RbacAccessEvaluator.evaluate(state.currentRole, it, state.rbacSecurityPolicy)
                }

                if (gatedModuleKey != null && accessDecision != null && !accessDecision.canRead) {
                    ModuleAccessRestrictedScreen(
                        route = state.currentWireframe,
                        moduleKey = gatedModuleKey,
                        activeRole = state.currentRole,
                        decision = accessDecision,
                        lang = lang,
                        onSwitchRole = { vm.setRoleSwitcherOpen(true) },
                        onOpenSecurityConfig = { vm.navigateTo(WireframeRoute.SECURITY_RBAC) },
                        onBackToDashboard = { vm.navigateTo(WireframeRoute.MASTER_DASHBOARD) }
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (
                            gatedModuleKey != null &&
                            accessDecision != null &&
                            accessDecision.canRead &&
                            !accessDecision.canWrite &&
                            state.rbacSecurityPolicy.enforceRoleRestrictions
                        ) {
                            Surface(
                                color = AmberWarning.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rbac_readonly_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = "Read-only RBAC mode",
                                        tint = AmberWarning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.LO)
                                            "ໂໝດອ່ານຢ່າງດຽວ (RBAC): ${state.currentRole.title.lo} ບໍ່ສາມາດບັນທຶກຂໍ້ມູນຂຶ້ນ Cloud ໃນໂມດູນນີ້"
                                        else
                                            "Read-Only Mode (Firestore RBAC): ${state.currentRole.title.en} cannot commit cloud writes in this module",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    TextButton(
                                        onClick = { vm.navigateTo(WireframeRoute.SECURITY_RBAC) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("rbac_readonly_open_rules_btn")
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.LO) "ກົດ RBAC" else "Rules",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (state.currentWireframe) {
                                WireframeRoute.LOGIN -> LoginWireframeScreen(state, vm)
                                WireframeRoute.MFA -> MfaWireframeScreen(state, vm)
                                WireframeRoute.MASTER_DASHBOARD -> MasterDashboardScreen(state, vm)
                                WireframeRoute.EA_AI_ARCHITECT -> EnterpriseArchitectureAiScreen(state = state, vm = vm)
                                WireframeRoute.PHASE0_BLUEPRINT -> BlueprintHubScreen(state = state, vm = vm)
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
                                WireframeRoute.SECURITY_RBAC -> SecurityPermissionsConfigScreen(state, vm)
                                WireframeRoute.LEGAL_COMPLIANCE -> LegalComplianceWireframeScreen(state, vm)
                                WireframeRoute.ENTERPRISE_RISK -> EnterpriseRiskWireframeScreen(state, vm)
                                WireframeRoute.IT_CYBER_OPS -> ItCyberSecurityWireframeScreen(state, vm)
                                WireframeRoute.CLOUD_AUDIT_LOGS -> CloudAuditLogViewerScreen(state, vm)
                                WireframeRoute.SYSTEM_ADMIN -> SystemAdminWireframeScreen(state, vm)
                            }
                        }
                    }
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
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, SovereignGoldBright),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lhse_official_logo_1796970305696),
                            contentDescription = stringResource(R.string.cd_lhse_emblem),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("LHSE SMART-OFFICE", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            text = if (lang == AppLanguage.LO) "ລັດວິສາຫະກິດຖືຮຸ້ນລາວ" else "Lao Holding State Enterprise",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${state.currentRole.title.get(lang)} • ${state.currentRole.defaultScope.code}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // Direct Blueprint & Security Rules Entries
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
            Spacer(modifier = Modifier.height(4.dp))
            NavigationDrawerItem(
                label = {
                    Text(
                        text = if (lang == AppLanguage.LO) "ກົດ Firestore & ສິດຜູ້ໃຊ້ (RBAC)" else "Firestore Rules & Permissions",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selected = state.workspaceMode == WorkspaceMode.PROTOTYPE && state.currentWireframe == WireframeRoute.SECURITY_RBAC,
                onClick = {
                    vm.navigateTo(WireframeRoute.SECURITY_RBAC)
                    onItemSelected()
                },
                icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                badge = {
                    Text(
                        text = "${state.rbacSecurityPolicy.executiveOnlyModules.size} Exec",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = CrimsonAlert
                    )
                },
                modifier = Modifier.testTag("drawer_quick_security_rules")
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
                    val routeModuleKey = RbacAccessEvaluator.moduleKeyForRoute(route)
                    val routeDecision = routeModuleKey?.let {
                        RbacAccessEvaluator.evaluate(state.currentRole, it, state.rbacSecurityPolicy)
                    }
                    val isLocked = routeDecision != null && !routeDecision.canRead
                    val isReadOnly = routeDecision != null && routeDecision.canRead && !routeDecision.canWrite && state.rbacSecurityPolicy.enforceRoleRestrictions

                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = "${route.number.toString().padStart(2, '0')}. ${route.title.get(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        badge = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isLocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Restricted module",
                                        tint = CrimsonAlert,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (isReadOnly) {
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = "Read-only module",
                                        tint = AmberWarning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (route.moduleNumber > 0) {
                                    Text(
                                        text = "M${route.moduleNumber.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = if (isLocked) CrimsonAlert else Color.Unspecified
                                    )
                                }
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
    vm: SmartOfficeViewModel,
    onSignOut: () -> Unit
) {
    val lang = state.language
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!state.signedInUid.isNullOrBlank()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SovereignNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SovereignGoldBright.copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = stringResource(R.string.cd_cloud_sync_status),
                                            tint = SovereignGoldBright
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = state.signedInName?.takeIf { it.isNotBlank() } ?: "LHSE Google Account",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.signedInEmail?.takeIf { it.isNotBlank() } ?: state.signedInUid,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            StatusBadge(
                                text = state.cloudSyncStatus,
                                toneColor = if (state.cloudErrorMessage != null) AmberWarning else EmeraldOperational
                            )
                        }

                        if (!state.cloudErrorMessage.isNullOrBlank()) {
                            Text(
                                text = state.cloudErrorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD6A5)
                            )
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("firebase_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (lang == AppLanguage.LO) R.string.auth_sign_out_lo
                                    else R.string.auth_sign_out_en
                                ),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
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
