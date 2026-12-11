package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
internal fun PayrollConfidentialBlockedCard(
    role: RbacRole,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = CrimsonAlert.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Payroll Confidential",
                tint = CrimsonAlert,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = if (lang == AppLanguage.LO) "HTTP 403 • ຂໍ້ມູນເງິນເດືອນຖືກຈຳກັດສິດ" else "HTTP 403 • Confidential Payroll Restricted",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CrimsonAlert
            )
            Text(
                text = if (lang == AppLanguage.LO)
                    "ບົດບາດ ${role.title.lo} ບໍ່ໄດ້ຮັບອະນຸຍາດເຂົ້າເບິ່ງຂໍ້ມູນເງິນເດືອນ. ກະລຸນາປ່ຽນເປັນ HR Officer, Finance Officer ຫຼື Executive."
                else
                    "Role '${role.title.en}' is blocked by LHSE Payroll Confidentiality Segregation. Switch to HR Officer, Finance Officer, Executive, or Super Admin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun PayrollCalculatorCard(
    structures: List<DemoSalaryStructure>,
    lang: AppLanguage
) {
    var selectedGradeIdx by remember { mutableIntStateOf(0) }
    var overtimeHours by remember { mutableFloatStateOf(8f) }
    var performanceBonusMlak by remember { mutableFloatStateOf(1.5f) }

    val safeStruct = structures.getOrNull(selectedGradeIdx) ?: structures.firstOrNull()
    val baseSalary = safeStruct?.midBaseMlak ?: 14.5
    val posAllowance = (baseSalary * ((safeStruct?.positionAllowancePct ?: 10.0) / 100.0))
    val hourlyRate = baseSalary / 160.0
    val overtimePay = hourlyRate * overtimeHours.toDouble() * 1.5
    val totalAllowances = posAllowance + overtimePay + performanceBonusMlak.toDouble()
    val grossPay = baseSalary + totalAllowances
    // Lao Social Security (LSS) 5.5% capped at 0.25M LAK (demo statutory cap)
    val lssDeduction = min(baseSalary * 0.055, 0.25)
    // Progressive Lao PIT simplified demo calculation
    val pitDeduction = when {
        grossPay <= 1.3 -> 0.0
        grossPay <= 5.0 -> (grossPay - 1.3) * 0.05
        grossPay <= 15.0 -> 0.185 + (grossPay - 5.0) * 0.10
        else -> 1.185 + (grossPay - 15.0) * 0.15
    }
    val totalDeductions = lssDeduction + pitDeduction
    val netPay = (grossPay - totalDeductions).coerceAtLeast(0.0)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_payroll_calculator_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ເຄື່ອງມືຄິດໄລ່ເງິນເດືອນສຸດທິ (LSS 5.5% + ອາກອນ PIT)" else "INTERACTIVE PAYROLL CALCULATOR (LSS + PIT)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈຳລອງການຄິດໄລ່ເງິນເດືອນພະນັກງານ LHSE" else "Real-Time Net Pay Estimator (M LAK)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "Net ${"%.2f".format(netPay)}M", toneColor = EmeraldOperational)
            }

            if (structures.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    structures.forEachIndexed { idx, st ->
                        val active = idx == selectedGradeIdx
                        FilterChip(
                            selected = active,
                            onClick = { selectedGradeIdx = idx },
                            label = {
                                Text(
                                    text = "${st.gradeCode} (${"%.1f".format(st.midBaseMlak)}M)",
                                    fontFamily = MonoFontFamily,
                                    color = if (active) SovereignNavyDeep else Color.White
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SovereignGold,
                                containerColor = Color.White.copy(alpha = 0.1f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hrp_calc_grade_${st.gradeCode.lowercase()}")
                        )
                    }
                }
            }

            // Overtime & Bonus Sliders
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊົ່ວໂມງລ່ວງເວລາ (1.5x OT)" else "Overtime Hours (1.5×)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "${overtimeHours.roundToInt()} hrs (+${"%.2f".format(overtimePay)}M)",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright
                    )
                }
                Slider(
                    value = overtimeHours,
                    onValueChange = { overtimeHours = it },
                    valueRange = 0f..40f,
                    colors = SliderDefaults.colors(
                        thumbColor = SovereignGoldBright,
                        activeTrackColor = SovereignGold
                    ),
                    modifier = Modifier.testTag("hrp_calc_ot_slider")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ເງິນອຸດໜູນ / ໂບນັດ KPI" else "Allowance / KPI Bonus",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "+${"%.2f".format(performanceBonusMlak)}M LAK",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color(0xFF86EFAC)
                    )
                }
                Slider(
                    value = performanceBonusMlak,
                    onValueChange = { performanceBonusMlak = it },
                    valueRange = 0f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF86EFAC),
                        activeTrackColor = EmeraldOperational
                    ),
                    modifier = Modifier.testTag("hrp_calc_bonus_slider")
                )
            }

            // Proportional Breakdown Canvas Bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                val w = size.width
                val h = size.height
                val denom = grossPay.coerceAtLeast(0.1)
                val baseW = w * (baseSalary / denom).toFloat()
                val alwW = w * (totalAllowances / denom).toFloat()
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                drawRoundRect(
                    color = SapphireInfo,
                    topLeft = Offset.Zero,
                    size = Size(baseW, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                drawRoundRect(
                    color = EmeraldOperational,
                    topLeft = Offset(baseW, 0f),
                    size = Size(alwW, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Gross: ${"%.2f".format(grossPay)}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = Color(0xFF93C5FD)
                )
                Text(
                    text = "LSS+PIT: -${"%.2f".format(totalDeductions)}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = Color(0xFFFCA5A5)
                )
                Text(
                    text = "Net: ${"%.2f".format(netPay)}M",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF86EFAC)
                )
            }
        }
    }
}

@Composable
internal fun PayrollCycleControlCard(
    selectedPeriod: String,
    payslips: List<DemoPayslip>,
    cycleStatus: String,
    lang: AppLanguage,
    onSelectPeriod: (String) -> Unit,
    onLockAndRoute: () -> Unit,
    onDisburse: () -> Unit
) {
    val grossSum = payslips.sumOf { it.grossPayMlak }
    val dedSum = payslips.sumOf { it.totalDeductionsMlak }
    val netSum = payslips.sumOf { it.netPayMlak }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄວບຄຸມຮອບຈ່າຍເງິນເດືອນ" else "Monthly Payroll Batch Control",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = cycleStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("2026-12", "2026-11").forEach { p ->
                        FilterChip(
                            selected = selectedPeriod == p,
                            onClick = { onSelectPeriod(p) },
                            label = { Text(p, fontFamily = MonoFontFamily) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hrp_period_$p")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Gross: ${"%.2f".format(grossSum)}M", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                Text("Ded: -${"%.2f".format(dedSum)}M", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = CrimsonAlert)
                Text("Net: ${"%.2f".format(netSum)}M LAK", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = EmeraldOperational)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onLockAndRoute,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_lock_route_batch")
                ) {
                    Icon(Icons.Filled.LockClock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ລັອກ & ອະນຸມັດ" else "Lock & Route", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onDisburse,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_disburse_batch")
                ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ໂອນຈ່າຍ" else "Disburse Paid", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun PayrollRulesToggleCard(
    components: List<DemoPayrollComponent>,
    lang: AppLanguage,
    onToggle: (DemoPayrollComponent) -> Unit
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ກົດລະບຽບເງິນອຸດໜູນ & ຫັກລົບ (${components.count { it.active }}/${components.size})" else "Active Allowance & Deduction Rules (${components.count { it.active }}/${components.size})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            components.take(4).forEach { comp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${comp.code} • ${if (lang == AppLanguage.LO) comp.nameLo else comp.nameEn}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = comp.calculationRule,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = comp.active,
                        onCheckedChange = { onToggle(comp) },
                        modifier = Modifier.testTag("hrp_rule_switch_${comp.id}")
                    )
                }
            }
        }
    }
}

@Composable
internal fun HrPayslipCard(
    slip: DemoPayslip,
    lang: AppLanguage,
    onSendEmail: () -> Unit
) {
    val stColor = when (slip.status) {
        "Paid" -> EmeraldOperational
        "Pending Approval" -> AmberWarning
        else -> SapphireInfo
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_payslip_card_${slip.id}")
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
                    text = "${slip.slipNumber} • ${slip.gradeCode}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = slip.status, toneColor = stColor)
            }
            Text(
                text = if (lang == AppLanguage.LO) slip.empNameLo else slip.empNameEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${slip.position} • ${slip.departmentCode} • ${slip.bankAccountMasked}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Net: ${"%.2f".format(slip.netPayMlak)}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                    Text(
                        text = "Gross ${"%.2f".format(slip.grossPayMlak)}M • Ded -${"%.2f".format(slip.totalDeductionsMlak)}M",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onSendEmail,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_send_slip_${slip.id}")
                ) {
                    Icon(Icons.Filled.MarkEmailRead, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ສົ່ງ PDF" else "Send PDF")
                }
            }
        }
    }
}

@Composable
internal fun AppraisalDistributionCard(
    evals: List<DemoPerformanceEval>,
    lang: AppLanguage,
    isFormOpen: Boolean,
    onToggleForm: () -> Unit
) {
    val avgKpi = if (evals.isEmpty()) 0f else evals.map { it.kpiScore }.average().toFloat()
    val avgComp = if (evals.isEmpty()) 0f else evals.map { it.competencyScore }.average().toFloat()
    val avgAtt = if (evals.isEmpty()) 0f else evals.map { it.attendanceScore }.average().toFloat()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LHSE TALENT & APPRAISAL ANALYTICS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄ່າສະເລ່ຍ 3 ມິຕິການປະເມີນຜົນງານ" else "3-Pillar Appraisal Benchmark",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onToggleForm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hrp_toggle_appraisal_form")
                ) {
                    Icon(
                        imageVector = if (isFormOpen) Icons.Filled.Close else Icons.Filled.AddTask,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ປະເມີນ" else "Evaluate", fontWeight = FontWeight.Bold)
                }
            }

            AppraisalPillarRow(label = "KPI Execution (50%)", score = avgKpi, barColor = SovereignGoldBright)
            AppraisalPillarRow(label = "Core Competency (30%)", score = avgComp, barColor = Color(0xFF93C5FD))
            AppraisalPillarRow(label = "Attendance & Discipline (20%)", score = avgAtt, barColor = Color(0xFF86EFAC))
        }
    }
}

@Composable
private fun AppraisalPillarRow(
    label: String,
    score: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Text("${"%.1f".format(score)}%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = barColor)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            drawRoundRect(
                color = barColor,
                size = Size(w * (score / 100f).coerceIn(0f, 1f), h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
        }
    }
}

@Composable
internal fun NewAppraisalFormCard(
    employees: List<DemoEmployee>,
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (emp: DemoEmployee, period: String, kpi: Int, comp: Int, att: Int, note: String) -> Unit
) {
    var selectedEmpIdx by remember { mutableIntStateOf(0) }
    var period by remember { mutableStateOf("2026-Q4") }
    var kpi by remember { mutableFloatStateOf(88f) }
    var comp by remember { mutableFloatStateOf(85f) }
    var att by remember { mutableFloatStateOf(92f) }
    var note by remember { mutableStateOf("") }

    val targetEmp = employees.getOrNull(selectedEmpIdx) ?: return
    val weighted = (kpi * 0.5f) + (comp * 0.3f) + (att * 0.2f)

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_new_appraisal_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ບັນທຶກການປະເມີນຜົນງານພະນັກງານ" else "Record Performance Appraisal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                employees.take(6).forEachIndexed { idx, emp ->
                    FilterChip(
                        selected = idx == selectedEmpIdx,
                        onClick = { selectedEmpIdx = idx },
                        label = { Text(emp.fullNameEn.substringBefore(" ")) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("2026-Q4", "2026-H2").forEach { p ->
                    FilterChip(
                        selected = period == p,
                        onClick = { period = p },
                        label = { Text(p, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Text(
                text = "Weighted Total: ${"%.1f".format(weighted)} / 100 (KPI ${kpi.roundToInt()} • Comp ${comp.roundToInt()} • Att ${att.roundToInt()})",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = EmeraldOperational
            )
            Slider(value = kpi, onValueChange = { kpi = it }, valueRange = 50f..100f)
            Slider(value = comp, onValueChange = { comp = it }, valueRange = 50f..100f)
            Slider(value = att, onValueChange = { att = it }, valueRange = 50f..100f)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(if (lang == AppLanguage.LO) "ຄຳເຫັນຜູ້ປະເມີນ" else "Reviewer Remark") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hrp_appraisal_note_input")
            )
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
                    onClick = { onSubmit(targetEmp, period, kpi.roundToInt(), comp.roundToInt(), att.roundToInt(), note) },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hrp_submit_appraisal_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກຄະແນນ" else "Save Score", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun PerformanceAppraisalCard(
    eval: DemoPerformanceEval,
    lang: AppLanguage
) {
    val bandColor = when {
        eval.finalScore >= 90.0 -> EmeraldOperational
        eval.finalScore >= 80.0 -> SapphireInfo
        eval.finalScore >= 70.0 -> SovereignGold
        else -> AmberWarning
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hrp_eval_card_${eval.id}")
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
                    text = "${eval.empCode} • ${eval.departmentCode} • ${eval.period}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = "${"%.1f".format(eval.finalScore)} • ${eval.ratingBand}", toneColor = bandColor)
            }
            Text(
                text = eval.empName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniPillarChip(label = "KPI", value = "${eval.kpiScore}", color = SovereignNavy, modifier = Modifier.weight(1f))
                MiniPillarChip(label = "Comp", value = "${eval.competencyScore}", color = SapphireInfo, modifier = Modifier.weight(1f))
                MiniPillarChip(label = "Attend", value = "${eval.attendanceScore}", color = EmeraldOperational, modifier = Modifier.weight(1f))
            }
            Text(
                text = eval.reviewerNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniPillarChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.09f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = color)
    }
}
