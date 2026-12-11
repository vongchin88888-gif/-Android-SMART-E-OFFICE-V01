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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class HrPayrollTab(val label: BiText, val icon: ImageVector) {
    DIRECTORY(BiText("Personnel", "ບັນຊີພະນັກງານ"), Icons.Filled.Badge),
    BIOMETRICS(BiText("Biometrics", "ສະແກນເຂົ້າວຽກ"), Icons.Filled.Fingerprint),
    PAYROLL(BiText("Payroll Calc", "ຄິດໄລ່ເງິນເດືອນ"), Icons.Filled.Payments),
    APPRAISALS(BiText("Appraisals", "ປະເມີນຜົນງານ"), Icons.Filled.WorkspacePremium)
}

private val HR_DEPTS = listOf("All", "EXEC", "FIN-BDG", "HR-ADM", "PRC-FLT", "OPS-IT")
private val BIO_STATUS_FILTERS = listOf("All", "On Time", "Late", "Overtime")
private val ZK_DRIVERS = listOf(
    "ADMS_HTTP_PUSH (Pending Firmware Audit)",
    "TCP_4370_PULL (LAN Polling)",
    "GPS_50M_HYBRID (Mobile Fallback)"
)

/**
 * Module 15 — Human Resources & Payroll Management Screen.
 * Unifies Personnel Directory, Biometric Attendance (ZKTeco K50 / GPS),
 * Interactive Payroll Calculation & Disbursement, and Performance Appraisal Tracking.
 */
@Composable
fun HrPayrollHubWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(HrPayrollTab.DIRECTORY) }
    var dirSearch by remember { mutableStateOf("") }
    var deptFilter by remember { mutableStateOf("All") }
    var showAddEmployeeForm by remember { mutableStateOf(false) }
    var bioStatusFilter by remember { mutableStateOf("All") }
    var selectedPayPeriod by remember { mutableStateOf("2026-12") }
    var showNewAppraisalForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != HrPayrollTab.DIRECTORY) {
        activeTab = HrPayrollTab.DIRECTORY
    }

    val periodPayslips = remember(state.payslips, selectedPayPeriod) {
        state.payslips.filter { it.period == selectedPayPeriod }
    }
    val totalNetMlak = remember(periodPayslips) {
        periodPayslips.sumOf { it.netPayMlak }
    }
    val avgAppraisalScore = remember(state.performanceEvals) {
        if (state.performanceEvals.isEmpty()) 0.0
        else state.performanceEvals.sumOf { it.finalScore } / state.performanceEvals.size
    }
    val canViewPayroll = state.currentRole != RbacRole.SYSTEM_ADMIN

    val filteredEmployees = remember(state.employees, deptFilter, dirSearch) {
        val q = dirSearch.trim()
        state.employees.filter { emp ->
            val deptOk = deptFilter == "All" || emp.departmentCode == deptFilter
            val queryOk = q.isBlank() ||
                emp.fullNameEn.contains(q, true) ||
                emp.fullNameLo.contains(q, true) ||
                emp.empCode.contains(q, true) ||
                emp.position.contains(q, true) ||
                emp.zkDevicePin.contains(q, true)
            deptOk && queryOk
        }
    }

    val filteredAttendance = remember(state.attendanceRecords, bioStatusFilter) {
        state.attendanceRecords.filter { bioStatusFilter == "All" || it.status == bioStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Emerald/Gold HR & Payroll Command Header
        item {
            HrPayrollCommandHeaderCard(
                lang = lang,
                headcount = state.employees.size,
                biometricLogsCount = state.attendanceRecords.size,
                totalNetMlak = if (canViewPayroll) totalNetMlak else null,
                avgKpiScore = avgAppraisalScore,
                cycleStatus = state.payrollCycleStatus,
                onSyncBiometrics = {
                    activeTab = HrPayrollTab.BIOMETRICS
                    vm.triggerZktecoSyncDemo()
                },
                onRunPayroll = {
                    activeTab = HrPayrollTab.PAYROLL
                    vm.runMonthlyPayrollBatch(selectedPayPeriod)
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 15 HR, Biometrics, Payroll & Appraisal Pack", "PDF")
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
                HrPayrollTab.entries.forEach { tab ->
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
                            .testTag("hrp_tab_${tab.name.lowercase()}")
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
            // TAB 1: PERSONNEL DIRECTORY
            // =================================================================
            HrPayrollTab.DIRECTORY -> {
                item {
                    DepartmentHeadcountDistributionCard(employees = state.employees, lang = lang)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                SectionHeaderRow(
                                    title = if (lang == AppLanguage.LO) "ບັນຊີພະນັກງານ LHSE (${filteredEmployees.size})" else "LHSE Personnel Directory (${filteredEmployees.size})",
                                    subtitle = if (lang == AppLanguage.LO) "ຄົ້ນຫາຕາມຊື່, ພະແນກ ຫຼື ລະຫັດ ZKTeco PIN" else "Master staff records linked with ZKTeco biometric PINs"
                                )
                            }
                            FilledTonalButton(
                                onClick = { showAddEmployeeForm = !showAddEmployeeForm },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hrp_toggle_add_emp")
                            ) {
                                Icon(
                                    imageVector = if (showAddEmployeeForm) Icons.Filled.Close else Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (lang == AppLanguage.LO) "ເພີ່ມ" else "Add")
                            }
                        }

                        AnimatedVisibility(visible = showAddEmployeeForm) {
                            RegisterPersonnelFormCard(
                                lang = lang,
                                onCancel = { showAddEmployeeForm = false },
                                onSubmit = { en, lo, dept, pos, email, phone ->
                                    vm.registerPersonnelRecord(en, lo, dept, pos, email, phone)
                                    showAddEmployeeForm = false
                                }
                            )
                        }

                        OutlinedTextField(
                            value = dirSearch,
                            onValueChange = { dirSearch = it },
                            placeholder = {
                                Text(if (lang == AppLanguage.LO) "ຄົ້ນຫາຊື່, ລະຫັດພະນັກງານ, ຕຳແໜ່ງ..." else "Search name, LHSE code, position or ZK PIN...")
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hrp_dir_search_input")
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HR_DEPTS.forEach { d ->
                                FilterChip(
                                    selected = deptFilter == d,
                                    onClick = { deptFilter = d },
                                    label = { Text(if (d == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else d) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hrp_dept_filter_${d.lowercase().replace("-", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredEmployees, key = { it.id }) { emp ->
                    PersonnelDirectoryCard(
                        emp = emp,
                        lang = lang,
                        onOpenProfile = { vm.openEmployeeProfile(emp.id) },
                        onRecordPunch = { vm.recordBiometricPunchDemo(emp) }
                    )
                }
            }

            // =================================================================
            // TAB 2: ATTENDANCE BIOMETRICS (ZKTECO K50 & GPS)
            // =================================================================
            HrPayrollTab.BIOMETRICS -> {
                item {
                    BiometricTerminalHubCard(
                        adapterMode = state.zktecoAdapterMode,
                        lastSyncLabel = state.zktecoLastSyncLabel,
                        syncedCount = state.zktecoSyncedCount,
                        duplicatesSkipped = state.zktecoDuplicatesSkipped,
                        lang = lang,
                        onSelectDriver = { vm.setZktecoAdapterMode(it) },
                        onTriggerSync = { vm.triggerZktecoSyncDemo() }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນທຶກການສະແກນເຂົ້າ-ອອກວຽກ (${filteredAttendance.size})" else "Biometric & GPS Attendance Log (${filteredAttendance.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຂໍ້ມູນດິບບໍ່ສາມາດແກ້ໄຂໂດຍກົງ • ສົ່ງຄຳຮ້ອງປັບປຸງຜ່ານ Workflow" else "Immutable raw punches • Adjustments route to Dept Head › HR"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BIO_STATUS_FILTERS.forEach { st ->
                                FilterChip(
                                    selected = bioStatusFilter == st,
                                    onClick = { bioStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hrp_bio_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredAttendance, key = { it.id }) { rec ->
                    BiometricAttendanceRowCard(
                        rec = rec,
                        lang = lang,
                        onRequestAdjustment = { vm.requestAttendanceAdjustment(rec) }
                    )
                }
            }

            // =================================================================
            // TAB 3: PAYROLL CALCULATION & DISBURSEMENT
            // =================================================================
            HrPayrollTab.PAYROLL -> {
                if (!canViewPayroll) {
                    item {
                        PayrollConfidentialBlockedCard(role = state.currentRole, lang = lang)
                    }
                } else {
                    item {
                        PayrollCalculatorCard(
                            structures = state.salaryStructures,
                            lang = lang
                        )
                    }

                    item {
                        PayrollCycleControlCard(
                            selectedPeriod = selectedPayPeriod,
                            payslips = periodPayslips,
                            cycleStatus = state.payrollCycleStatus,
                            lang = lang,
                            onSelectPeriod = { selectedPayPeriod = it },
                            onLockAndRoute = { vm.runMonthlyPayrollBatch(selectedPayPeriod) },
                            onDisburse = { vm.disbursePayrollCycle(selectedPayPeriod) }
                        )
                    }

                    item {
                        PayrollRulesToggleCard(
                            components = state.payrollComponents,
                            lang = lang,
                            onToggle = { vm.togglePayrollComponentActive(it) }
                        )
                    }

                    item {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ໃບເງິນເດືອນງວດ $selectedPayPeriod (${periodPayslips.size})" else "Payslip Register • $selectedPayPeriod (${periodPayslips.size})",
                            subtitle = if (lang == AppLanguage.LO) "ເຂົ້າລະຫັດ AES-256 ພ້ອມລະຫັດ QR ກວດສອບ" else "AES-256 protected slips with QR verification hashes"
                        )
                    }

                    items(periodPayslips, key = { it.id }) { slip ->
                        HrPayslipCard(
                            slip = slip,
                            lang = lang,
                            onSendEmail = { vm.sendPayslipEmail(slip) }
                        )
                    }
                }
            }

            // =================================================================
            // TAB 4: PERFORMANCE APPRAISAL TRACKING
            // =================================================================
            HrPayrollTab.APPRAISALS -> {
                item {
                    AppraisalDistributionCard(
                        evals = state.performanceEvals,
                        lang = lang,
                        isFormOpen = showNewAppraisalForm,
                        onToggleForm = { showNewAppraisalForm = !showNewAppraisalForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showNewAppraisalForm) {
                        NewAppraisalFormCard(
                            employees = state.employees,
                            lang = lang,
                            onCancel = { showNewAppraisalForm = false },
                            onSubmit = { emp, period, kpi, comp, att, note ->
                                vm.submitPerformanceEvaluation(emp, period, kpi, comp, att, note)
                                showNewAppraisalForm = false
                            }
                        )
                    }
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຜົນການປະເມີນຜົນງານພະນັກງານ (${state.performanceEvals.size})" else "Performance Appraisal Records (${state.performanceEvals.size})",
                        subtitle = if (lang == AppLanguage.LO) "ນ້ຳໜັກຄະແນນ: KPI 50% • ສະມັດຖະພາບ 30% • ການເຂົ້າວຽກ 20%" else "Weighted Scoring: KPI 50% • Competency 30% • Attendance 20%"
                    )
                }

                items(state.performanceEvals, key = { it.id }) { eval ->
                    PerformanceAppraisalCard(eval = eval, lang = lang)
                }
            }
        }
    }
}

@Composable
private fun HrPayrollCommandHeaderCard(
    lang: AppLanguage,
    headcount: Int,
    biometricLogsCount: Int,
    totalNetMlak: Double?,
    avgKpiScore: Double,
    cycleStatus: String,
    onSyncBiometrics: () -> Unit,
    onRunPayroll: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF14423C))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 15 • ບໍລິຫານບຸກຄະລາກອນ & ເງິນເດືອນ" else "MODULE 15 • HR & PAYROLL MANAGEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນ HR, Biometrics & ເງິນເດືອນ LHSE" else "Workforce, Biometrics & Payroll Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = cycleStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = "$headcount Staff",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF86EFAC),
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
                HrKpiTile(
                    label = if (lang == AppLanguage.LO) "ພະນັກງານ" else "Staff",
                    value = "$headcount",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                HrKpiTile(
                    label = "Bio Logs",
                    value = "$biometricLogsCount",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                HrKpiTile(
                    label = "Net (M)",
                    value = totalNetMlak?.let { "${"%.1f".format(it)}" } ?: "LOCKED",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                HrKpiTile(
                    label = "Avg KPI",
                    value = "${"%.1f".format(avgKpiScore)}",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSyncBiometrics,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_header_sync_bio")
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊິງ K50" else "Sync Bio",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onRunPayroll,
                    border = BorderStroke(1.dp, Color(0xFF86EFAC).copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_header_run_payroll")
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ເງິນເດືອນ" else "Payroll")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_export_pdf")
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
private fun HrKpiTile(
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
private fun DepartmentHeadcountDistributionCard(
    employees: List<DemoEmployee>,
    lang: AppLanguage
) {
    val depts = listOf(
        "EXEC" to SovereignNavy,
        "FIN-BDG" to SovereignGold,
        "HR-ADM" to EmeraldOperational,
        "PRC-FLT" to AmberWarning,
        "OPS-IT" to SapphireInfo
    )
    val total = employees.size.coerceAtLeast(1)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ສັດສ່ວນບຸກຄະລາກອນຕາມ 5 ພະແນກ" else "5-Department Workforce Distribution",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = "${employees.size} Active", toneColor = EmeraldOperational)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                var x = 0f
                depts.forEach { (code, color) ->
                    val count = employees.count { it.departmentCode == code }
                    val segW = w * (count.toFloat() / total)
                    if (segW > 0f) {
                        drawRect(
                            color = color,
                            topLeft = Offset(x, 0f),
                            size = Size(segW, h)
                        )
                        x += segW
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                depts.forEach { (code, color) ->
                    val count = employees.count { it.departmentCode == code }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Text(
                            text = "$code: $count",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterPersonnelFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (en: String, lo: String, dept: String, pos: String, email: String, phone: String) -> Unit
) {
    var nameEn by remember { mutableStateOf("") }
    var nameLo by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("OPS-IT") }
    var position by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_register_emp_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ລົງທະບຽນພະນັກງານໃໝ່ & ອອກລະຫັດ ZKTeco PIN" else "Onboard Personnel & Enroll Biometric PIN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = nameEn,
                onValueChange = { nameEn = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ ແລະ ນາມສະກຸນ (EN)" else "Full Name (English)") },
                placeholder = { Text("e.g. Bounsouay Inthavong") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hrp_emp_name_en")
            )
            OutlinedTextField(
                value = nameLo,
                onValueChange = { nameLo = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ ແລະ ນາມສະກຸນ (ລາວ)" else "Full Name (Lao - Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = position,
                onValueChange = { position = it },
                label = { Text(if (lang == AppLanguage.LO) "ຕຳແໜ່ງງານ" else "Job Position") },
                placeholder = { Text("e.g. Senior Payroll & HRIS Specialist") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hrp_emp_position")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HR_DEPTS.drop(1).forEach { d ->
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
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
                    onClick = { onSubmit(nameEn, nameLo, dept, position, email, phone) },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_submit_emp_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Onboard", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PersonnelDirectoryCard(
    emp: DemoEmployee,
    lang: AppLanguage,
    onOpenProfile: () -> Unit,
    onRecordPunch: () -> Unit
) {
    val initials = emp.fullNameEn.split(" ")
        .filter { it.isNotBlank() && !it.endsWith(".") }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
        .ifBlank { "LH" }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_emp_card_${emp.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SovereignNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) emp.fullNameLo else emp.fullNameEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = emp.position,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(
                    text = emp.status,
                    toneColor = if (emp.status == "Active") EmeraldOperational else AmberWarning
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${emp.empCode} • ${emp.departmentCode} • ${emp.zkDevicePin}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavy
                )
                Text(
                    text = emp.phone,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_emp_profile_${emp.id}")
                ) {
                    Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ປະຫວັດ" else "Profile")
                }
                FilledTonalButton(
                    onClick = onRecordPunch,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_emp_punch_${emp.id}")
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ສະແກນເຂົ້າ" else "Bio Punch")
                }
            }
        }
    }
}

@Composable
private fun BiometricTerminalHubCard(
    adapterMode: String,
    lastSyncLabel: String,
    syncedCount: Int,
    duplicatesSkipped: Int,
    lang: AppLanguage,
    onSelectDriver: (String) -> Unit,
    onTriggerSync: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEMO BIOMETRIC FEED • ZKTECO K50 + GPS 50M",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ເຄື່ອງສະແກນລາຍນິ້ວມື & ໃບໜ້າ LHSE" else "Biometric Attendance Gateway",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Last sync: $lastSyncLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
                Button(
                    onClick = onTriggerSync,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_bio_sync_now")
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ຊິງ" else "Sync", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HrKpiTile(label = "Synced", value = "$syncedCount", accent = Color(0xFF86EFAC), modifier = Modifier.weight(1f))
                HrKpiTile(label = "Dupes Skipped", value = "$duplicatesSkipped", accent = Color(0xFFFCD34D), modifier = Modifier.weight(1f))
                HrKpiTile(label = "Geofence", value = "50m HQ", accent = Color(0xFF93C5FD), modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ZK_DRIVERS.forEach { drv ->
                    val active = adapterMode == drv
                    FilterChip(
                        selected = active,
                        onClick = { onSelectDriver(drv) },
                        label = {
                            Text(
                                text = drv.substringBefore(" ("),
                                fontFamily = MonoFontFamily,
                                color = if (active) SovereignNavyDeep else Color.White
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SovereignGold,
                            containerColor = Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BiometricAttendanceRowCard(
    rec: DemoAttendanceRecord,
    lang: AppLanguage,
    onRequestAdjustment: () -> Unit
) {
    val stColor = when (rec.status) {
        "On Time" -> EmeraldOperational
        "Overtime" -> SapphireInfo
        "Late" -> CrimsonAlert
        else -> AmberWarning
    }
    val isZk = rec.source.contains("ZKTeco", true)

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_att_card_${rec.id}")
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
                    text = "${rec.empCode} • ${rec.departmentCode}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = rec.status, toneColor = stColor)
            }
            Text(
                text = rec.empName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IN ${rec.checkIn}  •  OUT ${rec.checkOut}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (rec.distanceMeters != null) "${rec.source} (${rec.distanceMeters.toInt()}m from HQ)" else rec.source,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isZk) EmeraldOperational else SapphireInfo
                    )
                }
                TextButton(
                    onClick = onRequestAdjustment,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_att_adjust_${rec.id}")
                ) {
                    Text(if (lang == AppLanguage.LO) "ຂໍປັບເວລາ" else "Adjust")
                }
            }
        }
    }
}
