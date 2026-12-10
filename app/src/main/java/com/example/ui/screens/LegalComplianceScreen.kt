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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class LegalTab(val label: BiText, val icon: ImageVector) {
    CONTRACTS(BiText("Contracts", "ສັນຍາ"), Icons.Filled.Description),
    FILINGS(BiText("Filings", "ເອກະສານທາງການ"), Icons.Filled.AccountBalance),
    LITIGATION(BiText("Litigation", "ຄະດີຄວາມ"), Icons.Filled.Gavel),
    CHECKLISTS(BiText("Checklists", "ກວດສອບລະບຽບ"), Icons.Filled.Rule)
}

private val CONTRACT_CATEGORIES = listOf("Concession / PPA", "Joint Venture", "Vendor MSA", "Facility Lease")
private val CONTRACT_RISKS = listOf("Low", "Medium", "High")
private val LEGAL_DEPTS = listOf("EXEC", "FIN-BDG", "OPS-IT", "PRC-FLT", "HR-ADM")

/**
 * Module 12 — Legal & Regulatory Compliance Screen.
 * Features Contract Lifecycle Management, Regulatory Filings Repository,
 * Litigation & Dispute Tracking, and Interactive Compliance Audit Checklists.
 */
@Composable
fun LegalComplianceWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(LegalTab.CONTRACTS) }
    var contractStageFilter by remember { mutableStateOf("All") }
    var filingStatusFilter by remember { mutableStateOf("All") }
    var litigationStatusFilter by remember { mutableStateOf("All") }
    var showNewContractForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != LegalTab.CONTRACTS) {
        activeTab = LegalTab.CONTRACTS
    }

    val pendingFilingsCount = remember(state.regulatoryFilings) {
        state.regulatoryFilings.count { it.status != "Filed" }
    }
    val activeLitigationCount = remember(state.litigationCases) {
        state.litigationCases.count { it.status == "Active" || it.status == "Mediation" }
    }
    val totalChecklistPoints = remember(state.complianceChecklists) {
        state.complianceChecklists.sumOf { it.items.size }
    }
    val checkedChecklistPoints = remember(state.complianceChecklists) {
        state.complianceChecklists.sumOf { chk -> chk.items.count { it.checked } }
    }
    val auditReadinessPct = remember(checkedChecklistPoints, totalChecklistPoints) {
        if (totalChecklistPoints == 0) 100 else (checkedChecklistPoints * 100) / totalChecklistPoints
    }

    val filteredContracts = remember(state.legalContracts, contractStageFilter) {
        state.legalContracts.filter { contractStageFilter == "All" || it.stage == contractStageFilter }
    }
    val filteredFilings = remember(state.regulatoryFilings, filingStatusFilter) {
        state.regulatoryFilings.filter { filingStatusFilter == "All" || it.status == filingStatusFilter }
    }
    val filteredCases = remember(state.litigationCases, litigationStatusFilter) {
        state.litigationCases.filter { litigationStatusFilter == "All" || it.status == litigationStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy & Gold Legal Governance Command Header
        item {
            LegalCommandHeaderCard(
                lang = lang,
                contractsCount = state.legalContracts.size,
                pendingFilingsCount = pendingFilingsCount,
                activeLitigationCount = activeLitigationCount,
                auditReadinessPct = auditReadinessPct,
                onNewContractClick = {
                    activeTab = LegalTab.CONTRACTS
                    showNewContractForm = true
                },
                onOpenChecklistsClick = {
                    activeTab = LegalTab.CHECKLISTS
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Module 12 Contracts, Statutory Filings & Legal Compliance Dossier", "PDF")
                }
            )
        }

        // 2. Scrollable 4-Tab Sovereign Navy Pill Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegalTab.entries.forEach { tab ->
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
                            .testTag("legal_tab_${tab.name.lowercase()}")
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
            // TAB 1: CONTRACT LIFECYCLE MANAGEMENT
            // =================================================================
            LegalTab.CONTRACTS -> {
                item {
                    ContractLifecyclePipelineCard(
                        contracts = state.legalContracts,
                        lang = lang,
                        onToggleForm = { showNewContractForm = !showNewContractForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showNewContractForm) {
                        CreateLegalContractFormCard(
                            lang = lang,
                            onCancel = { showNewContractForm = false },
                            onSubmit = { title, party, cat, valMlak, dept, risk ->
                                vm.createLegalContract(title, party, cat, valMlak, dept, risk)
                                showNewContractForm = false
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ທະບຽນສັນຍາອົງກອນ (${filteredContracts.size})" else "Contract Lifecycle Register (${filteredContracts.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຮ່າງສັນຍາ, ກວດສອບກົດໝາຍ, ມີຜົນບັງຄັບ & ຕໍ່ອາຍຸ" else "Drafting, legal counsel review, executed agreements & renewals"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Drafting", "Legal Review", "Executed", "Renewal Due").forEach { st ->
                                FilterChip(
                                    selected = contractStageFilter == st,
                                    onClick = { contractStageFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("legal_ctr_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredContracts, key = { it.id }) { contract ->
                    LegalContractCard(
                        contract = contract,
                        lang = lang,
                        onAdvanceStage = { vm.advanceLegalContractStage(contract) }
                    )
                }
            }

            // =================================================================
            // TAB 2: REGULATORY FILINGS REPOSITORY
            // =================================================================
            LegalTab.FILINGS -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຄັງເອກະສານຍື່ນຕໍ່ອົງການລັດ (${filteredFilings.size})" else "Regulatory Filings Repository (${filteredFilings.size})",
                            subtitle = if (lang == AppLanguage.LO) "ກະຊວງການເງິນ, ກະຊວງອຸດສາຫະກຳ, ທະນາຄານກາງ & ສ່ວຍສາອາກອນ" else "MoF, MoIC Registry, Bank of the Lao PDR & Tax Department"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Pending Submission", "Under Review", "Filed").forEach { st ->
                                FilterChip(
                                    selected = filingStatusFilter == st,
                                    onClick = { filingStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("legal_filing_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredFilings, key = { it.id }) { filing ->
                    RegulatoryFilingCard(
                        filing = filing,
                        lang = lang,
                        onSubmitNext = { vm.submitRegulatoryFiling(filing) }
                    )
                }
            }

            // =================================================================
            // TAB 3: LITIGATION & DISPUTE TRACKING
            // =================================================================
            LegalTab.LITIGATION -> {
                item {
                    LitigationExposureSummaryCard(
                        cases = state.litigationCases,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນຊີຕິດຕາມຄະດີ ແລະ ຂໍ້ຂັດແຍ່ງ (${filteredCases.size})" else "Litigation & Dispute Docket (${filteredCases.size})",
                            subtitle = if (lang == AppLanguage.LO) "ສານປະຊາຊົນ, ອະນຸຍາໂຕຕຸລາການ & ມູນຄ່າຄວາມສ່ຽງ" else "Courts, arbitration panels, legal counsel & hearing dates"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Active", "Mediation", "Settled", "Closed").forEach { st ->
                                FilterChip(
                                    selected = litigationStatusFilter == st,
                                    onClick = { litigationStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("legal_case_filter_${st.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredCases, key = { it.id }) { caseItem ->
                    LitigationCaseCard(
                        caseItem = caseItem,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceLitigationStatus(caseItem) }
                    )
                }
            }

            // =================================================================
            // TAB 4: INTERACTIVE COMPLIANCE AUDIT CHECKLISTS
            // =================================================================
            LegalTab.CHECKLISTS -> {
                item {
                    ComplianceAuditReadinessCard(
                        checkedCount = checkedChecklistPoints,
                        totalCount = totalChecklistPoints,
                        readinessPct = auditReadinessPct,
                        lang = lang
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລາຍການກວດສອບລະບຽບກົດໝາຍ (${state.complianceChecklists.size})" else "Statutory Compliance Checklists (${state.complianceChecklists.size})",
                        subtitle = if (lang == AppLanguage.LO) "ແຕະແຕ່ລະຂໍ້ເພື່ອຢັ້ງຢືນການປະຕິບັດຕາມກົດໝາຍ (RBAC)" else "Tap individual statutory controls to verify or reopen audit items"
                    )
                }

                items(state.complianceChecklists, key = { it.id }) { checklist ->
                    ComplianceChecklistCard(
                        checklist = checklist,
                        lang = lang,
                        onTogglePoint = { pointId ->
                            vm.toggleComplianceChecklistItem(checklist.id, pointId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalCommandHeaderCard(
    lang: AppLanguage,
    contractsCount: Int,
    pendingFilingsCount: Int,
    activeLitigationCount: Int,
    auditReadinessPct: Int,
    onNewContractClick: () -> Unit,
    onOpenChecklistsClick: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF282E58))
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
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 12 • ກົດໝາຍ & ການປະຕິບັດຕາມລະບຽບ" else "MODULE 12 • LEGAL & REGULATORY COMPLIANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ສູນຄຸ້ມຄອງສັນຍາ, ຄະດີ & ກວດສອບກົດໝາຍ" else "General Counsel & Compliance Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "$auditReadinessPct% Audit",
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
                LegalKpiTile(
                    label = if (lang == AppLanguage.LO) "ສັນຍາ" else "Contracts",
                    value = "$contractsCount",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                LegalKpiTile(
                    label = if (lang == AppLanguage.LO) "ລໍຖ້າຍື່ນ" else "Due Filings",
                    value = "$pendingFilingsCount",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
                LegalKpiTile(
                    label = if (lang == AppLanguage.LO) "ຄະດີເປີດ" else "Litigation",
                    value = "$activeLitigationCount",
                    accent = if (activeLitigationCount > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                LegalKpiTile(
                    label = if (lang == AppLanguage.LO) "ກວດສອບ" else "Checklist",
                    value = "$auditReadinessPct%",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNewContractClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("legal_header_new_contract")
                ) {
                    Icon(Icons.Filled.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ສ້າງສັນຍາ" else "New Contract",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenChecklistsClick,
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("legal_header_checklists_btn")
                ) {
                    Icon(Icons.Filled.Rule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ກວດສອບ" else "Audit")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("legal_export_pdf")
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
private fun LegalKpiTile(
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
            color = Color.White.copy(alpha = 0.72f),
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
private fun ContractLifecyclePipelineCard(
    contracts: List<DemoLegalContract>,
    lang: AppLanguage,
    onToggleForm: () -> Unit
) {
    val totalValueMlak = remember(contracts) { contracts.sumOf { it.valueMlak } }
    val executedCount = remember(contracts) { contracts.count { it.stage == "Executed" } }
    val reviewCount = remember(contracts) { contracts.count { it.stage == "Legal Review" || it.stage == "Drafting" } }
    val renewalCount = remember(contracts) { contracts.count { it.stage == "Renewal Due" } }
    val totalSafe = contracts.size.coerceAtLeast(1).toFloat()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        text = if (lang == AppLanguage.LO) "ມູນຄ່າສັນຍາລວມ LHSE" else "Active Contract Portfolio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%,.0f".format(totalValueMlak)}M LAK • $executedCount Executed • $renewalCount Renewal Due",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy
                    )
                }
                FilledTonalButton(
                    onClick = onToggleForm,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("legal_toggle_contract_form")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ຮ່າງໃໝ່" else "Draft")
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(999.dp))
            ) {
                val wExec = (executedCount / totalSafe) * size.width
                val wRev = (reviewCount / totalSafe) * size.width
                val wRen = (renewalCount / totalSafe) * size.width
                drawRoundRect(
                    color = EmeraldOperational,
                    topLeft = Offset.Zero,
                    size = Size(wExec, size.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRect(
                    color = SapphireInfo,
                    topLeft = Offset(wExec, 0f),
                    size = Size(wRev, size.height)
                )
                drawRect(
                    color = CrimsonAlert,
                    topLeft = Offset(wExec + wRev, 0f),
                    size = Size(wRen, size.height)
                )
            }
        }
    }
}

@Composable
private fun CreateLegalContractFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (title: String, counterparty: String, category: String, valueMlak: Double, dept: String, risk: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var counterparty by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CONTRACT_CATEGORIES.first()) }
    var valueText by remember { mutableStateOf("1200") }
    var dept by remember { mutableStateOf("EXEC") }
    var risk by remember { mutableStateOf("Low") }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_create_contract_form")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ລົງທະບຽນຮ່າງສັນຍາໃໝ່" else "Register New Contract Draft",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ສັນຍາ" else "Contract Title") },
                placeholder = { Text("e.g. Solar Microgrid EPC Agreement") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("legal_contract_title_input")
            )
            OutlinedTextField(
                value = counterparty,
                onValueChange = { counterparty = it },
                label = { Text(if (lang == AppLanguage.LO) "ຄູ່ສັນຍາ / ອົງກອນ" else "Counterparty Organization") },
                placeholder = { Text("e.g. Mekong Energy Engineering Co.") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("legal_contract_party_input")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CONTRACT_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                label = { Text("Contract Value (Million LAK)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LEGAL_DEPTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d, fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CONTRACT_RISKS.forEach { r ->
                    FilterChip(
                        selected = risk == r,
                        onClick = { risk = r },
                        label = { Text("Risk: $r") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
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
                    onClick = {
                        onSubmit(title, counterparty, category, valueText.toDoubleOrNull() ?: 0.0, dept, risk)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("legal_submit_contract_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກສັນຍາ" else "Save Draft", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LegalContractCard(
    contract: DemoLegalContract,
    lang: AppLanguage,
    onAdvanceStage: () -> Unit
) {
    val stageColor = when (contract.stage) {
        "Executed" -> EmeraldOperational
        "Legal Review" -> SapphireInfo
        "Renewal Due" -> CrimsonAlert
        else -> AmberWarning
    }
    val riskColor = when (contract.riskLevel) {
        "High" -> CrimsonAlert
        "Medium" -> AmberWarning
        else -> EmeraldOperational
    }
    val nextAction = when (contract.stage) {
        "Drafting" -> if (lang == AppLanguage.LO) "ສົ່ງກວດກົດໝາຍ" else "Send to Legal Review"
        "Legal Review" -> if (lang == AppLanguage.LO) "ລົງນາມບັງຄັບໃຊ້" else "Execute Agreement"
        "Renewal Due" -> if (lang == AppLanguage.LO) "ຕໍ່ອາຍຸສັນຍາ 2 ປີ" else "Renew Contract (+2Y)"
        else -> null
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_contract_card_${contract.id}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SovereignNavy.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = contract.contractCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = "${contract.riskLevel} Risk", toneColor = riskColor)
                }
                StatusBadge(text = contract.stage, toneColor = stageColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = contract.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${contract.counterparty} • ${contract.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${"%,.0f".format(contract.valueMlak)}M LAK",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = "${contract.effectiveDate} -> ${contract.expiryDate} (${contract.ownerDept})",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (nextAction != null) {
                Button(
                    onClick = onAdvanceStage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (contract.stage == "Renewal Due") CrimsonAlert else SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("legal_advance_ctr_${contract.id}")
                ) {
                    Text(nextAction, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RegulatoryFilingCard(
    filing: DemoRegulatoryFiling,
    lang: AppLanguage,
    onSubmitNext: () -> Unit
) {
    val statusColor = when (filing.status) {
        "Filed" -> EmeraldOperational
        "Under Review" -> SapphireInfo
        else -> AmberWarning
    }
    val actionLabel = when (filing.status) {
        "Pending Submission" -> if (lang == AppLanguage.LO) "ຍື່ນເອກະສານທາງການ" else "Submit to Regulator"
        "Under Review" -> if (lang == AppLanguage.LO) "ຢືນຢັນການຮັບຮອງ" else "Confirm Official Filing"
        else -> null
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("legal_filing_card_${filing.id}")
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
                    text = "${filing.filingCode} • ${filing.filingType}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = filing.status, toneColor = statusColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = filing.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = filing.regulator,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SovereignGold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ກຳນົດສົ່ງ: ${filing.dueDate}" else "Due: ${filing.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = filing.referenceHash,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavy
                )
            }

            if (actionLabel != null) {
                Button(
                    onClick = onSubmitNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("legal_submit_filing_${filing.id}")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
