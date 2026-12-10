package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// VISITOR REGISTRATION & LOBBY PASS DESK
// =============================================================================
@Composable
fun NewVisitorRegistrationForm(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (name: String, org: String, dept: String, purpose: String, window: String, idSuffix: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var org by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("EXEC") }
    var purpose by remember { mutableStateOf("") }
    var window by remember { mutableStateOf("09 Dec • 14:00 – 16:00") }
    var idSuffix by remember { mutableStateOf("") }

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
                text = if (lang == AppLanguage.LO) "ລົງທະບຽນຜູ້ມາຢ້ຽມຢາມລ່ວງໜ້າ" else "Pre-Register HQ Visitor Pass",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ ແລະ ນາມສະກຸນຜູ້ມາຢ້ຽມຢາມ" else "Visitor Full Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visitor_form_name_input")
            )

            OutlinedTextField(
                value = org,
                onValueChange = { org = it },
                label = { Text(if (lang == AppLanguage.LO) "ພາກສ່ວນ / ກະຊວງ / ບໍລິສັດ" else "Organization / Ministry") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visitor_form_org_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DemoRepository.departments.forEach { d ->
                    FilterChip(
                        selected = dept == d.code,
                        onClick = { dept = d.code },
                        label = { Text(d.code) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = window,
                    onValueChange = { window = it },
                    label = { Text(if (lang == AppLanguage.LO) "ເວລາຢ້ຽມຢາມ" else "Visit Window") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = idSuffix,
                    onValueChange = { idSuffix = it },
                    label = { Text("ID Last 4") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text(if (lang == AppLanguage.LO) "ຈຸດປະສົງການພົບປະ" else "Purpose of Visit") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
                Button(
                    onClick = { onSubmit(name, org, dept, purpose, window, idSuffix) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("visitor_form_submit_btn")
                ) { Text(if (lang == AppLanguage.LO) "ອອກບັດ QR" else "Issue QR Pass") }
            }
        }
    }
}

@Composable
fun VisitorPassCard(
    pass: DemoVisitorPass,
    lang: AppLanguage,
    onUpdateStatus: (String) -> Unit
) {
    val statusTone = when (pass.status) {
        "Checked In" -> EmeraldOperational
        "Pre-Registered" -> AmberWarning
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        text = "${pass.passCode} • ${pass.qrBadgeToken}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = pass.visitorName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = pass.organization,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = pass.status, toneColor = statusTone)
            }

            Text(
                text = pass.purpose,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Host: ${pass.hostName} (${pass.departmentCode})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pass.visitWindow} • ${pass.idDocSuffix}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavy
                )
            }

            if (pass.status != "Checked Out") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (pass.status == "Pre-Registered") {
                        Button(
                            onClick = { onUpdateStatus("Checked In") },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("visitor_checkin_${pass.id}")
                        ) {
                            Icon(Icons.Filled.Badge, contentDescription = "Check In Visitor", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ເຊັກອິນ & ອອກບັດ" else "Check In & Issue Badge")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onUpdateStatus("Checked Out") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("visitor_checkout_${pass.id}")
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = "Check Out Visitor", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ເຊັກເອົາອອກຕຶກ" else "Check Out")
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// HOT-DESKING WORKSPACE COMPONENTS
// =============================================================================
@Composable
fun HotDeskOccupancySummaryCard(
    lang: AppLanguage,
    desks: List<DemoHotDesk>
) {
    val available = desks.count { it.status == "Available" }
    val total = desks.size.coerceAtLeast(1)
    val occupancyRatio = ((total - available).toFloat() / total.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.45f))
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
                    text = if (lang == AppLanguage.LO) "ອັດຕາການນຳໃຊ້ໂຕະເຮັດວຽກວັນນີ້" else "LHSE HQ Flex-Desk Occupancy",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "$available / ${desks.size} Open",
                    toneColor = EmeraldOperational
                )
            }
            LinearProgressIndicator(
                progress = { occupancyRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = SovereignGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun HotDeskItemCard(
    desk: DemoHotDesk,
    lang: AppLanguage,
    onToggleBook: () -> Unit
) {
    val isAvailable = desk.status == "Available"
    val tone = when (desk.status) {
        "Available" -> EmeraldOperational
        "Booked" -> SapphireInfo
        else -> AmberWarning
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isAvailable) EmeraldOperational.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = desk.deskCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = desk.floorZone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = desk.status, toneColor = tone)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                desk.amenities.forEach { amenity ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = amenity,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (desk.bookedBy != null)
                        "${desk.bookedBy} • ${desk.timeWindow}"
                    else
                        if (lang == AppLanguage.LO) "ພ້ອມໃຫ້ຈອງທັນທີ" else "Ready for instant check-in",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (isAvailable) {
                    Button(
                        onClick = onToggleBook,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hotdesk_book_${desk.id}")
                    ) {
                        Icon(Icons.Filled.Desk, contentDescription = "Book Desk", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ຈອງໂຕະ" else "Book Desk")
                    }
                } else {
                    OutlinedButton(
                        onClick = onToggleBook,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hotdesk_release_${desk.id}")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ປ່ອຍໂຕະ" else "Release")
                    }
                }
            }
        }
    }
}

// =============================================================================
// SMART CAFETERIA ORDERING COMPONENTS
// =============================================================================
@Composable
fun CafeteriaMenuItemCard(
    item: DemoCafeteriaMenuItem,
    lang: AppLanguage,
    onOrderClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        text = if (lang == AppLanguage.LO) item.nameLo else item.nameEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) item.nameEn else item.nameLo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = item.dietaryTag, toneColor = EmeraldOperational)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "%,d LAK".format(item.priceKip),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = "${item.category} • ~${item.prepMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onOrderClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = SovereignNavyDeep),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("caf_order_${item.id}")
                ) {
                    Icon(Icons.Filled.RestaurantMenu, contentDescription = "Order Meal", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ສັ່ງຊື້" else "Order", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CafeteriaOrderQueueCard(
    order: DemoCafeteriaOrder,
    lang: AppLanguage,
    onAdvanceOrder: () -> Unit
) {
    val tone = when (order.status) {
        "Ready for Pickup" -> EmeraldOperational
        "Preparing" -> AmberWarning
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.orderCode} • ${order.pickupSlot}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = order.status, toneColor = tone)
            }
            Text(
                text = "${order.quantity}x ${order.itemName}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.deliveryTarget} • %,d LAK".format(order.totalKip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (order.status != "Completed") {
                    FilledTonalButton(
                        onClick = onAdvanceOrder,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("caf_advance_${order.id}")
                    ) {
                        Text(
                            text = if (order.status == "Preparing")
                                (if (lang == AppLanguage.LO) "ພ້ອມຮັບແລ້ວ" else "Mark Ready")
                            else
                                (if (lang == AppLanguage.LO) "ຮັບແລ້ວ" else "Picked Up")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceCafeteriaOrderDialog(
    item: DemoCafeteriaMenuItem,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (qty: Int, pickupSlot: String, deliveryTarget: String) -> Unit
) {
    var qty by remember(item.id) { mutableIntStateOf(1) }
    var pickupSlot by remember(item.id) { mutableStateOf("12:00") }
    var deliveryTarget by remember(item.id) { mutableStateOf("Cafeteria Counter A") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (lang == AppLanguage.LO) item.nameLo else item.nameEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈຳນວນ" else "Quantity",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { if (qty > 1) qty-- },
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity") }
                        Text(
                            text = "$qty",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        FilledTonalIconButton(
                            onClick = { if (qty < 15) qty++ },
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase quantity") }
                    }
                }

                Text(
                    text = if (lang == AppLanguage.LO) "ເວລາຮັບອາຫານ" else "Pickup / Delivery Time",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("11:30", "12:00", "12:30", "15:00").forEach { slot ->
                        FilterChip(
                            selected = pickupSlot == slot,
                            onClick = { pickupSlot = slot },
                            label = { Text(slot, fontFamily = MonoFontFamily) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = deliveryTarget,
                    onValueChange = { deliveryTarget = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຈຸດຮັບ / ຫ້ອງປະຊຸມ" else "Pickup Counter or Room") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Total: %,d LAK".format(item.priceKip * qty),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(qty, pickupSlot, deliveryTarget) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("caf_dialog_confirm_btn")
            ) { Text(if (lang == AppLanguage.LO) "ຢືນຢັນສັ່ງຊື້" else "Place Order") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
        }
    )
}
