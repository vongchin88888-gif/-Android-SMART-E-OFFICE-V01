package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

private enum class LeaveHrTab(val label: BiText) {
    BALANCES(BiText("Balances", "ຍອດຄົງເຫຼືອ")),
    LEAVE_FORM(BiText("Leave Form", "ຂໍລາພັກ")),
    OVERTIME(BiText("Overtime", "ລ່ວງເວລາ")),
    PERFORMANCE(BiText("KPI Score", "ປະເມີນ KPI"))
}

/**
 * Module 05 — Leave & HR Management Screen.
 * Unifies Leave Entitlement Balance Tracker, Leave Request Submission Form,
 * Overtime Claim Submission (aligned to 08:00–16:00 shift), and Weighted KPI
 * Performance Evaluation Scoring with RBAC & Central Workflow integration.
 */
@Composable
fun LeaveHrWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(LeaveHrTab.BALANCES) }
    var preselectedLeaveType by remember { mutableStateOf("ANNUAL") }

    val totalRemaining = state.leaveBalances.sumOf { it.remainingDays }
    val pendingOtHours = state.overtimeRequests.filter { it.status == "Pending" }.sumOf { it.hours }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Top Summary KPI Strip
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "ວັນລາພັກຄົງເຫຼືອລວມ" else "Total Leave Remaining",
                    value = "${"%.1f".format(totalRemaining)} d",
                    delta = "${state.leaveBalances.size} Types",
                    icon = Icons.Filled.BeachAccess,
                    accentColor = EmeraldOperational,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = LeaveHrTab.BALANCES }
                )
                KpiMetricCard(
                    label = if (lang == AppLanguage.LO) "OT ລໍຖ້າ & ປະເມີນ KPI" else "Pending OT • KPIs",
                    value = "${"%.1f".format(pendingOtHours)}h • ${state.performanceEvals.size}",
                    delta = "08:00–16:00",
                    icon = Icons.Filled.TrendingUp,
                    accentColor = SovereignGold,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = LeaveHrTab.PERFORMANCE }
                )
            }
        }

        // 4-Tab Segmented Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                LeaveHrTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(idx, LeaveHrTab.entries.size),
                        modifier = Modifier.testTag("leave_hr_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (activeTab) {
            LeaveHrTab.BALANCES -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຕິດຕາມສິດ ແລະ ຍອດລາພັກ (FY2026)" else "Entitlement Balance Tracker (FY2026)",
                        subtitle = if (lang == AppLanguage.LO) "ສະແດງວັນທີ່ໃຊ້ແລ້ວ, ລໍຖ້າອະນຸມັດ ແລະ ຄົງເຫຼືອ"
                        else "Tracks Entitled, Used, Pending Workflow & Remaining Days",
                        actionLabel = if (lang == AppLanguage.LO) "ຂໍລາພັກ" else "Apply Leave",
                        onActionClick = { activeTab = LeaveHrTab.LEAVE_FORM },
                        actionTag = "balance_apply_leave_button"
                    )
                }
                items(state.leaveBalances, key = { it.code }) { bal ->
                    LeaveBalanceTrackerCard(
                        balance = bal,
                        lang = lang,
                        onQuickApply = {
                            preselectedLeaveType = bal.code
                            activeTab = LeaveHrTab.LEAVE_FORM
                        }
                    )
                }
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ປະຫວັດຄຳຮ້ອງລາພັກ" else "Leave Request History",
                        subtitle = "Connected to Central Workflow Engine (Module 08)"
                    )
                }
                items(state.leaveRequests, key = { it.id }) { lv ->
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

            LeaveHrTab.LEAVE_FORM -> {
                item {
                    LeaveRequestFormCard(
                        state = state,
                        initialLeaveCode = preselectedLeaveType,
                        vm = vm
                    )
                }
            }

            LeaveHrTab.OVERTIME -> {
                item {
                    OvertimeSubmissionCard(state = state, vm = vm)
                }
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລາຍການຄຳຮ້ອງ OT" else "Overtime Request Log (DEMO)",
                        subtitle = "Approved OT hours automatically feed Module 06 Payroll"
                    )
                }
                items(state.overtimeRequests, key = { it.id }) { ot ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(text = ot.refCode, toneColor = SovereignNavy)
                                    StatusBadge(text = ot.rateLabel, toneColor = SovereignGold)
                                }
                                StatusBadge(
                                    text = ot.status,
                                    toneColor = if (ot.status == "Approved") EmeraldOperational else AmberWarning
                                )
                            }
                            Text("${ot.empName} • ${ot.workDate} (${ot.timeRange} • ${ot.hours}h)", style = MaterialTheme.typography.titleSmall)
                            Text(ot.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ot.approverStep, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            LeaveHrTab.PERFORMANCE -> {
                item {
                    PerformanceEvaluationScoringCard(state = state, vm = vm)
                }
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ບັນທຶກຜົນການປະເມີນ KPI" else "Performance Evaluation Records",
                        subtitle = "Weighted Formula: KPI 50% + Competency 30% + Attendance 20%"
                    )
                }
                items(state.performanceEvals, key = { it.id }) { ev ->
                    val gradeColor = when {
                        ev.finalScore >= 90.0 -> EmeraldOperational
                        ev.finalScore >= 80.0 -> SapphireInfo
                        ev.finalScore >= 70.0 -> SovereignGold
                        else -> AmberWarning
                    }
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ev.empName} (${ev.departmentCode})", style = MaterialTheme.typography.titleSmall)
                                    Text("${ev.empCode} • ${ev.period} • ${ev.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${ev.finalScore} / 100",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = gradeColor
                                    )
                                    StatusBadge(text = ev.ratingBand, toneColor = gradeColor)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(text = "KPI: ${ev.kpiScore}", toneColor = SovereignNavy)
                                StatusBadge(text = "Comp: ${ev.competencyScore}", toneColor = SapphireInfo)
                                StatusBadge(text = "Att: ${ev.attendanceScore}", toneColor = EmeraldOperational)
                            }
                            Text(ev.reviewerNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaveBalanceTrackerCard(
    balance: DemoLeaveBalance,
    lang: AppLanguage,
    onQuickApply: () -> Unit
) {
    val usedColor = MaterialTheme.colorScheme.primary
    val pendingColor = SovereignGold
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) balance.nameLo else balance.nameEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Entitled: ${balance.entitledDays}d • Used: ${balance.usedDays}d • Pending: ${balance.pendingDays}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = MonoFontFamily
                    )
                }
                StatusBadge(
                    text = "${"%.1f".format(balance.remainingDays)}d left",
                    toneColor = if (balance.remainingDays > 2.0) EmeraldOperational else AmberWarning
                )
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                val r = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(color = trackColor, size = size, cornerRadius = r)
                drawRoundRect(color = pendingColor, size = Size(size.width * balance.committedFraction, size.height), cornerRadius = r)
                drawRoundRect(color = usedColor, size = Size(size.width * balance.usedFraction, size.height), cornerRadius = r)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ໃຊ້ແລ້ວ / ລໍຖ້າ / ຄົງເຫຼືອ" else "Used (Navy) • Pending (Gold) • Remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onQuickApply,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_apply_${balance.code.lowercase()}")
                ) {
                    Text(if (lang == AppLanguage.LO) "ຂໍລາປະເພດນີ້" else "Request")
                }
            }
        }
    }
}

@Composable
private fun LeaveRequestFormCard(
    state: SmartOfficeUiState,
    initialLeaveCode: String,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var selectedTypeCode by remember(initialLeaveCode) { mutableStateOf(initialLeaveCode) }
    var startDate by remember { mutableStateOf("14 Dec 2026") }
    var endDate by remember { mutableStateOf("15 Dec 2026") }
    var durationDays by remember { mutableDoubleStateOf(2.0) }
    var reason by remember { mutableStateOf("") }

    val selectedBalance = state.leaveBalances.firstOrNull { it.code == selectedTypeCode } ?: state.leaveBalances.first()
    val projectedRemaining = (selectedBalance.remainingDays - durationDays)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = if (lang == AppLanguage.LO) "ແບບຟອມຂໍລາພັກ (Workflow 2 ຂັ້ນຕອນ)" else "Leave Request Form (2-Step Workflow)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (lang == AppLanguage.LO) "ເລືອກປະເພດການລາພັກ:" else "Select Leave Entitlement Type:",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.leaveBalances.forEach { bal ->
                    FilterChip(
                        selected = selectedTypeCode == bal.code,
                        onClick = { selectedTypeCode = bal.code },
                        label = { Text("${if (lang == AppLanguage.LO) bal.nameLo else bal.nameEn} (${bal.remainingDays}d)") },
                        modifier = Modifier.heightIn(min = 40.dp).testTag("leave_type_${bal.code.lowercase()}")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text(if (lang == AppLanguage.LO) "ວັນທີເລີ່ມ" else "Start Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("leave_start_date_input")
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text(if (lang == AppLanguage.LO) "ວັນທີສິ້ນສຸດ" else "End Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("leave_end_date_input")
                )
            }

            // Duration Stepper (0.5 day increments)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈຳນວນວັນລາພັກ" else "Duration (0.5d steps)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = if (projectedRemaining >= 0)
                            "Balance after request: ${"%.1f".format(projectedRemaining)}d"
                        else
                            "Exceeds balance by ${"%.1f".format(-projectedRemaining)}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (projectedRemaining >= 0) EmeraldOperational else CrimsonAlert
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = { if (durationDays > 0.5) durationDays -= 0.5 },
                        modifier = Modifier.size(48.dp).testTag("leave_days_minus")
                    ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease leave days") }
                    Text(
                        text = "${"%.1f".format(durationDays)} d",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalIconButton(
                        onClick = { if (durationDays < 30.0) durationDays += 0.5 },
                        modifier = Modifier.size(48.dp).testTag("leave_days_plus")
                    ) { Icon(Icons.Filled.Add, contentDescription = "Increase leave days") }
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(if (lang == AppLanguage.LO) "ເຫດຜົນການລາພັກ & ຜູ້ຮັບຜິດຊອບວຽກແທນ" else "Reason & Handover Notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("leave_reason_input")
            )

            Button(
                onClick = {
                    vm.submitLeaveRequest(
                        leaveTypeCode = selectedTypeCode,
                        startDate = startDate,
                        endDate = endDate,
                        days = durationDays,
                        reason = reason
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("leave_submit_form_button")
            ) {
                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ສົ່ງຄຳຮ້ອງລາພັກເຂົ້າ Workflow" else "Submit Leave Request to Workflow")
            }
        }
    }
}

@Composable
private fun OvertimeSubmissionCard(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var workDate by remember { mutableStateOf("08 Dec 2026") }
    var timeRange by remember { mutableStateOf("16:30 – 19:30") }
    var rateLabel by remember { mutableStateOf("1.5x Weekday") }
    var hours by remember { mutableFloatStateOf(3.0f) }
    var reason by remember { mutableStateOf("Monthly financial consolidation & E-Office archiving") }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຍື່ນຄຳຮ້ອງເຮັດວຽກລ່ວງເວລາ (OT)" else "Overtime Request Submission",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusBadge(text = "Core: ${DemoRepository.WORK_HOURS_LABEL}", toneColor = SovereignNavy)
            }
            Text(
                text = "OT applies outside core shift (${DemoRepository.WORK_HOURS_LABEL}, Break ${DemoRepository.BREAK_HOURS_LABEL}) and syncs to Module 06 Payroll upon approval.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1.5x Weekday", "2.0x Weekend/Holiday").forEach { rate ->
                    FilterChip(
                        selected = rateLabel == rate,
                        onClick = {
                            rateLabel = rate
                            timeRange = if (rate.startsWith("1.5")) "16:30 – 19:30" else "08:30 – 12:30"
                        },
                        label = { Text(rate) },
                        modifier = Modifier.testTag("ot_rate_${rate.take(3)}")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = workDate,
                    onValueChange = { workDate = it },
                    label = { Text(if (lang == AppLanguage.LO) "ວັນທີ" else "Work Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("ot_date_input")
                )
                OutlinedTextField(
                    value = timeRange,
                    onValueChange = { timeRange = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຊ່ວງເວລາ" else "Time Window") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("ot_time_input")
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (lang == AppLanguage.LO) "ຈຳນວນຊົ່ວໂມງ OT" else "Overtime Hours", style = MaterialTheme.typography.labelLarge)
                    Text("${"%.1f".format(hours)} hrs", style = MaterialTheme.typography.titleSmall, fontFamily = MonoFontFamily, color = SovereignGold)
                }
                Slider(
                    value = hours,
                    onValueChange = { hours = (it * 2).roundToInt() / 2f },
                    valueRange = 1f..8f,
                    steps = 13,
                    modifier = Modifier.testTag("ot_hours_slider")
                )
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(if (lang == AppLanguage.LO) "ລາຍລະອຽດວຽກງານລ່ວງເວລາ" else "Deliverable / Task Justification") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("ot_reason_input")
            )

            Button(
                onClick = {
                    vm.submitOvertimeRequest(
                        workDate = workDate,
                        timeRange = timeRange,
                        hours = hours.toDouble(),
                        rateLabel = rateLabel,
                        reason = reason
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("ot_submit_button")
            ) {
                Icon(Icons.Filled.MoreTime, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ສົ່ງຄຳຮ້ອງ OT ເຂົ້າອະນຸມັດ" else "Submit Overtime Request")
            }
        }
    }
}

@Composable
private fun PerformanceEvaluationScoringCard(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var selectedEmpId by remember { mutableStateOf(state.employees.firstOrNull()?.id ?: "e1") }
    var period by remember { mutableStateOf("2026-Q4") }
    var kpiScore by remember { mutableFloatStateOf(88f) }
    var competencyScore by remember { mutableFloatStateOf(85f) }
    var attendanceScore by remember { mutableFloatStateOf(92f) }
    var reviewerNote by remember { mutableStateOf("Consistent delivery on department objectives and cross-unit governance.") }

    val selectedEmp = state.employees.firstOrNull { it.id == selectedEmpId } ?: state.employees.first()
    val weighted = ((kpiScore * 0.50f) + (competencyScore * 0.30f) + (attendanceScore * 0.20f))
    val rounded = (weighted * 10f).roundToInt() / 10f
    val (gradeText, gradeColor) = when {
        rounded >= 90f -> "A+ Outstanding" to EmeraldOperational
        rounded >= 80f -> "A Exceeds" to SapphireInfo
        rounded >= 70f -> "B+ Meets" to SovereignGold
        rounded >= 60f -> "B Developing" to AmberWarning
        else -> "C Improvement Needed" to CrimsonAlert
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ໃຫ້ຄະແນນປະເມີນຜົນງານ (KPI)" else "Performance Evaluation Scoring",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "RBAC Guarded: Dept Head / HR / Executive",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$rounded",
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = gradeColor
                    )
                    StatusBadge(text = gradeText, toneColor = gradeColor)
                }
            }

            // Employee Selector Strip
            Text(if (lang == AppLanguage.LO) "ເລືອກພະນັກງານ:" else "Select Employee to Evaluate:", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.employees.forEach { emp ->
                    FilterChip(
                        selected = selectedEmpId == emp.id,
                        onClick = { selectedEmpId = emp.id },
                        label = { Text("${emp.fullNameEn.substringBefore(" ")} (${emp.departmentCode})") },
                        modifier = Modifier.testTag("eval_emp_${emp.id}")
                    )
                }
            }

            // Period Selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("2026-Q4", "2026-Annual").forEach { p ->
                    FilterChip(
                        selected = period == p,
                        onClick = { period = p },
                        label = { Text(p) }
                    )
                }
            }

            // 3 Weighted Scoring Sliders
            ScoreSliderRow(
                label = if (lang == AppLanguage.LO) "ຜົນສຳເລັດ KPI (ນ້ຳໜັກ 50%)" else "KPI Goal Delivery (50%)",
                score = kpiScore.roundToInt(),
                accent = SovereignNavy,
                onValueChange = { kpiScore = it },
                tag = "eval_slider_kpi"
            )
            ScoreSliderRow(
                label = if (lang == AppLanguage.LO) "ສະມັດຖະພາບວິຊາຊີບ (ນ້ຳໜັກ 30%)" else "Core Competencies (30%)",
                score = competencyScore.roundToInt(),
                accent = SapphireInfo,
                onValueChange = { competencyScore = it },
                tag = "eval_slider_competency"
            )
            ScoreSliderRow(
                label = if (lang == AppLanguage.LO) "ວິໄນ & ການເຂົ້າວຽກ (ນ້ຳໜັກ 20%)" else "Attendance & Discipline (20%)",
                score = attendanceScore.roundToInt(),
                accent = EmeraldOperational,
                onValueChange = { attendanceScore = it },
                tag = "eval_slider_attendance"
            )

            OutlinedTextField(
                value = reviewerNote,
                onValueChange = { reviewerNote = it },
                label = { Text(if (lang == AppLanguage.LO) "ຄຳເຫັນຜູ້ປະເມີນ" else "Evaluator Remarks") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("eval_note_input")
            )

            Button(
                onClick = {
                    vm.submitPerformanceEvaluation(
                        emp = selectedEmp,
                        period = period,
                        kpiScore = kpiScore.roundToInt(),
                        competencyScore = competencyScore.roundToInt(),
                        attendanceScore = attendanceScore.roundToInt(),
                        note = reviewerNote
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("eval_submit_button")
            ) {
                Icon(Icons.Filled.Grade, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ບັນທຶກຄະແນນປະເມີນ KPI" else "Finalize & Save Evaluation")
            }
        }
    }
}

@Composable
private fun ScoreSliderRow(
    label: String,
    score: Int,
    accent: Color,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("$score / 100", style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, color = accent, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = score.toFloat(),
            onValueChange = onValueChange,
            valueRange = 40f..100f,
            modifier = Modifier.testTag(tag)
        )
    }
}
