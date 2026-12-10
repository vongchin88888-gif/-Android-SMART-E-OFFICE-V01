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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

private enum class AssetTab(
    val label: BiText,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    REGISTRY(BiText("Registry", "ທະບຽນຊັບສິນ"), Icons.Filled.Inventory),
    DEPRECIATION(BiText("Depreciation", "ຄ່າຫຼຸ້ຍຫ້ຽນ"), Icons.Filled.TrendingDown),
    QR_AUDIT(BiText("QR Audit", "ກວດສອບ QR"), Icons.Filled.QrCodeScanner),
    WAREHOUSE(BiText("Warehouse", "ສາງພັດສະດຸ"), Icons.Filled.Warehouse),
    CUSTODY(BiText("Custody", "ການມອບໝາຍ"), Icons.Filled.SwapHoriz)
}

private val ASSET_CATEGORIES = listOf(
    "IT Infrastructure",
    "Attendance Hardware",
    "AV Equipment",
    "Fleet & Mobility"
)

private val LHSE_DEPARTMENTS = listOf("EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT")

private val PRESET_TAGS = listOf(
    "Critical",
    "Capitalized",
    "AuditReady",
    "Insured",
    "Warranty2028",
    "Security",
    "Boardroom",
    "Fleet",
    "Biometric"
)

/**
 * Module 13 — Asset Management Screen (Wireframe #18).
 * Supports Capitalized Asset Registry, interactive Category & Tag Taxonomy,
 * Departmental Custody Assignment & Transfer Tracking, and Straight-Line
 * Monthly Depreciation Batch Posting & Ledger Analytics.
 */
@Composable
fun AssetRegistryWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(AssetTab.REGISTRY) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTagFilter by remember { mutableStateOf("All") }
    var showRegisterForm by remember { mutableStateOf(false) }
    var tagDialogAssetId by remember { mutableStateOf<String?>(null) }
    var selectedCustodyAssetId by remember(state.assets) {
        mutableStateOf(state.assets.firstOrNull()?.id ?: "as-1")
    }
    var selectedDepPeriod by remember { mutableStateOf("All") }

    // Warehouse Stock Tracking UI state
    var warehouseCategoryFilter by remember { mutableStateOf("All") }
    var lowStockOnly by remember { mutableStateOf(false) }
    var showAddSkuForm by remember { mutableStateOf(false) }
    var stockMoveTarget by remember { mutableStateOf<Pair<DemoWarehouseStockItem, Boolean>?>(null) }

    BackHandler(enabled = activeTab != AssetTab.REGISTRY) {
        activeTab = AssetTab.REGISTRY
    }

    val filteredWarehouseStock = remember(state.warehouseStock, warehouseCategoryFilter, lowStockOnly) {
        state.warehouseStock.filter { item ->
            val catOk = warehouseCategoryFilter == "All" || item.category == warehouseCategoryFilter
            val lowOk = !lowStockOnly || item.isLowStock
            catOk && lowOk
        }
    }

    // Portfolio valuation roll-up
    val totalCostMlak = remember(state.assets) { state.assets.sumOf { it.purchaseCostMlak } }
    val totalNbvMlak = remember(state.assets) { state.assets.sumOf { it.bookValueMlak } }
    val totalAccDepMlak = remember(state.assets) { state.assets.sumOf { it.accumulatedDepMlak } }
    val totalMonthlyRunRate = remember(state.assets) {
        state.assets.filter { it.bookValueMlak > 0.01 }.sumOf { it.monthlyDepMlak }
    }
    val retainedRatio = if (totalCostMlak > 0.0) (totalNbvMlak / totalCostMlak).toFloat().coerceIn(0f, 1f) else 0f

    val allTags = remember(state.assets) {
        state.assets.flatMap { it.tags }.distinct().sorted()
    }

    val filteredAssets = remember(state.assets, searchQuery, selectedCategory, selectedTagFilter) {
        val q = searchQuery.trim().lowercase()
        state.assets.filter { asset ->
            val catOk = selectedCategory == "All" || asset.category == selectedCategory
            val tagOk = selectedTagFilter == "All" || asset.tags.any { it.equals(selectedTagFilter, ignoreCase = true) }
            val queryOk = q.isBlank() ||
                asset.assetTag.lowercase().contains(q) ||
                asset.name.lowercase().contains(q) ||
                asset.serialNumber.lowercase().contains(q) ||
                asset.assignedTo.lowercase().contains(q) ||
                asset.location.lowercase().contains(q) ||
                asset.departmentCode.lowercase().contains(q) ||
                asset.tags.any { it.lowercase().contains(q) }
            catOk && tagOk && queryOk
        }
    }

    val depPeriods = remember(state.depreciationLogs) {
        listOf("All") + state.depreciationLogs.map { it.period }.distinct()
    }
    val filteredDepLogs = remember(state.depreciationLogs, selectedDepPeriod) {
        state.depreciationLogs.filter { selectedDepPeriod == "All" || it.period == selectedDepPeriod }
    }
    val decBatchPosted = remember(state.depreciationLogs) {
        state.depreciationLogs.any { it.period == "2026-12" }
    }

    val tagDialogAsset = remember(state.assets, tagDialogAssetId) {
        state.assets.firstOrNull { it.id == tagDialogAssetId }
    }

    if (tagDialogAsset != null) {
        AddAssetTagDialog(
            asset = tagDialogAsset,
            lang = lang,
            onDismiss = { tagDialogAssetId = null },
            onAddTag = { rawTag ->
                vm.addTagToAsset(tagDialogAsset, rawTag)
                tagDialogAssetId = null
            }
        )
    }

    stockMoveTarget?.let { (skuItem, isIn) ->
        WarehouseStockMovementDialog(
            item = skuItem,
            isStockIn = isIn,
            lang = lang,
            onDismiss = { stockMoveTarget = null },
            onConfirm = { delta, refNote ->
                vm.adjustWarehouseStock(skuItem, delta, refNote)
                stockMoveTarget = null
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy Asset Valuation Vault Header
        item {
            AssetValuationHeaderCard(
                lang = lang,
                assetCount = state.assets.size,
                totalCostMlak = totalCostMlak,
                totalNbvMlak = totalNbvMlak,
                totalAccDepMlak = totalAccDepMlak,
                retainedRatio = retainedRatio,
                onRegisterClick = {
                    activeTab = AssetTab.REGISTRY
                    showRegisterForm = !showRegisterForm
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Enterprise Asset, QR Audit & Warehouse Inventory Ledger", "PDF")
                }
            )
        }

        // 2. Scrollable 5-Tab Sovereign Pill Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssetTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("asset_tab_${tab.name.lowercase()}")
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
            // =====================================================================
            // TAB 1: ASSET REGISTRY & CATEGORY TAGGING
            // =====================================================================
            AssetTab.REGISTRY -> {
                item {
                    AnimatedVisibility(visible = showRegisterForm) {
                        RegisterAssetFormCard(
                            lang = lang,
                            onCancel = { showRegisterForm = false },
                            onSubmit = { name, category, dept, custodian, location, cost, life, tags ->
                                vm.registerAsset(name, category, dept, custodian, location, cost, life, tags)
                                showRegisterForm = false
                            }
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("asset_search_input"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search assets") },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("asset_search_clear")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                if (lang == AppLanguage.LO) "ຄົ້ນຫາລະຫັດ, ຊື່ຊັບສິນ, ຜູ້ຮັບຜິດຊອບ ຫຼື #ແທັກ..."
                                else "Search tag, asset name, serial, custodian, or #tag..."
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Category Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val categories = listOf("All") + ASSET_CATEGORIES
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = {
                                        Text(
                                            if (cat == "All" && lang == AppLanguage.LO) "ທຸກໝວດໝູ່" else cat
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("asset_cat_chip_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        // Tag Taxonomy Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.LocalOffer,
                                contentDescription = "Filter by tag",
                                tint = SovereignGold,
                                modifier = Modifier.size(16.dp)
                            )
                            FilterChip(
                                selected = selectedTagFilter == "All",
                                onClick = { selectedTagFilter = "All" },
                                label = { Text(if (lang == AppLanguage.LO) "ທຸກແທັກ" else "All Tags") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("asset_tag_filter_all")
                            )
                            allTags.forEach { tag ->
                                FilterChip(
                                    selected = selectedTagFilter == tag,
                                    onClick = {
                                        selectedTagFilter = if (selectedTagFilter == tag) "All" else tag
                                    },
                                    label = { Text("#$tag") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("asset_tag_filter_${tag.lowercase()}")
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ທະບຽນຊັບສິນຖາວອນ (${filteredAssets.size})" else "Capitalized Asset Registry (${filteredAssets.size})",
                        subtitle = if (lang == AppLanguage.LO) "ເຊື່ອມຕໍ່ GRN ຈັດຊື້, ແທັກໝວດໝູ່ ແລະ ການມອບໝາຍ" else "Linked to Procurement GRN, Tag Taxonomy & Custody"
                    )
                }

                if (filteredAssets.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ພົບຊັບສິນທີ່ກົງກັບເງື່ອນໄຂ" else "No assets match the current filter",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedCategory = "All"
                                        selectedTagFilter = "All"
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("asset_reset_filters")
                                ) {
                                    Text(if (lang == AppLanguage.LO) "ລ້າງຕົວກອງ" else "Reset Filters")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredAssets, key = { it.id }) { asset ->
                        AssetRegistryCard(
                            asset = asset,
                            lang = lang,
                            onAddTagClick = { tagDialogAssetId = asset.id },
                            onRemoveTag = { tag -> vm.removeTagFromAsset(asset, tag) },
                            onTransferClick = {
                                selectedCustodyAssetId = asset.id
                                activeTab = AssetTab.CUSTODY
                            },
                            onDisposeClick = { vm.triggerDeleteGuardDemo(asset.assetTag) }
                        )
                    }
                }
            }

            // =====================================================================
            // TAB 2: CUSTODY & ASSIGNMENT TRACKING
            // =====================================================================
            AssetTab.CUSTODY -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ໂອນຍ້າຍຜູ້ຮັບຜິດຊອບຊັບສິນ" else "Custody & Department Handover",
                        subtitle = if (lang == AppLanguage.LO) "ບັນທຶກການມອບໝາຍ ແລະ ສົ່ງອະນຸມັດຕາມພະແນກ" else "Routes custody transfer through receiving Dept Head"
                    )
                }

                item {
                    CustodyTransferFormCard(
                        assets = state.assets,
                        selectedAssetId = selectedCustodyAssetId,
                        onSelectAsset = { selectedCustodyAssetId = it },
                        lang = lang,
                        onSubmitTransfer = { asset, dept, custodian, location, note ->
                            vm.transferAssetCustody(asset, dept, custodian, location, note)
                        }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ປະຫວັດການມອບໝາຍຊັບສິນ (${state.assetAssignments.size})" else "Custody Assignment Trail (${state.assetAssignments.size})",
                        subtitle = if (lang == AppLanguage.LO) "ບັນທຶກການຮັບ-ມອບຊັບສິນທັງໝົດ" else "Immutable audit chain of asset custody handovers"
                    )
                }

                items(state.assetAssignments, key = { it.id }) { log ->
                    CustodyLogCard(log = log, lang = lang)
                }
            }

            // =====================================================================
            // TAB 3: DEPRECIATION LOGS & ANALYTICS
            // =====================================================================
            AssetTab.DEPRECIATION -> {
                item {
                    DepreciationBatchControlCard(
                        lang = lang,
                        assetCount = state.assets.count { it.bookValueMlak > 0.01 },
                        monthlyRunRateMlak = totalMonthlyRunRate,
                        decBatchPosted = decBatchPosted,
                        onRunBatch = { vm.runMonthlyDepreciationBatch("2026-12") },
                        onExportPdf = { vm.triggerReportExport("LHSE Monthly Depreciation Schedule", "PDF") },
                        onExportExcel = { vm.triggerReportExport("LHSE Fixed Asset Depreciation Ledger", "Excel") }
                    )
                }

                item {
                    DepreciationCanvasCard(
                        assets = state.assets,
                        lang = lang
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນປະຈຳເດືອນ (${filteredDepLogs.size})" else "Depreciation Posting Ledger (${filteredDepLogs.size})",
                            subtitle = if (lang == AppLanguage.LO) "ວິທີຄິດໄລ່ແບບເສັ້ນຊື່ (Straight-Line)" else "Straight-Line monthly amortization entries"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            depPeriods.forEach { period ->
                                FilterChip(
                                    selected = selectedDepPeriod == period,
                                    onClick = { selectedDepPeriod = period },
                                    label = {
                                        Text(
                                            if (period == "All") {
                                                if (lang == AppLanguage.LO) "ທຸກງວດ" else "All Periods"
                                            } else period
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dep_period_chip_${period.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredDepLogs, key = { it.id }) { entry ->
                    DepreciationLogCard(entry = entry, lang = lang)
                }
            }
            // =====================================================================
            // TAB 3: QR CODE AUDITING
            // =====================================================================
            AssetTab.QR_AUDIT -> {
                item {
                    AssetQrAuditWorkbenchCard(
                        lang = lang,
                        assets = state.assets,
                        auditLogs = state.assetQrAuditLogs,
                        onSubmitAudit = { qrTag, cond, loc, note ->
                            vm.recordAssetQrAudit(qrTag, cond, loc, note)
                        }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ປະຫວັດການກວດສອບ QR (${state.assetQrAuditLogs.size})" else "QR Audit Log History (${state.assetQrAuditLogs.size})",
                        subtitle = if (lang == AppLanguage.LO)
                            "ບັນທຶກການກວດນັບຊັບສິນຕົວຈິງພ້ອມສະຖານທີ່ ແລະ ສະພາບ"
                        else
                            "Immutable on-site barcode verification records"
                    )
                }

                items(state.assetQrAuditLogs, key = { it.id }) { log ->
                    AssetQrAuditLogCard(log = log)
                }
            }

            // =====================================================================
            // TAB 4: WAREHOUSE STOCK TRACKING
            // =====================================================================
            AssetTab.WAREHOUSE -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຕິດຕາມສະຕັອກສາງພັດສະດຸ (Warehouse Inventory)" else "Warehouse Stock & Bin Tracking",
                        subtitle = if (lang == AppLanguage.LO)
                            "ສະແດງ ${filteredWarehouseStock.size} ຈາກ ${state.warehouseStock.size} SKU • ແຈ້ງເຕືອນສະຕັອກຕ່ຳອັດຕະໂນມັດ"
                        else
                            "Showing ${filteredWarehouseStock.size} of ${state.warehouseStock.size} SKUs • Auto reorder alerts",
                        actionLabel = if (showAddSkuForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ SKU ໃໝ່" else "+ Add SKU"),
                        onActionClick = { showAddSkuForm = !showAddSkuForm },
                        actionTag = "wh_toggle_add_sku_btn"
                    )
                }

                item {
                    WarehouseSummaryCard(lang = lang, items = state.warehouseStock)
                }

                item {
                    AnimatedVisibility(visible = showAddSkuForm) {
                        AddWarehouseSkuForm(
                            lang = lang,
                            onCancel = { showAddSkuForm = false },
                            onSubmit = { name, cat, bin, unit, qty, reorder, cost ->
                                vm.addWarehouseStockItem(name, cat, bin, unit, qty, reorder, cost)
                                showAddSkuForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = lowStockOnly,
                            onClick = { lowStockOnly = !lowStockOnly },
                            label = { Text(if (lang == AppLanguage.LO) "ໃກ້ໝົດສາງເທົ່ານັ້ນ" else "Low Stock Only", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("wh_filter_low_stock")
                        )
                        listOf("All", "IT Consumables", "Office Supplies", "Fleet Spare Parts", "Safety & Facility").forEach { cat ->
                            FilterChip(
                                selected = warehouseCategoryFilter == cat,
                                onClick = { warehouseCategoryFilter = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                items(filteredWarehouseStock, key = { it.id }) { sku ->
                    WarehouseStockCard(
                        item = sku,
                        lang = lang,
                        onStockIn = { stockMoveTarget = sku to true },
                        onIssueOut = { stockMoveTarget = sku to false }
                    )
                }
            }
        }
    }
}

@Composable
private fun AssetValuationHeaderCard(
    lang: AppLanguage,
    assetCount: Int,
    totalCostMlak: Double,
    totalNbvMlak: Double,
    totalAccDepMlak: Double,
    retainedRatio: Float,
    onRegisterClick: () -> Unit,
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
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF193C66))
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
                        text = if (lang == AppLanguage.LO) "ຄຸ້ມຄອງຊັບສິນ ແລະ ສາງພັດສະດຸ LHSE" else "ASSET & INVENTORY VAULT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ທະບຽນຊັບສິນ, QR Audit & ສາງ" else "Enterprise Asset & Stock Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SovereignGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "$assetCount ${if (lang == AppLanguage.LO) "ລາຍການ" else "Assets"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGoldBright,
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
                VaultMetricCell(
                    label = if (lang == AppLanguage.LO) "ມູນຄ່າສຸດທິ (NBV)" else "Net Book Value",
                    value = "${"%.1f".format(totalNbvMlak)}M",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                VaultMetricCell(
                    label = if (lang == AppLanguage.LO) "ມູນຄ່າຊື້ເດີມ" else "Original Cost",
                    value = "${"%.1f".format(totalCostMlak)}M",
                    accent = Color.White,
                    modifier = Modifier.weight(1f)
                )
                VaultMetricCell(
                    label = if (lang == AppLanguage.LO) "ຫຼຸ້ຍຫ້ຽນສະສົມ" else "Accum. Dep.",
                    value = "${"%.1f".format(totalAccDepMlak)}M",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ອັດຕາມູນຄ່າຄົງເຫຼືອຂອງຊັບສິນ" else "Portfolio Remaining Book Value",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "${(retainedRatio * 100).roundToInt()}% NBV",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { retainedRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SovereignGoldBright,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRegisterClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("asset_register_toggle_button")
                ) {
                    Icon(Icons.Filled.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ລົງທະບຽນຊັບສິນ" else "Register Asset",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("asset_header_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun VaultMetricCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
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

@Composable
private fun RegisterAssetFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (String, String, String, String, String, Double, Int, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ASSET_CATEGORIES.first()) }
    var dept by remember { mutableStateOf("OPS-IT") }
    var custodian by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("LHSE HQ Vientiane") }
    var costText by remember { mutableStateOf("45.0") }
    var lifeText by remember { mutableStateOf("5") }
    var tagsText by remember { mutableStateOf("Capitalized, AuditReady") }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.65f))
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
                    text = if (lang == AppLanguage.LO) "ລົງທະບຽນຊັບສິນໃໝ່ (Capitalize Asset)" else "Capitalize & Tag New Asset",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel, modifier = Modifier.testTag("register_asset_close")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close registration form")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ຊັບສິນ" else "Asset Name / Model") },
                placeholder = { Text("e.g. HP LaserJet Enterprise MFP") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_asset_name")
            )

            Text(
                text = if (lang == AppLanguage.LO) "ໝວດໝູ່ຊັບສິນ" else "Category",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ASSET_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(
                text = if (lang == AppLanguage.LO) "ພະແນກຮັບຜິດຊອບ" else "Department",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LHSE_DEPARTMENTS.forEach { code ->
                    FilterChip(
                        selected = dept == code,
                        onClick = { dept = code },
                        label = { Text(code) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text(if (lang == AppLanguage.LO) "ມູນຄ່າ (M LAK)" else "Cost (M LAK)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("register_asset_cost")
                )
                OutlinedTextField(
                    value = lifeText,
                    onValueChange = { lifeText = it },
                    label = { Text(if (lang == AppLanguage.LO) "ອາຍຸການໃຊ້ງານ (ປີ)" else "Useful Life (Yrs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("register_asset_life")
                )
            }

            OutlinedTextField(
                value = custodian,
                onValueChange = { custodian = it },
                label = { Text(if (lang == AppLanguage.LO) "ຜູ້ຮັບຜິດຊອບ (Custodian)" else "Assigned Custodian") },
                placeholder = { Text("e.g. Souksavanh Phommachanh") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_asset_custodian")
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(if (lang == AppLanguage.LO) "ສະຖານທີ່ຕັ້ງ" else "Physical Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_asset_location")
            )

            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text(if (lang == AppLanguage.LO) "ແທັກໝວດໝູ່ (ຄັ່ນດ້ວຍ ,)" else "Category Tags (comma-separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_asset_tags")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
                }
                Button(
                    onClick = {
                        val parsedCost = costText.trim().toDoubleOrNull() ?: 0.0
                        val parsedLife = lifeText.trim().toIntOrNull() ?: 5
                        val parsedTags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        onSubmit(name, category, dept, custodian, location, parsedCost, parsedLife, parsedTags)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("register_asset_submit")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກຊັບສິນ" else "Capitalize Asset")
                }
            }
        }
    }
}

@Composable
private fun AssetRegistryCard(
    asset: DemoAssetItem,
    lang: AppLanguage,
    onAddTagClick: () -> Unit,
    onRemoveTag: (String) -> Unit,
    onTransferClick: () -> Unit,
    onDisposeClick: () -> Unit
) {
    val statusTone = when {
        asset.status.contains("Pending", ignoreCase = true) -> AmberWarning
        asset.status.contains("In Use", ignoreCase = true) -> EmeraldOperational
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = asset.assetTag, toneColor = SovereignNavy)
                    StatusBadge(text = asset.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = asset.status, toneColor = statusTone)
            }

            // Title & metadata
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = asset.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${asset.category} • S/N: ${asset.serialNumber} • Acq: ${asset.acquisitionDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = MonoFontFamily
                )
            }

            // Custodian & Location pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PersonPin, contentDescription = null, tint = SovereignNavy, modifier = Modifier.size(16.dp))
                    Text(
                        text = asset.assignedTo,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = asset.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Valuation & Straight-line depreciation progress
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "NBV: ${"%.2f".format(asset.bookValueMlak)}M LAK",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                    Text(
                        text = "Cost: ${"%.1f".format(asset.purchaseCostMlak)}M • ${asset.usefulLifeYears}y (${"%.2f".format(asset.monthlyDepMlak)}M/mo)",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { asset.bookValueRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = SovereignNavy,
                    trackColor = SovereignGold.copy(alpha = 0.28f)
                )
            }

            // Interactive Category Tagging Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                asset.tags.forEach { tag ->
                    InputChip(
                        selected = false,
                        onClick = { onRemoveTag(tag) },
                        label = { Text("#$tag", style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Remove tag $tag",
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("asset_remove_tag_${asset.id}_${tag.lowercase()}")
                    )
                }
                AssistChip(
                    onClick = onAddTagClick,
                    leadingIcon = {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = SovereignGold)
                    },
                    label = { Text(if (lang == AppLanguage.LO) "ເພີ່ມແທັກ" else "Add Tag") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("asset_add_tag_${asset.id}")
                )
            }

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onTransferClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("asset_transfer_${asset.id}")
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ໂອນຍ້າຍ" else "Transfer")
                }
                OutlinedButton(
                    onClick = onDisposeClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("asset_dispose_${asset.id}")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ຈຳໜ່າຍອອກ" else "Dispose")
                }
            }
        }
    }
}

@Composable
private fun AddAssetTagDialog(
    asset: DemoAssetItem,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onAddTag: (String) -> Unit
) {
    var customTag by remember { mutableStateOf("") }
    val availablePresets = remember(asset.tags) {
        PRESET_TAGS.filter { preset -> asset.tags.none { it.equals(preset, ignoreCase = true) } }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (lang == AppLanguage.LO) "ເພີ່ມແທັກໃຫ້ ${asset.assetTag}" else "Tag Asset ${asset.assetTag}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = asset.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = customTag,
                    onValueChange = { customTag = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຊື່ແທັກໃໝ່" else "Custom Tag") },
                    placeholder = { Text("e.g. HighValue, Floor4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("asset_tag_dialog_input")
                )
                if (availablePresets.isNotEmpty()) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ແທັກມາດຕະຖານ:" else "Quick Enterprise Tags:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availablePresets.forEach { preset ->
                            SuggestionChip(
                                onClick = { onAddTag(preset) },
                                label = { Text("#$preset") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("asset_preset_tag_${preset.lowercase()}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (customTag.isNotBlank()) onAddTag(customTag) },
                enabled = customTag.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.heightIn(min = 48.dp).testTag("asset_tag_dialog_confirm")
            ) {
                Text(if (lang == AppLanguage.LO) "ເພີ່ມແທັກ" else "Add Tag")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (lang == AppLanguage.LO) "ປິດ" else "Cancel")
            }
        }
    )
}

@Composable
private fun CustodyTransferFormCard(
    assets: List<DemoAssetItem>,
    selectedAssetId: String,
    onSelectAsset: (String) -> Unit,
    lang: AppLanguage,
    onSubmitTransfer: (DemoAssetItem, String, String, String, String) -> Unit
) {
    val activeAsset = remember(assets, selectedAssetId) {
        assets.firstOrNull { it.id == selectedAssetId } ?: assets.firstOrNull()
    }
    var targetDept by remember(activeAsset?.id) { mutableStateOf(activeAsset?.departmentCode ?: "OPS-IT") }
    var newCustodian by remember(activeAsset?.id) { mutableStateOf("") }
    var newLocation by remember(activeAsset?.id) { mutableStateOf(activeAsset?.location ?: "LHSE HQ Vientiane") }
    var note by remember { mutableStateOf("") }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "1. ເລືອກຊັບສິນທີ່ຕ້ອງການໂອນຍ້າຍ" else "1. Select Asset to Transfer",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                assets.forEach { item ->
                    FilterChip(
                        selected = item.id == activeAsset?.id,
                        onClick = { onSelectAsset(item.id) },
                        label = { Text(item.assetTag, fontFamily = MonoFontFamily) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("custody_select_${item.id}")
                    )
                }
            }

            if (activeAsset != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SovereignNavy.copy(alpha = 0.06f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(activeAsset.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${if (lang == AppLanguage.LO) "ຜູ້ຮັບຜິດຊອບປັດຈຸບັນ" else "Current"}: ${activeAsset.assignedTo} (${activeAsset.departmentCode}) • ${activeAsset.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = if (lang == AppLanguage.LO) "2. ພະແນກຜູ້ຮັບມອບ" else "2. Receiving Department",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LHSE_DEPARTMENTS.forEach { dept ->
                    FilterChip(
                        selected = targetDept == dept,
                        onClick = { targetDept = dept },
                        label = { Text(dept) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("custody_dept_${dept.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = newCustodian,
                onValueChange = { newCustodian = it },
                label = { Text(if (lang == AppLanguage.LO) "ຜູ້ຮັບຜິດຊອບໃໝ່" else "Receiving Custodian / Officer") },
                placeholder = { Text("e.g. Sengdao Keomany (FIN-BDG)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custody_new_custodian_input")
            )

            OutlinedTextField(
                value = newLocation,
                onValueChange = { newLocation = it },
                label = { Text(if (lang == AppLanguage.LO) "ສະຖານທີ່ຕັ້ງໃໝ່" else "New Location / Floor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custody_new_location_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(if (lang == AppLanguage.LO) "ໝາຍເຫດການມອບ-ຮັບ" else "Handover Note / Condition") },
                placeholder = { Text("e.g. Verified serial & accessories intact") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custody_note_input")
            )

            Button(
                onClick = {
                    if (activeAsset != null) {
                        onSubmitTransfer(activeAsset, targetDept, newCustodian, newLocation, note)
                        newCustodian = ""
                        note = ""
                    }
                },
                enabled = activeAsset != null,
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("custody_transfer_submit_button")
            ) {
                Icon(Icons.Filled.AssignmentInd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.LO) "ສົ່ງຄຳຮ້ອງໂອນຍ້າຍຊັບສິນ" else "Initiate Custody Transfer",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CustodyLogCard(
    log: DemoAssetAssignmentLog,
    lang: AppLanguage
) {
    val badgeTone = when {
        log.status.contains("Active", ignoreCase = true) -> EmeraldOperational
        log.status.contains("Pending", ignoreCase = true) -> AmberWarning
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = log.assetTag, toneColor = SovereignNavy)
                    StatusBadge(text = log.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = log.status, toneColor = badgeTone)
            }

            Text(log.assetName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈາກ" else "FROM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = log.fromCustodian,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Transferred to",
                    tint = SovereignGold,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ໄປຫາ" else "TO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = log.toCustodian,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = log.transferDate,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = log.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DepreciationBatchControlCard(
    lang: AppLanguage,
    assetCount: Int,
    monthlyRunRateMlak: Double,
    decBatchPosted: Boolean,
    onRunBatch: () -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (decBatchPosted) EmeraldOperational.copy(alpha = 0.55f) else SovereignGold.copy(alpha = 0.7f))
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
                        text = if (lang == AppLanguage.LO) "ຄຳນວນຄ່າຫຼຸ້ຍຫ້ຽນປະຈຳເດືອນ (2026-12)" else "Monthly Depreciation Batch (2026-12)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Straight-Line • $assetCount depreciable assets • Est. ${"%.2f".format(monthlyRunRateMlak)}M LAK/mo",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(
                    text = if (decBatchPosted) "Posted" else "Ready",
                    toneColor = if (decBatchPosted) EmeraldOperational else AmberWarning
                )
            }

            Button(
                onClick = onRunBatch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (decBatchPosted) EmeraldOperational else SovereignNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("run_depreciation_batch_button")
            ) {
                Icon(
                    if (decBatchPosted) Icons.Filled.CheckCircle else Icons.Filled.Calculate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (decBatchPosted) {
                        if (lang == AppLanguage.LO) "ບັນທຶກງວດ 2026-12 ແລ້ວ (ກວດສອບຊ້ຳ)" else "2026-12 Batch Posted (Idempotency Guard)"
                    } else {
                        if (lang == AppLanguage.LO) "ບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນ 2026-12" else "Run 2026-12 Depreciation Batch"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dep_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export PDF")
                }
                OutlinedButton(
                    onClick = onExportExcel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dep_export_excel")
                ) {
                    Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export Excel")
                }
            }
        }
    }
}

@Composable
private fun DepreciationCanvasCard(
    assets: List<DemoAssetItem>,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ສັດສ່ວນມູນຄ່າສຸດທິ ທຽບກັບ ຄ່າຫຼຸ້ຍຫ້ຽນສະສົມ" else "Net Book Value vs. Accumulated Depreciation",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(SovereignNavy))
                    Text(if (lang == AppLanguage.LO) "ມູນຄ່າສຸດທິ (NBV)" else "Net Book Value", style = MaterialTheme.typography.labelSmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(SovereignGold))
                    Text(if (lang == AppLanguage.LO) "ຄ່າຫຼຸ້ຍຫ້ຽນສະສົມ" else "Accumulated Dep.", style = MaterialTheme.typography.labelSmall)
                }
            }

            assets.forEach { asset ->
                val nbvFrac = asset.bookValueRatio
                val depFrac = (1f - nbvFrac).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${asset.assetTag} • ${asset.name}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${"%.1f".format(asset.bookValueMlak)}M / ${"%.1f".format(asset.purchaseCostMlak)}M",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    ) {
                        val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        // Track
                        drawRoundRect(
                            color = Color(0xFFE2E8F0),
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = radius
                        )
                        val nbvWidth = size.width * nbvFrac
                        if (nbvWidth > 0f) {
                            drawRoundRect(
                                color = SovereignNavy,
                                topLeft = Offset.Zero,
                                size = Size(nbvWidth, size.height),
                                cornerRadius = radius
                            )
                        }
                        val depWidth = size.width * depFrac
                        if (depWidth > 0f) {
                            drawRoundRect(
                                color = SovereignGold,
                                topLeft = Offset(nbvWidth, 0f),
                                size = Size(depWidth, size.height),
                                cornerRadius = radius
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DepreciationLogCard(
    entry: DemoDepreciationLog,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = entry.period, toneColor = SovereignNavy)
                    StatusBadge(text = entry.assetTag, toneColor = SapphireInfo)
                }
                StatusBadge(text = entry.method, toneColor = EmeraldOperational)
            }

            Text(entry.assetName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CrimsonAlert.copy(alpha = 0.08f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄ່າຫຼຸ້ຍຫ້ຽນເດືອນ" else "Monthly Exp.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "-${"%.2f".format(entry.monthlyExpenseMlak)}M",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonAlert
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SovereignGold.copy(alpha = 0.12f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະສົມລວມ" else "Accumulated",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${"%.2f".format(entry.accumulatedMlak)}M",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldOperational.copy(alpha = 0.1f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ມູນຄ່າປິດງວດ" else "Closing NBV",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${"%.2f".format(entry.closingBookValueMlak)}M",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
            }

            Text(
                text = "${if (lang == AppLanguage.LO) "ບັນທຶກໂດຍ" else "Posted by"}: ${entry.postedBy}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
