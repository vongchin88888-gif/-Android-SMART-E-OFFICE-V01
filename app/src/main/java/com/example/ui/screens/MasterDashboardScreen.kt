package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BlueprintDeliverablesJtoR
import com.example.data.CloudflareEdgeConnectionStatus
import com.example.data.DemoRepository
import com.example.data.EnterpriseModuleKey
import com.example.data.RbacAccessEvaluator
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class ModuleCategoryFilter(val label: BiText) {
    ALL(BiText("All (19)", "ທັງໝົດ (19)")),
    CORE(BiText("Executive & Core", "ບໍລິຫານ")),
    PEOPLE(BiText("People & HR", "ບຸກຄະລາກອນ")),
    EOFFICE(BiText("E-Office & Flow", "E-Office")),
    FINANCE_OPS(BiText("Finance & Ops", "ການເງິນ & ປະຕິບັດການ")),
    INTEL_ADMIN(BiText("Intel & Admin", "ວິເຄາະ & ລະບົບ"))
}

private data class EnterpriseModuleCardItem(
    val number: Int,
    val code: String,
    val category: ModuleCategoryFilter,
    val title: BiText,
    val subtitle: BiText,
    val metricBadge: String,
    val icon: ImageVector,
    val accentColor: Color,
    val onOpen: () -> Unit
)

/**
 * Module 01 — Master Dashboard Screen for LHSE SMART-OFFICE-COMPLEX.
 * Features an executive hero banner, real-time KPI summary, category filter,
 * responsive grid cards for all 19 enterprise modules, 5-department budget chart,
 * and actionable approval inbox preview.
 */
@Composable
fun MasterDashboardScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var selectedCategory by remember { mutableStateOf(ModuleCategoryFilter.ALL) }

    val pendingApprovals = state.approvals.count { it.status == "Pending" }
    val unreadNotifications = state.notifications.count { it.unread }
    val totalAllocated = state.budgetLines.sumOf { it.allocatedMlak }
    val totalRemaining = state.budgetLines.sumOf { it.remainingMlak }
    val pendingAiCount = state.aiSuggestions.count { it.reviewStatus == "Advisory Only" }

    val all19Modules = remember(
        state.employees.size,
        state.attendanceRecords.size,
        state.leaveRequests.size,
        state.performanceEvals.size,
        state.documents.size,
        pendingApprovals,
        totalRemaining,
        state.procurements.size,
        state.vehicles.size,
        state.meetings.size,
        state.assets.size,
        state.hseDaysWithoutLti,
        state.esgRenewableSharePct,
        state.legalContracts.size,
        state.enterpriseRisks.size,
        state.vulnerabilityAlerts,
        state.cyberIncidentTickets.size,
        state.boardMeetings.size,
        state.corporateResolutions,
        state.projectCharters.size,
        state.projectMilestones,
        state.capexProposals.size,
        state.ledgerAuditEntries,
        state.supplierDeliveries.size,
        state.logisticsDispatches,
        state.predictiveForecasts,
        state.assetAutoAuditLogs.size,
        state.buildingFloorZones,
        state.iotMaintenanceAlerts,
        state.fleetPredictiveRoutes,
        state.autoDispatchAssignments,
        state.tasks.size,
        unreadNotifications,
        pendingAiCount,
        state.auditLogs.size,
        state.managedUserPermissions.size,
        state.language
    ) {
        listOf(
            EnterpriseModuleCardItem(
                number = 0, code = "A–R", category = ModuleCategoryFilter.CORE,
                title = BiText("Phase 0 Blueprint (A–R)", "ແຜນແມ່ບົດ Phase 0 (A–R)"),
                subtitle = BiText("18 Specs, Diagrams & Native PDF Export", "18 ເອກະສານ, ແຜນຜັງ & ສົ່ງອອກ PDF"),
                metricBadge = "18 Docs • PDF",
                icon = Icons.Filled.Architecture, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.PHASE0_BLUEPRINT) }
            ),
            EnterpriseModuleCardItem(
                number = 1, code = "M01", category = ModuleCategoryFilter.CORE,
                title = BiText("Executive Governance", "ບໍລິຫານ & ທຳມະພິບານ"),
                subtitle = BiText("KPIs, Board Schedule, Resolutions & Packs", "KPI, ຕາຕະລາງສະພາ, ມະຕິ & ລາຍງານ"),
                metricBadge = "${state.boardMeetings.size} Boards",
                icon = Icons.Filled.AccountBalance, accentColor = SovereignNavy,
                onOpen = { vm.navigateTo(WireframeRoute.EXECUTIVE_GOVERNANCE) }
            ),
            EnterpriseModuleCardItem(
                number = 2, code = "PPM", category = ModuleCategoryFilter.CORE,
                title = BiText("Project Portfolio", "ໂຄງການ & ພອດໂຟລິໂອ"),
                subtitle = BiText("Charters, Milestones, Resources & Gantt", "Charter, ໄລຍະສຳຄັນ, ຊັບພະຍາກອນ & Gantt"),
                metricBadge = "${state.projectCharters.size} Projects",
                icon = Icons.Filled.Timeline, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.PROJECT_PORTFOLIO) }
            ),
            EnterpriseModuleCardItem(
                number = 2, code = "M02", category = ModuleCategoryFilter.CORE,
                title = BiText("Organization", "ໂຄງສ້າງອົງກອນ"),
                subtitle = BiText("5 Departments, Org Chart & Cost Centers", "5 ພະແນກ, ຕຳແໜ່ງ & ລະບຽບ"),
                metricBadge = "${DemoRepository.departments.size} Depts",
                icon = Icons.Filled.AccountTree, accentColor = SovereignNavyLight,
                onOpen = { vm.navigateTo(WireframeRoute.ORGANIZATION) }
            ),
            EnterpriseModuleCardItem(
                number = 3, code = "M03", category = ModuleCategoryFilter.PEOPLE,
                title = BiText("Employee Master", "ຄຸ້ມຄອງພະນັກງານ"),
                subtitle = BiText("Profiles, Directory & Excel Import", "ປະຫວັດ & ນຳເຂົ້າ Excel ທາງການ"),
                metricBadge = "${state.employees.size} DEMO",
                icon = Icons.Filled.Badge, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.EMPLOYEE_LIST) }
            ),
            EnterpriseModuleCardItem(
                number = 4, code = "M04", category = ModuleCategoryFilter.PEOPLE,
                title = BiText("Attendance", "ການເຂົ້າ-ອອກວຽກ"),
                subtitle = BiText("ZKTeco K50 Adapter & GPS 50m", "ເຄື່ອງສະແກນ K50 & GPS 50m"),
                metricBadge = "${state.attendanceRecords.size} Logs",
                icon = Icons.Filled.Fingerprint, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.ATTENDANCE) }
            ),
            EnterpriseModuleCardItem(
                number = 5, code = "M05", category = ModuleCategoryFilter.PEOPLE,
                title = BiText("Leave & HR", "ການລາພັກ & HR"),
                subtitle = BiText("Leave Balances, Overtime & KPIs", "ສິດລາພັກ, ລ່ວງເວລາ & ປະເມີນ"),
                metricBadge = "${state.leaveRequests.size} Reqs",
                icon = Icons.Filled.EventAvailable, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.LEAVE_HR) }
            ),
            EnterpriseModuleCardItem(
                number = 6, code = "M06", category = ModuleCategoryFilter.PEOPLE,
                title = BiText("Payroll", "ບໍລິຫານເງິນເດືອນ"),
                subtitle = BiText("Confidential Salaries & Payslips", "ໂຄງສ້າງເງິນເດືອນ & ໃບເງິນເດືອນ"),
                metricBadge = "Protected",
                icon = Icons.Filled.Payments, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.PAYROLL) }
            ),
            EnterpriseModuleCardItem(
                number = 15, code = "HRP", category = ModuleCategoryFilter.PEOPLE,
                title = BiText("HR & Payroll Hub", "ບຸກຄະລາກອນ & ເງິນເດືອນ"),
                subtitle = BiText("Directory, Biometrics, Calc & KPIs", "ບັນຊີພະນັກງານ, ສະແກນ, ຄິດໄລ່ & KPI"),
                metricBadge = "${state.employees.size} Staff",
                icon = Icons.Filled.Groups, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.HR_PAYROLL_HUB) }
            ),
            EnterpriseModuleCardItem(
                number = 7, code = "M07", category = ModuleCategoryFilter.EOFFICE,
                title = BiText("E-Office & Docs", "ເອກະສານ E-Office"),
                subtitle = BiText("In/Out Registry, PKI Sign & QR Seal", "ທະບຽນເອກະສານ, ລາຍເຊັນ & QR"),
                metricBadge = "${state.documents.size} Docs",
                icon = Icons.Filled.Description, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.EOFFICE_REGISTRY) }
            ),
            EnterpriseModuleCardItem(
                number = 8, code = "M08", category = ModuleCategoryFilter.EOFFICE,
                title = BiText("Workflow & Approvals", "ຂັ້ນຕອນອະນຸມັດ"),
                subtitle = BiText("Sequential & Parallel (ALL / ANY)", "ອະນຸມັດຕາມລຳດັບ & ຂະໜານ"),
                metricBadge = "$pendingApprovals Pending",
                icon = Icons.Filled.FactCheck, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) }
            ),
            EnterpriseModuleCardItem(
                number = 3, code = "FIN", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Financial Management", "ການເງິນ & ງົບປະມານ"),
                subtitle = BiText("CAPEX, OPEX, Cash Flow & GL Audit", "CAPEX, OPEX, ກະແສເງິນສົດ & ກວດ GL"),
                metricBadge = "${state.capexProposals.size} CAPEX",
                icon = Icons.Filled.ShowChart, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.FINANCIAL_MANAGEMENT) }
            ),
            EnterpriseModuleCardItem(
                number = 9, code = "M09", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Budget Control", "ຄຸ້ມຄອງງົບປະມານ"),
                subtitle = BiText("Allocations & Atomic Reservations", "ຈັດສັນ & ຈອງງົບປ້ອງກັນເກີນ"),
                metricBadge = "${"%.0f".format(totalRemaining)}M Rem",
                icon = Icons.Filled.AccountBalanceWallet, accentColor = SovereignNavy,
                onOpen = { vm.navigateTo(WireframeRoute.BUDGET) }
            ),
            EnterpriseModuleCardItem(
                number = 10, code = "M10", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Procurement", "ຈັດຊື້-ຈັດຈ້າງ"),
                subtitle = BiText("PR, RFQ Comparison, PO & Receipt", "ໃບສະເໜີ, ປຽບທຽບລາຄາ & PO"),
                metricBadge = "${state.procurements.size} Active",
                icon = Icons.Filled.ShoppingCartCheckout, accentColor = AmberWarning,
                onOpen = { vm.navigateTo(WireframeRoute.PROCUREMENT) }
            ),
            EnterpriseModuleCardItem(
                number = 11, code = "M11", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Fleet & Vehicles", "ຍານພາຫະນະ"),
                subtitle = BiText("Bookings, Drivers, Fuel & Service", "ຈອງລົດ, ຄົນຂັບ & ນ້ຳມັນ"),
                metricBadge = "${state.vehicles.size} Vehicles",
                icon = Icons.Filled.DirectionsCar, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.FLEET) }
            ),
            EnterpriseModuleCardItem(
                number = 12, code = "M12", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Meeting Rooms", "ຈອງຫ້ອງປະຊຸມ"),
                subtitle = BiText("Calendar, Equipment & QR Check-In", "ຕາຕະລາງຫ້ອງ & ສະແກນ QR"),
                metricBadge = "${state.meetings.size} Today",
                icon = Icons.Filled.MeetingRoom, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.MEETING_ROOMS) }
            ),
            EnterpriseModuleCardItem(
                number = 13, code = "M13", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Asset Registry", "ທະບຽນຊັບສິນ"),
                subtitle = BiText("Custody, Transfers & Depreciation", "ມອບໝາຍ, ໂອນຍ້າຍ & ຄ່າຫຼຸ້ຍຫ້ຽນ"),
                metricBadge = "${state.assets.size} Assets",
                icon = Icons.Filled.Inventory2, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.ASSETS) }
            ),
            EnterpriseModuleCardItem(
                number = 9, code = "HSE", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Health, Safety & Env.", "ຄວາມປອດໄພ & ສິ່ງແວດລ້ອມ"),
                subtitle = BiText("Incidents, Audits, ISO & Emergency", "ລາຍງານເຫດ, ກວດສອບ & ສຸກເສີນ"),
                metricBadge = "${state.hseDaysWithoutLti}d LTI-Free",
                icon = Icons.Filled.HealthAndSafety, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.HSE_MANAGEMENT) }
            ),
            EnterpriseModuleCardItem(
                number = 10, code = "ESG", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Energy & ESG", "ພະລັງງານ & ESG"),
                subtitle = BiText("Smart Meters, Carbon & GRI Board", "ມິເຕີໄຟຟ້າ, ກາກບອນ & ລາຍງານ ESG"),
                metricBadge = "${state.esgRenewableSharePct}% Clean",
                icon = Icons.Filled.EnergySavingsLeaf, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.ESG_SUSTAINABILITY) }
            ),
            EnterpriseModuleCardItem(
                number = 16, code = "SCM", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Supply Chain & Logistics", "ຕ່ອງໂສ້ການສະໜອງ"),
                subtitle = BiText("Deliveries, WH Flows, Dispatch & Turns", "ຂົນສົ່ງ, ສາງ, ປ່ອຍລົດ & ໝູນວຽນ"),
                metricBadge = "${state.supplierDeliveries.size} Shipments",
                icon = Icons.Filled.LocalShipping, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.SUPPLY_CHAIN_LOGISTICS) }
            ),
            EnterpriseModuleCardItem(
                number = 18, code = "FAI", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Fleet AI & Dispatch", "AI ຍານພາຫະນະ & ຈັດສົ່ງ"),
                subtitle = BiText("Predictive Routing, Auto-Dispatch & Fuel", "ເສັ້ນທາງສ້ອມ, ຈັດສົ່ງ AI & ນ້ຳມັນ"),
                metricBadge = "${state.autoDispatchAssignments.size} Trips",
                icon = Icons.Filled.AutoMode, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.FLEET_AI_DISPATCH) }
            ),
            EnterpriseModuleCardItem(
                number = 19, code = "IOT", category = ModuleCategoryFilter.FINANCE_OPS,
                title = BiText("Smart Building IoT", "ອາຄານອັດສະລິຍະ IoT"),
                subtitle = BiText("Occupancy, HVAC, Lighting & BMS Alerts", "ຄວາມໜາແໜ້ນ, ແອ, ໄຟ & ແຈ້ງເຕືອນ BMS"),
                metricBadge = "${state.buildingFloorZones.size} Floors",
                icon = Icons.Filled.Sensors, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.SMART_BUILDING_IOT) }
            ),
            EnterpriseModuleCardItem(
                number = 14, code = "M14", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Tasks & Projects", "ວຽກງານ & ໂຄງການ"),
                subtitle = BiText("Milestones, Timelines & Progress", "ຕິດຕາມໂຄງການ & ຄວາມຄືບໜ້າ"),
                metricBadge = "${state.tasks.size} Active",
                icon = Icons.Filled.AssignmentTurnedIn, accentColor = SovereignNavyLight,
                onOpen = { vm.navigateTo(WireframeRoute.TASKS_PROJECTS) }
            ),
            EnterpriseModuleCardItem(
                number = 15, code = "M15", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Notifications", "ການແຈ້ງເຕືອນ"),
                subtitle = BiText("System, Approval & Email Alerts", "ແຈ້ງເຕືອນອະນຸມັດ & ປະກາດ"),
                metricBadge = if (unreadNotifications > 0) "$unreadNotifications Unread" else "${state.notifications.size} All",
                icon = Icons.Filled.NotificationsActive, accentColor = AmberWarning,
                onOpen = { vm.setNotificationsSheetOpen(true) }
            ),
            EnterpriseModuleCardItem(
                number = 16, code = "M16", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Reports & Analytics", "ລາຍງານ & ວິເຄາະ"),
                subtitle = BiText("Enterprise Packs & PDF/Excel Export", "ລາຍງານລວມ & ສົ່ງອອກ PDF/XLS"),
                metricBadge = "PDF / XLS",
                icon = Icons.Filled.Assessment, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.REPORTS) }
            ),
            EnterpriseModuleCardItem(
                number = 17, code = "AIA", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Asset Intelligence", "ວິເຄາະອັດສະລິຍະຊັບສິນ"),
                subtitle = BiText("Predictive RUL, Heatmap & Depreciation", "ຄາດຄະເນບຳລຸງ, ແຜນທີ່ & ຄ່າຫຼຸ້ຍຫ້ຽນ"),
                metricBadge = "${state.predictiveForecasts.size} Alerts",
                icon = Icons.Filled.AutoGraph, accentColor = SovereignNavy,
                onOpen = { vm.navigateTo(WireframeRoute.ASSET_INTELLIGENCE) }
            ),
            EnterpriseModuleCardItem(
                number = 17, code = "M17", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("AI & Data Quality", "AI & ຄຸນນະພາບຂໍ້ມູນ"),
                subtitle = BiText("Advisory Summaries & Duplicate Flags", "ແນະນຳຂໍ້ມູນຊ້ຳ (ບໍ່ແກ້ອັດຕະໂນມັດ)"),
                metricBadge = "$pendingAiCount Advisory",
                icon = Icons.Filled.AutoAwesome, accentColor = EmeraldOperational,
                onOpen = { vm.navigateTo(WireframeRoute.AI_ASSISTANT) }
            ),
            EnterpriseModuleCardItem(
                number = 18, code = "M18", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Security Rules & RBAC", "ກົດ Firestore & ສິດຜູ້ໃຊ້"),
                subtitle = BiText("Firestore Rules, Users & Module Access", "ກຳນົດສິດຜູ້ບໍລິຫານ/ພະນັກງານ & Rules"),
                metricBadge = "${state.managedUserPermissions.size} Users",
                icon = Icons.Filled.AdminPanelSettings, accentColor = CrimsonAlert,
                onOpen = { vm.navigateTo(WireframeRoute.SECURITY_RBAC) }
            ),
            EnterpriseModuleCardItem(
                number = 12, code = "LGL", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Legal & Compliance", "ກົດໝາຍ & ລະບຽບການ"),
                subtitle = BiText("Contracts, Filings, Litigation & Audit", "ສັນຍາ, ເອກະສານລັດ, ຄະດີ & ກວດສອບ"),
                metricBadge = "${state.legalContracts.size} Contracts",
                icon = Icons.Filled.Gavel, accentColor = SovereignGold,
                onOpen = { vm.navigateTo(WireframeRoute.LEGAL_COMPLIANCE) }
            ),
            EnterpriseModuleCardItem(
                number = 13, code = "ERM", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("Enterprise Risk", "ບໍລິຫານຄວາມສ່ຽງ (ERM)"),
                subtitle = BiText("Heat Map, Mitigation, Matrix & KRIs", "ແຜນທີ່ຄວາມສ່ຽງ, ແຜນແກ້ໄຂ & KRI"),
                metricBadge = "${state.enterpriseRisks.size} Risks",
                icon = Icons.Filled.GridView, accentColor = CrimsonAlert,
                onOpen = { vm.navigateTo(WireframeRoute.ENTERPRISE_RISK) }
            ),
            EnterpriseModuleCardItem(
                number = 14, code = "SOC", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("IT & Cyber Ops", "ປະຕິບັດການ IT & ໄຊເບີ"),
                subtitle = BiText("IT Assets, CVE Scan, ACL & IR Tickets", "ຊັບສິນ IT, ສະແກນ CVE & ແຈ້ງເຫດ SOC"),
                metricBadge = "${state.vulnerabilityAlerts.count { it.status != "Patched" }} CVEs",
                icon = Icons.Filled.Security, accentColor = SapphireInfo,
                onOpen = { vm.navigateTo(WireframeRoute.IT_CYBER_OPS) }
            ),
            EnterpriseModuleCardItem(
                number = 19, code = "M19", category = ModuleCategoryFilter.INTEL_ADMIN,
                title = BiText("System Admin", "ຕັ້ງຄ່າລະບົບຫຼັກ"),
                subtitle = BiText("EN/LO Packs, Adapters & Cloud Backup", "ພາສາ, ຕັ້ງຄ່າ K50 & ສຳຮອງຂໍ້ມູນ"),
                metricBadge = state.language.code,
                icon = Icons.Filled.SettingsApplications, accentColor = SovereignNavy,
                onOpen = { vm.navigateTo(WireframeRoute.SYSTEM_ADMIN) }
            )
        )
    }

    val visibleModules = remember(all19Modules, selectedCategory) {
        if (selectedCategory == ModuleCategoryFilter.ALL) all19Modules
        else all19Modules.filter { it.category == selectedCategory }
    }

    val rbacLookup = remember(state.currentRole) {
        BlueprintDeliverablesJtoR.rbacMatrix.associate { entry ->
            entry.moduleNumber to (entry.rolePermissions[state.currentRole] ?: "V")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val gridColumns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        val chunkedModules = remember(visibleModules, gridColumns) {
            visibleModules.chunked(gridColumns)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
        ) {
            item { DemoDataBanner(lang = lang, role = state.currentRole) }

            // Modern Asymmetric Executive & Enterprise Architecture AI Hero Canvas
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 216.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ea_ai_hero_banner_1797214965754),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        ObsidianCanvas.copy(alpha = 0.94f),
                                        SovereignNavyDeep.copy(alpha = 0.78f),
                                        ObsidianCanvas.copy(alpha = 0.56f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(text = "19 MODULES", toneColor = SovereignGoldBright)
                                StatusBadge(text = "TOGAF EA AI", toneColor = AiMintGlow)
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(2.dp, SovereignGoldBright),
                                shadowElevation = 6.dp,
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
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.org_full_name),
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneMist,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(R.string.platform_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.LO)
                                    "ແພລດຟອມບໍລິຫານອັດສະລິຍະ • Cloud Firestore + Cloudflare Edge + Gemini EA AI"
                                else
                                    "Executive Digital Command • Cloud Firestore + Cloudflare Edge + Gemini EA AI",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { vm.navigateTo(WireframeRoute.EA_AI_ARCHITECT) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SovereignGold,
                                    contentColor = ObsidianCanvas
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_hero_ea_ai_btn")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (lang == AppLanguage.LO) "EA AI ສະຖາປັດຕະຍະກຳ" else "EA AI Architect",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = { vm.setCloudSyncSheetOpen(open = true, initialTab = 3) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_hero_edge_cf_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = SovereignGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Edge CF",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bento TOGAF 4-Layer Enterprise Architecture AI Spotlight
            item {
                val syncedRatio = (state.syncedModulesMap.size * 100 / 19).coerceIn(0, 100)
                val techScore = when (state.cloudflareEdge.connectionStatus) {
                    CloudflareEdgeConnectionStatus.AUTH_VERIFIED -> 96
                    CloudflareEdgeConnectionStatus.CONNECTED -> 91
                    else -> 84
                }
                val businessScore = if (pendingApprovals <= 5) 92 else 85
                val appScore = if (state.rbacSecurityPolicy.enforceRoleRestrictions) 94 else 82

                Card(
                    onClick = { vm.navigateTo(WireframeRoute.EA_AI_ARCHITECT) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_ea_togaf_bento_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(SovereignGold.copy(alpha = 0.11f), Color.Transparent),
                                        center = Offset(size.width * 0.92f, 0f),
                                        radius = size.width * 0.55f
                                    )
                                )
                            }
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SovereignNavy,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Hub,
                                            contentDescription = null,
                                            tint = SovereignGoldBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (lang == AppLanguage.LO)
                                            "TOGAF Enterprise Architecture AI"
                                        else
                                            "TOGAF Enterprise Architecture AI",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.LO)
                                            "ກົດເພື່ອວິເຄາະສະຖາປັດຕະຍະກຳ & ປັບປຸງ UX/UI ດ້ວຍ Gemini"
                                        else
                                            "Tap for live Gemini architecture audit & UX optimizer",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ArrowForwardIos,
                                contentDescription = "Open Enterprise Architecture AI",
                                tint = SovereignGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EaMiniBentoPill("Biz", "$businessScore%", SovereignGold, Modifier.weight(1f))
                            EaMiniBentoPill("Data", "$syncedRatio%", ElectricCyan, Modifier.weight(1f))
                            EaMiniBentoPill("App", "$appScore%", AiIndigo, Modifier.weight(1f))
                            EaMiniBentoPill("Tech", "$techScore%", AiMintGlow, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Real-Time Cloud Firestore Synchronization Status Panel (All 19 LHSE Modules)
            if (state.cloudSyncConnected) {
                item {
                    FirestoreSyncStatusPanel(state = state, vm = vm)
                }
            }

            // Quick Action Bar (Blueprint + Approvals)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT) },
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("open_blueprint_hub_button")
                    ) {
                        Icon(Icons.Filled.Architecture, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ແຜນແມ່ບົດ A–R" else "Phase 0 Blueprint (A–R)")
                    }
                    OutlinedButton(
                        onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("open_approvals_quick_button")
                    ) {
                        Icon(Icons.Filled.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ ($pendingApprovals)" else "Approvals ($pendingApprovals)")
                    }
                }
            }

            // Quick-Action Launcher for Lao State Enterprise Holding
            item {
                ExecutiveQuickActionLauncher(state = state, vm = vm, columns = gridColumns)
            }

            // Executive KPI Widgets Suite + Radial Health Gauges
            item {
                ExecutiveKpiWidgetsSection(state = state, vm = vm)
            }

            // Corporate Announcements Board with Read-Receipt & Broadcast Composer
            item {
                CorporateAnnouncementsSection(state = state, vm = vm)
            }

            // 19 Enterprise Modules Grid Header & Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "19 ໂມດູນຫຼັກ SMART-OFFICE-COMPLEX" else "All 19 Enterprise Modules",
                        subtitle = if (lang == AppLanguage.LO)
                            "ແຕະກາດໃດໜຶ່ງເພື່ອເປີດໂມດູນ • ສະແດງສິດທິ RBAC ຕາມບົດບາດປັດຈຸບັນ"
                        else
                            "Tap any module card to launch • RBAC scope badges reflect active role",
                        actionLabel = if (lang == AppLanguage.LO) "ອອກແບບ Flow" else "Workflow",
                        onActionClick = { vm.navigateTo(WireframeRoute.WORKFLOW_DESIGNER) },
                        actionTag = "dashboard_open_workflow_designer"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModuleCategoryFilter.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label.get(lang), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("module_filter_${cat.name.lowercase()}")
                            )
                        }
                        AssistChip(
                            onClick = { vm.navigateTo(WireframeRoute.SECURITY_RBAC) },
                            label = {
                                Text(
                                    text = if (lang == AppLanguage.LO)
                                        "ກົດ RBAC (${state.rbacSecurityPolicy.executiveOnlyModules.size} Exec)"
                                    else
                                        "RBAC Rules (${state.rbacSecurityPolicy.executiveOnlyModules.size} Exec)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Configure Firestore RBAC rules",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("dashboard_open_rbac_rules_chip")
                        )
                    }
                }
            }

            // Responsive Multi-Column Grid Cards for All 19 Modules
            items(chunkedModules, key = { row -> row.joinToString("_") { it.code } }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { module ->
                        val fallbackPermText = rbacLookup[module.number] ?: "V"
                        val moduleKey = EnterpriseModuleKey.entries.firstOrNull { it.moduleNumber == module.number }
                        val liveDecision = if (module.code == "M18" || moduleKey == null) {
                            null
                        } else {
                            RbacAccessEvaluator.evaluate(state.currentRole, moduleKey, state.rbacSecurityPolicy)
                        }
                        val isDenied = if (liveDecision != null) {
                            !liveDecision.canRead
                        } else {
                            fallbackPermText.startsWith("DENY")
                        }
                        val isReadOnly = liveDecision != null &&
                            liveDecision.canRead &&
                            !liveDecision.canWrite &&
                            state.rbacSecurityPolicy.enforceRoleRestrictions
                        val badgeLabel = when {
                            module.code == "M18" -> "RULES & RBAC"
                            liveDecision != null && !liveDecision.canRead -> "LOCKED • ${liveDecision.badge}"
                            isReadOnly -> "READ ONLY"
                            liveDecision != null -> liveDecision.badge
                            else -> fallbackPermText
                        }
                        EnterpriseModuleGridCard(
                            module = module,
                            lang = lang,
                            rbacBadge = badgeLabel,
                            isDenied = isDenied,
                            isReadOnly = isReadOnly,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill trailing empty slots on final row for balanced grid geometry
                    val remainingSlots = gridColumns - rowItems.size
                    repeat(remainingSlots) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 5-Department Budget Utilization Chart Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ການນຳໃຊ້ງົບປະມານ 5 ພະແນກ (DEMO)" else "5-Department Budget Utilization (DEMO)",
                            subtitle = "Central Budget Control • Transaction-Safe Reservations",
                            actionLabel = if (lang == AppLanguage.LO) "ເບິ່ງທັງໝົດ" else "Budget",
                            onActionClick = { vm.navigateTo(WireframeRoute.BUDGET) },
                            actionTag = "dashboard_open_budget_button"
                        )
                        BudgetUtilizationCanvas(lines = state.budgetLines)
                    }
                }
            }

            // Pending Approvals Action Preview
            item {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ລາຍການອະນຸມັດດ່ວນ" else "Actionable Approval Queue",
                    subtitle = "Sequential & Parallel (ALL / ANY) Central Workflow Engine"
                )
            }
            items(state.approvals.take(2), key = { it.id }) { item ->
                ApprovalQuickCard(item = item, lang = lang, vm = vm)
            }
        }
    }
}

@Composable
private fun EnterpriseModuleGridCard(
    module: EnterpriseModuleCardItem,
    lang: AppLanguage,
    rbacBadge: String,
    isDenied: Boolean,
    isReadOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cardAccent = when {
        isDenied -> CrimsonAlert
        isReadOnly -> AmberWarning
        else -> module.accentColor
    }
    Card(
        onClick = module.onOpen,
        modifier = modifier
            .heightIn(min = 160.dp)
            .testTag("module_grid_card_${module.code.lowercase()}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isDenied) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDenied) 0.dp else 2.dp),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isDenied -> CrimsonAlert.copy(alpha = 0.35f)
                isReadOnly -> AmberWarning.copy(alpha = 0.45f)
                else -> cardAccent.copy(alpha = 0.24f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(cardAccent.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(0f, 0f),
                            radius = size.width * 0.9f
                        )
                    )
                }
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Elevated Tonal Icon + Module Code + Live Metric Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cardAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.26f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDenied) Icons.Filled.Lock else module.icon,
                            contentDescription = module.title.get(lang),
                            tint = cardAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = module.code,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = cardAccent
                    )
                    StatusBadge(text = module.metricBadge, toneColor = cardAccent)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Middle: Module Title & Bilingual Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = module.title.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = module.subtitle.get(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom RBAC Permission Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDenied) rbacBadge else "RBAC: $rbacBadge",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = when {
                        isDenied -> CrimsonAlert
                        isReadOnly -> AmberWarning
                        else -> MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isDenied) Icons.Filled.Lock else Icons.Filled.ArrowOutward,
                    contentDescription = null,
                    tint = if (isDenied) CrimsonAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun EaMiniBentoPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

