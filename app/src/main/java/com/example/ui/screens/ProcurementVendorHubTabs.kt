package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// VENDOR DIRECTORY COMPONENTS
// =============================================================================
@Composable
fun NewVendorOnboardingForm(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (name: String, category: String, taxId: String, contact: String, email: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("IT & Infrastructure") }
    var taxId by remember { mutableStateOf("LA-TIN-2026-") }
    var contact by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+856 21 ") }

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
                text = if (lang == AppLanguage.LO) "ລົງທະບຽນຜູ້ສະໜອງໃໝ່ (Vendor Onboarding)" else "Register New Approved Vendor",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ບໍລິສັດຜູ້ສະໜອງ" else "Company / Legal Vendor Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vendor_form_name_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("IT & Infrastructure", "Fleet & Auto", "Office & Facilities", "Advisory & Audit").forEach { cat ->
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
                    value = taxId,
                    onValueChange = { taxId = it },
                    label = { Text(if (lang == AppLanguage.LO) "ເລກອາກອນ (TIN)" else "Lao Tax ID (TIN)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vendor_form_tax_input")
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຜູ້ຕິດຕໍ່" else "Contact Person") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vendor_form_contact_input")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (lang == AppLanguage.LO) "ເບີໂທ" else "Phone") },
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
                ) {
                    Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
                }
                Button(
                    onClick = { onSubmit(name, category, taxId, contact, email, phone) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vendor_form_submit_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກຜູ້ສະໜອງ" else "Register Vendor")
                }
            }
        }
    }
}

@Composable
fun VendorDirectoryCard(
    vendor: DemoVendor,
    lang: AppLanguage,
    onChangeStatus: (String) -> Unit
) {
    val statusTone = when (vendor.status) {
        "Preferred" -> EmeraldOperational
        "Approved" -> SapphireInfo
        "Under Review" -> AmberWarning
        else -> CrimsonAlert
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
                        text = vendor.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${vendor.vendorCode} • ${vendor.category}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = vendor.status, toneColor = statusTone)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TIN: ${vendor.taxId}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (lang == AppLanguage.LO)
                        "ຄະແນນປະຕິບັດ: ${vendor.complianceScore}/100"
                    else
                        "Compliance: ${vendor.complianceScore}/100",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (vendor.complianceScore >= 90) EmeraldOperational else AmberWarning
                )
            }

            LinearProgressIndicator(
                progress = { (vendor.complianceScore / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (vendor.complianceScore >= 90) EmeraldOperational else SovereignGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = "${vendor.contactPerson} • ${vendor.phone} • ${vendor.email}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = "${vendor.activeContractsCount} Active Contracts",
                    toneColor = SovereignNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (vendor.status != "Preferred") {
                        FilledTonalButton(
                            onClick = {
                                val next = if (vendor.status == "Approved") "Preferred" else "Approved"
                                onChangeStatus(next)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vendor_promote_${vendor.id}")
                        ) {
                            Text(
                                text = if (vendor.status == "Approved") (if (lang == AppLanguage.LO) "ຜູ້ສະໜອງຫຼັກ" else "Preferred") else (if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approve"),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    if (vendor.status != "Suspended") {
                        OutlinedButton(
                            onClick = { onChangeStatus("Suspended") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vendor_suspend_${vendor.id}")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.LO) "ລະງັບ" else "Suspend",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// TENDER MANAGEMENT COMPONENTS
// =============================================================================
@Composable
fun NewTenderNoticeForm(
    lang: AppLanguage,
    prs: List<DemoProcurementReq>,
    onCancel: () -> Unit,
    onSubmit: (title: String, linkedPr: String, dept: String, method: String, ceiling: Double, closingDate: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var linkedPr by remember { mutableStateOf(prs.firstOrNull()?.prNumber ?: "PR-2026-0194") }
    var dept by remember { mutableStateOf("OPS-IT") }
    var method by remember { mutableStateOf("Open Competitive Bidding") }
    var ceilingText by remember { mutableStateOf("250.0") }
    var closingDate by remember { mutableStateOf("28 Dec 2026") }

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
                text = if (lang == AppLanguage.LO) "ປະກາດເປີດຊອງປະມູນໃໝ່" else "Publish New Tender Notice",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ຊອງປະມູນ" else "Tender Title / Scope of Work") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tender_form_title_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Open Competitive Bidding", "Selective 3-Bid RFQ", "Direct Contracting").forEach { m ->
                    FilterChip(
                        selected = method == m,
                        onClick = { method = m },
                        label = { Text(m, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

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
                    value = linkedPr,
                    onValueChange = { linkedPr = it },
                    label = { Text("Linked PR") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ceilingText,
                    onValueChange = { ceilingText = it },
                    label = { Text("Ceiling (M LAK)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tender_form_ceiling_input")
                )
            }

            OutlinedTextField(
                value = closingDate,
                onValueChange = { closingDate = it },
                label = { Text(if (lang == AppLanguage.LO) "ວັນປິດຮັບຊອງ" else "Bid Closing Date") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        onSubmit(title, linkedPr, dept, method, ceilingText.toDoubleOrNull() ?: 0.0, closingDate)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tender_form_submit_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ປະກາດປະມູນ" else "Publish Tender")
                }
            }
        }
    }
}

@Composable
fun TenderNoticeCard(
    tender: DemoTenderNotice,
    lang: AppLanguage,
    onCompareBids: () -> Unit,
    onAdvanceStage: () -> Unit
) {
    val stages = listOf("Published", "Sealed Bids Open", "Technical Eval", "Awarded")
    val stageIdx = stages.indexOf(tender.stage).coerceAtLeast(0)
    val stageTone = when (tender.stage) {
        "Awarded" -> EmeraldOperational
        "Technical Eval" -> SovereignGold
        "Sealed Bids Open" -> SapphireInfo
        else -> AmberWarning
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tender.tenderCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tender.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = tender.stage, toneColor = stageTone)
            }

            // 4-step Tender Lifecycle Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stages.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (idx <= stageIdx) stageTone else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tender.procurementMethod} • ${tender.departmentCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${"%.1f".format(tender.ceilingMlak)}M LAK",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = "PR: ${tender.linkedPrNumber}", toneColor = SapphireInfo)
                StatusBadge(text = "${tender.bidsReceived} Sealed Bids", toneColor = SovereignNavy)
                Text(
                    text = "Closes ${tender.closingDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (tender.awardedVendor != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldOperational.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = "Awarded Vendor", tint = EmeraldOperational, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (lang == AppLanguage.LO) "ຜູ້ຊະນະປະມູນ: ${tender.awardedVendor}" else "Awarded To: ${tender.awardedVendor}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOperational
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCompareBids,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tender_compare_${tender.id}")
                ) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = "Compare RFQ Bids", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ປຽບທຽບລາຄາ" else "Compare Bids")
                }
                if (tender.stage != "Awarded") {
                    val nextLabel = when (tender.stage) {
                        "Published" -> if (lang == AppLanguage.LO) "ເປີດຊອງ" else "Open Bids"
                        "Sealed Bids Open" -> if (lang == AppLanguage.LO) "ປະເມີນ" else "Start Eval"
                        else -> if (lang == AppLanguage.LO) "ມອບຜົນປະມູນ" else "Award Tender"
                    }
                    Button(
                        onClick = onAdvanceStage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tender.stage == "Technical Eval") EmeraldOperational else SovereignNavy
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tender_advance_${tender.id}")
                    ) {
                        Text(nextLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =============================================================================
// CONTRACT TRACKING COMPONENTS
// =============================================================================
@Composable
fun NewVendorContractForm(
    lang: AppLanguage,
    vendors: List<DemoVendor>,
    onCancel: () -> Unit,
    onSubmit: (title: String, vendorName: String, dept: String, linkedRef: String, valueMlak: Double, start: String, end: String, milestones: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedVendor by remember { mutableStateOf(vendors.firstOrNull()?.name ?: "Lao Tech Systems Co., Ltd") }
    var dept by remember { mutableStateOf("PRC-FLT") }
    var linkedRef by remember { mutableStateOf("TND-LHSE-2026-014") }
    var valueText by remember { mutableStateOf("180.0") }
    var milestonesText by remember { mutableStateOf("4") }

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
                text = if (lang == AppLanguage.LO) "ບັນທຶກສັນຍາຜູ້ສະໜອງໃໝ່" else "Register Vendor Contract",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຊື່ສັນຍາ" else "Contract Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contract_form_title_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vendors.forEach { v ->
                    FilterChip(
                        selected = selectedVendor == v.name,
                        onClick = { selectedVendor = v.name },
                        label = { Text(v.name, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("Value (M LAK)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contract_form_value_input")
                )
                OutlinedTextField(
                    value = milestonesText,
                    onValueChange = { milestonesText = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຈຳນວນງວດ" else "Milestones") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = linkedRef,
                    onValueChange = { linkedRef = it },
                    label = { Text("Ref (PO / Tender)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dept,
                    onValueChange = { dept = it },
                    label = { Text("Dept") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        onSubmit(
                            title,
                            selectedVendor,
                            dept.ifBlank { "PRC-FLT" },
                            linkedRef,
                            valueText.toDoubleOrNull() ?: 0.0,
                            "15 Dec 2026",
                            "14 Dec 2027",
                            milestonesText.toIntOrNull() ?: 4
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("contract_form_submit_btn")
                ) {
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກສັນຍາ" else "Save Contract")
                }
            }
        }
    }
}

@Composable
fun VendorContractCard(
    contract: DemoVendorContract,
    lang: AppLanguage,
    onCertifyMilestone: () -> Unit
) {
    val statusTone = when (contract.status) {
        "Active" -> EmeraldOperational
        "Expiring Soon" -> AmberWarning
        "Pending Sign" -> SapphireInfo
        else -> SovereignNavy
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (contract.status == "Expiring Soon") AmberWarning.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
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
                        text = "${contract.contractNumber} • ${contract.linkedRef}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = contract.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${contract.vendorName} • ${contract.departmentCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = contract.status, toneColor = statusTone)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${contract.startDate} → ${contract.endDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (contract.renewalNoticeDays <= 45 && contract.status != "Completed") {
                    StatusBadge(
                        text = "Renew in ${contract.renewalNoticeDays}d",
                        toneColor = CrimsonAlert
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ງວດມອບຮັບ: ${contract.milestonesCompleted}/${contract.totalMilestones}"
                        else
                            "Milestones: ${contract.milestonesCompleted}/${contract.totalMilestones}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${"%.1f".format(contract.disbursedMlak)} / ${"%.1f".format(contract.valueMlak)}M LAK",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                }
                LinearProgressIndicator(
                    progress = { contract.disbursedRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (contract.status == "Completed") EmeraldOperational else SovereignGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            if (contract.milestonesCompleted < contract.totalMilestones) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    FilledTonalButton(
                        onClick = onCertifyMilestone,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("contract_certify_${contract.id}")
                    ) {
                        Icon(Icons.Filled.TaskAlt, contentDescription = "Certify Next Milestone", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.LO)
                                "ຢືນຢັນງວດ ${contract.milestonesCompleted + 1}/${contract.totalMilestones}"
                            else
                                "Certify Milestone ${contract.milestonesCompleted + 1}/${contract.totalMilestones}"
                        )
                    }
                }
            }
        }
    }
}
