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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

private enum class ProcurementTab(
    val label: BiText,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    REQUISITIONS(BiText("Requisitions", "ໃບຂໍຈັດຊື້"), Icons.Filled.ShoppingCart),
    VENDORS(BiText("Vendors", "ຜູ້ສະໜອງ"), Icons.Filled.Storefront),
    TENDERS(BiText("Tenders", "ການປະມູນ"), Icons.Filled.Gavel),
    CONTRACTS(BiText("Contracts", "ສັນຍາ"), Icons.Filled.Description),
    COMPARISON(BiText("Compare RFQ", "ປຽບທຽບລາຄາ"), Icons.Filled.CompareArrows),
    ORDERS(BiText("Orders (PO)", "ໃບສັ່ງຊື້ PO"), Icons.Filled.ReceiptLong)
}

/**
 * Procurement & Vendor Management Screen (Wireframe #15).
 * End-to-end LHSE pipeline: Purchase Requisitions (linked to Budget Lock),
 * Vendor Directory & Compliance Registry, Tender Management & Committee Workflow,
 * Contract Tracking & Milestone Disbursement, 3-Bid RFQ Comparison, and PO / GRN.
 */
@Composable
fun ProcurementWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(ProcurementTab.REQUISITIONS) }
    var stageFilter by remember { mutableStateOf("All") }
    var poFilter by remember { mutableStateOf("All") }
    var showNewPrForm by remember { mutableStateOf(false) }
    var showAddQuoteForm by remember { mutableStateOf(false) }
    var selectedPrForCompare by remember(state.procurements) {
        mutableStateOf(state.procurements.firstOrNull()?.prNumber ?: "PR-2026-0194")
    }

    // Vendor Directory, Tender Management & Contract Tracking UI state
    var vendorQuery by remember { mutableStateOf("") }
    var vendorCategoryFilter by remember { mutableStateOf("All") }
    var vendorStatusFilter by remember { mutableStateOf("All") }
    var showNewVendorForm by remember { mutableStateOf(false) }

    var tenderStageFilter by remember { mutableStateOf("All") }
    var showNewTenderForm by remember { mutableStateOf(false) }

    var contractStatusFilter by remember { mutableStateOf("All") }
    var showNewContractForm by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTab != ProcurementTab.REQUISITIONS) {
        activeTab = ProcurementTab.REQUISITIONS
    }

    val totalContractVolume = remember(state.vendorContracts) { state.vendorContracts.sumOf { it.valueMlak } }
    val filteredPrs = remember(state.procurements, stageFilter) {
        state.procurements.filter { stageFilter == "All" || it.stage == stageFilter }
    }
    val activePrObj = remember(state.procurements, selectedPrForCompare) {
        state.procurements.firstOrNull { it.prNumber == selectedPrForCompare } ?: state.procurements.firstOrNull()
    }
    val rankedQuotesForPr = remember(state.supplierQuotes, selectedPrForCompare) {
        state.supplierQuotes
            .filter { it.prNumber == selectedPrForCompare }
            .sortedByDescending { it.weightedScore }
    }
    val filteredPos = remember(state.purchaseOrders, poFilter) {
        state.purchaseOrders.filter { poFilter == "All" || it.status == poFilter }
    }
    val filteredVendors = remember(state.vendors, vendorQuery, vendorCategoryFilter, vendorStatusFilter) {
        val q = vendorQuery.trim()
        state.vendors.filter { v ->
            val matchCat = vendorCategoryFilter == "All" || v.category == vendorCategoryFilter
            val matchSt = vendorStatusFilter == "All" || v.status == vendorStatusFilter
            val matchQ = q.isBlank() ||
                v.name.contains(q, ignoreCase = true) ||
                v.vendorCode.contains(q, ignoreCase = true) ||
                v.taxId.contains(q, ignoreCase = true) ||
                v.contactPerson.contains(q, ignoreCase = true)
            matchCat && matchSt && matchQ
        }
    }
    val filteredTenders = remember(state.tenders, tenderStageFilter) {
        state.tenders.filter { tenderStageFilter == "All" || it.stage == tenderStageFilter }
    }
    val filteredContracts = remember(state.vendorContracts, contractStatusFilter) {
        state.vendorContracts.filter { contractStatusFilter == "All" || it.status == contractStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Procurement & Vendor Management Command Vault Header
        item {
            ProcurementHeaderBanner(
                lang = lang,
                prCount = state.procurements.size,
                vendorCount = state.vendors.size,
                tenderCount = state.tenders.size,
                contractCount = state.vendorContracts.size,
                totalContractMlak = totalContractVolume,
                onNewPrClick = {
                    activeTab = ProcurementTab.REQUISITIONS
                    showNewPrForm = !showNewPrForm
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Procurement, Vendor & Contract Register (DEMO)", "PDF")
                }
            )
        }

        // Scrollable 6-Tab Sovereign Pill Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProcurementTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("proc_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                tint = if (selected) SovereignGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            ProcurementTab.REQUISITIONS -> {
                item {
                    AnimatedVisibility(visible = showNewPrForm) {
                        NewPurchaseRequisitionForm(
                            lang = lang,
                            budgetLines = state.budgetLines,
                            onCancel = { showNewPrForm = false },
                            onSubmit = { title, dept, est, lockNow ->
                                vm.createPurchaseRequisition(title, dept, est, lockNow)
                                showNewPrForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Requisition", "RFQ", "Comparison", "PO Issued", "Goods Receipt").forEach { stage ->
                            FilterChip(
                                selected = stageFilter == stage,
                                onClick = { stageFilter = stage },
                                label = { Text(stage, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("proc_stage_${stage.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredPrs, key = { it.id }) { pr ->
                    val quoteCount = state.supplierQuotes.count { it.prNumber == pr.prNumber }
                    PurchaseRequisitionCard(
                        pr = pr,
                        quoteCount = quoteCount,
                        lang = lang,
                        onOpenCompare = {
                            selectedPrForCompare = pr.prNumber
                            activeTab = ProcurementTab.COMPARISON
                        }
                    )
                }
            }

            ProcurementTab.VENDORS -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ບັນຊີຜູ້ສະໜອງ LHSE (Vendor Directory)" else "Approved Vendor Directory",
                        subtitle = if (lang == AppLanguage.LO)
                            "ສະແດງ ${filteredVendors.size} ຈາກ ${state.vendors.size} ບໍລິສັດ • ກວດສອບ TIN & ປະຕິບັດຕາມກົດລະບຽບ"
                        else
                            "Showing ${filteredVendors.size} of ${state.vendors.size} suppliers • Tax ID & compliance tracked",
                        actionLabel = if (showNewVendorForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ເພີ່ມຜູ້ສະໜອງ" else "+ Register"),
                        onActionClick = { showNewVendorForm = !showNewVendorForm },
                        actionTag = "proc_toggle_new_vendor_btn"
                    )
                }

                item {
                    AnimatedVisibility(visible = showNewVendorForm) {
                        NewVendorOnboardingForm(
                            lang = lang,
                            onCancel = { showNewVendorForm = false },
                            onSubmit = { name, cat, tin, contact, email, phone ->
                                vm.registerVendor(name, cat, tin, contact, email, phone)
                                showNewVendorForm = false
                            }
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = vendorQuery,
                        onValueChange = { vendorQuery = it },
                        placeholder = {
                            Text(
                                if (lang == AppLanguage.LO) "ຄົ້ນຫາຊື່ບໍລິສັດ, ລະຫັດຜູ້ສະໜອງ ຫຼື ເລກອາກອນ TIN..."
                                else "Search vendor name, code, TIN, or contact..."
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Vendors") },
                        trailingIcon = {
                            if (vendorQuery.isNotEmpty()) {
                                IconButton(onClick = { vendorQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear vendor search")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vendor_search_input")
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("All", "IT & Infrastructure", "Fleet & Auto", "Office & Facilities", "Advisory & Audit").forEach { cat ->
                                FilterChip(
                                    selected = vendorCategoryFilter == cat,
                                    onClick = { vendorCategoryFilter = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("All", "Preferred", "Approved", "Under Review", "Suspended").forEach { st ->
                                FilterChip(
                                    selected = vendorStatusFilter == st,
                                    onClick = { vendorStatusFilter = st },
                                    label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                items(filteredVendors, key = { it.id }) { vendor ->
                    VendorDirectoryCard(
                        vendor = vendor,
                        lang = lang,
                        onChangeStatus = { nextStatus -> vm.updateVendorStatus(vendor, nextStatus) }
                    )
                }
            }

            ProcurementTab.TENDERS -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ການຄຸ້ມຄອງການປະມູນ (Tender Management)" else "State Enterprise Tender Management",
                        subtitle = if (lang == AppLanguage.LO)
                            "${filteredTenders.size} ຊອງປະມູນ • ຂະບວນການເປີດຊອງ ແລະ ປະເມີນດ້ານເຕັກນິກ/ລາຄາ"
                        else
                            "${filteredTenders.size} tender notices • Sealed-bid committee & award governance",
                        actionLabel = if (showNewTenderForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ເປີດປະມູນ" else "+ Publish"),
                        onActionClick = { showNewTenderForm = !showNewTenderForm },
                        actionTag = "proc_toggle_new_tender_btn"
                    )
                }

                item {
                    AnimatedVisibility(visible = showNewTenderForm) {
                        NewTenderNoticeForm(
                            lang = lang,
                            prs = state.procurements,
                            onCancel = { showNewTenderForm = false },
                            onSubmit = { title, prNum, dept, method, ceiling, closing ->
                                vm.publishTenderNotice(title, prNum, dept, method, ceiling, closing)
                                showNewTenderForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Published", "Sealed Bids Open", "Technical Eval", "Awarded").forEach { st ->
                            FilterChip(
                                selected = tenderStageFilter == st,
                                onClick = { tenderStageFilter = st },
                                label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tender_stage_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredTenders, key = { it.id }) { tender ->
                    TenderNoticeCard(
                        tender = tender,
                        lang = lang,
                        onCompareBids = {
                            selectedPrForCompare = tender.linkedPrNumber
                            activeTab = ProcurementTab.COMPARISON
                        },
                        onAdvanceStage = { vm.advanceTenderStage(tender) }
                    )
                }
            }

            ProcurementTab.CONTRACTS -> {
                item {
                    val totalDisbursed = state.vendorContracts.sumOf { it.disbursedMlak }
                    val expiringCount = state.vendorContracts.count { it.status == "Expiring Soon" }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕິດຕາມສັນຍາ ແລະ ງວດການຈ່າຍເງິນ" else "Vendor Contract Tracking & Milestones",
                            subtitle = if (lang == AppLanguage.LO)
                                "ມູນຄ່າລວມ ${"%.1f".format(totalContractVolume)}M LAK • ຈ່າຍແລ້ວ ${"%.1f".format(totalDisbursed)}M LAK • ໃກ້ໝົດອາຍຸ $expiringCount"
                            else
                                "Portfolio ${"%.1f".format(totalContractVolume)}M LAK • Disbursed ${"%.1f".format(totalDisbursed)}M LAK • $expiringCount Expiring Soon",
                            actionLabel = if (showNewContractForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ສັນຍາໃໝ່" else "+ Contract"),
                            onActionClick = { showNewContractForm = !showNewContractForm },
                            actionTag = "proc_toggle_new_contract_btn"
                        )
                    }
                }

                item {
                    AnimatedVisibility(visible = showNewContractForm) {
                        NewVendorContractForm(
                            lang = lang,
                            vendors = state.vendors,
                            onCancel = { showNewContractForm = false },
                            onSubmit = { title, vendor, dept, ref, value, start, end, milestones ->
                                vm.registerVendorContract(title, vendor, dept, ref, value, start, end, milestones)
                                showNewContractForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Active", "Expiring Soon", "Pending Sign", "Completed").forEach { st ->
                            FilterChip(
                                selected = contractStatusFilter == st,
                                onClick = { contractStatusFilter = st },
                                label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("contract_status_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredContracts, key = { it.id }) { contract ->
                    VendorContractCard(
                        contract = contract,
                        lang = lang,
                        onCertifyMilestone = { vm.recordContractMilestone(contract) }
                    )
                }
            }

            ProcurementTab.COMPARISON -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ປຽບທຽບໃບສະເໜີລາຄາ (RFQ Matrix)" else "Supplier Quotation Comparison",
                        subtitle = "60% Technical / 40% Commercial Scoring • Zero Duplicate Budget Lock",
                        actionLabel = if (showAddQuoteForm) {
                            if (lang == AppLanguage.LO) "ປິດ" else "Close"
                        } else {
                            if (lang == AppLanguage.LO) "+ ເພີ່ມລາຄາ" else "+ Add Bid"
                        },
                        onActionClick = { showAddQuoteForm = !showAddQuoteForm },
                        actionTag = "proc_add_quote_toggle"
                    )
                }

                // PR Picker Strip
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        state.procurements.forEach { pr ->
                            FilterChip(
                                selected = selectedPrForCompare == pr.prNumber,
                                onClick = { selectedPrForCompare = pr.prNumber },
                                label = { Text(pr.prNumber, fontFamily = MonoFontFamily) },
                                modifier = Modifier.testTag("proc_compare_pr_${pr.prNumber}")
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showAddQuoteForm) {
                        AddSupplierQuoteForm(
                            lang = lang,
                            prNumber = selectedPrForCompare,
                            estimatedMlak = activePrObj?.estimatedMlak ?: 100.0,
                            onCancel = { showAddQuoteForm = false },
                            onSubmit = { supplier, price, days, techScore ->
                                vm.submitSupplierQuote(selectedPrForCompare, supplier, price, days, techScore)
                                showAddQuoteForm = false
                            }
                        )
                    }
                }

                if (activePrObj != null && rankedQuotesForPr.isNotEmpty()) {
                    item {
                        QuotationComparisonChartCard(
                            lang = lang,
                            pr = activePrObj,
                            quotes = rankedQuotesForPr
                        )
                    }
                }

                if (rankedQuotesForPr.isEmpty()) {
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
                                Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (lang == AppLanguage.LO) "ຍັງບໍ່ມີໃບສະເໜີລາຄາສຳລັບ $selectedPrForCompare" else "No supplier quotes recorded yet for $selectedPrForCompare",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Button(
                                    onClick = { showAddQuoteForm = true },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text(if (lang == AppLanguage.LO) "ບັນທຶກໃບສະເໜີລາຄາທຳອິດ" else "Record First Quotation") }
                            }
                        }
                    }
                } else {
                    itemsIndexed(rankedQuotesForPr, key = { _, q -> q.id }) { idx, quote ->
                        SupplierQuoteComparisonCard(
                            rank = idx + 1,
                            quote = quote,
                            prEstimateMlak = activePrObj?.estimatedMlak ?: quote.quotedMlak,
                            lang = lang,
                            onAwardAndIssuePo = { vm.selectWinningQuoteAndIssuePo(quote) }
                        )
                    }
                }
            }

            ProcurementTab.ORDERS -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ໃບສັ່ງຊື້ (PO) & ໃບຮັບສິນຄ້າ (GRN)" else "Purchase Orders & Goods Receipt",
                        subtitle = "Each PO binds existing Module 09 reservation lock without double-charging"
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "PO Issued", "Goods Received").forEach { st ->
                            FilterChip(
                                selected = poFilter == st,
                                onClick = { poFilter = st },
                                label = { Text(st) },
                                modifier = Modifier.testTag("po_filter_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredPos, key = { it.id }) { po ->
                    PurchaseOrderCard(
                        po = po,
                        lang = lang,
                        onConfirmGrn = { vm.confirmGoodsReceipt(po) },
                        onExportPoPdf = { vm.triggerReportExport("${po.poNumber} • ${po.supplierName}", "PDF") }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProcurementHeaderBanner(
    lang: AppLanguage,
    prCount: Int,
    vendorCount: Int,
    tenderCount: Int,
    contractCount: Int,
    totalContractMlak: Double,
    onNewPrClick: () -> Unit,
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
                .background(Brush.linearGradient(listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF19426F))))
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
                            text = if (lang == AppLanguage.LO) "ຈັດຊື້-ຈັດຈ້າງ ແລະ ຄຸ້ມຄອງຜູ້ສະໜອງ LHSE" else "Procurement & Vendor Management Hub",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Requisitions • Vendor Directory • Tenders • Contracts • PO",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright
                        )
                    }
                    StatusBadge(text = "${"%.0f".format(totalContractMlak)}M CTR", toneColor = Color(0xFF34D399))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProcMetricTile(if (lang == AppLanguage.LO) "ໃບຂໍຊື້" else "PRs", "$prCount", SapphireInfo, Modifier.weight(1f))
                    ProcMetricTile(if (lang == AppLanguage.LO) "ຜູ້ສະໜອງ" else "Vendors", "$vendorCount", SovereignGoldBright, Modifier.weight(1f))
                    ProcMetricTile(if (lang == AppLanguage.LO) "ປະມູນ" else "Tenders", "$tenderCount", AmberWarning, Modifier.weight(1f))
                    ProcMetricTile(if (lang == AppLanguage.LO) "ສັນຍາ" else "Contracts", "$contractCount", Color(0xFF34D399), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onNewPrClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = SovereignNavyDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("proc_new_pr_button")
                    ) {
                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ສ້າງໃບຂໍຊື້ PR" else "New PR")
                    }
                    OutlinedButton(
                        onClick = onExportPdf,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("proc_export_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ລາຍງານ PDF" else "Export PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProcMetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            Text(value, style = MaterialTheme.typography.titleMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun NewPurchaseRequisitionForm(
    lang: AppLanguage,
    budgetLines: List<DemoBudgetLine>,
    onCancel: () -> Unit,
    onSubmit: (String, String, Double, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf("OPS-IT") }
    var estimateText by remember { mutableStateOf("65") }
    var lockBudget by remember { mutableStateOf(true) }

    val matchingBudget = budgetLines.firstOrNull { it.departmentCode == selectedDept }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ສ້າງໃບຂໍຈັດຊື້ໃໝ່ (New PR)" else "Create Purchase Requisition",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (matchingBudget != null) {
                    StatusBadge(
                        text = "Rem: ${"%.0f".format(matchingBudget.remainingMlak)}M",
                        toneColor = EmeraldOperational
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ລາຍການທີ່ຕ້ອງການຈັດຊື້" else "Item / Service Description") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pr_title_input")
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT").forEach { dept ->
                    FilterChip(
                        selected = selectedDept == dept,
                        onClick = { selectedDept = dept },
                        label = { Text(dept, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("pr_dept_$dept")
                    )
                }
            }
            OutlinedTextField(
                value = estimateText,
                onValueChange = { estimateText = it },
                label = { Text(if (lang == AppLanguage.LO) "ງົບປະມານຄາດຄະເນ (ລ້ານກີບ)" else "Estimated Budget Ceiling (M LAK)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pr_estimate_input")
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = lockBudget,
                    onCheckedChange = { lockBudget = it },
                    modifier = Modifier.testTag("pr_lock_budget_checkbox")
                )
                Text(
                    text = if (lang == AppLanguage.LO) "ຈອງງົບປະມານພະແນກທັນທີ (Module 09 Lock)" else "Reserve Department Budget Immediately (Module 09)",
                    style = MaterialTheme.typography.bodySmall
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
                        val est = estimateText.toDoubleOrNull() ?: 0.0
                        onSubmit(title, selectedDept, est, lockBudget)
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("pr_submit_button")
                ) { Text(if (lang == AppLanguage.LO) "ສົ່ງໃບຂໍຈັດຊື້" else "Submit PR") }
            }
        }
    }
}

@Composable
private fun PurchaseRequisitionCard(
    pr: DemoProcurementReq,
    quoteCount: Int,
    lang: AppLanguage,
    onOpenCompare: () -> Unit
) {
    val stageTone = when (pr.stage) {
        "Goods Receipt" -> EmeraldOperational
        "PO Issued" -> SapphireInfo
        "Comparison" -> SovereignGold
        else -> SovereignNavy
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("pr_card_${pr.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = pr.prNumber, toneColor = SovereignNavy)
                    StatusBadge(text = pr.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = pr.stage, toneColor = stageTone)
            }
            Text(pr.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Est: ${"%.1f".format(pr.estimatedMlak)}M LAK • Quotes: $quoteCount • Supplier: ${pr.supplierSelected}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (pr.budgetReserved) "Budget Lock Verified" else "Pending Budget Check",
                    toneColor = if (pr.budgetReserved) EmeraldOperational else AmberWarning
                )
                FilledTonalButton(
                    onClick = onOpenCompare,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pr_compare_btn_${pr.id}")
                ) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ປຽບທຽບ ($quoteCount)" else "Compare ($quoteCount)")
                }
            }
        }
    }
}

@Composable
private fun AddSupplierQuoteForm(
    lang: AppLanguage,
    prNumber: String,
    estimatedMlak: Double,
    onCancel: () -> Unit,
    onSubmit: (String, Double, Int, Int) -> Unit
) {
    var supplier by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("${"%.0f".format(estimatedMlak * 0.95)}") }
    var deliveryText by remember { mutableStateOf("14") }
    var techScore by remember { mutableFloatStateOf(88f) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (lang == AppLanguage.LO) "ບັນທຶກໃບສະເໜີລາຄາສຳລັບ $prNumber" else "Record Supplier Bid for $prNumber",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = supplier,
                onValueChange = { supplier = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ບໍລິສັດຜູ້ສະໜອງ" else "Supplier / Vendor Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quote_supplier_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Quoted (M LAK)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quote_price_input")
                )
                OutlinedTextField(
                    value = deliveryText,
                    onValueChange = { deliveryText = it },
                    label = { Text("Delivery (Days)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quote_days_input")
                )
            }
            Column {
                Text(
                    text = "Technical Evaluation Score: ${techScore.roundToInt()} / 100",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily
                )
                Slider(
                    value = techScore,
                    onValueChange = { techScore = it },
                    valueRange = 60f..100f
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
                        onSubmit(
                            supplier,
                            priceText.toDoubleOrNull() ?: 0.0,
                            deliveryText.toIntOrNull() ?: 14,
                            techScore.roundToInt()
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("quote_submit_button")
                ) { Text(if (lang == AppLanguage.LO) "ບັນທຶກລາຄາ" else "Save Bid") }
            }
        }
    }
}

@Composable
private fun QuotationComparisonChartCard(
    lang: AppLanguage,
    pr: DemoProcurementReq,
    quotes: List<DemoSupplierQuote>
) {
    val maxPrice = (quotes.maxOfOrNull { it.quotedMlak } ?: pr.estimatedMlak)
        .coerceAtLeast(pr.estimatedMlak) * 1.12
    val ceilingFrac = (pr.estimatedMlak / maxPrice).toFloat().coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${pr.prNumber} • ${pr.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ເພດານງົບປະມານ: ${"%.1f".format(pr.estimatedMlak)}M LAK (ເສັ້ນປະ)"
                        else "PR Budget Ceiling: ${"%.1f".format(pr.estimatedMlak)}M LAK (dashed line)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = "${quotes.size} Bids", toneColor = SapphireInfo)
            }

            quotes.forEachIndexed { idx, q ->
                val frac = (q.quotedMlak / maxPrice).toFloat().coerceIn(0.05f, 1f)
                val barColor = when {
                    q.selected || idx == 0 -> EmeraldOperational
                    q.quotedMlak > pr.estimatedMlak -> CrimsonAlert
                    else -> SovereignNavy
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${idx + 1} ${q.supplierName}",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${"%.1f".format(q.quotedMlak)}M (${"%.1f".format(q.weightedScore)} pts)",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val r = CornerRadius(h / 2f, h / 2f)
                        drawRoundRect(color = trackColor, size = Size(w, h), cornerRadius = r)
                        drawRoundRect(color = barColor, size = Size(w * frac, h), cornerRadius = r)
                        val ceilingX = w * ceilingFrac
                        drawLine(
                            color = SovereignGold,
                            start = Offset(ceilingX, 0f),
                            end = Offset(ceilingX, h),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierQuoteComparisonCard(
    rank: Int,
    quote: DemoSupplierQuote,
    prEstimateMlak: Double,
    lang: AppLanguage,
    onAwardAndIssuePo: () -> Unit
) {
    val variancePct = if (prEstimateMlak > 0.0) ((quote.quotedMlak - prEstimateMlak) / prEstimateMlak) * 100.0 else 0.0
    val underBudget = variancePct <= 0.0
    val borderTone = when {
        quote.selected -> EmeraldOperational
        rank == 1 -> SovereignGold
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (quote.selected || rank == 1) 1.5.dp else 1.dp, borderTone),
        modifier = Modifier.testTag("quote_card_${quote.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = if (quote.selected) "AWARDED" else if (rank == 1) "#1 Recommended" else "Rank #$rank",
                        toneColor = if (quote.selected) EmeraldOperational else if (rank == 1) SovereignGold else SovereignNavy
                    )
                    StatusBadge(text = quote.quoteRef, toneColor = SapphireInfo)
                }
                Text(
                    text = "${"%.1f".format(quote.weightedScore)}/100",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldOperational
                )
            }
            Text(quote.supplierName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${"%.1f".format(quote.quotedMlak)}M LAK",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(
                    text = "${if (underBudget) "" else "+"}${"%.1f".format(variancePct)}% vs Est",
                    toneColor = if (underBudget) EmeraldOperational else AmberWarning
                )
            }
            Text(
                text = "Tech ${quote.technicalScore}/100 (60%) • Comm ${quote.commercialScore}/100 (40%) • Lead: ${quote.deliveryDays}d • Warranty: ${quote.warrantyMonths}m",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!quote.selected) {
                Button(
                    onClick = onAwardAndIssuePo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (rank == 1) EmeraldOperational else SovereignNavy
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("award_quote_${quote.id}")
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ເລືອກຜູ້ສະໜອງ & ອອກ PO" else "Award Supplier & Issue PO")
                }
            }
        }
    }
}

@Composable
private fun PurchaseOrderCard(
    po: DemoPurchaseOrder,
    lang: AppLanguage,
    onConfirmGrn: () -> Unit,
    onExportPoPdf: () -> Unit
) {
    val isReceived = po.status == "Goods Received"
    val tone = if (isReceived) EmeraldOperational else SapphireInfo

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("po_card_${po.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = po.poNumber, toneColor = SovereignNavy)
                    StatusBadge(text = po.prNumber, toneColor = SovereignGold)
                }
                StatusBadge(text = po.status, toneColor = tone)
            }
            Text(po.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Supplier: ${po.supplierName} • Dept: ${po.departmentCode} • Due: ${po.deliveryDeadline}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = po.budgetLockRef, toneColor = EmeraldOperational)
                Text(
                    text = "${"%.1f".format(po.amountMlak)}M LAK",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
            if (po.goodsReceiptNote != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldOperational.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "GRN: ${po.goodsReceiptNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldOperational,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (!isReceived) {
                    Button(
                        onClick = onConfirmGrn,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("po_confirm_grn_${po.id}")
                    ) {
                        Icon(Icons.Filled.Inventory, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ຢືນຢັນຮັບສິນຄ້າ (GRN)" else "Confirm GRN")
                    }
                }
                OutlinedButton(
                    onClick = onExportPoPdf,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("po_pdf_${po.id}")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PO PDF")
                }
            }
        }
    }
}
