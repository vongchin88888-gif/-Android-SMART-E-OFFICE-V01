package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class AssetIntelTab(val label: BiText, val icon: ImageVector) {
    PREDICTIVE(BiText("Predictive Maint.", "ຄາດຄະເນບຳລຸງ"), Icons.Filled.BuildCircle),
    HEATMAP(BiText("Utilization Map", "ແຜນທີ່ການນຳໃຊ້"), Icons.Filled.GridView),
    DEPRECIATION(BiText("Depreciation", "ຄ່າຫຼຸ້ຍຫ້ຽນ"), Icons.Filled.AutoGraph),
    AUTO_AUDIT(BiText("Auto Audit", "ບັນທຶກກວດສອບ"), Icons.Filled.VerifiedUser)
}

private val PREDICTIVE_FILTERS = listOf("All", "Critical", "High", "Work Order Queued", "Mitigated")
private val HEATMAP_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
private val AUTO_AUDIT_FILTERS = listOf("All", "Escalated", "Pending Review", "Auto-Verified")

/**
 * Module 17 — Enterprise Asset Intelligence & Analytics Screen.
 * Features Predictive Maintenance Forecasts, Utilization Rate Heatmaps,
 * Asset Lifecycle Depreciation Charts, and Automated Audit Logging.
 */
@Composable
fun AssetIntelligenceWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(AssetIntelTab.PREDICTIVE) }
    var predictiveFilter by remember { mutableStateOf("All") }
    var auditFilter by remember { mutableStateOf("All") }

    BackHandler(enabled = activeTab != AssetIntelTab.PREDICTIVE) {
        activeTab = AssetIntelTab.PREDICTIVE
    }

    val avgHealthPct = remember(state.predictiveForecasts) {
        if (state.predictiveForecasts.isNotEmpty()) {
            state.predictiveForecasts.map { it.healthScorePct }.average().toInt()
        } else 100
    }
    val highRiskCount = remember(state.predictiveForecasts) {
        state.predictiveForecasts.count { it.failureRiskPct >= 50 && it.status != "Mitigated" }
    }
    val avgUtilPct = remember(state.assetUtilizations) {
        if (state.assetUtilizations.isNotEmpty()) {
            state.assetUtilizations.map { it.avgUtilizationPct }.average().toInt()
        } else 0
    }
    val totalBookMlak = remember(state.assetLifecycleCurves) {
        state.assetLifecycleCurves.sumOf { it.currentBookMlak }
    }
    val escalatedAuditCount = remember(state.assetAutoAuditLogs) {
        state.assetAutoAuditLogs.count { it.verificationState == "Escalated" }
    }

    val filteredForecasts = remember(state.predictiveForecasts, predictiveFilter) {
        when (predictiveFilter) {
            "All" -> state.predictiveForecasts
            "Critical", "High" -> state.predictiveForecasts.filter { it.priority == predictiveFilter }
            else -> state.predictiveForecasts.filter { it.status == predictiveFilter }
        }
    }
    val filteredAuditLogs = remember(state.assetAutoAuditLogs, auditFilter) {
        if (auditFilter == "All") state.assetAutoAuditLogs
        else state.assetAutoAuditLogs.filter { it.verificationState == auditFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("aia_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }

        item {
            AssetIntelCommandHeaderCard(
                lang = lang,
                avgHealthPct = avgHealthPct,
                highRiskCount = highRiskCount,
                avgUtilPct = avgUtilPct,
                totalBookMlak = totalBookMlak,
                autoLogCount = state.assetAutoAuditLogs.size,
                escalatedAuditCount = escalatedAuditCount,
                onRunSweep = {
                    activeTab = AssetIntelTab.AUTO_AUDIT
                    vm.runAutomatedAssetAuditScan()
                },
                onOpenDepreciation = { activeTab = AssetIntelTab.DEPRECIATION },
                onExportPack = {
                    vm.triggerReportExport("M17 LHSE Enterprise Asset Intelligence Report", "PDF + XLSX")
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
                AssetIntelTab.entries.forEach { tab ->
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
                            .testTag("aia_tab_${tab.name.lowercase()}")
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
            AssetIntelTab.PREDICTIVE -> {
                item {
                    PredictiveMaintenanceSummaryCard(
                        lang = lang,
                        forecasts = state.predictiveForecasts
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Predictive Maintenance Forecasts (${filteredForecasts.size})",
                            "ການຄາດຄະເນການບຳລຸງຮັກສາ (${filteredForecasts.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Sensor telemetry RUL predictions, failure probability & preventive dispatch",
                            "ການວິເຄາະອາຍຸການໃຊ້ງານທີ່ເຫຼືອ (RUL), ຄວາມສ່ຽງຂັດຂ້ອງ & ໃບສັ່ງສ້ອມແປງ"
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
                        PREDICTIVE_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = predictiveFilter == flt,
                                onClick = { predictiveFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("aia_pred_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredForecasts, key = { it.id }) { forecast ->
                    PredictiveForecastCard(
                        lang = lang,
                        forecast = forecast,
                        onDispatchWorkOrder = { vm.dispatchPredictiveWorkOrder(forecast) }
                    )
                }
            }

            AssetIntelTab.HEATMAP -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Equipment Utilization Rate Heatmap",
                            "ແຜນທີ່ຄວາມຮ້ອນອັດຕາການນຳໃຊ້ອຸປະກອນ"
                        ).get(lang),
                        subtitle = BiText(
                            "5-day weekday load intensity across critical LHSE infrastructure fleets",
                            "ຄວາມໜາແໜ້ນການນຳໃຊ້ 5 ວັນເຮັດວຽກຂອງອຸປະກອນຫຼັກ LHSE"
                        ).get(lang)
                    )
                }

                item {
                    UtilizationHeatmapMatrixCard(
                        lang = lang,
                        rows = state.assetUtilizations
                    )
                }

                items(state.assetUtilizations, key = { it.id }) { row ->
                    AssetUtilizationRowCard(
                        lang = lang,
                        row = row,
                        onRebalance = { vm.rebalanceAssetUtilization(row) }
                    )
                }
            }

            AssetIntelTab.DEPRECIATION -> {
                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Asset Lifecycle Depreciation Curves",
                            "ກຣາຟຄ່າຫຼຸ້ຍຫ້ຽນຕະຫຼອດອາຍຸຊັບສິນ"
                        ).get(lang),
                        subtitle = BiText(
                            "Straight-Line & Double-Declining book value trajectories vs salvage floor",
                            "ເສັ້ນໂຄ້ງມູນຄ່າທາງບັນຊີແບບເສັ້ນຊື່ & ຍອດຫຼຸດລົງທຽບມູນຄ່າຊາກ"
                        ).get(lang)
                    )
                }

                item {
                    AssetLifecycleDepreciationChartCard(
                        lang = lang,
                        curves = state.assetLifecycleCurves
                    )
                }

                items(state.assetLifecycleCurves, key = { it.id }) { curve ->
                    AssetLifecycleBreakdownCard(lang = lang, curve = curve)
                }
            }

            AssetIntelTab.AUTO_AUDIT -> {
                item {
                    AutomatedAuditStatusBannerCard(
                        lang = lang,
                        logs = state.assetAutoAuditLogs,
                        onRunSweep = { vm.runAutomatedAssetAuditScan() }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = BiText(
                            "Automated Equipment Audit Stream (${filteredAuditLogs.size})",
                            "ບັນທຶກກວດສອບຊັບສິນອັດຕະໂນມັດ (${filteredAuditLogs.size})"
                        ).get(lang),
                        subtitle = BiText(
                            "Cryptographically hashed RFID, IoT sensor & GL depreciation events",
                            "ເຫດການຈາກ RFID, ເຊັນເຊີ IoT ແລະ ການລົງບັນຊີຄ່າຫຼຸ້ຍຫ້ຽນພ້ອມລະຫັດ SHA-256"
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
                        AUTO_AUDIT_FILTERS.forEach { flt ->
                            FilterChip(
                                selected = auditFilter == flt,
                                onClick = { auditFilter = flt },
                                label = { Text(flt, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("aia_audit_filter_${flt.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredAuditLogs, key = { it.id }) { log ->
                    AssetAutoAuditLogCard(
                        lang = lang,
                        log = log,
                        onVerify = { vm.verifyAssetAutoAudit(log, "Auto-Verified") },
                        onEscalate = { vm.verifyAssetAutoAudit(log, "Escalated") }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AssetIntelCommandHeaderCard(
    lang: AppLanguage,
    avgHealthPct: Int,
    highRiskCount: Int,
    avgUtilPct: Int,
    totalBookMlak: Double,
    autoLogCount: Int,
    escalatedAuditCount: Int,
    onRunSweep: () -> Unit,
    onOpenDepreciation: () -> Unit,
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
                        listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF153862))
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
                            text = BiText("MODULE 17 • ASSET INTELLIGENCE & ANALYTICS", "ໂມດູນ 17 • ວິເຄາະອັດສະລິຍະຊັບສິນ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BiText("Equipment Telemetry Hub", "ສູນວິເຄາະຊັບສິນອຸປະກອນອົງກອນ").get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BiText(
                                "Predictive RUL • Heatmap Load • Lifecycle Valuation • Auto-Audit",
                                "ຄາດຄະເນບຳລຸງ • ແຜນທີ່ການນຳໃຊ້ • ຄ່າຫຼຸ້ຍຫ້ຽນ • ກວດສອບອັດຕະໂນມັດ"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (avgHealthPct >= 75) EmeraldOperational.copy(alpha = 0.25f) else AmberWarning.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, if (avgHealthPct >= 75) EmeraldOperational else SovereignGoldBright)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$avgHealthPct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = BiText("Health", "ສຸຂະພາບ").get(lang),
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
                    AiaHeroKpiTile(
                        label = BiText("At Risk", "ສ່ຽງສູງ").get(lang),
                        value = "$highRiskCount",
                        accent = if (highRiskCount > 0) CrimsonContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AiaHeroKpiTile(
                        label = BiText("Avg Util", "ການນຳໃຊ້").get(lang),
                        value = "$avgUtilPct%",
                        accent = SapphireInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AiaHeroKpiTile(
                        label = BiText("Book Val", "ມູນຄ່າບັນຊີ").get(lang),
                        value = "${String.format("%.1f", totalBookMlak / 1000.0)}B",
                        accent = SovereignGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    AiaHeroKpiTile(
                        label = BiText("Auto Logs", "ບັນທຶກ").get(lang),
                        value = "$autoLogCount",
                        accent = if (escalatedAuditCount > 0) AmberWarningContainer else EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRunSweep,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = SovereignNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .testTag("aia_run_sweep_cta")
                    ) {
                        Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = BiText("Audit Sweep", "ກວດອັດຕະໂນມັດ").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDepreciation,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("aia_open_depr_cta")
                    ) {
                        Icon(Icons.Filled.AutoGraph, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Curves", "ກຣາຟ").get(lang), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onExportPack,
                        border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGoldBright),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("aia_export_pdf_cta")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export Asset Intelligence PDF", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiaHeroKpiTile(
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
private fun PredictiveMaintenanceSummaryCard(
    lang: AppLanguage,
    forecasts: List<DemoPredictiveMaintForecast>
) {
    val criticalCount = forecasts.count { it.priority == "Critical" && it.status != "Mitigated" }
    val queuedCount = forecasts.count { it.status == "Work Order Queued" }
    val minRul = forecasts.filter { it.status != "Mitigated" }.minOfOrNull { it.remainingUsefulDays } ?: 180
    val avgHealth = if (forecasts.isNotEmpty()) forecasts.map { it.healthScorePct }.average().toInt() else 100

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
                    text = BiText("Fleet Reliability & Shortest RUL", "ຄວາມໜ້າເຊື່ອຖື ແລະ ອາຍຸ RUL ສັ້ນສຸດ").get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "Min RUL: ${minRul}d",
                    toneColor = if (minRul <= 25) CrimsonAlert else EmeraldOperational
                )
            }
            LinearProgressIndicator(
                progress = { (avgHealth / 100f).coerceIn(0f, 1f) },
                color = if (avgHealth >= 75) EmeraldOperational else AmberWarning,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(5.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(text = "Critical: $criticalCount", toneColor = if (criticalCount > 0) CrimsonAlert else EmeraldOperational)
                StatusBadge(text = "WO Queued: $queuedCount", toneColor = SapphireInfo)
                StatusBadge(text = "Avg Health: $avgHealth%", toneColor = SovereignNavy)
            }
        }
    }
}

@Composable
private fun PredictiveForecastCard(
    lang: AppLanguage,
    forecast: DemoPredictiveMaintForecast,
    onDispatchWorkOrder: () -> Unit
) {
    val priorityTone = when (forecast.priority) {
        "Critical" -> CrimsonAlert
        "High" -> AmberWarning
        "Moderate" -> SapphireInfo
        else -> EmeraldOperational
    }
    val healthTone = when {
        forecast.healthScorePct >= 85 -> EmeraldOperational
        forecast.healthScorePct >= 65 -> AmberWarning
        else -> CrimsonAlert
    }
    val riskTone = when {
        forecast.failureRiskPct >= 65 -> CrimsonAlert
        forecast.failureRiskPct >= 40 -> AmberWarning
        else -> EmeraldOperational
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (forecast.priority == "Critical" && forecast.status != "Mitigated") 1.5.dp else 1.dp,
            color = if (forecast.priority == "Critical" && forecast.status != "Mitigated") CrimsonAlert.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_forecast_card_${forecast.id}")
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
                            text = forecast.assetTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StatusBadge(text = forecast.priority, toneColor = priorityTone)
                }
                StatusBadge(
                    text = forecast.status,
                    toneColor = if (forecast.status == "Mitigated") EmeraldOperational else SapphireInfo
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = forecast.assetName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${forecast.assetClass} • ${forecast.siteLocation} • RUL: ${forecast.remainingUsefulDays}d",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Sensor anomaly callout
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = priorityTone.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, priorityTone.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sensors,
                        contentDescription = null,
                        tint = priorityTone,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = forecast.sensorTrigger,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Dual Health Score vs Failure Probability meters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = BiText("Health Score", "ສຸຂະພາບ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${forecast.healthScorePct}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = healthTone
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        drawRoundRect(color = trackColor, size = size, cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))
                        drawRoundRect(
                            color = healthTone,
                            size = Size(size.width * (forecast.healthScorePct / 100f).coerceIn(0f, 1f), size.height),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = BiText("Failure Risk", "ຄວາມສ່ຽງ").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${forecast.failureRiskPct}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = riskTone
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        drawRoundRect(color = trackColor, size = size, cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))
                        drawRoundRect(
                            color = riskTone,
                            size = Size(size.width * (forecast.failureRiskPct / 100f).coerceIn(0f, 1f), size.height),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }

            Text(
                text = "${BiText("Action", "ແນະນຳ").get(lang)}: ${forecast.recommendedAction}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (forecast.status != "Mitigated") {
                val isQueued = forecast.status == "Work Order Queued"
                Button(
                    onClick = onDispatchWorkOrder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isQueued) EmeraldOperational else SovereignNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("aia_forecast_action_${forecast.id}")
                ) {
                    Icon(
                        imageVector = if (isQueued) Icons.Filled.CheckCircle else Icons.Filled.Engineering,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isQueued) {
                            BiText("Complete Preventive Service (Mitigate)", "ປິດງານບຳລຸງຮັກສາສຳເລັດ").get(lang)
                        } else {
                            BiText("Dispatch Preventive Work Order", "ອອກໃບສັ່ງບຳລຸງຮັກສາລ່ວງໜ້າ").get(lang)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun UtilizationHeatmapMatrixCard(
    lang: AppLanguage,
    rows: List<DemoAssetUtilizationRow>
) {
    var selectedRowId by remember(rows) { mutableStateOf(rows.firstOrNull()?.id) }
    val selectedRow = rows.firstOrNull { it.id == selectedRowId } ?: rows.firstOrNull()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_heatmap_matrix_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = BiText("WEEKLY UTILIZATION HEATMAP", "ແຜນທີ່ຄວາມໜາແໜ້ນການນຳໃຊ້").get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = BiText("Mon–Fri Equipment Load (%)", "ພາລະການນຳໃຊ້ ຈັນ–ສຸກ (%)").get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = "5×5 Matrix", toneColor = SovereignGoldBright)
            }

            // Heatmap color legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeatmapLegendPill(SapphireInfo, "<45% Low")
                HeatmapLegendPill(EmeraldOperational, "45–84% Opt")
                HeatmapLegendPill(AmberWarning, "85–92% High")
                HeatmapLegendPill(CrimsonAlert, ">92% Peak")
            }

            // Column headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BiText("FLEET GROUP", "ກຸ່ມອຸປະກອນ").get(lang),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.width(88.dp)
                )
                HEATMAP_DAYS.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Matrix rows
            rows.forEach { row ->
                val isSelected = row.id == selectedRow?.id
                Surface(
                    onClick = { selectedRowId = row.id },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, SovereignGoldBright) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("aia_heatmap_row_${row.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Column(modifier = Modifier.width(84.dp)) {
                            Text(
                                text = row.assetGroupCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SovereignGoldBright else Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "Avg ${row.avgUtilizationPct}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.68f)
                            )
                        }
                        row.weeklySlotsPct.take(5).forEach { pct ->
                            val cellColor = heatmapCellColor(pct)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(cellColor)
                            ) {
                                Text(
                                    text = "$pct",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (selectedRow != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedRow.groupName,
                                style = MaterialTheme.typography.labelLarge,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Peak ${selectedRow.peakLoadPct}% • Idle ${selectedRow.idleHoursWeek}h/wk • ${selectedRow.departmentCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        StatusBadge(
                            text = selectedRow.status,
                            toneColor = utilizationStatusColor(selectedRow.status)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatmapLegendPill(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun AssetUtilizationRowCard(
    lang: AppLanguage,
    row: DemoAssetUtilizationRow,
    onRebalance: () -> Unit
) {
    val statusTone = utilizationStatusColor(row.status)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aia_util_card_${row.id}")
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
                            text = row.assetGroupCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = OnSovereignNavyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = row.departmentCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavyLight
                    )
                }
                StatusBadge(text = row.status, toneColor = statusTone)
            }

            Text(
                text = row.groupName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${BiText("Avg", "ສະເລ່ຍ").get(lang)}: ${row.avgUtilizationPct}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = statusTone
                )
                Text(
                    text = "${BiText("Peak", "ສູງສຸດ").get(lang)}: ${row.peakLoadPct}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${BiText("Idle", "ວ່າງ").get(lang)}: ${row.idleHoursWeek}h/wk",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (row.status != "Optimal") {
                OutlinedButton(
                    onClick = onRebalance,
                    border = BorderStroke(1.dp, statusTone),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = statusTone),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("aia_util_rebalance_${row.id}")
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (row.status == "Over-Utilized") {
                            BiText("Rebalance Peak Load to Optimal Band", "ປັບຫຼຸດພາລະວຽກເກີນເພດານ").get(lang)
                        } else {
                            BiText("Reallocate Idle Fleet Capacity", "ຈັດສັນອຸປະກອນວ່າງໃຫ້ເກີດປະໂຫຍດ").get(lang)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun heatmapCellColor(pct: Int): Color = when {
    pct > 92 -> CrimsonAlert
    pct >= 85 -> AmberWarning
    pct >= 45 -> EmeraldOperational
    else -> SapphireInfo
}

private fun utilizationStatusColor(status: String): Color = when (status) {
    "Optimal" -> EmeraldOperational
    "Over-Utilized" -> CrimsonAlert
    else -> SapphireInfo
}
