package com.example.ui.screens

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

// 1. Login Page Wireframe
@Composable
fun LoginWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    var username by remember { mutableStateOf("executive.demo@lhse.la") }
    var password by remember { mutableStateOf("••••••••••••") }
    val lang = state.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }
        item {
            Card(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_lhse_emblem_1796545730763),
                        contentDescription = stringResource(R.string.cd_lhse_emblem),
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "SMART-OFFICE-COMPLEX",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ລັດວິສາຫະກິດຖືຮຸ້ນລາວ (LHSE) • ເຂົ້າສູ່ລະບົບ"
                        else "Lao State Enterprise Holding (LHSE) • Enterprise Sign-In",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(if (lang == AppLanguage.LO) "ອີເມວ / ຊື່ຜູ້ໃຊ້" else "Corporate Email / Username") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_username_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (lang == AppLanguage.LO) "ລະຫັດຜ່ານ" else "Password (Argon2id + TLS 1.3)") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                    )
                    Button(
                        onClick = { vm.performDemoLogin(username) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("login_submit_button")
                    ) {
                        Icon(Icons.Filled.Login, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.LO) "ດຳເນີນຕໍ່ໄປຢືນຢັນ MFA" else "Sign In & Proceed to MFA")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(text = "RBAC + MFA Mandatory", toneColor = EmeraldOperational)
                        StatusBadge(text = "Rate Limit: 10/min", toneColor = SovereignGold)
                    }
                }
            }
        }
    }
}

// 2. MFA Verification Wireframe
@Composable
fun MfaWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    var totpCode by remember { mutableStateOf("482910") }
    val lang = state.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            Card(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SovereignGold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "MFA Shield",
                            tint = SovereignGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = if (lang == AppLanguage.LO) "ຢືນຢັນຕົວຕົນ 2 ຂັ້ນຕອນ (MFA)" else "Multi-Factor Verification (TOTP)",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ປ້ອນລະຫັດ 6 ໂຕເລກຈາກແອັບ Authenticator ເພື່ອເຂົ້າເຖິງສິດທິ ${state.currentRole.title.lo}"
                        else
                            "Enter the 6-digit authenticator code to establish your ${state.currentRole.defaultScope.code}-scoped JWT session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = totpCode,
                        onValueChange = { if (it.length <= 6) totpCode = it },
                        label = { Text("6-Digit TOTP Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mfa_code_input")
                    )
                    Button(
                        onClick = { vm.performMfaVerify(totpCode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("mfa_verify_button")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.LO) "ຢືນຢັນລະຫັດ MFA" else "Verify & Issue Session")
                    }
                    TextButton(
                        onClick = { vm.navigateTo(WireframeRoute.LOGIN) },
                        modifier = Modifier.testTag("mfa_back_login_button")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ກັບຄືນໜ້າເຂົ້າສູ່ລະບົບ" else "Back to Login")
                    }
                }
            }
        }
    }
}

// 3. Master Dashboard Wireframe (Module 01)
@Composable
fun MasterDashboardScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val pendingApprovals = state.approvals.count { it.status == "Pending" }
    val totalAllocated = state.budgetLines.sumOf { it.allocatedMlak }
    val totalRemaining = state.budgetLines.sumOf { it.remainingMlak }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Executive Hero Banner with Generated Architectural Visual
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_lhse_hero_1796545731517),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    SovereignNavyDeep.copy(alpha = 0.94f),
                                    SovereignNavy.copy(alpha = 0.72f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(text = "ONE PLATFORM • 19 MODULES", toneColor = SovereignGoldBright)
                        StatusBadge(text = "5 DEPTS", toneColor = EmeraldOperational)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ລັດວິສາຫະກິດຖືຮຸ້ນລາວ (LHSE)" else "Lao State Enterprise Holding",
                            style = MaterialTheme.typography.labelLarge,
                            color = SovereignGoldBright
                        )
                        Text(
                            text = "SMART-OFFICE-COMPLEX",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (lang == AppLanguage.LO)
                                "ແດຊບອດລວມສູນ • ຖານຂໍ້ມູນ PostgreSQL ດຽວ • 18 ເອກະສານ Phase 0"
                            else
                                "Central Digital Workplace • Single PostgreSQL Source of Truth",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Quick Action Bar to Jump into Phase 0 Blueprint Deliverables or Key Workflows
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { vm.setWorkspaceMode(WorkspaceMode.BLUEPRINT) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_blueprint_hub_button")
                ) {
                    Icon(Icons.Filled.Architecture, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ແຜນແມ່ບົດ A–R" else "Phase 0 Blueprint (A–R)")
                }
                OutlinedButton(
                    onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_approvals_quick_button")
                ) {
                    Icon(Icons.Filled.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ ($pendingApprovals)" else "Approvals ($pendingApprovals)")
                }
            }
        }

        // 2x3 Executive KPI Grid covering HR, Finance, Procurement, Fleet, E-Office, Meetings
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ງົບຄົງເຫຼືອ (DEMO)" else "Budget Remaining (DEMO)",
                        value = "${"%.0f".format(totalRemaining)}M LAK",
                        delta = "of ${"%.0f".format(totalAllocated)}M",
                        icon = Icons.Filled.AccountBalanceWallet,
                        accentColor = SovereignNavy,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.BUDGET) }
                    )
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ" else "Pending Approvals",
                        value = "$pendingApprovals",
                        delta = "Seq + Parallel",
                        icon = Icons.Filled.FactCheck,
                        accentColor = SovereignGold,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ພະນັກງານ (ຕົວຢ່າງ)" else "HR Directory (DEMO)",
                        value = "${state.employees.size} sample",
                        delta = "Excel Ready",
                        icon = Icons.Filled.Badge,
                        accentColor = EmeraldOperational,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.EMPLOYEE_LIST) }
                    )
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ເອກະສານ E-Office" else "E-Office Docs",
                        value = "${state.documents.size} active",
                        delta = "PKI + QR",
                        icon = Icons.Filled.Description,
                        accentColor = SapphireInfo,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.EOFFICE_REGISTRY) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ການຈັດຊື້ & ຍານພາຫະນະ" else "Procurement & Fleet",
                        value = "${state.procurements.size} PR • ${state.vehicles.size} Veh",
                        delta = "Locked",
                        icon = Icons.Filled.LocalShipping,
                        accentColor = AmberWarning,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.PROCUREMENT) }
                    )
                    KpiMetricCard(
                        label = if (lang == AppLanguage.LO) "ຫ້ອງປະຊຸມ & AI ແນະນຳ" else "Meetings & AI Quality",
                        value = "${state.meetings.size} Rm • ${state.aiSuggestions.size} AI",
                        delta = "Advisory",
                        icon = Icons.Filled.AutoAwesome,
                        accentColor = EmeraldOperational,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.navigateTo(WireframeRoute.AI_ASSISTANT) }
                    )
                }
            }
        }

        // Enterprise Budget Utilization Chart Card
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
        items(state.approvals.take(2)) { item ->
            ApprovalQuickCard(item = item, lang = lang, vm = vm)
        }
    }
}

// 4. Organization Management (Module 02)
@Composable
fun OrganizationWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ໂຄງສ້າງ 5 ພະແນກຫຼັກ LHSE" else "LHSE 5-Department Structure",
                subtitle = "Central org_departments & org_cost_centers shared by all 19 modules",
                actionLabel = if (lang == AppLanguage.LO) "ກວດສອບນະໂຍບາຍ" else "Policy SOP",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.CONFIRMATION,
                            title = BiText("Organization Charter (DEMO)", "ລະບຽບໂຄງສ້າງອົງກອນ"),
                            message = BiText("All 5 departments enforce strict department_id isolation in backend API queries.", "ທັງ 5 ພະແນກໃຊ້ການແຍກສິດຂໍ້ມູນຕາມ department_id ຢູ່ Backend."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "org_policy_button"
            )
        }
        items(DemoRepository.departments) { dept ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${dept.code} • ${dept.costCenter}", toneColor = SovereignNavy)
                        StatusBadge(text = "Budget: ${"%.0f".format(dept.budgetAllocatedMlak)}M LAK", toneColor = SovereignGold)
                    }
                    Text(
                        text = if (lang == AppLanguage.LO) dept.nameLo else dept.nameEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Head: ${dept.headName} • Demo Sample Staff: ${dept.demoStaffCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 5. Employee List + Official Excel Import (Module 03)
@Composable
fun EmployeeListWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var query by remember { mutableStateOf("") }
    val filtered = remember(state.employees, query) {
        state.employees.filter {
            query.isBlank() || it.fullNameEn.contains(query, true) || it.empCode.contains(query, true) || it.departmentCode.contains(query, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = SapphireInfoContainer.copy(alpha = 0.45f))
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = SapphireInfo)
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ໝາຍເຫດສຳຄັນ: ຈຳນວນພະນັກງານທາງການ (103 ຫຼື ~96 ຄົນ) ຍັງບໍ່ທັນຢືນຢັນ. ລະບົບຮອງຮັບການນຳເຂົ້າໄຟລ໌ Excel ທາງການ."
                        else
                            "Discovery Rule: Official headcount (earlier noted as 103 or ~96) is NOT hardcoded. Use the Verified Official Excel Import pipeline below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ບັນຊີພະນັກງານ (DEMO)" else "Employee Directory (DEMO)",
                subtitle = "Central hr_employees table shared across all 19 modules",
                actionLabel = if (lang == AppLanguage.LO) "ນຳເຂົ້າ Excel" else "Import Excel",
                onActionClick = { vm.triggerExcelImportWizard() },
                actionTag = "employee_excel_import_button"
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, LHSE code, or department...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("employee_search_input")
            )
        }
        items(filtered) { emp ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.openEmployeeProfile(emp.id) }
                    .testTag("employee_card_${emp.id}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emp.fullNameEn.take(2).uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.LO) emp.fullNameLo else emp.fullNameEn,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${emp.empCode} • ${emp.position}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            StatusBadge(text = emp.departmentCode, toneColor = SovereignNavy)
                            StatusBadge(text = emp.zkDevicePin, toneColor = SovereignGold)
                        }
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Open Profile")
                }
            }
        }
    }
}

// 6. Employee Profile Wireframe (Module 03)
@Composable
fun EmployeeProfileWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val emp = state.employees.firstOrNull { it.id == state.selectedEmployeeId } ?: state.employees.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier.size(60.dp).clip(CircleShape).background(SovereignNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emp.fullNameEn.take(2).uppercase(), style = MaterialTheme.typography.titleLarge, color = SovereignGoldBright)
                        }
                        Column {
                            Text(emp.fullNameEn, style = MaterialTheme.typography.titleLarge)
                            Text(emp.fullNameLo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusBadge(text = "${emp.status} • ${emp.departmentCode}", toneColor = EmeraldOperational)
                        }
                    }
                    HorizontalDivider()
                    ProfileMetaRow("Employee Code", emp.empCode)
                    ProfileMetaRow("Position", emp.position)
                    ProfileMetaRow("Corporate Email", emp.email)
                    ProfileMetaRow("Phone", emp.phone)
                    ProfileMetaRow("ZKTeco Biometric Mapping", "${emp.zkDevicePin} (Adapter Linked)")
                    ProfileMetaRow("Hire Date", emp.hireDate)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        OutlinedButton(
                            onClick = { vm.navigateTo(WireframeRoute.EMPLOYEE_LIST) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_back_list_button")
                        ) { Text(if (lang == AppLanguage.LO) "ກັບຄືນບັນຊີ" else "Back to List") }
                        Button(
                            onClick = { vm.triggerDeleteGuardDemo(emp.empCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_soft_delete_button")
                        ) { Text(if (lang == AppLanguage.LO) "ປິດໃຊ້ງານ" else "Deactivate") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetaRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

// 7. Attendance Monitoring + GPS 50m Simulator + ZKTeco K50 Adapter (Module 04)
@Composable
fun AttendanceWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var sliderMeters by remember { mutableFloatStateOf(18f) }
    val distance = vm.calculateDistanceFromOfficeMeters(state.simulatedGpsLat, state.simulatedGpsLng)
    val withinRadius = distance <= DemoRepository.GPS_PERMITTED_RADIUS_METERS

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Interactive GPS Geofence Simulator (Exact Confirmed LHSE Coordinates & 50m Radius)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (withinRadius) EmeraldOperational.copy(alpha = 0.5f) else CrimsonAlert.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ກວດສອບພິກັດ GPS (ລັດສະໝີ 50m)" else "GPS Geofence Check-In Simulator",
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusBadge(
                            text = if (withinRadius) "INSIDE 50m" else "OUTSIDE (>50m)",
                            toneColor = if (withinRadius) EmeraldOperational else CrimsonAlert
                        )
                    }
                    Text(
                        text = "LHSE HQ: ${DemoRepository.OFFICE_LATITUDE}, ${DemoRepository.OFFICE_LONGITUDE} • Shift: ${DemoRepository.WORK_HOURS_LABEL} (Break ${DemoRepository.BREAK_HOURS_LABEL})",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Simulated Distance: ${((distance * 10).roundToInt() / 10.0)} meters (Permitted: <= 50.0m)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (withinRadius) EmeraldOperational else CrimsonAlert
                    )
                    Slider(
                        value = sliderMeters,
                        onValueChange = {
                            sliderMeters = it
                            vm.updateSimulatedGpsOffset(it.toDouble())
                        },
                        valueRange = 5f..120f,
                        modifier = Modifier.testTag("gps_distance_slider")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.triggerGpsCheckIn() },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("gps_checkin_button")
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ເຊັກອິນ GPS" else "GPS Check-In")
                        }
                        OutlinedButton(
                            onClick = { vm.triggerZktecoSyncDemo() },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("zkteco_sync_button")
                        ) {
                            Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ZKTeco K50")
                        }
                    }
                    Text(
                        text = "Adapter: ${state.zktecoAdapterMode} — Port/firmware/protocol remain configurable pending on-site audit.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ບັນທຶກການເຂົ້າ-ອອກວຽກປະຈຳວັນ" else "Daily Attendance Logs (DEMO)",
                subtitle = "Unified stream from ZKTeco K50 Adapter + GPS Mobile/Web"
            )
        }
        items(state.attendanceRecords) { rec ->
            val tone = when (rec.status) {
                "On Time" -> EmeraldOperational
                "Overtime" -> SapphireInfo
                else -> AmberWarning
            }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.empName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${rec.source} • In ${rec.checkIn} / Out ${rec.checkOut}" +
                                (rec.distanceMeters?.let { " • ${it}m" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(text = rec.status, toneColor = tone)
                }
            }
        }
    }
}

// 8. Leave & HR Requests Wireframe (Module 05)
@Composable
fun LeaveHrWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("Annual Balance", "12.0 d", "of 15d", Icons.Filled.BeachAccess, EmeraldOperational, Modifier.weight(1f))
                KpiMetricCard("Sick Leave", "28.0 d", "of 30d", Icons.Filled.MedicalServices, SapphireInfo, Modifier.weight(1f))
            }
        }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ຄຳຮ້ອງລາພັກ ແລະ ລ່ວງເວລາ" else "Leave & Overtime Requests",
                subtitle = "Routed via Central Workflow Engine",
                actionLabel = if (lang == AppLanguage.LO) "ສ້າງຄຳຮ້ອງ" else "New Request",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.CONFIRMATION,
                            title = BiText("Submit Leave Request (DEMO)", "ສົ່ງຄຳຮ້ອງລາພັກ (DEMO)"),
                            message = BiText("Route 2-day Annual Leave request through Dept Head -> HR Officer sequential approval?", "ສົ່ງຄຳຮ້ອງລາພັກ 2 ວັນ ຜ່ານຫົວໜ້າພະແນກ ແລະ HR?"),
                            confirmLabel = BiText("Submit", "ສົ່ງຄຳຮ້ອງ"),
                            onConfirm = {
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.SUCCESS,
                                        title = BiText("Leave Request Routed", "ສົ່ງຄຳຮ້ອງສຳເລັດ"),
                                        message = BiText("Workflow instance created and Dept Head notified.", "ສ້າງ Workflow ແລະ ແຈ້ງເຕືອນຫົວໜ້າພະແນກແລ້ວ."),
                                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                                        cancelLabel = null
                                    )
                                )
                            }
                        )
                    )
                },
                actionTag = "leave_new_request_button"
            )
        }
        items(state.leaveRequests) { lv ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(lv.empName, style = MaterialTheme.typography.titleSmall)
                        StatusBadge(
                            text = lv.status,
                            toneColor = if (lv.status == "Approved") EmeraldOperational else AmberWarning
                        )
                    }
                    Text("${lv.leaveType} • ${lv.dateRange} (${lv.days}d)", style = MaterialTheme.typography.bodySmall)
                    Text(lv.approverStep, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun ApprovalQuickCard(
    item: DemoApprovalItem,
    lang: AppLanguage,
    vm: SmartOfficeViewModel
) {
    val statusTone = when (item.status) {
        "Approved" -> EmeraldOperational
        "Rejected" -> CrimsonAlert
        "Returned" -> AmberWarning
        else -> SovereignGold
    }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = item.refCode, toneColor = SovereignNavy)
                    StatusBadge(text = item.routingMode, toneColor = SapphireInfo)
                }
                StatusBadge(text = item.status, toneColor = statusTone)
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${item.moduleName} • ${item.requester} (${item.departmentCode})" +
                    (item.amountLabel?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Current: ${item.currentStep}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (item.status == "Pending") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.APPROVAL) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("approve_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approve") }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.RETURN_CORRECTION) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("return_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ສົ່ງແກ້ໄຂ" else "Return") }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.REJECTION) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reject_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ປະຕິເສດ" else "Reject") }
                }
            }
        }
    }
}
