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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlin.math.abs

// =============================================================================
// QR CODE AUDITING COMPONENTS
// =============================================================================
@Composable
fun AssetQrAuditWorkbenchCard(
    lang: AppLanguage,
    assets: List<DemoAssetItem>,
    auditLogs: List<DemoAssetQrAuditLog>,
    onSubmitAudit: (qrOrTag: String, condition: String, location: String, notes: String) -> Unit
) {
    var qrInput by remember(assets) { mutableStateOf(assets.firstOrNull()?.assetTag ?: "LHSE-AST-0101") }
    var condition by remember { mutableStateOf("Verified OK") }
    var locationInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }

    val matchedAsset = remember(assets, qrInput) {
        val clean = qrInput.trim()
        assets.firstOrNull {
            it.assetTag.equals(clean, ignoreCase = true) ||
                it.serialNumber.equals(clean, ignoreCase = true)
        }
    }

    val auditedDistinctCount = remember(assets, auditLogs) {
        val auditedTags = auditLogs.map { it.assetTag }.toSet()
        assets.count { it.assetTag in auditedTags }
    }
    val auditRatio = if (assets.isNotEmpty()) (auditedDistinctCount.toFloat() / assets.size.toFloat()).coerceIn(0f, 1f) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Physical Audit Progress Strip
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຄວາມຄືບໜ້າການກວດນັບຊັບສິນ QR FY2026" else "FY2026 Physical QR Audit Cycle",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(
                        text = "$auditedDistinctCount / ${assets.size} Verified",
                        toneColor = EmeraldOperational
                    )
                }
                LinearProgressIndicator(
                    progress = { auditRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldOperational,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Interactive QR Tag Preview & Audit Form
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.LO) "ສະແກນ ແລະ ກວດສອບລະຫັດ QR ຊັບສິນ" else "QR Barcode Asset Verification",
                    subtitle = if (lang == AppLanguage.LO)
                        "ເລືອກປ້າຍຊັບສິນ ຫຼື ປ້ອນລະຫັດ QR/Serial ເພື່ອບັນທຶກການກວດນັບ"
                    else
                        "Tap an asset tag or enter QR / serial number to post an audit check"
                )

                // Quick-Pick Asset Tag Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    assets.forEach { asset ->
                        FilterChip(
                            selected = qrInput.equals(asset.assetTag, ignoreCase = true),
                            onClick = {
                                qrInput = asset.assetTag
                                locationInput = asset.location
                            },
                            label = {
                                Text(
                                    text = asset.assetTag,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("qr_pick_${asset.assetTag}")
                        )
                    }
                }

                // Visual QR Preview + Matched Asset Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssetQrMatrixGraphic(
                        seed = qrInput.ifBlank { "LHSE-AST" },
                        modifier = Modifier.size(88.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (matchedAsset != null) {
                            StatusBadge(text = "TAG MATCHED", toneColor = EmeraldOperational)
                            Text(
                                text = matchedAsset.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${matchedAsset.departmentCode} • ${matchedAsset.assignedTo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "SN: ${matchedAsset.serialNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = SovereignNavy
                            )
                        } else {
                            StatusBadge(text = "UNREGISTERED TAG", toneColor = CrimsonAlert)
                            Text(
                                text = if (lang == AppLanguage.LO) "ບໍ່ພົບລະຫັດນີ້ໃນທະບຽນຊັບສິນ" else "Tag not found in capitalized registry",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = qrInput,
                    onValueChange = { qrInput = it },
                    label = { Text(if (lang == AppLanguage.LO) "ລະຫັດ QR ຫຼື Serial ຊັບສິນ" else "Asset QR Tag or Serial Number") },
                    leadingIcon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = "QR Tag Input") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_audit_tag_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Verified OK", "Needs Service", "Relocated", "Missing").forEach { cond ->
                        FilterChip(
                            selected = condition == cond,
                            onClick = { condition = cond },
                            label = { Text(cond, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("qr_cond_${cond.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text(if (lang == AppLanguage.LO) "ສະຖານທີ່ກວດພົບ" else "Verified Location") },
                        placeholder = { Text(matchedAsset?.location ?: "LHSE HQ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(if (lang == AppLanguage.LO) "ໝາຍເຫດ" else "Audit Note") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qr_audit_note_input")
                    )
                }

                Button(
                    onClick = {
                        onSubmitAudit(qrInput, condition, locationInput, notesInput)
                        notesInput = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("qr_audit_submit_btn")
                ) {
                    Icon(Icons.Filled.FactCheck, contentDescription = "Record Physical QR Audit", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກຜົນກວດສອບ QR" else "Record Physical QR Audit", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AssetQrMatrixGraphic(
    seed: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(2.dp, SovereignGold)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            val grid = 9
            val cell = size.minDimension / grid
            val hash = abs(seed.hashCode())
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 3 && c < 3
                    val inTopRight = r < 3 && c >= grid - 3
                    val inBottomLeft = r >= grid - 3 && c < 3
                    val filled = when {
                        inTopLeft || inTopRight || inBottomLeft -> {
                            val lr = if (r >= grid - 3) r - (grid - 3) else r
                            val lc = if (c >= grid - 3) c - (grid - 3) else c
                            lr == 0 || lr == 2 || lc == 0 || lc == 2 || (lr == 1 && lc == 1)
                        }
                        else -> ((hash shr ((r * grid + c) % 24)) and 1) == 1 || ((r + c) % 3 == 0)
                    }
                    if (filled) {
                        drawRect(
                            color = SovereignNavyDeep,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.92f, cell * 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AssetQrAuditLogCard(
    log: DemoAssetQrAuditLog
) {
    val condTone = when (log.condition) {
        "Verified OK" -> EmeraldOperational
        "Needs Service" -> AmberWarning
        "Relocated" -> SapphireInfo
        else -> CrimsonAlert
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${log.auditCode} • ${log.assetTag}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = log.assetName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = log.condition, toneColor = condTone)
            }
            Text(
                text = "${log.departmentCode} • ${log.verifiedLocation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = log.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${log.auditedBy} • ${log.auditedAt}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =============================================================================
// WAREHOUSE STOCK TRACKING COMPONENTS
// =============================================================================
@Composable
fun WarehouseSummaryCard(
    lang: AppLanguage,
    items: List<DemoWarehouseStockItem>
) {
    val lowCount = items.count { it.isLowStock }
    val totalUnits = items.sumOf { it.quantityOnHand }
    val totalVal = items.sumOf { it.totalValueMlak }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (lowCount > 0) AmberWarning.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WarehouseMiniMetric(
                label = if (lang == AppLanguage.LO) "ລາຍການ SKU" else "Active SKUs",
                value = "${items.size} ($totalUnits u)",
                accent = SovereignNavy,
                modifier = Modifier.weight(1f)
            )
            WarehouseMiniMetric(
                label = if (lang == AppLanguage.LO) "ໃກ້ໝົດສາງ" else "Low Stock",
                value = "$lowCount Alerts",
                accent = if (lowCount > 0) CrimsonAlert else EmeraldOperational,
                modifier = Modifier.weight(1f)
            )
            WarehouseMiniMetric(
                label = if (lang == AppLanguage.LO) "ມູນຄ່າສາງ" else "Stock Value",
                value = "${"%.1f".format(totalVal)}M",
                accent = SovereignGold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WarehouseMiniMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
        }
    }
}

@Composable
fun AddWarehouseSkuForm(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (name: String, category: String, bin: String, unit: String, qty: Int, reorder: Int, costMlak: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("IT Consumables") }
    var bin by remember { mutableStateOf("HQ-WH-A09") }
    var unit by remember { mutableStateOf("Box") }
    var qtyText by remember { mutableStateOf("12") }
    var reorderText by remember { mutableStateOf("5") }
    var costText by remember { mutableStateOf("0.75") }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.LO) "ເພີ່ມພັດສະດຸສາງໃໝ່ (New Warehouse SKU)" else "Add New Warehouse Stock SKU",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ພັດສະດຸ" else "Stock Item Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wh_form_name_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("IT Consumables", "Office Supplies", "Fleet Spare Parts", "Safety & Facility").forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bin,
                    onValueChange = { bin = it },
                    label = { Text("Bin / Rack") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Qty") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reorderText,
                    onValueChange = { reorderText = it },
                    label = { Text("Reorder Pt") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Unit M LAK") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
                Button(
                    onClick = {
                        onSubmit(
                            name,
                            category,
                            bin,
                            unit,
                            qtyText.toIntOrNull() ?: 0,
                            reorderText.toIntOrNull() ?: 5,
                            costText.toDoubleOrNull() ?: 0.0
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("wh_form_submit_btn")
                ) { Text(if (lang == AppLanguage.LO) "ບັນທຶກ SKU" else "Save SKU") }
            }
        }
    }
}

@Composable
fun WarehouseStockCard(
    item: DemoWarehouseStockItem,
    lang: AppLanguage,
    onStockIn: () -> Unit,
    onIssueOut: () -> Unit
) {
    val stockRatio = (item.quantityOnHand.toFloat() / (item.reorderPoint * 2f).coerceAtLeast(1f)).coerceIn(0f, 1f)
    val stockTone = if (item.isLowStock) CrimsonAlert else EmeraldOperational

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isLowStock) CrimsonAlert.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.skuCode} • ${item.warehouseBin} • ${item.category}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = if (item.isLowStock) "LOW STOCK" else "IN STOCK",
                    toneColor = stockTone
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.quantityOnHand} ${item.unit} on hand (Min: ${item.reorderPoint})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = stockTone
                )
                Text(
                    text = "${"%.2f".format(item.totalValueMlak)}M LAK",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }

            LinearProgressIndicator(
                progress = { stockRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = stockTone,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = item.lastMovementNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onStockIn,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("wh_stock_in_${item.id}")
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = "Stock In", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ຮັບເຂົ້າ (+)" else "Stock In (+)")
                }
                OutlinedButton(
                    onClick = onIssueOut,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("wh_stock_out_${item.id}")
                ) {
                    Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Issue Out", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ເບີກອອກ (-)" else "Issue Out (-)")
                }
            }
        }
    }
}

@Composable
fun WarehouseStockMovementDialog(
    item: DemoWarehouseStockItem,
    isStockIn: Boolean,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (delta: Int, referenceNote: String) -> Unit
) {
    var qtyText by remember(item.id, isStockIn) { mutableStateOf(if (isStockIn) "10" else "2") }
    var refNote by remember(item.id, isStockIn) {
        mutableStateOf(if (isStockIn) "PO Goods Receipt" else "Issued to Operations Dept")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isStockIn)
                    (if (lang == AppLanguage.LO) "ຮັບພັດສະດຸເຂົ້າສາງ • ${item.skuCode}" else "Receive Stock • ${item.skuCode}")
                else
                    (if (lang == AppLanguage.LO) "ເບີກພັດສະດຸອອກສາງ • ${item.skuCode}" else "Issue Stock • ${item.skuCode}"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${item.name} • On Hand: ${item.quantityOnHand} ${item.unit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຈຳນວນ (${item.unit})" else "Quantity (${item.unit})") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wh_move_qty_input")
                )
                OutlinedTextField(
                    value = refNote,
                    onValueChange = { refNote = it },
                    label = { Text(if (lang == AppLanguage.LO) "ອ້າງອີງ PO / ພະແນກ" else "PO / Department Reference") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wh_move_ref_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = (qtyText.toIntOrNull() ?: 0).coerceAtLeast(1)
                    onConfirm(if (isStockIn) qty else -qty, refNote)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("wh_move_confirm_btn")
            ) {
                Text(if (isStockIn) (if (lang == AppLanguage.LO) "ຢືນຢັນຮັບເຂົ້າ" else "Receive") else (if (lang == AppLanguage.LO) "ຢືນຢັນເບີກອອກ" else "Issue"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
        }
    )
}
