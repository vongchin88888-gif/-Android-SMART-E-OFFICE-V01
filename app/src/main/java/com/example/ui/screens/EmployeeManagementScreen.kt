package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

/**
 * Module 03 — HR, Attendance & Personnel Management Hub Screen.
 * Features 4 interactive workspaces:
 *  1. Directory (searchable EN/LO roster, 5-department filters, Excel Import, adaptive tablet List-Detail)
 *  2. Biometric Check-In Log (ZKTeco K50 adapter discovery status + GPS 50m logs + correction workflow)
 *  3. Leave Request Tracking (entitlement balances, quick leave submission, inline Approve/Return/Reject)
 *  4. Staff Shift Schedules (department/shift filters, weekly coverage summary, RBAC shift reassignment)
 */
@Composable
fun EmployeeListWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(HrPersonnelTab.DIRECTORY) }
    var query by remember { mutableStateOf("") }
    var selectedDeptCode by remember { mutableStateOf<String?>(null) }
    var selectedStatus by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != HrPersonnelTab.DIRECTORY) {
        activeTab = HrPersonnelTab.DIRECTORY
    }

    val pendingLeavesCount = remember(state.leaveRequests) {
        state.leaveRequests.count { it.status == "Pending" }
    }

    val deptCountMap = remember(state.employees) {
        state.employees.groupingBy { it.departmentCode }.eachCount()
    }

    val filteredEmployees = remember(state.employees, query, selectedDeptCode, selectedStatus) {
        val trimmed = query.trim()
        state.employees.filter { emp ->
            val matchesDept = selectedDeptCode == null || emp.departmentCode == selectedDeptCode
            val matchesStatus = selectedStatus == "All" || emp.status.equals(selectedStatus, ignoreCase = true)
            val matchesQuery = trimmed.isBlank() ||
                emp.fullNameEn.contains(trimmed, ignoreCase = true) ||
                emp.fullNameLo.contains(trimmed, ignoreCase = true) ||
                emp.empCode.contains(trimmed, ignoreCase = true) ||
                emp.position.contains(trimmed, ignoreCase = true) ||
                emp.email.contains(trimmed, ignoreCase = true) ||
                emp.departmentCode.contains(trimmed, ignoreCase = true) ||
                emp.zkDevicePin.contains(trimmed, ignoreCase = true)
            matchesDept && matchesStatus && matchesQuery
        }
    }

    val activeProfileEmp = remember(state.employees, state.selectedEmployeeId, filteredEmployees) {
        state.employees.firstOrNull { it.id == state.selectedEmployeeId }
            ?: filteredEmployees.firstOrNull()
            ?: state.employees.first()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HrPersonnelTabBar(
            activeTab = activeTab,
            pendingLeavesCount = pendingLeavesCount,
            lang = lang,
            onSelectTab = { activeTab = it }
        )

        when (activeTab) {
            HrPersonnelTab.DIRECTORY -> {
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val isExpanded = maxWidth >= 840.dp

                    if (isExpanded) {
                        // Canonical Adaptive List-Detail Layout for Tablets / Foldables
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            EmployeeDirectoryPane(
                                state = state,
                                vm = vm,
                                query = query,
                                onQueryChange = { query = it },
                                selectedDeptCode = selectedDeptCode,
                                onSelectDept = { selectedDeptCode = it },
                                selectedStatus = selectedStatus,
                                onSelectStatus = { selectedStatus = it },
                                deptCountMap = deptCountMap,
                                filteredEmployees = filteredEmployees,
                                highlightedEmpId = activeProfileEmp.id,
                                onEmployeeClick = { emp -> vm.selectEmployeeOnly(emp.id) },
                                modifier = Modifier.weight(1.1f)
                            )
                            EmployeeProfileDetailPane(
                                emp = activeProfileEmp,
                                state = state,
                                vm = vm,
                                showBackToListButton = false,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    } else {
                        EmployeeDirectoryPane(
                            state = state,
                            vm = vm,
                            query = query,
                            onQueryChange = { query = it },
                            selectedDeptCode = selectedDeptCode,
                            onSelectDept = { selectedDeptCode = it },
                            selectedStatus = selectedStatus,
                            onSelectStatus = { selectedStatus = it },
                            deptCountMap = deptCountMap,
                            filteredEmployees = filteredEmployees,
                            highlightedEmpId = null,
                            onEmployeeClick = { emp -> vm.openEmployeeProfile(emp.id) },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            HrPersonnelTab.BIOMETRIC -> {
                BiometricCheckInLogPane(
                    state = state,
                    vm = vm,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            HrPersonnelTab.LEAVES -> {
                HrLeaveTrackingPane(
                    state = state,
                    vm = vm,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            HrPersonnelTab.SHIFTS -> {
                StaffShiftSchedulesPane(
                    state = state,
                    vm = vm,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Module 03 — Standalone Employee Profile Detail Screen (Phone / Direct Route).
 */
@Composable
fun EmployeeProfileWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val emp = state.employees.firstOrNull { it.id == state.selectedEmployeeId } ?: state.employees.first()
    EmployeeProfileDetailPane(
        emp = emp,
        state = state,
        vm = vm,
        showBackToListButton = true,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    )
}

@Composable
private fun EmployeeDirectoryPane(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedDeptCode: String?,
    onSelectDept: (String?) -> Unit,
    selectedStatus: String,
    onSelectStatus: (String) -> Unit,
    deptCountMap: Map<String, Int>,
    filteredEmployees: List<DemoEmployee>,
    highlightedEmpId: String?,
    onEmployeeClick: (DemoEmployee) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val activeCount = state.employees.count { it.status == "Active" }
    val leaveCount = state.employees.count { it.status == "On Leave" }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        item {
            HrPersonnelCommandHeaderCard(
                state = state,
                onImportExcel = { vm.triggerExcelImportWizard() },
                onSyncK50 = { vm.triggerZktecoSyncDemo() }
            )
        }

        // Headcount Discovery Notice (LHSE confirmed requirement)
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = SapphireInfoContainer.copy(alpha = 0.42f)),
                border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Info, contentDescription = "Headcount Discovery Note", tint = SapphireInfo)
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ໝາຍເຫດ: ຈຳນວນພະນັກງານທາງການ (ເຄີຍລະບຸ 103 ຫຼື ~96 ຄົນ) ຍັງບໍ່ຢືນຢັນ. ລະບົບຮອງຮັບການນຳເຂົ້າໄຟລ໌ Excel ທາງການ."
                        else
                            "Headcount Policy: Official employee count (previously cited as 103 or ~96) is NOT hardcoded. Import the verified official LHSE Excel roster via the button below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Directory Header + Official Excel Import Action
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ບັນຊີພະນັກງານ (Module 03)" else "Employee Directory (Module 03)",
                subtitle = if (lang == AppLanguage.LO)
                    "ສະແດງ ${filteredEmployees.size} ຈາກ ${state.employees.size} ລາຍການຕົວຢ່າງ • 5 ພະແນກ"
                else
                    "Showing ${filteredEmployees.size} of ${state.employees.size} sample records • 5 LHSE Departments",
                actionLabel = if (lang == AppLanguage.LO) "ນຳເຂົ້າ Excel" else "Import Excel",
                onActionClick = { vm.triggerExcelImportWizard() },
                actionTag = "employee_excel_import_button"
            )
        }

        // Compact Summary Metrics
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "ພະນັກງານປົກກະຕິ" else "Active (DEMO)",
                    value = "$activeCount",
                    delta = "${DemoRepository.departments.size} Depts",
                    icon = Icons.Filled.Groups,
                    accentColor = EmeraldOperational,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "ກຳລັງລາພັກ / ລໍຖ້າ" else "On Leave / Staged",
                    value = "$leaveCount / ${state.excelImportCountSimulated}",
                    delta = "ZK Linked",
                    icon = Icons.Filled.Badge,
                    accentColor = SovereignGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search Input with Clear Button
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        if (lang == AppLanguage.LO) "ຄົ້ນຫາຊື່, ລະຫັດ, ຕຳແໜ່ງ, ອີເມວ ຫຼື ZK PIN..."
                        else "Search EN/LO name, code, position, email, or ZK PIN..."
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Employees") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("employee_search_clear")
                        ) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("employee_search_input")
            )
        }

        // 5-Department Filter Chips + Status Filter Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (lang == AppLanguage.LO) "ກັ່ນຕອງຕາມພະແນກ (5 ພະແນກ)" else "Filter by Department (5 LHSE Departments)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedDeptCode == null,
                        onClick = { onSelectDept(null) },
                        label = {
                            Text(
                                if (lang == AppLanguage.LO) "ທັງໝົດ (${state.employees.size})"
                                else "All Depts (${state.employees.size})"
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("emp_dept_filter_all")
                    )
                    DemoRepository.departments.forEach { dept ->
                        val count = deptCountMap[dept.code] ?: 0
                        FilterChip(
                            selected = selectedDeptCode == dept.code,
                            onClick = {
                                onSelectDept(if (selectedDeptCode == dept.code) null else dept.code)
                            },
                            label = { Text("${dept.code} ($count)") },
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("emp_dept_filter_${dept.code.lowercase()}")
                        )
                    }
                }

                // Employment Status Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Active", "On Leave", "Staged Valid").forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { onSelectStatus(status) },
                            label = { Text(status, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("emp_status_filter_${status.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        // Empty State when no employee matches filter/search
        if (filteredEmployees.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonSearch,
                            contentDescription = "No matching employees",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.LO) "ບໍ່ພົບພະນັກງານທີ່ຄົ້ນຫາ" else "No matching employees found",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (lang == AppLanguage.LO) "ລອງລ້າງຄຳຄົ້ນຫາ ຫຼື ເລືອກພະແນກທັງໝົດ"
                            else "Try clearing the search query or resetting the department/status filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                onQueryChange("")
                                onSelectDept(null)
                                onSelectStatus("All")
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("emp_reset_filters_button")
                        ) {
                            Text(if (lang == AppLanguage.LO) "ລ້າງຕົວກັ່ນຕອງ" else "Reset Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredEmployees, key = { it.id }) { emp ->
                val isHighlighted = highlightedEmpId == emp.id
                val statusTone = when (emp.status) {
                    "Active" -> EmeraldOperational
                    "On Leave" -> AmberWarning
                    else -> SapphireInfo
                }
                val deptInfo = DemoRepository.departments.firstOrNull { it.code == emp.departmentCode }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEmployeeClick(emp) }
                        .testTag("employee_card_${emp.id}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isHighlighted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isHighlighted) 1.5.dp else 1.dp,
                        color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SovereignNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emp.fullNameEn.split(" ")
                                    .filter { it.isNotBlank() && !it.endsWith(".") }
                                    .take(2)
                                    .joinToString("") { it.take(1).uppercase() }
                                    .ifBlank { emp.fullNameEn.take(2).uppercase() },
                                style = MaterialTheme.typography.titleSmall,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) emp.fullNameLo else emp.fullNameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(text = emp.status, toneColor = statusTone)
                            }
                            Text(
                                text = "${emp.empCode} • ${emp.position}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = deptInfo?.let { if (lang == AppLanguage.LO) it.nameLo else it.nameEn } ?: emp.departmentCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                StatusBadge(text = emp.departmentCode, toneColor = SovereignNavy)
                                StatusBadge(text = emp.zkDevicePin, toneColor = SovereignGold)
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Open Profile Details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployeeProfileDetailPane(
    emp: DemoEmployee,
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    showBackToListButton: Boolean,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clipboard = LocalClipboardManager.current
    var profileTab by remember(emp.id) { mutableIntStateOf(0) }
    var showReassignDialog by remember(emp.id) { mutableStateOf(false) }

    val deptInfo = remember(emp.departmentCode) {
        DemoRepository.departments.firstOrNull { it.code == emp.departmentCode }
    }
    val statusTone = when (emp.status) {
        "Active" -> EmeraldOperational
        "On Leave" -> AmberWarning
        else -> SapphireInfo
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        if (showBackToListButton) {
            item { DemoDataBanner(lang = lang, role = state.currentRole) }
        }

        // Executive Profile Identity Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SovereignNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emp.fullNameEn.take(2).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGoldBright
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(emp.fullNameEn, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = emp.fullNameLo,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(text = emp.status, toneColor = statusTone)
                                StatusBadge(text = "${emp.departmentCode} • ${deptInfo?.costCenter ?: "CC"}", toneColor = SovereignNavy)
                            }
                        }
                    }

                    // Quick Contact & HR Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(emp.email))
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.SUCCESS,
                                        title = BiText("Email Copied", "ຄັດລອກອີເມວແລ້ວ"),
                                        message = BiText("Copied ${emp.email} to clipboard.", "ຄັດລອກ ${emp.email} ສຳເລັດ."),
                                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                                        cancelLabel = null
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_copy_email_button")
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = "Copy Email", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ອີເມວ" else "Email")
                        }
                        FilledTonalButton(
                            onClick = { showReassignDialog = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_reassign_button")
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Reassign Department", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ຍ້າຍພະແນກ" else "Reassign")
                        }
                    }
                }
            }
        }

        // Profile Detail Section Switcher (Overview / History / Documents)
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = if (lang == AppLanguage.LO) {
                    listOf("ຂໍ້ມູນຫຼັກ", "ປະຫວັດວຽກ", "ເອກະສານ")
                } else {
                    listOf("Overview", "History", "Documents")
                }
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = profileTab == idx,
                        onClick = { profileTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("profile_tab_$idx")
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Tab Content
        when (profileTab) {
            0 -> {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.LO) "ຂໍ້ມູນການຈ້າງງານ & ການເຊື່ອມຕໍ່" else "Employment & System Profile (DEMO)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            EmployeeDetailRow("Employee Code", emp.empCode, isMono = true)
                            EmployeeDetailRow("Department", deptInfo?.let { if (lang == AppLanguage.LO) it.nameLo else it.nameEn } ?: emp.departmentCode)
                            EmployeeDetailRow("Cost Center", deptInfo?.costCenter ?: "CC-0000", isMono = true)
                            EmployeeDetailRow("Position", emp.position)
                            EmployeeDetailRow("Corporate Email", emp.email)
                            EmployeeDetailRow("Phone", emp.phone, isMono = true)
                            EmployeeDetailRow("ZKTeco K50 PIN", "${emp.zkDevicePin} (Adapter Linked)", isMono = true)
                            EmployeeDetailRow("Hire Date", emp.hireDate, isMono = true)
                            EmployeeDetailRow("Shift Schedule", "${DemoRepository.WORK_HOURS_LABEL} (Break ${DemoRepository.BREAK_HOURS_LABEL})")
                        }
                    }
                }
            }
            1 -> {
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
                            Text(
                                text = if (lang == AppLanguage.LO) "ປະຫວັດການປະຕິບັດງານ (DEMO)" else "Employment History Timeline (DEMO)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HistoryTimelineRow("Current", "${emp.position} • ${emp.departmentCode}", "Active assignment synced across Workflow, Payroll & Attendance", EmeraldOperational)
                            HistoryTimelineRow("2025-01", "Annual Performance KPI Verified", "Rated Meets & Exceeds Expectations (Module 05 HR Record)", SovereignGold)
                            HistoryTimelineRow(emp.hireDate, "Onboarded to LHSE Central Registry", "Assigned ${emp.empCode} & biometric mapping ${emp.zkDevicePin}", SovereignNavy)
                        }
                    }
                }
            }
            else -> {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.LO) "ເອກະສານພະນັກງານ (Encrypted S3)" else "Employee Documents (Encrypted S3)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            listOf(
                                Triple("Employment Contract & Appointment Order", "PDF • Confidential • Signed", "HR-DOC-01"),
                                Triple("National ID & Qualification Dossier", "PDF • Restricted PII", "HR-DOC-02"),
                                Triple("FY2026 KPI & Leave Entitlement Statement", "PDF • Verified", "HR-DOC-03")
                            ).forEach { (docTitle, meta, code) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { vm.triggerReportExport("${emp.empCode} - $docTitle", "PDF") }
                                        .testTag("emp_doc_$code")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = SapphireInfo)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(docTitle, style = MaterialTheme.typography.titleSmall)
                                            Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.Filled.Download, contentDescription = "Export Document", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation & Soft-Delete Action Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (showBackToListButton) {
                    OutlinedButton(
                        onClick = { vm.navigateTo(WireframeRoute.EMPLOYEE_LIST) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_back_list_button")
                    ) { Text(if (lang == AppLanguage.LO) "ກັບຄືນບັນຊີ" else "Back to Directory") }
                }
                Button(
                    onClick = { vm.triggerDeleteGuardDemo(emp.empCode) },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_soft_delete_button")
                ) {
                    Icon(Icons.Filled.PersonOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ປິດໃຊ້ງານ (Soft Delete)" else "Deactivate Record")
                }
            }
        }
    }

    if (showReassignDialog) {
        ReassignEmployeeDialog(
            emp = emp,
            lang = lang,
            onDismiss = { showReassignDialog = false },
            onConfirm = { newDept, newPos ->
                showReassignDialog = false
                vm.reassignEmployeeDepartment(emp, newDept, newPos)
            }
        )
    }
}

@Composable
private fun EmployeeDetailRow(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.44f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (isMono) MonoFontFamily else null,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.56f)
        )
    }
}

@Composable
private fun HistoryTimelineRow(date: String, title: String, detail: String, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        StatusBadge(text = date, toneColor = accent)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReassignEmployeeDialog(
    emp: DemoEmployee,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var chosenDept by remember { mutableStateOf(emp.departmentCode) }
    var positionInput by remember { mutableStateOf(emp.position) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (lang == AppLanguage.LO) "ຍ້າຍພະແນກ & ຕຳແໜ່ງ" else "Department & Position Assignment")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${emp.fullNameEn} (${emp.empCode})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (lang == AppLanguage.LO) "ເລືອກພະແນກປາຍທາງ:" else "Select Target Department:",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DemoRepository.departments.forEach { dept ->
                        FilterChip(
                            selected = chosenDept == dept.code,
                            onClick = { chosenDept = dept.code },
                            label = { Text(dept.code) },
                            modifier = Modifier.testTag("reassign_dept_${dept.code.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = positionInput,
                    onValueChange = { positionInput = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຕຳແໜ່ງໃໝ່" else "Job Position Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reassign_position_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(chosenDept, positionInput) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("reassign_confirm_button")
            ) { Text(if (lang == AppLanguage.LO) "ດຳເນີນຕໍ່" else "Continue") }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
        }
    )
}
