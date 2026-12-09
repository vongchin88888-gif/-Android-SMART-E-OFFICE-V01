package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class BudgetTab(val label: BiText) {
    ALLOCATION(BiText("Allocation", "ຈັດສັນງົບ")),
    RESERVATIONS(BiText("Reserve", "ຈອງງົບປະມານ")),
    UTILIZATION(BiText("Utilization", "ຕິດຕາມການໃຊ້"))
}

/**
 * Module 09 — Budget Management Screen (Wireframe #14).
 * Enterprise annual budget allocation across 5 LHSE departments, transaction-safe
 * atomic department budget reservation (with overspend lock), reservation ledger
 * (commit actual / release lock), inter-department budget transfer, and utilization tracking.
 */
@Composable
fun BudgetWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(BudgetTab.ALLOCATION) }
    var deptFilter by remember { mutableStateOf("All") }
    var showTransferForm by remember { mutableStateOf(false) }

    val totalApproved = remember(state.budgetLines) { state.budgetLines.sumOf { it.approvedMlak } }
    val totalAllocated = remember(state.budgetLines) { state.budgetLines.sumOf { it.allocatedMlak } }
    val totalReserved = remember(state.budgetLines) { state.budgetLines.sumOf { it.reservedMlak } }
    val totalActual = remember(state.budgetLines) { state.budgetLines.sumOf { it.actualMlak } }
    val totalRemaining = remember(state.budgetLines) { state.budgetLines.sumOf { it.remainingMlak } }
    val overallUtilPct = if (totalAllocated > 0.0) {
        ((totalActual + totalReserved) / totalAllocated).toFloat().coerceIn(0f, 1f)
    } else 0f

    val filteredLines = remember(state.budgetLines, deptFilter) {
        state.budgetLines.filter { deptFilter == "All" || it.departmentCode == deptFilter }
    }
    val activeLocksCount = remember(state.budgetReservations) {
        state.budgetReservations.count { it.status == "Reserved (Locked)" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Sovereign Navy Enterprise Annual Budget Header
        item {
            AnnualBudgetVaultCard(
                lang = lang,
                approvedMlak = totalApproved,
                allocatedMlak = totalAllocated,
                reservedMlak = totalReserved,
                actualMlak = totalActual,
                remainingMlak = totalRemaining,
                utilizationPct = overallUtilPct,
                activeLocks = activeLocksCount,
                onToggleTransfer = {
                    activeTab = BudgetTab.ALLOCATION
                    showTransferForm = !showTransferForm
                },
                onExportPdf = {
                    vm.triggerReportExport("FY2026 LHSE Enterprise Budget Utilization Report (DEMO)", "PDF")
                }
            )
        }

        // 3-Tab Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BudgetTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(idx, BudgetTab.entries.size),
                        modifier = Modifier.testTag("budget_tab_${tab.name.lowercase()}")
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
            BudgetTab.ALLOCATION -> {
                item {
                    AnimatedVisibility(visible = showTransferForm) {
                        BudgetTransferFormCard(
                            lang = lang,
                            lines = state.budgetLines,
                            onCancel = { showTransferForm = false },
                            onSubmit = { fromLine, toLine, amount, reason ->
                                vm.requestBudgetTransfer(fromLine, toLine, amount, reason)
                                showTransferForm = false
                            }
                        )
                    }
                }

                // Department Filter Chips
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT").forEach { code ->
                            FilterChip(
                                selected = deptFilter == code,
                                onClick = { deptFilter = code },
                                label = { Text(code) },
                                modifier = Modifier.testTag("budget_dept_filter_$code")
                            )
                        }
                    }
                }

                items(filteredLines, key = { it.id }) { line ->
                    DepartmentBudgetAllocationCard(
                        line = line,
                        lang = lang,
                        onQuickReserve = { vm.triggerBudgetReservation(line, 120.0, "Operational Allocation Reserve") },
                        onTestOverspend = { vm.triggerBudgetReservation(line, 5000.0, "Overspend Guard Test") }
                    )
                }
            }

            BudgetTab.RESERVATIONS -> {
                item {
                    AtomicReservationFormCard(
                        lang = lang,
                        lines = state.budgetLines,
                        onReserve = { line, amount, purpose ->
                            vm.triggerBudgetReservation(line, amount, purpose)
                        }
                    )
                }
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ບັນຊີລາຍການຈອງງົບປະມານ ($activeLocksCount ລັອກ)" else "Reservation Locks Ledger ($activeLocksCount Locked)",
                        subtitle = if (lang == AppLanguage.LO)
                            "ປ່ຽນເປັນລາຍຈ່າຍຈິງ ຫຼື ປ່ອຍງົບຄືນດ້ວຍ Audit Trail"
                        else
                            "Convert locked reservations to Actual Expenditure or release back to Remaining"
                    )
                }
                items(state.budgetReservations, key = { it.id }) { res ->
                    BudgetReservationLedgerCard(
                        res = res,
                        lang = lang,
                        onCommitActual = { vm.convertReservationToActual(res) },
                        onReleaseLock = { vm.releaseBudgetReservation(res) }
                    )
                }
            }

            BudgetTab.UTILIZATION -> {
                item {
                    EnterpriseBurnGaugeCard(
                        lang = lang,
                        allocatedMlak = totalAllocated,
                        actualMlak = totalActual,
                        reservedMlak = totalReserved,
                        remainingMlak = totalRemaining
                    )
                }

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
                                text = if (lang == AppLanguage.LO) "ການນຳໃຊ້ງົບປະມານແຍກຕາມ 5 ພະແນກ (DEMO)" else "5-Department Utilization Breakdown (DEMO)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            BudgetUtilizationCanvas(lines = state.budgetLines)
                        }
                    }
                }

                // High-Velocity Threshold Watchlist (>= 75%)
                val highVelocity = state.budgetLines.filter { it.utilizationPct >= 0.75f }
                if (highVelocity.isNotEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = AmberWarning.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = AmberWarning)
                                    Text(
                                        text = if (lang == AppLanguage.LO) "ແຈ້ງເຕືອນອັດຕາການໃຊ້ງົບສູງ (>= 75%)" else "High Utilization Threshold Watch (>= 75%)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberWarning
                                    )
                                }
                                highVelocity.forEach { line ->
                                    Text(
                                        text = "• ${line.departmentCode} (${line.category}): ${(line.utilizationPct * 100).toInt()}% committed (${"%.1f".format(line.remainingMlak)}M LAK remaining)",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { vm.triggerReportExport("FY2026 Budget Variance Summary (DEMO)", "PDF") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("budget_export_variance_pdf")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ລາຍງານ PDF" else "PDF Report")
                        }
                        OutlinedButton(
                            onClick = { vm.triggerReportExport("FY2026 Department Ledger Matrix (DEMO)", "EXCEL") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("budget_export_excel")
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ສົ່ງອອກ Excel" else "Excel Export")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnualBudgetVaultCard(
    lang: AppLanguage,
    approvedMlak: Double,
    allocatedMlak: Double,
    reservedMlak: Double,
    actualMlak: Double,
    remainingMlak: Double,
    utilizationPct: Float,
    activeLocks: Int,
    onToggleTransfer: () -> Unit,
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
                .background(Brush.linearGradient(listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF183D68))))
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
                            text = if (lang == AppLanguage.LO) "ງົບປະມານປະຈຳປີ LHSE • FY2026" else "LHSE Annual Budget • FY2026",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Approved ${"%.0f".format(approvedMlak)}M • Allocated ${"%.0f".format(allocatedMlak)}M LAK • $activeLocks Locks",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright
                        )
                    }
                    StatusBadge(
                        text = "${(utilizationPct * 100).toInt()}% Used",
                        toneColor = if (utilizationPct >= 0.85f) AmberWarning else Color(0xFF34D399)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BudgetHeroTile(
                        label = if (lang == AppLanguage.LO) "ຄົງເຫຼືອ" else "Remaining",
                        value = "${"%.0f".format(remainingMlak)}M",
                        accent = Color(0xFF34D399),
                        modifier = Modifier.weight(1f)
                    )
                    BudgetHeroTile(
                        label = if (lang == AppLanguage.LO) "ຈອງໄວ້" else "Reserved",
                        value = "${"%.0f".format(reservedMlak)}M",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    BudgetHeroTile(
                        label = if (lang == AppLanguage.LO) "ຈ່າຍຈິງ" else "Actual",
                        value = "${"%.0f".format(actualMlak)}M",
                        accent = Color(0xFF93C5FD),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleTransfer,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = SovereignNavyDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("budget_transfer_toggle_button")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ໂອນງົບພະແນກ" else "Transfer")
                    }
                    OutlinedButton(
                        onClick = onExportPdf,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("budget_header_export_button")
                    ) {
                        Icon(Icons.Filled.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ລາຍງານ PDF" else "Summary PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetHeroTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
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
private fun DepartmentBudgetAllocationCard(
    line: DemoBudgetLine,
    lang: AppLanguage,
    onQuickReserve: () -> Unit,
    onTestOverspend: () -> Unit
) {
    val pct = (line.utilizationPct * 100).toInt()
    val healthTone = when {
        pct >= 88 -> CrimsonAlert
        pct >= 75 -> AmberWarning
        else -> EmeraldOperational
    }
    val healthLabel = when {
        pct >= 88 -> if (lang == AppLanguage.LO) "ໃກ້ເຕັມວົງເງິນ" else "Near Limit"
        pct >= 75 -> if (lang == AppLanguage.LO) "ໃຊ້ງົບໄວ" else "Watch ($pct%)"
        else -> if (lang == AppLanguage.LO) "ປົກກະຕິ" else "Healthy ($pct%)"
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("budget_line_card_${line.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = line.departmentCode, toneColor = SovereignNavy)
                    StatusBadge(text = healthLabel, toneColor = healthTone)
                }
                Text(
                    text = "${"%.1f".format(line.remainingMlak)}M rem",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldOperational
                )
            }
            Text(line.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            // Stacked mini progress bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val w = size.width
                val h = size.height
                val r = CornerRadius(h / 2f, h / 2f)
                drawRoundRect(color = trackColor, size = Size(w, h), cornerRadius = r)
                val actualFrac = if (line.allocatedMlak > 0) (line.actualMlak / line.allocatedMlak).toFloat().coerceIn(0f, 1f) else 0f
                val resFrac = if (line.allocatedMlak > 0) ((line.actualMlak + line.reservedMlak) / line.allocatedMlak).toFloat().coerceIn(0f, 1f) else 0f
                drawRoundRect(color = SovereignGold, size = Size(w * resFrac, h), cornerRadius = r)
                drawRoundRect(color = SovereignNavy, size = Size(w * actualFrac, h), cornerRadius = r)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Alloc: ${"%.0f".format(line.allocatedMlak)}M", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                Text("Res: ${"%.0f".format(line.reservedMlak)}M", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = SovereignGold)
                Text("Actual: ${"%.0f".format(line.actualMlak)}M", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = SovereignNavy)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onQuickReserve,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reserve_safe_${line.id}")
                ) { Text(if (lang == AppLanguage.LO) "ຈອງ 120M" else "Reserve 120M") }
                OutlinedButton(
                    onClick = onTestOverspend,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reserve_overspend_${line.id}")
                ) { Text(if (lang == AppLanguage.LO) "ທົດສອບເກີນງົບ" else "Test Overspend") }
            }
        }
    }
}

@Composable
private fun BudgetTransferFormCard(
    lang: AppLanguage,
    lines: List<DemoBudgetLine>,
    onCancel: () -> Unit,
    onSubmit: (DemoBudgetLine, DemoBudgetLine, Double, String) -> Unit
) {
    var fromIndex by remember { mutableIntStateOf(0) }
    var toIndex by remember { mutableIntStateOf(if (lines.size > 3) 3 else 1) }
    var amountText by remember { mutableStateOf("100") }
    var reason by remember { mutableStateOf("") }

    val fromLine = lines.getOrElse(fromIndex) { lines.first() }
    val toLine = lines.getOrElse(toIndex) { lines.last() }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (lang == AppLanguage.LO) "ໂອນງົບປະມານລະຫວ່າງພະແນກ (DEMO)" else "Inter-Department Budget Transfer",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (lang == AppLanguage.LO) "ຈາກພະແນກ (ຄົງເຫຼືອ ${"%.1f".format(fromLine.remainingMlak)}M):" else "From Department (Rem: ${"%.1f".format(fromLine.remainingMlak)}M):",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                lines.forEachIndexed { idx, line ->
                    FilterChip(
                        selected = fromIndex == idx,
                        onClick = { fromIndex = idx },
                        label = { Text(line.departmentCode) },
                        modifier = Modifier.testTag("transfer_from_${line.departmentCode}")
                    )
                }
            }
            Text(
                text = if (lang == AppLanguage.LO) "ໄປພະແນກ:" else "To Department:",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                lines.forEachIndexed { idx, line ->
                    FilterChip(
                        selected = toIndex == idx,
                        onClick = { toIndex = idx },
                        label = { Text(line.departmentCode) },
                        modifier = Modifier.testTag("transfer_to_${line.departmentCode}")
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (M LAK)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("transfer_amount_input")
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Justification") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("transfer_reason_input")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        onSubmit(fromLine, toLine, amt, reason)
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("transfer_submit_button")
                ) { Text(if (lang == AppLanguage.LO) "ຢືນຢັນໂອນງົບ" else "Submit Transfer") }
            }
        }
    }
}

@Composable
private fun AtomicReservationFormCard(
    lang: AppLanguage,
    lines: List<DemoBudgetLine>,
    onReserve: (DemoBudgetLine, Double, String) -> Unit
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    var amountText by remember { mutableStateOf("120") }
    var purpose by remember { mutableStateOf("") }
    val selectedLine = lines.getOrElse(selectedIdx) { lines.first() }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຈອງງົບປະມານພະແນກ (Atomic Lock)" else "Department Budget Reservation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = "SERIALIZABLE", toneColor = SapphireInfo)
            }
            Text(
                text = "Target: ${selectedLine.departmentCode} • Remaining: ${"%.1f".format(selectedLine.remainingMlak)}M LAK",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                color = EmeraldOperational
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                lines.forEachIndexed { idx, line ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(line.departmentCode) },
                        modifier = Modifier.testTag("res_target_${line.departmentCode}")
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("50", "120", "250", "5000").forEach { preset ->
                    AssistChip(
                        onClick = { amountText = preset },
                        label = {
                            Text(
                                text = if (preset == "5000") "5,000M (Overspend)" else "${preset}M",
                                color = if (preset == "5000") CrimsonAlert else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(if (lang == AppLanguage.LO) "ຈຳນວນເງິນຈອງ (ລ້ານກີບ)" else "Reservation Amount (M LAK)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("res_custom_amount_input")
            )
            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text(if (lang == AppLanguage.LO) "ອ້າງອີງ PR ຫຼື ຈຸດປະສົງ" else "Linked PR / Purpose (e.g. PR-2026-0205)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("res_custom_purpose_input")
            )
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    onReserve(selectedLine, amt, purpose)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("res_submit_atomic_button")
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (lang == AppLanguage.LO) "ລັອກງົບປະມານ (SELECT FOR UPDATE)" else "Reserve Atomic Budget Lock")
            }
        }
    }
}

@Composable
private fun BudgetReservationLedgerCard(
    res: DemoBudgetReservation,
    lang: AppLanguage,
    onCommitActual: () -> Unit,
    onReleaseLock: () -> Unit
) {
    val isLocked = res.status == "Reserved (Locked)"
    val statusTone = when (res.status) {
        "Committed Actual" -> EmeraldOperational
        "Released" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> SovereignGold
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("budget_res_card_${res.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = res.refCode, toneColor = SovereignNavy)
                    StatusBadge(text = res.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = res.status, toneColor = statusTone)
            }
            Text(res.purpose, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${res.createdBy} • ${res.createdAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${"%.1f".format(res.amountMlak)}M LAK",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
            if (isLocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onCommitActual,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("res_commit_${res.id}")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ບັນທຶກຈ່າຍຈິງ" else "Post Actual")
                    }
                    OutlinedButton(
                        onClick = onReleaseLock,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("res_release_${res.id}")
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ປ່ອຍງົບຄືນ" else "Release")
                    }
                }
            }
        }
    }
}

@Composable
private fun EnterpriseBurnGaugeCard(
    lang: AppLanguage,
    allocatedMlak: Double,
    actualMlak: Double,
    reservedMlak: Double,
    remainingMlak: Double
) {
    val safeAlloc = allocatedMlak.coerceAtLeast(1.0)
    val actualSweep = ((actualMlak / safeAlloc).toFloat().coerceIn(0f, 1f)) * 270f
    val reservedSweep = ((reservedMlak / safeAlloc).toFloat().coerceIn(0f, 1f)) * 270f
    val totalPct = (((actualMlak + reservedMlak) / safeAlloc) * 100.0).toInt().coerceIn(0, 100)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val pad = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(pad, pad)
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = SovereignGold,
                        startAngle = 135f,
                        sweepAngle = (actualSweep + reservedSweep).coerceAtMost(270f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = SovereignNavy,
                        startAngle = 135f,
                        sweepAngle = actualSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$totalPct%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຜູກພັນແລ້ວ" else "Committed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (lang == AppLanguage.LO) "ອັດຕາການໃຊ້ງົບອົງກອນ" else "Enterprise Burn Rate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                GaugeLegendRow(SovereignNavy, if (lang == AppLanguage.LO) "ລາຍຈ່າຍຈິງ" else "Actual", "${"%.0f".format(actualMlak)}M LAK")
                GaugeLegendRow(SovereignGold, if (lang == AppLanguage.LO) "ຈອງໄວ້" else "Reserved", "${"%.0f".format(reservedMlak)}M LAK")
                GaugeLegendRow(EmeraldOperational, if (lang == AppLanguage.LO) "ຄົງເຫຼືອ" else "Remaining", "${"%.0f".format(remainingMlak)}M LAK")
            }
        }
    }
}

@Composable
private fun GaugeLegendRow(color: Color, label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(amount, style = MaterialTheme.typography.labelMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold)
    }
}
