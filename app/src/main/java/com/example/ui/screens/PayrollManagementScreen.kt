package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class PayrollTab(val label: BiText) {
    STRUCTURES(BiText("Structures", "ໂຄງສ້າງ")),
    COMPONENTS(BiText("Components", "ອົງປະກອບ")),
    PAYSLIPS(BiText("Payslips", "ໃບເງິນເດືອນ"))
}

/**
 * Module 06 — Payroll Management Screen (Confidential).
 * Covers LHSE Salary Structures (Grade Bands), Allowances & Deductions Components,
 * Monthly Payroll Batch Control, and an interactive Confidential Payslips Viewer
 * with strict RBAC Separation of Duties (System Admin explicitly blocked per Deliverable K).
 */
@Composable
fun PayrollWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val role = state.currentRole
    val isDenied = role == RbacRole.SYSTEM_ADMIN
    val isFullAccess = role in listOf(
        RbacRole.FINANCE_OFFICER,
        RbacRole.HR_OFFICER,
        RbacRole.EXECUTIVE,
        RbacRole.SUPER_ADMIN,
        RbacRole.AUDITOR
    )

    var activeTab by remember { mutableStateOf(PayrollTab.STRUCTURES) }
    var selectedPeriod by remember { mutableStateOf("2026-12") }
    var componentFilter by remember { mutableStateOf("All") }
    var deptFilter by remember { mutableStateOf("All") }
    var showAddComponentForm by remember { mutableStateOf(false) }
    var selectedPayslip by remember { mutableStateOf<DemoPayslip?>(null) }

    // Own-scope employee mapping for non-Finance/HR roles
    val ownEmpId = remember(role) {
        when (role) {
            RbacRole.DEPT_HEAD -> "e2"
            else -> "e6"
        }
    }

    val visiblePeriodSlips = remember(state.payslips, selectedPeriod, isFullAccess, ownEmpId, deptFilter) {
        state.payslips.filter { slip ->
            slip.period == selectedPeriod &&
                (isFullAccess || slip.empId == ownEmpId) &&
                (!isFullAccess || deptFilter == "All" || slip.departmentCode == deptFilter)
        }
    }

    val totalBaseMlak = remember(visiblePeriodSlips) { visiblePeriodSlips.sumOf { it.baseSalaryMlak } }
    val totalAllowMlak = remember(visiblePeriodSlips) { visiblePeriodSlips.sumOf { it.totalAllowancesMlak } }
    val totalDeductMlak = remember(visiblePeriodSlips) { visiblePeriodSlips.sumOf { it.totalDeductionsMlak } }
    val totalNetMlak = remember(visiblePeriodSlips) { visiblePeriodSlips.sumOf { it.netPayMlak } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = role) }

        if (isDenied) {
            item {
                PayrollConfidentialityBlockCard(
                    lang = lang,
                    onSwitchRole = { vm.setRoleSwitcherOpen(true) }
                )
            }
        } else {
            // Sovereign Navy Payroll Vault Summary Header
            item {
                PayrollVaultHeaderCard(
                    lang = lang,
                    isFullAccess = isFullAccess,
                    period = selectedPeriod,
                    cycleStatus = state.payrollCycleStatus,
                    slipCount = visiblePeriodSlips.size,
                    grossMlak = totalBaseMlak + totalAllowMlak,
                    deductionsMlak = totalDeductMlak,
                    netMlak = totalNetMlak,
                    onRunBatch = { vm.runMonthlyPayrollBatch(selectedPeriod) },
                    onExportPdf = {
                        vm.triggerReportExport(
                            if (isFullAccess) "LHSE Payroll Register $selectedPeriod (DEMO)"
                            else "Personal Payslip Statement $selectedPeriod (DEMO)",
                            "PDF"
                        )
                    }
                )
            }

            // 3-Tab Switcher
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    PayrollTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            shape = SegmentedButtonDefaults.itemShape(index, PayrollTab.entries.size),
                            modifier = Modifier.testTag("payroll_tab_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                PayrollTab.STRUCTURES -> {
                    item {
                        PayrollCompositionCard(
                            lang = lang,
                            baseMlak = totalBaseMlak,
                            allowancesMlak = totalAllowMlak,
                            deductionsMlak = totalDeductMlak,
                            netMlak = totalNetMlak,
                            otCount = state.overtimeRequests.size
                        )
                    }
                    item {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ໂຄງສ້າງຂັ້ນເງິນເດືອນ (G3–G9)" else "Salary Structures & Grade Bands",
                            subtitle = if (lang == AppLanguage.LO)
                                "ເຊື່ອມຕໍ່ກັບຕຳແໜ່ງງານ Module 02 • ຈຳນວນພະນັກງານຈິງອີງຕາມ Excel"
                            else
                                "Linked to Module 02 Positions • Headcount imported from official Excel"
                        )
                    }
                    items(state.salaryStructures, key = { it.id }) { structure ->
                        SalaryStructureCard(structure = structure, lang = lang)
                    }
                }

                PayrollTab.COMPONENTS -> {
                    item {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ອົງປະກອບເງິນເດືອນ (ອຸດໜູນ & ຫັກ)" else "Allowances & Deductions Rules",
                            subtitle = "Synced with Module 04 Attendance, Module 05 OT & Lao Statutory Tax",
                            actionLabel = if (showAddComponentForm) {
                                if (lang == AppLanguage.LO) "ປິດຟອມ" else "Close"
                            } else {
                                if (lang == AppLanguage.LO) "+ ເພີ່ມໃໝ່" else "+ Add Rule"
                            },
                            onActionClick = { showAddComponentForm = !showAddComponentForm },
                            actionTag = "payroll_add_component_toggle"
                        )
                    }

                    item {
                        AnimatedVisibility(visible = showAddComponentForm) {
                            AddPayrollComponentForm(
                                lang = lang,
                                onSubmit = { name, category, rule, amount, taxable ->
                                    vm.addPayrollComponent(name, category, rule, amount, taxable)
                                    showAddComponentForm = false
                                }
                            )
                        }
                    }

                    item {
                        val activeAllowances = state.payrollComponents.count {
                            it.active && it.category == PayrollComponentCategory.ALLOWANCE
                        }
                        val activeDeductions = state.payrollComponents.count {
                            it.active && it.category == PayrollComponentCategory.DEDUCTION
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = componentFilter == "All",
                                onClick = { componentFilter = "All" },
                                label = { Text(if (lang == AppLanguage.LO) "ທັງໝົດ (${state.payrollComponents.size})" else "All (${state.payrollComponents.size})") },
                                modifier = Modifier.testTag("payroll_comp_filter_all")
                            )
                            FilterChip(
                                selected = componentFilter == "ALLOWANCE",
                                onClick = { componentFilter = "ALLOWANCE" },
                                label = { Text(if (lang == AppLanguage.LO) "ເງິນອຸດໜູນ ($activeAllowances)" else "Allowances + ($activeAllowances)") },
                                modifier = Modifier.testTag("payroll_comp_filter_allowance")
                            )
                            FilterChip(
                                selected = componentFilter == "DEDUCTION",
                                onClick = { componentFilter = "DEDUCTION" },
                                label = { Text(if (lang == AppLanguage.LO) "ລາຍການຫັກ ($activeDeductions)" else "Deductions - ($activeDeductions)") },
                                modifier = Modifier.testTag("payroll_comp_filter_deduction")
                            )
                        }
                    }

                    val filteredComponents = state.payrollComponents.filter { comp ->
                        when (componentFilter) {
                            "ALLOWANCE" -> comp.category == PayrollComponentCategory.ALLOWANCE
                            "DEDUCTION" -> comp.category == PayrollComponentCategory.DEDUCTION
                            else -> true
                        }
                    }

                    items(filteredComponents, key = { it.id }) { comp ->
                        PayrollComponentCard(
                            component = comp,
                            lang = lang,
                            onToggleActive = { vm.togglePayrollComponentActive(comp) }
                        )
                    }
                }

                PayrollTab.PAYSLIPS -> {
                    item {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ກວດເບິ່ງໃບເງິນເດືອນ (Payslips)" else "Confidential Payslips Viewer",
                            subtitle = if (isFullAccess)
                                "Select period or department • Tap any slip for itemized statement & QR seal"
                            else
                                "OWN Scope Enforced: Only your personal encrypted payslips are visible"
                        )
                    }

                    // Period & Department Filter Strip
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ງວດ:" else "Period:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf("2026-12", "2026-11").forEach { period ->
                                    FilterChip(
                                        selected = selectedPeriod == period,
                                        onClick = { selectedPeriod = period },
                                        label = { Text(period, fontFamily = MonoFontFamily) },
                                        modifier = Modifier.testTag("payroll_period_$period")
                                    )
                                }
                            }
                            if (isFullAccess) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                ) {
                                    listOf("All", "EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT").forEach { code ->
                                        FilterChip(
                                            selected = deptFilter == code,
                                            onClick = { deptFilter = code },
                                            label = { Text(code) },
                                            modifier = Modifier.testTag("payroll_dept_$code")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (visiblePeriodSlips.isEmpty()) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ReceiptLong,
                                        contentDescription = "No Payslips",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.LO)
                                            "ບໍ່ພົບໃບເງິນເດືອນສຳລັບງວດ $selectedPeriod"
                                        else
                                            "No DEMO payslips match $selectedPeriod / $deptFilter",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }
                    } else {
                        items(visiblePeriodSlips, key = { it.id }) { slip ->
                            PayslipListCard(
                                slip = slip,
                                lang = lang,
                                onInspect = { selectedPayslip = slip }
                            )
                        }
                    }
                }
            }
        }
    }

    // Interactive Official Payslip Statement Viewer Dialog
    selectedPayslip?.let { slip ->
        PayslipDetailDialog(
            slip = slip,
            lang = lang,
            onDismiss = { selectedPayslip = null },
            onDownloadPdf = {
                selectedPayslip = null
                vm.triggerReportExport("Confidential Payslip ${slip.slipNumber} (${slip.empCode})", "PDF")
            },
            onEmailSlip = {
                selectedPayslip = null
                vm.sendPayslipEmail(slip)
            }
        )
    }
}

@Composable
private fun PayrollConfidentialityBlockCard(
    lang: AppLanguage,
    onSwitchRole: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = CrimsonContainer.copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, CrimsonAlert)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GppBad,
                    contentDescription = "Payroll Confidentiality Policy",
                    tint = CrimsonAlert,
                    modifier = Modifier.size(36.dp)
                )
                Column {
                    Text(
                        text = if (lang == AppLanguage.LO) "HTTP 403 • ນະໂຍບາຍຄວາມລັບເງິນເດືອນ" else "HTTP 403 • Payroll Confidentiality Gate",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrimsonAlert,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Deliverable K • Separation of Duties Enforced",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonAlert.copy(alpha = 0.85f)
                    )
                }
            }
            Text(
                text = if (lang == AppLanguage.LO)
                    "ຜູ້ດູແລລະບົບ (System Administrator) ຖືກຈຳກັດບໍ່ໃຫ້ເຂົ້າເຖິງໂຄງສ້າງເງິນເດືອນ ແລະ ໃບເງິນເດືອນສ່ວນບຸກຄົນ ເພື່ອຮັກສາຫຼັກການແຍກໜ້າທີ່. ກະລຸນາປ່ຽນບົດບາດເປັນ Finance, HR, Executive ຫຼື Employee."
                else
                    "System Administrator is explicitly denied salary structures and individual payslips to enforce Separation of Duties. Switch to Finance Officer, HR Officer, Executive, or Employee (OWN payslip) to inspect Module 06.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = onSwitchRole,
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("payroll_switch_role_button")
            ) {
                Icon(Icons.Filled.SwitchAccount, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ປ່ຽນບົດບາດຜູ້ໃຊ້" else "Switch Role Context")
            }
        }
    }
}

@Composable
private fun PayrollVaultHeaderCard(
    lang: AppLanguage,
    isFullAccess: Boolean,
    period: String,
    cycleStatus: String,
    slipCount: Int,
    grossMlak: Double,
    deductionsMlak: Double,
    netMlak: Double,
    onRunBatch: () -> Unit,
    onExportPdf: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF173B66))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ບໍລິຫານເງິນເດືອນ LHSE • $period" else "LHSE Payroll Vault • $period",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFullAccess) "$cycleStatus • $slipCount DEMO Slips" else "OWN Scope • Confidential Personal Statement",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright
                        )
                    }
                    StatusBadge(
                        text = if (isFullAccess) "AES-256" else "OWN SCOPE",
                        toneColor = SovereignGoldBright
                    )
                }

                // Net Pay Highlight + Gross/Deductions Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaultMetricTile(
                        label = if (lang == AppLanguage.LO) "ຍອດສຸດທິ (Net)" else "Net Payout",
                        value = "${"%.2f".format(netMlak)}M",
                        accent = Color(0xFF34D399),
                        modifier = Modifier.weight(1f)
                    )
                    VaultMetricTile(
                        label = if (lang == AppLanguage.LO) "ລາຍຮັບລວມ (Gross)" else "Gross Pay",
                        value = "${"%.2f".format(grossMlak)}M",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    VaultMetricTile(
                        label = if (lang == AppLanguage.LO) "ລາຍການຫັກ" else "Deductions",
                        value = "-${"%.2f".format(deductionsMlak)}M",
                        accent = Color(0xFFFCA5A5),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isFullAccess) {
                        Button(
                            onClick = onRunBatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SovereignGold,
                                contentColor = SovereignNavyDeep
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("payroll_run_batch_button")
                        ) {
                            Icon(Icons.Filled.LockClock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (lang == AppLanguage.LO) "ລັອກ & ສົ່ງອະນຸມັດ" else "Lock & Route Batch",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onExportPdf,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("payroll_export_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.LO) "ສົ່ງອອກ PDF" else "Export PDF",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$value LAK",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PayrollCompositionCard(
    lang: AppLanguage,
    baseMlak: Double,
    allowancesMlak: Double,
    deductionsMlak: Double,
    netMlak: Double,
    otCount: Int
) {
    val totalVolume = (baseMlak + allowancesMlak + deductionsMlak).coerceAtLeast(0.01)
    val baseFrac = (baseMlak / totalVolume).toFloat()
    val allowFrac = (allowancesMlak / totalVolume).toFloat()
    val deductFrac = (deductionsMlak / totalVolume).toFloat()

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ສັດສ່ວນອົງປະກອບເງິນເດືອນ (DEMO)" else "Compensation Mix Breakdown (DEMO)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = "OT Linked: $otCount", toneColor = SapphireInfo)
            }

            // Stacked horizontal bar Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
            ) {
                val w = size.width
                val h = size.height
                val baseW = w * baseFrac
                val allowW = w * allowFrac
                val deductW = w * deductFrac
                drawRoundRect(color = SovereignNavy, topLeft = Offset.Zero, size = Size(baseW, h), cornerRadius = CornerRadius(4f, 4f))
                drawRect(color = EmeraldOperational, topLeft = Offset(baseW, 0f), size = Size(allowW, h))
                drawRect(color = CrimsonAlert, topLeft = Offset(baseW + allowW, 0f), size = Size(deductW, h))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MixLegendItem(color = SovereignNavy, label = "Base ${"%.1f".format(baseMlak)}M")
                MixLegendItem(color = EmeraldOperational, label = "+Allow ${"%.1f".format(allowancesMlak)}M")
                MixLegendItem(color = CrimsonAlert, label = "-Deduct ${"%.1f".format(deductionsMlak)}M")
            }
            Text(
                text = if (lang == AppLanguage.LO)
                    "ຍອດໂອນສຸດທິ: ${"%.2f".format(netMlak)}M LAK • ຊິງຂໍ້ມູນການມາວຽກ ZKTeco/GPS ແລ້ວ"
                else
                    "Net Disbursement: ${"%.2f".format(netMlak)}M LAK • Synced with Module 04 ZKTeco/GPS & Module 05 OT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MixLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SalaryStructureCard(
    structure: DemoSalaryStructure,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("salary_structure_${structure.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = structure.gradeCode, toneColor = SovereignNavy)
                StatusBadge(
                    text = "Pos. Allow +${structure.positionAllowancePct.toInt()}%",
                    toneColor = SovereignGold
                )
            }
            Text(
                text = if (lang == AppLanguage.LO) structure.bandTitleLo else structure.bandTitleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = structure.linkedPositions,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Min / Mid / Max Range Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SalaryRangePoint("Min", "${"%.1f".format(structure.minBaseMlak)}M", MaterialTheme.colorScheme.onSurfaceVariant)
                    SalaryRangePoint("Midpoint", "${"%.1f".format(structure.midBaseMlak)}M", EmeraldOperational)
                    SalaryRangePoint("Max", "${"%.1f".format(structure.maxBaseMlak)}M", SovereignNavy)
                }
            }
        }
    }
}

@Composable
private fun SalaryRangePoint(label: String, value: String, tone: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, color = tone, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PayrollComponentCard(
    component: DemoPayrollComponent,
    lang: AppLanguage,
    onToggleActive: () -> Unit
) {
    val isAllowance = component.category == PayrollComponentCategory.ALLOWANCE
    val tone = if (isAllowance) EmeraldOperational else CrimsonAlert

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (component.active) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            1.dp,
            if (component.active) tone.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.testTag("payroll_comp_${component.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = if (isAllowance) "+ ${component.code}" else "- ${component.code}",
                        toneColor = tone
                    )
                    StatusBadge(
                        text = if (component.taxable) "Taxable" else "Tax-Exempt",
                        toneColor = if (component.taxable) AmberWarning else SapphireInfo
                    )
                }
                Switch(
                    checked = component.active,
                    onCheckedChange = { onToggleActive() },
                    modifier = Modifier.testTag("payroll_comp_switch_${component.code.lowercase()}")
                )
            }
            Text(
                text = if (lang == AppLanguage.LO) component.nameLo else component.nameEn,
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
                        text = component.calculationRule,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = component.sourceModule,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = if (component.defaultAmountMlak > 0.0) {
                        val sign = if (isAllowance) "+" else "-"
                        "$sign${"%.2f".format(component.defaultAmountMlak)}M"
                    } else "Auto",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = tone
                )
            }
        }
    }
}

@Composable
private fun AddPayrollComponentForm(
    lang: AppLanguage,
    onSubmit: (String, PayrollComponentCategory, String, Double, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PayrollComponentCategory.ALLOWANCE) }
    var rule by remember { mutableStateOf("Fixed Monthly Policy") }
    var amountText by remember { mutableStateOf("0.50") }
    var taxable by remember { mutableStateOf(true) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ເພີ່ມອົງປະກອບເງິນເດືອນໃໝ່ (DEMO)" else "Create Custom Payroll Component (DEMO)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = category == PayrollComponentCategory.ALLOWANCE,
                    onClick = { category = PayrollComponentCategory.ALLOWANCE },
                    label = { Text(if (lang == AppLanguage.LO) "ເງິນອຸດໜູນ (+)" else "Allowance (+)") },
                    modifier = Modifier.testTag("payroll_new_type_allowance")
                )
                FilterChip(
                    selected = category == PayrollComponentCategory.DEDUCTION,
                    onClick = { category = PayrollComponentCategory.DEDUCTION },
                    label = { Text(if (lang == AppLanguage.LO) "ລາຍການຫັກ (-)" else "Deduction (-)") },
                    modifier = Modifier.testTag("payroll_new_type_deduction")
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ອົງປະກອບ" else "Component Name (e.g. Digital IT Allowance)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payroll_new_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Default (M LAK)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("payroll_new_amount_input")
                )
                OutlinedTextField(
                    value = rule,
                    onValueChange = { rule = it },
                    label = { Text("Formula / Rule") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = taxable, onCheckedChange = { taxable = it })
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄິດໄລ່ອາກອນລາຍໄດ້ (PIT)" else "Subject to Lao PIT",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = {
                        val parsed = amountText.toDoubleOrNull() ?: 0.0
                        onSubmit(name, category, rule, parsed, taxable)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("payroll_new_submit_button")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Save Rule")
                }
            }
        }
    }
}

@Composable
private fun PayslipListCard(
    slip: DemoPayslip,
    lang: AppLanguage,
    onInspect: () -> Unit
) {
    val statusColor = when (slip.status) {
        "Paid" -> EmeraldOperational
        "Pending Approval" -> SovereignGold
        else -> SapphireInfo
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("payslip_card_${slip.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = slip.slipNumber, toneColor = SovereignNavy)
                    StatusBadge(text = slip.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = slip.status, toneColor = statusColor)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) slip.empNameLo else slip.empNameEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${slip.position} • ${slip.gradeCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ເງິນສຸດທິ" else "Net Pay",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${"%.2f".format(slip.netPayMlak)}M LAK",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Base ${"%.1f".format(slip.baseSalaryMlak)}M  •  +${"%.2f".format(slip.totalAllowancesMlak)}M  •  -${"%.2f".format(slip.totalDeductionsMlak)}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (lang == AppLanguage.LO) "ເປີດເບິ່ງ ›" else "Inspect ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PayslipDetailDialog(
    slip: DemoPayslip,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onDownloadPdf: () -> Unit,
    onEmailSlip: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
                .testTag("payslip_detail_dialog"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SovereignNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LHSE CONFIDENTIAL PAYSLIP",
                                style = MaterialTheme.typography.labelMedium,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(text = "DEMO DATA", toneColor = SovereignGoldBright)
                        }
                        Text(
                            text = if (lang == AppLanguage.LO) slip.empNameLo else slip.empNameEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${slip.empCode} • ${slip.position} • ${slip.gradeCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Period: ${slip.period} • Slip: ${slip.slipNumber} • ${slip.bankAccountMasked} • ${slip.costCenter}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                // Earnings Breakdown
                Text(
                    text = if (lang == AppLanguage.LO) "ລາຍຮັບ (Earnings & Allowances)" else "Earnings & Allowances (+)",
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldOperational,
                    fontWeight = FontWeight.Bold
                )
                PayslipLineRow(
                    label = if (lang == AppLanguage.LO) "ເງິນເດືອນພື້ນຖານ (Base Salary)" else "Base Salary (${slip.gradeCode})",
                    note = "Monthly Structure",
                    amount = "+${"%.2f".format(slip.baseSalaryMlak)}M LAK",
                    amountColor = MaterialTheme.colorScheme.onSurface
                )
                slip.allowances.forEach { item ->
                    PayslipLineRow(
                        label = if (lang == AppLanguage.LO) item.labelLo else item.labelEn,
                        note = item.note,
                        amount = "+${"%.2f".format(item.amountMlak)}M LAK",
                        amountColor = EmeraldOperational
                    )
                }
                PayslipSummaryRow(
                    label = if (lang == AppLanguage.LO) "ລວມລາຍຮັບ (Gross Pay)" else "Total Gross Earnings",
                    amount = "${"%.2f".format(slip.grossPayMlak)}M LAK",
                    tone = SovereignNavy
                )

                HorizontalDivider()

                // Deductions Breakdown
                Text(
                    text = if (lang == AppLanguage.LO) "ລາຍການຫັກ (Statutory & Policy Deductions)" else "Statutory & Policy Deductions (-)",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrimsonAlert,
                    fontWeight = FontWeight.Bold
                )
                slip.deductions.forEach { item ->
                    PayslipLineRow(
                        label = if (lang == AppLanguage.LO) item.labelLo else item.labelEn,
                        note = item.note,
                        amount = "-${"%.2f".format(item.amountMlak)}M LAK",
                        amountColor = CrimsonAlert
                    )
                }
                PayslipSummaryRow(
                    label = if (lang == AppLanguage.LO) "ລວມລາຍການຫັກ (Total Deductions)" else "Total Deductions",
                    amount = "-${"%.2f".format(slip.totalDeductionsMlak)}M LAK",
                    tone = CrimsonAlert
                )

                // Net Pay Highlight + QR Seal
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldOperational.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (lang == AppLanguage.LO) "ເງິນເດືອນສຸດທິທີ່ໄດ້ຮັບ" else "NET TAKE-HOME PAY",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldOperational,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "QR: ${slip.qrVerificationHash}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${"%.2f".format(slip.netPayMlak)}M LAK",
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOperational
                        )
                    }
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownloadPdf,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("payslip_dialog_download_pdf")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ດາວໂຫຼດ PDF" else "PDF Slip")
                    }
                    OutlinedButton(
                        onClick = onEmailSlip,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("payslip_dialog_email_slip")
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ສົ່ງອີເມວ" else "Email")
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                        .testTag("payslip_dialog_close")
                ) {
                    Text(if (lang == AppLanguage.LO) "ປິດໜ້າຕ່າງ" else "Close Statement")
                }
            }
        }
    }
}

@Composable
private fun PayslipLineRow(
    label: String,
    note: String,
    amount: String,
    amountColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            if (note.isNotBlank()) {
                Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            text = amount,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            color = amountColor
        )
    }
}

@Composable
private fun PayslipSummaryRow(
    label: String,
    amount: String,
    tone: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(amount, style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = tone)
    }
}
