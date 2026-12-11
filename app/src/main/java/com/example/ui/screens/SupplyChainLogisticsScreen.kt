package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private enum class ScmTab(val label: BiText, val icon: ImageVector) {
    DELIVERIES(BiText("Deliveries", "ຕິດຕາມຂົນສົ່ງ"), Icons.Filled.LocalShipping),
    WAREHOUSE_FLOW(BiText("Warehouse Flow", "ການເຄື່ອນໄຫວສາງ"), Icons.Filled.Warehouse),
    DISPATCH(BiText("Dispatch", "ຕາຕະລາງປ່ອຍລົດ"), Icons.Filled.Route),
    TURNOVER(BiText("Turnover", "ອັດຕາໝູນວຽນສາງ"), Icons.Filled.Analytics)
}

private val DELIVERY_STATUS_FILTERS = listOf("All", "Customs Hold", "In Transit", "Dispatched", "Delivered")
private val FLOW_TYPE_FILTERS = listOf("All", "Inbound Receipt", "Outbound Issue", "Inter-Depot Transfer")
private val DISPATCH_STATUS_FILTERS = listOf("All", "En Route", "Loading", "Scheduled", "Completed")
private val WAREHOUSE_ZONES = listOf(
    "Vientiane Central • Zone A1",
    "Vientiane Central • Zone B3",
    "Savannakhet Hub • Zone D1",
    "Fleet Motor Pool • Bay C2"
)

/**
 * Module 16 — Supply Chain & Logistics Management Screen.
 * Features Supplier Delivery Tracking, Warehouse Inventory Flow,
 * Logistics Dispatch Schedules, and Inventory Turnover Reports.
 */
@Composable
fun SupplyChainLogisticsWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(ScmTab.DELIVERIES) }
    var deliveryFilter by remember { mutableStateOf("All") }
    var flowFilter by remember { mutableStateOf("All") }
    var showLogFlowForm by remember { mutableStateOf(false) }
    var dispatchFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != ScmTab.DELIVERIES) {
        activeTab = ScmTab.DELIVERIES
    }

    val deliveredCount = remember(state.supplierDeliveries) {
        state.supplierDeliveries.count { it.status == "Delivered" }
    }
    val customsHoldCount = remember(state.supplierDeliveries) {
        state.supplierDeliveries.count { it.status == "Customs Hold" }
    }
    val pendingQcFlows = remember(state.warehouseFlows) {
        state.warehouseFlows.count { it.status == "Pending QC" }
    }
    val activeDispatches = remember(state.logisticsDispatches) {
        state.logisticsDispatches.count { it.status == "En Route" || it.status == "Loading" }
    }
    val avgTurnover = remember(state.inventoryTurnovers) {
        if (state.inventoryTurnovers.isNotEmpty()) {
            state.inventoryTurnovers.map { it.turnoverRatio }.average()
        } else 0.0
    }
    val otifPct = remember(state.supplierDeliveries, customsHoldCount) {
        if (state.supplierDeliveries.isNotEmpty()) {
            (((state.supplierDeliveries.size - customsHoldCount).toDouble() / state.supplierDeliveries.size) * 100.0).toInt()
        } else 100
    }

    val filteredDeliveries = remember(state.supplierDeliveries, deliveryFilter) {
        if (deliveryFilter == "All") state.supplierDeliveries
        else state.supplierDeliveries.filter { it.status == deliveryFilter }
    }
    val filteredFlows = remember(state.warehouseFlows, flowFilter) {
        if (flowFilter == "All") state.warehouseFlows
        else state.warehouseFlows.filter { it.movementType == flowFilter }
    }
    val filteredDispatches = remember(state.logisticsDispatches, dispatchFilter) {
        if (dispatchFilter == "All") state.logisticsDispatches
        else state.logisticsDispatches.filter { it.status == dispatchFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scm_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            ScmCommandHeaderCard(
                lang = lang,
                totalShipments = state.supplierDeliveries.size,
                deliveredCount = deliveredCount,
                pendingQcFlows = pendingQcFlows,
                activeDispatches = activeDispatches,
                avgTurnover = avgTurnover,
                otifPct = otifPct,
                onLogFlow = {
                    activeTab = ScmTab.WAREHOUSE_FLOW
                    showLogFlowForm = !showLogFlowForm
                },
                onOpenTurnover = { activeTab = ScmTab.TURNOVER },
                onExportPack = {
                    vm.triggerReportExport("M16 LHSE Supply Chain & Inventory Turnover Report", "PDF + XLSX")
                }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScmTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("scm_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                modifier = Modifier.size(18.dp),
                                tint = if (selected) SovereignGoldBright else SovereignNavyLight
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            ScmTab.DELIVERIES -> {
                item {
                    SupplierDeliverySummaryCard(
                        lang = lang,
                        deliveries = state.supplierDeliveries
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Inbound Supplier Deliveries (${filteredDeliveries.size})",
                            "ຕິດຕາມການຈັດສົ່ງຈາກຜູ້ສະໜອງ (${filteredDeliveries.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Cross-border dry-port customs clearance & regional depot receiving",
                            "ການແຈ້ງພາສີທ່າບົກຂ້າມແດນ ແລະ ການຮັບສິນຄ້າເຂົ້າສາງພາກພື້ນ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DELIVERY_STATUS_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = deliveryFilter == flt,
                                onClick = { deliveryFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("scm_deliv_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredDeliveries, key = { it.id }) { delivery ->
                    SupplierDeliveryCard(
                        lang = lang,
                        delivery = delivery,
                        onAdvance = { vm.advanceSupplierDelivery(delivery) }
                    )
                }
            }

            ScmTab.WAREHOUSE_FLOW -> {
                item {
                    WarehouseFlowOverviewCard(
                        lang = lang,
                        flows = state.warehouseFlows
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Warehouse Inventory Flow (${filteredFlows.size})",
                            "ການເຄື່ອນໄຫວສິນຄ້າໃນສາງ (${filteredFlows.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Inbound receipts, outbound requisitions & inter-depot transfers",
                            "ການຮັບເຂົ້າ, ເບີກຈ່າຍອອກ ແລະ ໂອນຍ້າຍລະຫວ່າງສາງ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FLOW_TYPE_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = flowFilter == flt,
                                onClick = { flowFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("scm_flow_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showLogFlowForm) {
                        LogWarehouseFlowFormCard(
                            lang = lang,
                            onDismiss = { showLogFlowForm = false },
                            onSubmit = { sku, name, zone, type, qty ->
                                vm.logWarehouseFlowMovement(sku, name, zone, type, qty)
                                showLogFlowForm = false
                            }
                        )
                    }
                }

                items(filteredFlows, key = { it.id }) { movement ->
                    WarehouseFlowCard(
                        lang = lang,
                        movement = movement,
                        onVerifyQc = { vm.verifyWarehouseFlow(movement) }
                    )
                }
            }

            ScmTab.DISPATCH -> {
                item {
                    DispatchScheduleOverviewCard(
                        lang = lang,
                        dispatches = state.logisticsDispatches
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Logistics Dispatch Schedule (${filteredDispatches.size})",
                            "ຕາຕະລາງປ່ອຍລົດຂົນສົ່ງ (${filteredDispatches.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Trunk-route freight corridors, vehicle assignments & payload status",
                            "ເສັ້ນທາງຂົນສົ່ງຫຼັກ, ການຈັດລົດ-ຄົນຂັບ ແລະ ສະຖານະການໂຫຼດສິນຄ້າ"
                        ).get(lang)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DISPATCH_STATUS_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = dispatchFilter == flt,
                                onClick = { dispatchFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("scm_disp_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredDispatches, key = { it.id }) { dispatch ->
                    LogisticsDispatchCard(
                        lang = lang,
                        dispatch = dispatch,
                        onAdvance = { vm.advanceLogisticsDispatch(dispatch) }
                    )
                }
            }

            ScmTab.TURNOVER -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Inventory Turnover & Velocity Reports",
                            "ລາຍງານອັດຕາໝູນວຽນສິນຄ້າຄົງຄັງ"
                        ).get(lang),
                        subtitle = BiText(
                            "Annualized turnover ratio vs targets, Days on Hand & stockout risk",
                            "ອັດຕາໝູນວຽນຕໍ່ປີທຽບເປົ້າໝາຍ, ຈຳນວນວັນຄ້າງສາງ & ຄວາມສ່ຽງຂາດສິນຄ້າ"
                        ).get(lang)
                    )
                }

                item {
                    InventoryTurnoverChartCard(
                        lang = lang,
                        metrics = state.inventoryTurnovers
                    )
                }

                items(state.inventoryTurnovers, key = { it.id }) { metric ->
                    InventoryTurnoverCategoryCard(lang = lang, metric = metric)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ScmCommandHeaderCard(
    lang: AppLanguage,
    totalShipments: Int,
    deliveredCount: Int,
    pendingQcFlows: Int,
    activeDispatches: Int,
    avgTurnover: Double,
    otifPct: Int,
    onLogFlow: () -> Unit,
    onOpenTurnover: () -> Unit,
    onExportPack: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF133A56))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("MODULE 16 • SUPPLY CHAIN & LOGISTICS", "ໂມດູນ 16 • ຕ່ອງໂສ້ການສະໜອງ & ໂລຈິສຕິກ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BiText("Logistics Control Tower", "ຫໍບັນຊາການຂົນສົ່ງ & ສາງສິນຄ້າ").get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BiText(
                                "Vientiane • Thanaleng Dry Port • Savannakhet • Nam Ngum",
                                "ນະຄອນຫຼວງວຽງຈັນ • ທ່າບົກທ່ານາແລ້ງ • ສະຫວັນນະເຂດ • ນ້ຳງື່ມ"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldOperational.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, EmeraldOperational)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$otifPct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "OTIF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScmHeroKpiTile(
                        label = BiText("Delivered", "ສົ່ງແລ້ວ").get(lang),
                        value = "$deliveredCount/$totalShipments",
                        accent = EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    ScmHeroKpiTile(
                        label = BiText("Pending QC", "ລໍຖ້າ QC").get(lang),
                        value = "$pendingQcFlows",
                        accent = if (pendingQcFlows > 0) AmberWarningContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    ScmHeroKpiTile(
                        label = BiText("Active Runs", "ກຳລັງແລ່ນ").get(lang),
                        value = "$activeDispatches",
                        accent = SapphireInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    ScmHeroKpiTile(
                        label = BiText("Avg Turns", "ໝູນວຽນ").get(lang),
                        value = "${String.format("%.1f", avgTurnover)}x",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLogFlow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = SovereignNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("scm_log_flow_cta")
                    ) {
                        Icon(Icons.Filled.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = BiText("Log Flow", "ບັນທຶກສາງ").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenTurnover,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("scm_turnover_cta")
                    ) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Turnover", "ໝູນວຽນ").get(lang), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onExportPack,
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("scm_export_pdf_cta")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export Logistics Report", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScmHeroKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SupplierDeliverySummaryCard(
    lang: AppLanguage,
    deliveries: List<DemoSupplierDelivery>
) {
    val inTransit = deliveries.count { it.status == "In Transit" || it.status == "Dispatched" }
    val customsHold = deliveries.count { it.status == "Customs Hold" }
    val delivered = deliveries.count { it.status == "Delivered" }
    val avgPct = if (deliveries.isNotEmpty()) deliveries.map { it.progressPct }.average().toInt() else 0

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText("Inbound Freight Pipeline", "ສະຖານະການຂົນສົ່ງຂາເຂົ້າ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$avgPct% Avg",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
            LinearProgressIndicator(
                progress = { (avgPct / 100f).coerceIn(0f, 1f) },
                color = EmeraldOperational,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "In Transit: $inTransit", toneColor = SapphireInfo)
                StatusBadge(text = "Customs Hold: $customsHold", toneColor = if (customsHold > 0) CrimsonAlert else EmeraldOperational)
                StatusBadge(text = "Delivered: $delivered", toneColor = EmeraldOperational)
            }
        }
    }
}

@Composable
private fun SupplierDeliveryCard(
    lang: AppLanguage,
    delivery: DemoSupplierDelivery,
    onAdvance: () -> Unit
) {
    val tone = when (delivery.status) {
        "Delivered" -> EmeraldOperational
        "Customs Hold" -> CrimsonAlert
        "In Transit" -> SapphireInfo
        else -> AmberWarning
    }
    val actionLabel = when (delivery.status) {
        "Dispatched" -> BiText("Mark In Transit (Border Crossed)", "ອັບເດດ: ກຳລັງຂົນສົ່ງ").get(lang)
        "Customs Hold" -> BiText("Clear Customs & Release Freight", "ອະນຸມັດຜ່ານດ່ານພາສີ").get(lang)
        "In Transit" -> BiText("Confirm Depot Delivery Receipt", "ຢືນຢັນຮັບສິນຄ້າເຂົ້າສາງ").get(lang)
        else -> null
    }
    val activeStep = when (delivery.status) {
        "Dispatched" -> 1
        "Customs Hold" -> 2
        "In Transit" -> 3
        else -> 4
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (delivery.status == "Customs Hold") 1.5.dp else 1.dp,
            color = if (delivery.status == "Customs Hold") CrimsonAlert.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_delivery_card_${delivery.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignNavyContainer
                    ) {
                        Text(
                            text = delivery.shipmentCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = delivery.poRef,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavyLight
                    )
                }
                StatusBadge(text = delivery.status, toneColor = tone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = delivery.supplierName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = delivery.itemSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Route & ETA strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${delivery.originHub} → ${delivery.destinationDepot}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ETA ${delivery.etaDate}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy
                    )
                }
            }

            // 4-Stage Visual Delivery Stepper
            val steps = listOf("Disp.", "Customs", "Transit", "Depot")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { idx, lbl ->
                    val stepNum = idx + 1
                    val reached = stepNum <= activeStep
                    val dotColor = when {
                        stepNum == 2 && delivery.status == "Customs Hold" -> CrimsonAlert
                        reached -> EmeraldOperational
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (idx < steps.lastIndex) {
                        HorizontalDivider(
                            color = if (stepNum < activeStep) EmeraldOperational else MaterialTheme.colorScheme.outlineVariant,
                            thickness = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            if (actionLabel != null) {
                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (delivery.status == "Customs Hold") AmberWarning else SovereignNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("scm_delivery_advance_${delivery.id}")
                ) {
                    Icon(
                        imageVector = if (delivery.status == "In Transit") Icons.Filled.Inventory else Icons.Filled.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WarehouseFlowOverviewCard(
    lang: AppLanguage,
    flows: List<DemoWarehouseFlowMovement>
) {
    val inboundUnits = flows.filter { it.movementType == "Inbound Receipt" }.sumOf { it.quantity }
    val outboundUnits = flows.filter { it.movementType == "Outbound Issue" }.sumOf { it.quantity }
    val transferUnits = flows.filter { it.movementType == "Inter-Depot Transfer" }.sumOf { it.quantity }
    val pendingQc = flows.count { it.status == "Pending QC" }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText("Warehouse Stock Flow Summary", "ສະຫຼຸບການເຂົ້າ-ອອກສາງ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = if (pendingQc > 0) "$pendingQc Pending QC" else "All Posted",
                    toneColor = if (pendingQc > 0) AmberWarning else EmeraldOperational
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BiText("Inbound", "ຮັບເຂົ້າສາງ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "+$inboundUnits",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOperational
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BiText("Transfers", "ໂອນລະຫວ່າງສາງ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "⇄ $transferUnits",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SapphireInfo
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BiText("Outbound", "ເບີກຈ່າຍອອກ").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "-$outboundUnits",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonAlert
                    )
                }
            }
        }
    }
}

@Composable
private fun LogWarehouseFlowFormCard(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (skuCode: String, itemName: String, zone: String, movementType: String, quantity: Int) -> Unit
) {
    var skuCode by remember { mutableStateOf("SKU-ELC-512") }
    var itemName by remember { mutableStateOf("") }
    var selectedZone by remember { mutableStateOf(WAREHOUSE_ZONES.first()) }
    var selectedType by remember { mutableStateOf("Inbound Receipt") }
    var qtyText by remember { mutableStateOf("20") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_log_flow_form")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText("Log Warehouse Inventory Flow", "ບັນທຶກການເຄື່ອນໄຫວສິນຄ້າສາງ").get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close warehouse flow form")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FLOW_TYPE_FILTERS.filter { it != "All" }.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = skuCode,
                    onValueChange = { skuCode = it },
                    label = { Text("SKU") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("scm_flow_sku_input")
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(BiText("Qty", "ຈຳນວນ").get(lang)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("scm_flow_qty_input")
                )
            }

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text(BiText("Item / Spare Part Name", "ຊື່ສິນຄ້າ / ອາໄຫຼ່").get(lang)) },
                placeholder = { Text("e.g. High-Voltage Circuit Breaker Coil Kit") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scm_flow_name_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WAREHOUSE_ZONES.forEach { z ->
                    FilterChip(
                        selected = selectedZone == z,
                        onClick = { selectedZone = z },
                        label = { Text(z, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(BiText("Cancel", "ຍົກເລີກ").get(lang))
                }
                Button(
                    onClick = {
                        onSubmit(skuCode, itemName, selectedZone, selectedType, qtyText.toIntOrNull() ?: 10)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("scm_flow_submit_btn")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Post Movement", "ບັນທຶກການເຄື່ອນໄຫວ").get(lang))
                }
            }
        }
    }
}

@Composable
private fun WarehouseFlowCard(
    lang: AppLanguage,
    movement: DemoWarehouseFlowMovement,
    onVerifyQc: () -> Unit
) {
    val (qtyPrefix, typeTone) = when (movement.movementType) {
        "Inbound Receipt" -> "+" to EmeraldOperational
        "Outbound Issue" -> "-" to CrimsonAlert
        else -> "⇄ " to SapphireInfo
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scm_flow_card_${movement.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SovereignNavyContainer
                    ) {
                        Text(
                            text = movement.movementCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = movement.movementType, toneColor = typeTone)
                }
                StatusBadge(
                    text = movement.status,
                    toneColor = if (movement.status == "Posted") EmeraldOperational else AmberWarning
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movement.itemName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${movement.skuCode} • ${movement.warehouseZone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = typeTone.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, typeTone.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$qtyPrefix${movement.quantity} ${movement.unit}",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = typeTone,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${movement.timestampLabel} • ${movement.handledBy}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${BiText("Stock After", "ຄົງເຫຼືອ").get(lang)}: ${movement.stockAfter}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }

            if (movement.status == "Pending QC") {
                Button(
                    onClick = onVerifyQc,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("scm_flow_verify_${movement.id}")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText("Verify QC & Post to Inventory Ledger", "ຢັ້ງຢືນ QC ແລະ ບັນທຶກຍອດສາງ").get(lang),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
