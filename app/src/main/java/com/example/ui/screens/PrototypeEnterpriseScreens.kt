package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

// 17. Meeting Room & Resource Calendar Wireframe (Module 12)
@Composable
fun MeetingRoomsWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຈອງຫ້ອງປະຊຸມ ແລະ ອຸປະກອນ" else "Meeting Room Calendar",
                subtitle = "PostgreSQL GIST Overlap Lock • QR Check-In • Catering",
                actionLabel = "Book Room",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Room Reservation Checked", "ກວດສອບຕາຕະລາງຫ້ອງສຳເລັດ"),
                            message = BiText("Zero overlap conflict confirmed by DB GIST constraint. QR Check-In token generated.", "ຫ້ອງວ່າງພ້ອມສ້າງລະຫັດ QR Check-In ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "meeting_book_button"
            )
        }
        items(state.meetings) { m ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = m.timeSlot, toneColor = SovereignNavy)
                        StatusBadge(text = m.status, toneColor = if (m.qrCheckedIn) EmeraldOperational else SovereignGold)
                    }
                    Text(m.title, style = MaterialTheme.typography.titleMedium)
                    Text("${m.roomName} • Host: ${m.organizer} • ${m.attendees} attendees", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!m.qrCheckedIn) {
                        FilledTonalButton(
                            onClick = { vm.triggerQrMeetingCheckIn(m) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("meeting_qr_${m.id}")
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simulate QR Check-In")
                        }
                    }
                }
            }
        }
    }
}

// 18. Asset Registry Wireframe (Module 13)
@Composable
fun AssetRegistryWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ທະບຽນຊັບສິນ ແລະ ຄ່າຫຼຸ້ຍຫ້ຽນ" else "Asset Registry & Depreciation",
                subtitle = "Linked to Procurement Goods Receipt & Dept Custody"
            )
        }
        items(state.assets) { asset ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = asset.assetTag, toneColor = SovereignNavy)
                        StatusBadge(text = asset.status, toneColor = EmeraldOperational)
                    }
                    Text(asset.name, style = MaterialTheme.typography.titleMedium)
                    Text("${asset.category} • Custodian: ${asset.assignedTo} • Book Value: ${asset.bookValueMlak}M LAK", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.CONFIRMATION,
                                        title = BiText("Initiate Custody Transfer", "ໂອນຍ້າຍຜູ້ຮັບຜິດຊອບຊັບສິນ"),
                                        message = BiText("Route custody transfer for ${asset.assetTag} through receiving Department Head?", "ສົ່ງຄຳຮ້ອງໂອນຍ້າຍຊັບສິນ ${asset.assetTag}?"),
                                        confirmLabel = BiText("Submit Transfer", "ສົ່ງຄຳຮ້ອງ")
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("asset_transfer_${asset.id}")
                        ) { Text("Transfer") }
                        OutlinedButton(
                            onClick = { vm.triggerDeleteGuardDemo(asset.assetTag) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("asset_dispose_${asset.id}")
                        ) { Text("Dispose") }
                    }
                }
            }
        }
    }
}

// 19. Tasks & Projects Dashboard Wireframe (Module 14)
@Composable
fun TasksProjectsWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ວຽກງານ ແລະ ໂຄງການ" else "Tasks & Project Milestones",
                subtitle = "Department timelines, assignments & delivery KPIs",
                actionLabel = "Add Milestone",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Milestone Created (DEMO)", "ເພີ່ມ Milestone ສຳເລັດ"),
                            message = BiText("Added Phase 1 Kickoff Gate linked to OPS-IT & Executive Board.", "ເພີ່ມ Milestone ໄລຍະທີ 1 ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "tasks_add_milestone_button"
            )
        }
        items(state.tasks) { tk ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${tk.projectCode} • ${tk.milestone}", toneColor = SovereignNavy)
                        Text("${(tk.progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = EmeraldOperational)
                    }
                    Text(tk.title, style = MaterialTheme.typography.titleMedium)
                    Text("Owner: ${tk.owner} (${tk.departmentCode}) • ${tk.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = { tk.progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            }
        }
    }
}

// 20. Reports & Analytics Wireframe (Module 16)
@Composable
fun ReportsWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val reports = listOf(
        Triple("Enterprise Executive Summary", "Modules 01–19 Consolidated KPI Pack", "ORG Scope"),
        Triple("HR & Attendance Compliance Report", "ZKTeco K50 + GPS 50m Late/OT Summary", "HR/DEPT Scope"),
        Triple("Budget vs. Actual Expenditure Ledger", "Approved, Allocated, Reserved & Remaining", "FIN Scope"),
        Triple("Procurement, Fleet & Asset Audit Pack", "POs, Fuel/Mileage & Asset Book Values", "AUDIT Scope")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ລາຍງານ ແລະ ວິເຄາະຂໍ້ມູນ" else "Enterprise Reports & Analytics",
                subtitle = "Role-scoped PDF & Excel exports with mandatory Audit Trail watermark"
            )
        }
        items(reports) { (title, desc, scope) ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusBadge(text = scope, toneColor = SovereignGold)
                    }
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.triggerReportExport(title, "PDF") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_pdf_${title.take(8).lowercase()}")
                        ) { Text("Export PDF") }
                        OutlinedButton(
                            onClick = { vm.triggerReportExport(title, "EXCEL") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_xlsx_${title.take(8).lowercase()}")
                        ) { Text("Export Excel") }
                    }
                }
            }
        }
    }
}

// 21. AI Assistant & Data Quality Guardrail Wireframe (Module 17)
@Composable
fun AiAssistantWireframeScreen(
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
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = AmberWarningContainer.copy(alpha = 0.65f)),
                border = BorderStroke(1.dp, AmberWarning)
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.GppGood, contentDescription = "AI Safety Guardrail", tint = AmberWarning)
                    Column {
                        Text("MANDATORY AI GOVERNANCE GUARDRAIL", style = MaterialTheme.typography.labelLarge, color = OnAmberWarningContainer, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (lang == AppLanguage.LO)
                                "AI ມີສິດພຽງແຕ່ແນະນຳບັນຫາຄຸນນະພາບຂໍ້ມູນ ແລະ ສະຫຼຸບເອກະສານເທົ່ານັ້ນ. ຫ້າມລຶບ, ລວມ, ອະນຸມັດ ຫຼື ແກ້ໄຂຂໍ້ມູນທາງການໂດຍອັດຕະໂນມັດ."
                            else
                                "AI service account holds READ-ONLY database privileges. It ONLY suggests duplicates, summaries, and anomalies — it NEVER autonomously deletes, merges, approves, or modifies official records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnAmberWarningContainer
                        )
                    }
                }
            }
        }
        items(state.aiSuggestions) { sug ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${sug.category} • ${sug.confidencePct}%", toneColor = SapphireInfo)
                        StatusBadge(
                            text = sug.reviewStatus,
                            toneColor = if (sug.reviewStatus == "Advisory Only") SovereignGold else EmeraldOperational
                        )
                    }
                    Text(sug.title, style = MaterialTheme.typography.titleMedium)
                    Text(sug.moduleSource, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(sug.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (sug.reviewStatus == "Advisory Only") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.reviewAiSuggestion(sug, "Reviewed by Officer") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_review_${sug.id}")
                            ) { Text("Mark Reviewed") }
                            OutlinedButton(
                                onClick = { vm.reviewAiSuggestion(sug, "Dismissed") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_dismiss_${sug.id}")
                            ) { Text("Dismiss") }
                        }
                    }
                }
            }
        }
    }
}

// 22. User, RBAC & Audit Management Wireframe (Module 18)
@Composable
fun SecurityRbacWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຜູ້ໃຊ້, RBAC & ປະຫວັດກວດສອບ" else "Security, RBAC & Live Audit Trail",
                subtitle = "11 Initial Roles • Mandatory MFA • Immutable Append-Only Logs",
                actionLabel = "Switch Role",
                onActionClick = { vm.setRoleSwitcherOpen(true) },
                actionTag = "security_switch_role_button"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("Active Role", state.currentRole.defaultScope.code, "Enforced", Icons.Filled.AdminPanelSettings, SovereignNavy, Modifier.weight(1f))
                KpiMetricCard("Audit Events", "${state.auditLogs.size}", "Immutable", Icons.Filled.Policy, EmeraldOperational, Modifier.weight(1f))
            }
        }
        item {
            OutlinedButton(
                onClick = { vm.selectDeliverable(DeliverableId.K_RBAC) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_full_rbac_matrix_button")
            ) {
                Icon(Icons.Filled.TableChart, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Inspect Full 19-Module × 11-Role RBAC Matrix (Deliverable K)")
            }
        }
        item {
            Text("Live Prototype Audit Trail (sec_audit_logs)", style = MaterialTheme.typography.titleMedium)
        }
        items(state.auditLogs) { log ->
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = log.action, toneColor = SovereignNavy)
                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                    }
                    Text("${log.actor} (${log.role}) -> ${log.target}", style = MaterialTheme.typography.bodySmall)
                    Text("Guard: ${log.scopeCheck}", style = MaterialTheme.typography.labelSmall, color = EmeraldOperational)
                }
            }
        }
    }
}

// 23. System Administration Wireframe (Module 19)
@Composable
fun SystemAdminWireframeScreen(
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
                title = if (lang == AppLanguage.LO) "ຕັ້ງຄ່າລະບົບຫຼັກ (Module 19)" else "System Administration",
                subtitle = "Bilingual Pack, Theme, ZKTeco K50 Adapter & Backup Controls"
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Platform Language (Lao / English)", style = MaterialTheme.typography.titleSmall)
                            Text("Active: ${state.language.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FilledTonalButton(
                            onClick = { vm.toggleLanguage() },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("sysadmin_lang_toggle")
                        ) { Text("Switch EN / ລາວ") }
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Appearance Theme", style = MaterialTheme.typography.titleSmall)
                            Text(if (state.darkMode) "Sovereign Midnight Dark" else "Institutional Alabaster Light", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.darkMode,
                            onCheckedChange = { vm.toggleDarkMode() },
                            modifier = Modifier.testTag("sysadmin_theme_switch")
                        )
                    }
                    HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ZKTeco K50 Integration Adapter", style = MaterialTheme.typography.titleSmall)
                        Text("Mode: ${state.zktecoAdapterMode}", style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily)
                        Text("HQ Geofence: 17.967233, 102.615733 (Radius: 50m) • Shift: 08:00–16:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            vm.showSweetAlert(
                                SweetAlertState(
                                    type = SweetAlertType.CONFIRMATION,
                                    title = BiText("Trigger Encrypted PostgreSQL Backup", "ສຳຮອງຂໍ້ມູນ PostgreSQL"),
                                    message = BiText("Create AES-256 encrypted PITR snapshot of central PostgreSQL database in geo-redundant cloud storage?", "ສ້າງ Backup ຖານຂໍ້ມູນ PostgreSQL ແບບເຂົ້າລະຫັດ AES-256?"),
                                    confirmLabel = BiText("Start Backup", "ເລີ່ມສຳຮອງຂໍ້ມູນ"),
                                    onConfirm = {
                                        vm.showSweetAlert(
                                            SweetAlertState(
                                                type = SweetAlertType.SUCCESS,
                                                title = BiText("Snapshot Verified", "ສຳຮອງຂໍ້ມູນສຳເລັດ"),
                                                message = BiText("Snapshot `lhse-pg16-20261206-ok` verified with SHA-256 checksum.", "ກວດສອບ Checksum ຂອງ Backup ສຳເລັດ."),
                                                confirmLabel = BiText("Done", "ສຳເລັດ"),
                                                cancelLabel = null
                                            )
                                        )
                                    }
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sysadmin_backup_button")
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Run Cloud Backup & Integrity Check")
                    }
                }
            }
        }
    }
}
