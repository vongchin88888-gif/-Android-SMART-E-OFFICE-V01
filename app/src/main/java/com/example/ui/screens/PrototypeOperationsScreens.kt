package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

// 9. Payroll Dashboard Wireframe (Module 06 — Strict Confidentiality Gate)
@Composable
fun PayrollWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val role = state.currentRole
    val isDenied = role == RbacRole.SYSTEM_ADMIN
    val isFullAccess = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.HR_OFFICER, RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN, RbacRole.AUDITOR)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = role) }

        if (isDenied) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CrimsonContainer.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, CrimsonAlert)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = "Confidentiality Block", tint = CrimsonAlert, modifier = Modifier.size(36.dp))
                        Text("HTTP 403 • Payroll Confidentiality Policy", style = MaterialTheme.typography.titleLarge, color = CrimsonAlert)
                        Text(
                            text = "Per LHSE RBAC Matrix (Deliverable K), System Administrator is explicitly denied individual salary & payslip records to enforce Separation of Duties. Switch role to Finance Officer, HR Officer, Executive, or Employee (own slip) to test authorized views.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { vm.setRoleSwitcherOpen(true) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("payroll_switch_role_button")
                        ) { Text("Switch Role Context") }
                    }
                }
            }
        } else {
            item {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ບໍລິຫານເງິນເດືອນ (ຄວາມລັບສູງ)" else "Payroll Management (Confidential)",
                    subtitle = if (isFullAccess) "Organization Payroll Batch (DEMO)" else "OWN Scope: Personal Payslip View Only",
                    actionLabel = if (isFullAccess) "Run Batch" else "Download Slip",
                    onActionClick = {
                        vm.triggerReportExport(
                            if (isFullAccess) "FY2026-12 LHSE Payroll Register" else "Personal Payslip 2026-12",
                            "PDF"
                        )
                    },
                    actionTag = "payroll_primary_action"
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = if (isFullAccess) "Est. Monthly Net (DEMO)" else "My Net Salary (DEMO)",
                        value = if (isFullAccess) "1,240M LAK" else "11.4M LAK",
                        delta = "Encrypted",
                        icon = Icons.Filled.Payments,
                        accentColor = EmeraldOperational,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        label = "Attendance Sync",
                        value = "ZKTeco + GPS",
                        delta = "Locked",
                        icon = Icons.Filled.SyncLock,
                        accentColor = SovereignNavy,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Salary Components Breakdown (DEMO)", style = MaterialTheme.typography.titleMedium)
                        Text("• Base Salary Structure: Grade 1–9 Linked to org_positions", style = MaterialTheme.typography.bodySmall)
                        Text("• Allowances: Position, Fuel/Transport, Overtime (from Module 04/05)", style = MaterialTheme.typography.bodySmall)
                        Text("• Deductions: Social Security (LSSO), Personal Income Tax (PIT)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// 10. E-Office Document Registry Wireframe (Module 07)
@Composable
fun EOfficeRegistryWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var dirFilter by remember { mutableStateOf("All") }
    val filtered = remember(state.documents, dirFilter) {
        state.documents.filter { dirFilter == "All" || it.direction == dirFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ທະບຽນເອກະສານ E-Office" else "E-Office Document Registry",
                subtitle = "Incoming / Outgoing / Internal • Auto-Numbering • QR Seal",
                actionLabel = if (lang == AppLanguage.LO) "ລົງທະບຽນໃໝ່" else "Register Doc",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Auto-Number Reserved", "ຈອງເລກທີເອກະສານອັດຕະໂນມັດ"),
                            message = BiText("Reserved sequence LHSE/INT/2026-0221 with version v1.0 and QR verification hash.", "ຈອງເລກທີ LHSE/INT/2026-0221 ພ້ອມລະຫັດ QR ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "eoffice_register_button"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Incoming", "Outgoing", "Internal").forEach { dir ->
                    FilterChip(
                        selected = dirFilter == dir,
                        onClick = { dirFilter = dir },
                        label = { Text(dir) },
                        modifier = Modifier.testTag("doc_filter_${dir.lowercase()}")
                    )
                }
            }
        }
        items(filtered) { doc ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.openDocumentDetail(doc.id) }
                    .testTag("doc_card_${doc.id}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${doc.direction} • ${doc.docNumber}", toneColor = SovereignNavy)
                        StatusBadge(text = doc.version, toneColor = SovereignGold)
                    }
                    Text(doc.title, style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${doc.departmentCode} • ${doc.classification} • ${doc.signatureType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusBadge(
                            text = doc.status,
                            toneColor = if (doc.status.contains("Signed")) EmeraldOperational else AmberWarning
                        )
                    }
                }
            }
        }
    }
}

// 11. Document Detail & Electronic / PKI Digital Signature Wireframe (Module 07)
@Composable
fun DocumentSignatureWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val doc = state.documents.firstOrNull { it.id == state.selectedDocumentId } ?: state.documents.first()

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
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = doc.docNumber, toneColor = SovereignNavy)
                        StatusBadge(text = doc.status, toneColor = if (doc.status.contains("Signed")) EmeraldOperational else SovereignGold)
                    }
                    Text(doc.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Direction: ${doc.direction} • Dept: ${doc.departmentCode} • Classification: ${doc.classification} • Version: ${doc.version}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // QR Verification & Digital Seal Block
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = "QR Seal", modifier = Modifier.size(48.dp), tint = SovereignNavy)
                            Column {
                                Text("Official LHSE Digital Seal & QR Verification", style = MaterialTheme.typography.titleSmall)
                                Text("Token: ${doc.qrHash}", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                                Text("Signature Mode: ${doc.signatureType}", style = MaterialTheme.typography.labelSmall, color = EmeraldOperational)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.signDocument(doc, "Electronic") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sign_electronic_button")
                        ) { Text("Electronic Sign") }
                        Button(
                            onClick = { vm.signDocument(doc, "Digital PKI") },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sign_pki_button")
                        ) { Text("PKI Digital Sign") }
                    }
                }
            }
        }
    }
}

// 12. Visual Workflow Designer Wireframe (Module 08)
@Composable
fun WorkflowDesignerWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var parallelRule by remember { mutableStateOf("ALL") }
    var approverResolver by remember { mutableStateOf("By Position + Department") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ອອກແບບຂັ້ນຕອນ Workflow ລວມສູນ" else "Central Visual Workflow Designer",
                subtitle = "Configurable Approval Matrix • Zero Hard-Coded Authorities",
                actionLabel = "Publish v3",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.CONFIRMATION,
                            title = BiText("Publish Workflow Version v3", "ເຜີຍແຜ່ Workflow ເວີຊັ່ນ v3"),
                            message = BiText(
                                "Publish new workflow version (Parallel Rule: $parallelRule, Resolver: $approverResolver)? In-flight instances stay pinned to v2.",
                                "ຢືນຢັນເຜີຍແຜ່ Workflow v3? ລາຍການທີ່ກຳລັງດຳເນີນການຢູ່ຈະຍັງໃຊ້ v2."
                            ),
                            confirmLabel = BiText("Publish Version", "ເຜີຍແຜ່"),
                            onConfirm = {
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.SUCCESS,
                                        title = BiText("Workflow v3 Active", "ເປີດໃຊ້ Workflow v3 ແລ້ວ"),
                                        message = BiText("Versioned workflow template saved and logged to Audit Trail.", "ບັນທຶກ Template Workflow ໃໝ່ແລ້ວ."),
                                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                                        cancelLabel = null
                                    )
                                )
                            }
                        )
                    )
                },
                actionTag = "workflow_publish_button"
            )
        }

        // Visual Node Pipeline Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WorkflowStepNode("STEP 1 • SEQUENTIAL", "Requester's Department Head", "Auto-resolved by department_id • Return / Reject Enabled", SovereignNavy)
                    WorkflowStepNode("STEP 2 • PARALLEL ($parallelRule)", "Finance Budget Officer + Legal/Compliance", "Parallel rule configurable: ALL must approve OR ANY first approver advances", SovereignGold)
                    WorkflowStepNode("STEP 3 • FINAL SIGNATURE", "Managing Director (Executive)", "Requires MFA + PKI Digital Signature & QR Seal", EmeraldOperational)

                    HorizontalDivider()
                    Text("Configure Parallel Branch Rule:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL", "ANY").forEach { mode ->
                            FilterChip(
                                selected = parallelRule == mode,
                                onClick = { parallelRule = mode },
                                label = { Text("Parallel: $mode") },
                                modifier = Modifier.testTag("wf_parallel_$mode")
                            )
                        }
                    }
                    Text("Approver Resolution Strategy:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("By Role", "By Position + Department", "Specific User").forEach { r ->
                            FilterChip(
                                selected = approverResolver == r,
                                onClick = { approverResolver = r },
                                label = { Text(r, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkflowStepNode(badge: String, title: String, desc: String, accent: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StatusBadge(text = badge, toneColor = accent)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 13. Approval Inbox Wireframe (Module 08)
@Composable
fun ApprovalInboxWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ກ່ອງລໍຖ້າການອະນຸມັດລວມສູນ" else "Central Approval Inbox",
                subtitle = "Approve, Return for Correction, or Reject with SweetAlert2 audit trail"
            )
        }
        items(state.approvals) { item ->
            ApprovalQuickCard(item = item, lang = lang, vm = vm)
        }
    }
}

// 14. Budget Dashboard Wireframe (Module 09 — Transaction-Safe Budget Control)
@Composable
fun BudgetWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຄຸ້ມຄອງງົບປະມານລວມສູນ (DEMO)" else "Central Budget Control (DEMO)",
                subtitle = "Annual -> Allocation -> Atomic Reservation -> Actual -> Remaining"
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BudgetUtilizationCanvas(lines = state.budgetLines)
                }
            }
        }
        items(state.budgetLines) { line ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = line.departmentCode, toneColor = SovereignNavy)
                        Text(
                            text = "Remaining: ${"%.1f".format(line.remainingMlak)}M LAK",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldOperational,
                            fontFamily = MonoFontFamily
                        )
                    }
                    Text(line.category, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Alloc: ${"%.0f".format(line.allocatedMlak)}M • Reserved: ${"%.0f".format(line.reservedMlak)}M • Actual: ${"%.0f".format(line.actualMlak)}M",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.triggerBudgetReservation(line, 120.0) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reserve_safe_${line.id}")
                        ) { Text("Reserve 120M") }
                        OutlinedButton(
                            onClick = { vm.triggerBudgetReservation(line, 5000.0) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reserve_overspend_${line.id}")
                        ) { Text("Test Overspend") }
                    }
                }
            }
        }
    }
}

// 15. Procurement Management Wireframe (Module 10)
@Composable
fun ProcurementWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຈັດຊື້-ຈັດຈ້າງ & ປຽບທຽບລາຄາ" else "Procurement & RFQ Pipeline",
                subtitle = "Plan -> PR -> Budget Lock -> RFQ -> Comparison -> PO -> Goods Receipt",
                actionLabel = "Compare RFQ",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.CONFIRMATION,
                            title = BiText("3-Supplier Quotation Comparison", "ປຽບທຽບໃບສະເໜີລາຄາ 3 ຜູ້ສະໜອງ"),
                            message = BiText("LaoTech Enterprise (420M LAK, Score 94/100) ranked #1 over Vientiane IT (445M) & Mekong Sys (438M). Confirm supplier selection?", "LaoTech Enterprise ໄດ້ຄະແນນສູງສຸດ 94/100. ຢືນຢັນເລືອກຜູ້ສະໜອງ?"),
                            confirmLabel = BiText("Select & Route PO", "ເລືອກ ແລະ ສ້າງ PO"),
                            onConfirm = {
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.SUCCESS,
                                        title = BiText("PO Draft Routed", "ສ້າງ PO ແລະ ສົ່ງອະນຸມັດແລ້ວ"),
                                        message = BiText("Linked to existing budget reservation lock (zero duplicate reservation).", "ເຊື່ອມຕໍ່ກັບງົບປະມານທີ່ຈອງໄວ້ແລ້ວ."),
                                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                                        cancelLabel = null
                                    )
                                )
                            }
                        )
                    )
                },
                actionTag = "procurement_rfq_button"
            )
        }
        items(state.procurements) { pr ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${pr.prNumber} • ${pr.departmentCode}", toneColor = SovereignNavy)
                        StatusBadge(text = pr.stage, toneColor = SapphireInfo)
                    }
                    Text(pr.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Est: ${"%.1f".format(pr.estimatedMlak)}M LAK • Supplier: ${pr.supplierSelected}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusBadge(
                        text = if (pr.budgetReserved) "Budget Reservation Locked" else "Pending Budget Check",
                        toneColor = if (pr.budgetReserved) EmeraldOperational else AmberWarning
                    )
                }
            }
        }
    }
}

// 16. Fleet & Vehicle Dashboard Wireframe (Module 11)
@Composable
fun FleetWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຄຸ້ມຄອງຍານພາຫະນະ ແລະ ຄົນຂັບ" else "Fleet & Vehicle Dashboard",
                subtitle = "Bookings, Driver Assignment, Mileage, Fuel & Insurance",
                actionLabel = "Book Vehicle",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Vehicle Booking Submitted", "ສົ່ງຄຳຮ້ອງຈອງລົດສຳເລັດ"),
                            message = BiText("Requested Toyota HiAce (ກຂ 9104 DEMO) for Ministry of Finance mission. Routed to Fleet Officer.", "ສົ່ງຄຳຮ້ອງຈອງລົດ ກຂ 9104 ໄປຫາພະນັກງານຍານພາຫະນະແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "fleet_book_button"
            )
        }
        items(state.vehicles) { v ->
            val tone = when (v.status) {
                "Available" -> EmeraldOperational
                "On Trip" -> SapphireInfo
                else -> AmberWarning
            }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${v.plate} • ${v.model}", style = MaterialTheme.typography.titleMedium)
                        StatusBadge(text = v.status, toneColor = tone)
                    }
                    Text("Driver: ${v.driver} • Odometer: ${v.mileageKm} km • Insurance Exp: ${v.insuranceExpiry}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
