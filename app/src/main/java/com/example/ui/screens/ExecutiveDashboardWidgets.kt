package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

private data class QuickLauncherItem(
    val id: String,
    val label: BiText,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

private val ANNOUNCEMENT_CATEGORIES = listOf(
    "Executive Directive",
    "Governance",
    "HR & Welfare",
    "IT & Security"
)

/**
 * Tactile Quick-Action Launcher grid for Lao State Enterprise Holding executives & staff.
 */
@Composable
fun ExecutiveQuickActionLauncher(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    columns: Int
) {
    val lang = state.language
    val pendingApprovals = state.approvals.count { it.status == "Pending" }
    val availableVehicles = state.vehicles.count { it.status == "Available" }
    val totalRemaining = state.budgetLines.sumOf { it.remainingMlak }

    val actions = remember(
        pendingApprovals,
        state.documents.size,
        state.meetings.size,
        availableVehicles,
        state.procurements.size,
        totalRemaining,
        state.assets.size
    ) {
        listOf(
            QuickLauncherItem(
                id = "approvals",
                label = BiText("Approvals", "ອະນຸມັດ"),
                badge = "$pendingApprovals",
                icon = Icons.Filled.FactCheck,
                accent = SovereignGold,
                onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) }
            ),
            QuickLauncherItem(
                id = "checkin",
                label = BiText("GPS Check-In", "ເຊັກອິນ GPS"),
                badge = "50m",
                icon = Icons.Filled.MyLocation,
                accent = SapphireInfo,
                onClick = { vm.navigateTo(WireframeRoute.ATTENDANCE) }
            ),
            QuickLauncherItem(
                id = "edoc",
                label = BiText("Sign E-Doc", "ເຊັນເອກະສານ"),
                badge = "${state.documents.size}",
                icon = Icons.Filled.Draw,
                accent = SovereignNavy,
                onClick = { vm.navigateTo(WireframeRoute.EOFFICE_REGISTRY) }
            ),
            QuickLauncherItem(
                id = "room",
                label = BiText("Book Room", "ຈອງຫ້ອງ"),
                badge = "${state.meetings.size}",
                icon = Icons.Filled.MeetingRoom,
                accent = EmeraldOperational,
                onClick = { vm.navigateTo(WireframeRoute.MEETING_ROOMS) }
            ),
            QuickLauncherItem(
                id = "fleet",
                label = BiText("Book Fleet", "ຈອງລົດ"),
                badge = "$availableVehicles Ready",
                icon = Icons.Filled.DirectionsCar,
                accent = SapphireInfo,
                onClick = { vm.navigateTo(WireframeRoute.FLEET) }
            ),
            QuickLauncherItem(
                id = "procurement",
                label = BiText("New PR/PO", "ຈັດຊື້ PR"),
                badge = "${state.procurements.size}",
                icon = Icons.Filled.ShoppingCartCheckout,
                accent = AmberWarning,
                onClick = { vm.navigateTo(WireframeRoute.PROCUREMENT) }
            ),
            QuickLauncherItem(
                id = "budget",
                label = BiText("Budget Lock", "ຈອງງົບ"),
                badge = "${"%.0f".format(totalRemaining)}M",
                icon = Icons.Filled.AccountBalanceWallet,
                accent = SovereignNavy,
                onClick = { vm.navigateTo(WireframeRoute.BUDGET) }
            ),
            QuickLauncherItem(
                id = "assets",
                label = BiText("Asset Vault", "ຊັບສິນ"),
                badge = "${state.assets.size}",
                icon = Icons.Filled.Inventory2,
                accent = SovereignGold,
                onClick = { vm.navigateTo(WireframeRoute.ASSETS) }
            )
        )
    }

    val launcherCols = if (columns >= 3) 4 else 4
    val rows = remember(actions, launcherCols) { actions.chunked(launcherCols) }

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
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ທາງລັດການດຳເນີນງານດ່ວນ" else "Quick-Action Launcher",
                subtitle = if (lang == AppLanguage.LO) "ເຂົ້າເຖິງຄຳສັ່ງຫຼັກຂອງ LHSE ໃນແຕະດຽວ" else "One-tap LHSE operational shortcuts",
                actionLabel = if (lang == AppLanguage.LO) "ລາຍງານ PDF" else "Exec PDF",
                onActionClick = { vm.triggerReportExport("LHSE Executive Daily Briefing Pack", "PDF") },
                actionTag = "exec_launcher_export_pdf"
            )

            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(12.dp),
                            color = item.accent.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, item.accent.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .testTag("quick_action_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(item.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label.get(lang),
                                        tint = item.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = item.label.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = item.accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Executive KPI Widgets Suite: 6 live cross-module KPI metric cards + 4 radial Canvas health gauges.
 */
@Composable
fun ExecutiveKpiWidgetsSection(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val totalAllocated = state.budgetLines.sumOf { it.allocatedMlak }
    val totalRemaining = state.budgetLines.sumOf { it.remainingMlak }
    val budgetUsedRatio = if (totalAllocated > 0.0) {
        ((totalAllocated - totalRemaining) / totalAllocated).toFloat().coerceIn(0f, 1f)
    } else 0f

    val pendingApprovals = state.approvals.count { it.status == "Pending" }
    val onTimeCount = state.attendanceRecords.count { it.status == "On Time" }
    val punctualityRatio = if (state.attendanceRecords.isNotEmpty()) {
        onTimeCount.toFloat() / state.attendanceRecords.size.toFloat()
    } else 0f

    val totalPoVolume = state.purchaseOrders.sumOf { it.amountMlak }
    val availableVehicles = state.vehicles.count { it.status == "Available" }
    val fleetReadyRatio = if (state.vehicles.isNotEmpty()) {
        availableVehicles.toFloat() / state.vehicles.size.toFloat()
    } else 0f

    val totalAssetNbv = state.assets.sumOf { it.bookValueMlak }
    val totalAssetCost = state.assets.sumOf { it.purchaseCostMlak }
    val assetRetainedRatio = if (totalAssetCost > 0.0) {
        (totalAssetNbv / totalAssetCost).toFloat().coerceIn(0f, 1f)
    } else 0f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderRow(
            title = if (lang == AppLanguage.LO) "ຕົວຊີ້ວັດ KPI ຜູ້ບໍລິຫານ LHSE" else "Executive KPI Scorecard",
            subtitle = if (lang == AppLanguage.LO) "ຂໍ້ມູນສົດລວມສູນຈາກ HR, ງົບປະມານ, ຈັດຊື້, ລົດ & ຊັບສິນ" else "Live cross-module telemetry across Finance, HR, Fleet & Assets"
        )

        // Row 1: Budget & Approvals
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ງົບຄົງເຫຼືອ (DEMO)" else "Budget Remaining",
                value = "${"%.0f".format(totalRemaining)}M",
                delta = "${(budgetUsedRatio * 100).roundToInt()}% utilized",
                icon = Icons.Filled.AccountBalanceWallet,
                accentColor = SovereignNavy,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.BUDGET) }
            )
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ" else "Pending Approvals",
                value = "$pendingApprovals",
                delta = "Seq + Parallel",
                icon = Icons.Filled.FactCheck,
                accentColor = SovereignGold,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.APPROVAL_INBOX) }
            )
        }

        // Row 2: Attendance & Procurement
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ອັດຕາມາວຽກຕົງເວລາ" else "Attendance On-Time",
                value = "${(punctualityRatio * 100).roundToInt()}%",
                delta = "$onTimeCount/${state.attendanceRecords.size} logs",
                icon = Icons.Filled.Fingerprint,
                accentColor = EmeraldOperational,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.ATTENDANCE) }
            )
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ມູນຄ່າໃບສັ່ງຊື້ (PO)" else "Procurement PO Vol.",
                value = "${"%.0f".format(totalPoVolume)}M",
                delta = "${state.procurements.size} active PRs",
                icon = Icons.Filled.ShoppingCartCheckout,
                accentColor = AmberWarning,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.PROCUREMENT) }
            )
        }

        // Row 3: Fleet Readiness & Fixed Asset NBV
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ຄວາມພ້ອມຍານພາຫະນະ" else "Fleet Readiness",
                value = "$availableVehicles/${state.vehicles.size}",
                delta = "${state.fleetTrips.count { it.status == "Dispatched" }} on trip",
                icon = Icons.Filled.DirectionsCar,
                accentColor = SapphireInfo,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.FLEET) }
            )
            KpiMetricCard(
                label = if (lang == AppLanguage.LO) "ມູນຄ່າຊັບສິນສຸດທິ" else "Fixed Asset NBV",
                value = "${"%.0f".format(totalAssetNbv)}M",
                delta = "${(assetRetainedRatio * 100).roundToInt()}% retained",
                icon = Icons.Filled.Inventory2,
                accentColor = SovereignGold,
                modifier = Modifier.weight(1f),
                onClick = { vm.navigateTo(WireframeRoute.ASSETS) }
            )
        }

        // Radial KPI Gauges Widget Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ດັດຊະນີສຸຂະພາບອົງກອນ LHSE" else "LHSE Operational Health Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(text = "FY2026 Q4", toneColor = SovereignNavy)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RadialKpiRingWidget(
                        progress = budgetUsedRatio,
                        label = if (lang == AppLanguage.LO) "ງົບທີ່ໃຊ້" else "Budget Used",
                        color = SovereignNavy,
                        modifier = Modifier.weight(1f)
                    )
                    RadialKpiRingWidget(
                        progress = punctualityRatio,
                        label = if (lang == AppLanguage.LO) "ຕົງເວລາ" else "On-Time",
                        color = EmeraldOperational,
                        modifier = Modifier.weight(1f)
                    )
                    RadialKpiRingWidget(
                        progress = fleetReadyRatio,
                        label = if (lang == AppLanguage.LO) "ລົດພ້ອມ" else "Fleet Ready",
                        color = SapphireInfo,
                        modifier = Modifier.weight(1f)
                    )
                    RadialKpiRingWidget(
                        progress = assetRetainedRatio,
                        label = if (lang == AppLanguage.LO) "ມູນຄ່າຊັບສິນ" else "Asset NBV",
                        color = SovereignGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RadialKpiRingWidget(
    progress: Float,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val pct = (progress.coerceIn(0f, 1f) * 100f).roundToInt()
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(62.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = color.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Corporate Announcements Board with category filters, read-receipt acknowledgment,
 * and Executive/Admin broadcast composer.
 */
@Composable
fun CorporateAnnouncementsSection(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var selectedCategory by remember { mutableStateOf("All") }
    var showBroadcastForm by remember { mutableStateOf(false) }

    val unackedCount = remember(state.announcements) { state.announcements.count { !it.acknowledged } }
    val filteredAnnouncements = remember(state.announcements, selectedCategory) {
        state.announcements.filter { selectedCategory == "All" || it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderRow(
            title = if (lang == AppLanguage.LO) "ປະກາດທາງການອົງກອນ LHSE ($unackedCount ໃໝ່)" else "Corporate Announcements ($unackedCount Unread)",
            subtitle = if (lang == AppLanguage.LO) "ຄຳສັ່ງຜູ້ບໍລິຫານ, ນະໂຍບາຍ ແລະ ແຈ້ງການພາຍໃນ" else "Official holding directives, governance & HR circulars",
            actionLabel = if (showBroadcastForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ປະກາດ" else "+ Broadcast"),
            onActionClick = { showBroadcastForm = !showBroadcastForm },
            actionTag = "exec_announcement_broadcast_toggle"
        )

        AnimatedVisibility(visible = showBroadcastForm) {
            BroadcastAnnouncementFormCard(
                lang = lang,
                onCancel = { showBroadcastForm = false },
                onPublish = { titleEn, titleLo, summary, category, priority, pinned ->
                    vm.publishCorporateAnnouncement(titleEn, titleLo, summary, category, priority, pinned)
                    showBroadcastForm = false
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (listOf("All") + ANNOUNCEMENT_CATEGORIES).forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(if (cat == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else cat) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ann_cat_${cat.lowercase().replace(" ", "_")}")
                )
            }
        }

        filteredAnnouncements.forEach { ann ->
            AnnouncementItemCard(
                announcement = ann,
                lang = lang,
                onAcknowledge = { vm.acknowledgeAnnouncement(ann) }
            )
        }
    }
}

@Composable
private fun AnnouncementItemCard(
    announcement: DemoCorporateAnnouncement,
    lang: AppLanguage,
    onAcknowledge: () -> Unit
) {
    val categoryTone = when (announcement.category) {
        "Executive Directive" -> SovereignNavy
        "Governance" -> SovereignGold
        "HR & Welfare" -> EmeraldOperational
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (announcement.pinned) 1.5.dp else 1.dp,
            color = if (announcement.pinned) SovereignGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        )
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (announcement.pinned) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = "Pinned announcement",
                            tint = SovereignGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    StatusBadge(text = announcement.refCode, toneColor = SovereignNavy)
                    StatusBadge(text = announcement.category, toneColor = categoryTone)
                }
                if (announcement.priority == "High") {
                    StatusBadge(text = "HIGH", toneColor = CrimsonAlert)
                }
            }

            Text(
                text = if (lang == AppLanguage.LO) announcement.titleLo else announcement.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (lang == AppLanguage.LO) announcement.summaryLo else announcement.summaryEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${announcement.author} (${announcement.departmentCode}) • ${announcement.publishedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                if (announcement.acknowledged) {
                    StatusBadge(
                        text = if (lang == AppLanguage.LO) "ຮັບຊາບແລ້ວ" else "Acknowledged",
                        toneColor = EmeraldOperational
                    )
                } else {
                    FilledTonalButton(
                        onClick = onAcknowledge,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ann_ack_${announcement.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (lang == AppLanguage.LO) "ຮັບຊາບ" else "Acknowledge", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BroadcastAnnouncementFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onPublish: (String, String, String, String, String, Boolean) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleLo by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ANNOUNCEMENT_CATEGORIES.first()) }
    var priority by remember { mutableStateOf("High") }
    var pinned by remember { mutableStateOf(true) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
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
                    text = if (lang == AppLanguage.LO) "ອອກປະກາດທາງການອົງກອນ" else "Broadcast Corporate Announcement",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Close broadcast form")
                }
            }

            OutlinedTextField(
                value = titleEn,
                onValueChange = { titleEn = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ປະກາດ (EN)" else "Headline (English)") },
                placeholder = { Text("e.g. Q1 2027 Holding Board Briefing Schedule") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ann_broadcast_title_en")
            )

            OutlinedTextField(
                value = titleLo,
                onValueChange = { titleLo = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ປະກາດ (ລາວ - ທາງເລືອກ)" else "Headline (Lao - Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ann_broadcast_title_lo")
            )

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text(if (lang == AppLanguage.LO) "ເນື້ອໃນໂດຍຫຍໍ້" else "Announcement Summary") },
                placeholder = { Text("Key instructions or dates for all 5 LHSE departments...") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("ann_broadcast_summary")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ANNOUNCEMENT_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High", "Normal").forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (lang == AppLanguage.LO) "ປັກໝຸດ" else "Pin", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
            }

            Button(
                onClick = { onPublish(titleEn, titleLo, summary, category, priority, pinned) },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("ann_broadcast_submit")
            ) {
                Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ເຜີຍແຜ່ປະກາດ" else "Publish Broadcast", fontWeight = FontWeight.Bold)
            }
        }
    }
}
