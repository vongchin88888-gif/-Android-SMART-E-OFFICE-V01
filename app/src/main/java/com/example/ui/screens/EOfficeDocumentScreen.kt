package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.abs

private enum class EOfficeTab(
    val label: BiText,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    REGISTRY(BiText("Repository", "ຄັງເອກະສານ"), Icons.Filled.FolderShared),
    SIGNATURE_QUEUE(BiText("Digital Sign", "ລາຍເຊັນ"), Icons.Filled.Draw),
    VERSION_CONTROL(BiText("Versions", "ເວີຊັ່ນ"), Icons.Filled.History),
    ARCHIVE_VAULT(BiText("Archive", "ຈັດເກັບຖາວອນ"), Icons.Filled.Inventory2),
    QR_VERIFY(BiText("QR Verify", "ກວດ QR"), Icons.Filled.QrCode2)
}

/**
 * Enterprise Document Management & E-Registry Screen (Wireframe #10).
 * Supports Document Repository & E-Registry, Electronic & PKI Digital Signatures,
 * Version Control Revision Ledger, Secure WORM Archiving Vault, and QR Verification.
 */
@Composable
fun EOfficeRegistryWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(EOfficeTab.REGISTRY) }
    var searchQuery by remember { mutableStateOf("") }
    var dirFilter by remember { mutableStateOf("All") }
    var classFilter by remember { mutableStateOf("All") }
    var showRegisterForm by remember { mutableStateOf(false) }

    // Version Control & Secure Archive UI state
    var selectedVersionDocId by remember(state.documents) {
        mutableStateOf(state.documents.firstOrNull()?.id ?: "")
    }
    var archivePolicyFilter by remember { mutableStateOf("All") }
    var showArchiveComposer by remember { mutableStateOf(false) }

    // QR Verification interactive state
    var qrInput by remember { mutableStateOf(state.documents.firstOrNull()?.qrHash ?: "QR-LHSE-8F4A-91C2") }
    var qrEvaluatedToken by remember { mutableStateOf<String?>(null) }
    var qrMatchedDoc by remember { mutableStateOf<DemoDocument?>(null) }

    BackHandler(enabled = activeTab != EOfficeTab.REGISTRY) {
        activeTab = EOfficeTab.REGISTRY
    }

    val totalRevisions = remember(state.documents) { state.documents.sumOf { it.versionNotes.size } }
    val signedCount = remember(state.documents) { state.documents.count { it.status.contains("Signed", ignoreCase = true) } }
    val archivedCount = state.archivedDocuments.size

    val filteredDocs = remember(state.documents, searchQuery, dirFilter, classFilter) {
        val q = searchQuery.trim()
        state.documents.filter { doc ->
            (dirFilter == "All" || doc.direction == dirFilter) &&
                (classFilter == "All" || doc.classification == classFilter) &&
                (q.isBlank() ||
                    doc.docNumber.contains(q, ignoreCase = true) ||
                    doc.title.contains(q, ignoreCase = true) ||
                    doc.counterparty.contains(q, ignoreCase = true) ||
                    doc.qrHash.contains(q, ignoreCase = true))
        }
    }

    val pendingSignDocs = remember(state.documents) {
        state.documents.filter { !it.status.contains("Signed", ignoreCase = true) && !it.status.contains("Archived", ignoreCase = true) }
    }

    val archiveEligibleDocs = remember(state.documents) {
        state.documents.filter { !it.status.contains("Archived", ignoreCase = true) }
    }

    val filteredArchives = remember(state.archivedDocuments, archivePolicyFilter) {
        state.archivedDocuments.filter { item ->
            when (archivePolicyFilter) {
                "All" -> true
                "Legal Hold" -> item.legalHold
                else -> item.retentionPolicy == archivePolicyFilter
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Enterprise Document & E-Registry Command Summary Banner
        item {
            EOfficeHeaderBanner(
                lang = lang,
                activeDocsCount = state.documents.size,
                signedCount = signedCount,
                revisionsCount = totalRevisions,
                archivedCount = archivedCount,
                onRegisterClick = {
                    activeTab = EOfficeTab.REGISTRY
                    showRegisterForm = !showRegisterForm
                },
                onQrQuickClick = { activeTab = EOfficeTab.QR_VERIFY }
            )
        }

        // Scrollable 5-Tab Sovereign Pill Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EOfficeTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("eoffice_tab_${tab.name.lowercase()}")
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
            EOfficeTab.REGISTRY -> {
                item {
                    AnimatedVisibility(visible = showRegisterForm) {
                        RegisterDocumentFormCard(
                            lang = lang,
                            onCancel = { showRegisterForm = false },
                            onSubmit = { dir, title, dept, classification, counterparty ->
                                vm.registerNewDocument(dir, title, dept, classification, counterparty)
                                showRegisterForm = false
                            }
                        )
                    }
                }

                // Search & Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    if (lang == AppLanguage.LO) "ຄົ້ນຫາເລກທີ, ຫົວຂໍ້, ພາກສ່ວນ ຫຼື ລະຫັດ QR..."
                                    else "Search doc number, title, ministry, or QR token..."
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("eoffice_search_input")
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("All", "Incoming", "Outgoing", "Internal").forEach { dir ->
                                FilterChip(
                                    selected = dirFilter == dir,
                                    onClick = { dirFilter = dir },
                                    label = {
                                        Text(
                                            when {
                                                lang == AppLanguage.LO && dir == "Incoming" -> "ຂາເຂົ້າ"
                                                lang == AppLanguage.LO && dir == "Outgoing" -> "ຂາອອກ"
                                                lang == AppLanguage.LO && dir == "Internal" -> "ພາຍໃນ"
                                                lang == AppLanguage.LO && dir == "All" -> "ທັງໝົດ"
                                                else -> dir
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("doc_filter_${dir.lowercase()}")
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("All", "Confidential", "Restricted", "Internal").forEach { cls ->
                                FilterChip(
                                    selected = classFilter == cls,
                                    onClick = { classFilter = cls },
                                    label = { Text(cls, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("doc_class_${cls.lowercase()}")
                                )
                            }
                        }
                    }
                }

                if (filteredDocs.isEmpty()) {
                    item {
                        EmptyDocumentsCard(lang = lang)
                    }
                } else {
                    items(filteredDocs, key = { it.id }) { doc ->
                        EOfficeDocumentCard(
                            doc = doc,
                            lang = lang,
                            onOpenDetail = { vm.openDocumentDetail(doc.id) },
                            onVerifyQr = {
                                qrInput = doc.qrHash
                                qrEvaluatedToken = doc.qrHash
                                qrMatchedDoc = doc
                                vm.logQrVerification(doc.qrHash, doc)
                                activeTab = EOfficeTab.QR_VERIFY
                            }
                        )
                    }
                }
            }

            EOfficeTab.QR_VERIFY -> {
                item {
                    QrVerificationPanel(
                        lang = lang,
                        docs = state.documents,
                        tokenInput = qrInput,
                        evaluatedToken = qrEvaluatedToken,
                        matchedDoc = qrMatchedDoc,
                        onTokenChange = { qrInput = it },
                        onVerify = { token ->
                            val clean = token.trim()
                            val match = state.documents.firstOrNull {
                                it.qrHash.equals(clean, ignoreCase = true) ||
                                    it.docNumber.equals(clean, ignoreCase = true)
                            }
                            qrEvaluatedToken = clean
                            qrMatchedDoc = match
                            vm.logQrVerification(clean, match)
                        },
                        onOpenMatched = { doc -> vm.openDocumentDetail(doc.id) }
                    )
                }
            }

            EOfficeTab.SIGNATURE_QUEUE -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຄິວລໍຖ້າລົງລາຍເຊັນ (${pendingSignDocs.size})" else "Pending Electronic & PKI Signatures (${pendingSignDocs.size})",
                        subtitle = if (lang == AppLanguage.LO)
                            "ເລືອກເອກະສານເພື່ອເປີດແປ້ນເຊັນເອເລັກໂຕຣນິກ ແລະ ປະທັບຕາ LHSE"
                        else
                            "Select a document to open the interactive signature pad & digital seal"
                    )
                }
                if (pendingSignDocs.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = EmeraldOperational.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = EmeraldOperational)
                                Text(
                                    text = if (lang == AppLanguage.LO) "ເອກະສານທັງໝົດຖືກລົງລາຍເຊັນແລ້ວ!" else "All registered DEMO documents are signed and sealed.",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldOperational
                                )
                            }
                        }
                    }
                } else {
                    items(pendingSignDocs, key = { "sig_${it.id}" }) { doc ->
                        EOfficeDocumentCard(
                            doc = doc,
                            lang = lang,
                            onOpenDetail = { vm.openDocumentDetail(doc.id) },
                            onVerifyQr = {
                                qrInput = doc.qrHash
                                qrEvaluatedToken = doc.qrHash
                                qrMatchedDoc = doc
                                vm.logQrVerification(doc.qrHash, doc)
                                activeTab = EOfficeTab.QR_VERIFY
                            }
                        )
                    }
                }
            }

            EOfficeTab.VERSION_CONTROL -> {
                item {
                    DocumentVersionControlSection(
                        lang = lang,
                        docs = state.documents,
                        selectedDocId = selectedVersionDocId,
                        onSelectDoc = { selectedVersionDocId = it },
                        onCommitVersion = { doc, note -> vm.bumpDocumentVersion(doc, note) },
                        onOpenSignature = { doc -> vm.openDocumentDetail(doc.id) }
                    )
                }
            }

            EOfficeTab.ARCHIVE_VAULT -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຄັງຈັດເກັບຖາວອນ (WORM Archive Vault)" else "Secure WORM Archive Vault",
                        subtitle = if (lang == AppLanguage.LO)
                            "${state.archivedDocuments.size} ລາຍການ • AES-256-GCM • ຄວບຄຸມອາຍຸການເກັບຮັກສາ & Legal Hold"
                        else
                            "${state.archivedDocuments.size} sealed records • AES-256-GCM • Retention & Legal Hold",
                        actionLabel = if (showArchiveComposer) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ຈັດເກັບ" else "+ Seal Doc"),
                        onActionClick = { showArchiveComposer = !showArchiveComposer },
                        actionTag = "archive_toggle_composer_btn"
                    )
                }

                item {
                    AnimatedVisibility(visible = showArchiveComposer) {
                        ArchiveDocumentToVaultComposer(
                            lang = lang,
                            eligibleDocs = archiveEligibleDocs,
                            onCancel = { showArchiveComposer = false },
                            onSeal = { doc, policy, hold ->
                                vm.archiveDocumentToVault(doc, policy, hold)
                                showArchiveComposer = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Permanent Charter", "10-Year State Audit", "5-Year Operational", "Legal Hold").forEach { pol ->
                            FilterChip(
                                selected = archivePolicyFilter == pol,
                                onClick = { archivePolicyFilter = pol },
                                label = { Text(pol, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("archive_filter_${pol.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredArchives, key = { it.id }) { arc ->
                    ArchivedVaultRecordCard(
                        item = arc,
                        lang = lang,
                        onVerifyIntegrity = { vm.verifyArchiveIntegrity(arc) },
                        onToggleLegalHold = { vm.toggleArchiveLegalHold(arc) }
                    )
                }
            }
        }
    }
}

/**
 * Module 07 — Document Detail, Interactive Electronic Signature Pad,
 * PKI Digital Signature & LHSE Digital Seal Screen (Wireframe #11).
 */
@Composable
fun DocumentSignatureWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val doc = state.documents.firstOrNull { it.id == state.selectedDocumentId } ?: state.documents.first()

    var selectedSigMode by remember(doc.id) {
        mutableStateOf(if (doc.signatureType == "Digital PKI") "Digital PKI" else "Electronic")
    }
    var applyDigitalStamp by remember(doc.id) { mutableStateOf(true) }
    var strokes by remember(doc.id) { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var activeStroke by remember(doc.id) { mutableStateOf<List<Offset>>(emptyList()) }
    var showVersionHistory by remember(doc.id) { mutableStateOf(false) }

    val hasDrawnSignature = strokes.isNotEmpty() || activeStroke.size > 1
    val isSigned = doc.status.contains("Signed", ignoreCase = true)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // Back to Registry Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { vm.navigateTo(WireframeRoute.EOFFICE_REGISTRY) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("doc_back_registry_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ກັບຄືນທະບຽນ E-Office" else "Back to Registry")
                }
                OutlinedButton(
                    onClick = { vm.triggerReportExport("${doc.docNumber} (${doc.version}) Sealed Copy", "PDF") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("doc_export_pdf_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
            }
        }

        // Official Document Metadata Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(text = doc.direction.uppercase(), toneColor = directionAccent(doc.direction))
                            StatusBadge(text = doc.docNumber, toneColor = SovereignNavy)
                        }
                        StatusBadge(text = doc.version, toneColor = SovereignGold)
                    }
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${doc.counterparty} • ${doc.departmentCode} • ${doc.registeredDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        StatusBadge(
                            text = doc.status,
                            toneColor = if (isSigned) EmeraldOperational else AmberWarning
                        )
                        StatusBadge(
                            text = doc.classification,
                            toneColor = if (doc.classification == "Confidential") CrimsonAlert else SapphireInfo
                        )
                        if (doc.stampApplied) {
                            StatusBadge(text = "LHSE Seal Applied", toneColor = EmeraldOperational)
                        }
                    }

                    if (doc.signedBy != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldOperational.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldOperational, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Signed (${doc.signatureType}) by ${doc.signedBy}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldOperational,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // QR Seal & SHA-256 Digest Block
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DeterministicQrCanvas(
                                seed = doc.qrHash,
                                modifier = Modifier.size(68.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ລະຫັດກວດສອບ QR & SHA-256" else "QR Seal & SHA-256 Digest",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = doc.qrHash,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = SovereignNavy
                                )
                                Text(
                                    text = "SHA-256: ${doc.sha256Digest}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            LhseDigitalSealCanvas(
                                active = doc.stampApplied || applyDigitalStamp,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    // Expandable Version History & Revision Bump
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showVersionHistory = !showVersionHistory },
                            modifier = Modifier.testTag("doc_version_history_toggle")
                        ) {
                            Icon(
                                imageVector = if (showVersionHistory) Icons.Filled.ExpandLess else Icons.Filled.History,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (lang == AppLanguage.LO) "ປະຫວັດເວີຊັ່ນ (${doc.versionNotes.size})"
                                else "Version History (${doc.versionNotes.size})"
                            )
                        }
                        TextButton(
                            onClick = { vm.bumpDocumentVersion(doc, "Revision updated by ${state.currentRole.title.en}") },
                            modifier = Modifier.testTag("doc_bump_version_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+0.1 Rev")
                        }
                    }
                    AnimatedVisibility(visible = showVersionHistory) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            doc.versionNotes.forEach { note ->
                                Text(
                                    text = "• $note",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Electronic & PKI Signature Console
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ແປ້ນລົງລາຍເຊັນເອເລັກໂຕຣນິກ & ດິຈິຕອນ PKI" else "Electronic & Digital PKI Signature Pad",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedSigMode == "Electronic",
                            onClick = { selectedSigMode = "Electronic" },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("sig_mode_electronic")
                        ) {
                            Text(if (lang == AppLanguage.LO) "ລາຍເຊັນເອເລັກໂຕຣນິກ" else "Electronic Draw")
                        }
                        SegmentedButton(
                            selected = selectedSigMode == "Digital PKI",
                            onClick = { selectedSigMode = "Digital PKI" },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("sig_mode_pki")
                        ) {
                            Text(if (lang == AppLanguage.LO) "ດິຈິຕອນ PKI (X.509)" else "Digital PKI")
                        }
                    }

                    if (selectedSigMode == "Electronic") {
                        Text(
                            text = if (lang == AppLanguage.LO)
                                "ແຕ້ມລາຍເຊັນດ້ວຍນິ້ວມືໃນກອບດ້ານລຸ່ມ ຫຼື ກົດໃຊ້ລາຍເຊັນຕົວຢ່າງ:"
                            else
                                "Draw your signature inside the pad below, or tap Auto-Fill Demo Signature:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .pointerInput(doc.id) {
                                    detectDragGestures(
                                        onDragStart = { offset -> activeStroke = listOf(offset) },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            activeStroke = activeStroke + change.position
                                        },
                                        onDragEnd = {
                                            if (activeStroke.size > 1) {
                                                strokes = strokes + listOf(activeStroke)
                                            }
                                            activeStroke = emptyList()
                                        }
                                    )
                                }
                                .testTag("electronic_signature_pad")
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Signature baseline
                                val baselineY = size.height * 0.78f
                                drawLine(
                                    color = Color(0xFFCBD5E1),
                                    start = Offset(24f, baselineY),
                                    end = Offset(size.width - 24f, baselineY),
                                    strokeWidth = 2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                                )
                                (strokes + listOf(activeStroke)).forEach { pts ->
                                    if (pts.size > 1) {
                                        val path = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                                        }
                                        drawPath(
                                            path = path,
                                            color = SovereignNavy,
                                            style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }
                            }
                            if (!hasDrawnSignature) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ເຊັນບ່ອນນີ້ (Sign Here)" else "Sign Here",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    strokes = listOf(
                                        listOf(
                                            Offset(60f, 180f), Offset(95f, 90f), Offset(130f, 175f),
                                            Offset(175f, 120f), Offset(220f, 160f), Offset(280f, 105f),
                                            Offset(345f, 155f), Offset(430f, 130f)
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sig_autofill_demo_button")
                            ) {
                                Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (lang == AppLanguage.LO) "ລາຍເຊັນຕົວຢ່າງ" else "Demo Stroke")
                            }
                            OutlinedButton(
                                onClick = {
                                    strokes = emptyList()
                                    activeStroke = emptyList()
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sig_clear_pad_button")
                            ) {
                                Text(if (lang == AppLanguage.LO) "ລ້າງ" else "Clear")
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldOperational.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "PKI X.509 Hardware / Cloud Certificate Ready (DEMO)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldOperational,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Signer: ${state.currentRole.userDemoName} • MFA Verified • SHA-256 Timestamped Signature",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = applyDigitalStamp,
                            onCheckedChange = { applyDigitalStamp = it },
                            modifier = Modifier.testTag("sig_apply_stamp_checkbox")
                        )
                        Text(
                            text = if (lang == AppLanguage.LO) "ປະທັບຕາອົງກອນ LHSE ດິຈິຕອນພ້ອມ QR" else "Embed Official LHSE Digital Stamp & QR Seal",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            if (selectedSigMode == "Electronic" && !hasDrawnSignature) {
                                vm.showSweetAlert(
                                    SweetAlertState(
                                        type = SweetAlertType.WARNING,
                                        title = BiText("Signature Stroke Required", "ກະລຸນາແຕ້ມລາຍເຊັນກ່ອນ"),
                                        message = BiText(
                                            "Draw your signature on the pad (or tap 'Demo Stroke') before sealing with Electronic Signature.",
                                            "ກະລຸນາແຕ້ມລາຍເຊັນໃນກອບ ຫຼື ກົດປຸ່ມ 'ລາຍເຊັນຕົວຢ່າງ' ກ່ອນຢືນຢັນ."
                                        ),
                                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                                        cancelLabel = null
                                    )
                                )
                            } else {
                                vm.signDocument(doc, selectedSigMode, applyDigitalStamp)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedSigMode == "Digital PKI") EmeraldOperational else SovereignNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("sign_execute_button")
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.LO)
                                "ຢືນຢັນລົງລາຍເຊັນ ($selectedSigMode)"
                            else
                                "Apply $selectedSigMode Signature & Seal"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EOfficeHeaderBanner(
    lang: AppLanguage,
    activeDocsCount: Int,
    signedCount: Int,
    revisionsCount: Int,
    archivedCount: Int,
    onRegisterClick: () -> Unit,
    onQrQuickClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF1A4373))))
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
                            text = if (lang == AppLanguage.LO) "ຄຸ້ມຄອງເອກະສານ ແລະ ທະບຽນດິຈິຕອນ LHSE" else "Enterprise Document & E-Registry Vault",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Repository • Digital Signatures • Version Control • WORM Archive",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright
                        )
                    }
                    StatusBadge(text = "$archivedCount Vault", toneColor = Color(0xFF34D399))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EOfficeStatChip(if (lang == AppLanguage.LO) "ເອກະສານ" else "Docs", "$activeDocsCount", SapphireInfo, Modifier.weight(1f))
                    EOfficeStatChip(if (lang == AppLanguage.LO) "ເຊັນແລ້ວ" else "Signed", "$signedCount", Color(0xFF34D399), Modifier.weight(1f))
                    EOfficeStatChip(if (lang == AppLanguage.LO) "ເວີຊັ່ນ" else "Revisions", "$revisionsCount", SovereignGoldBright, Modifier.weight(1f))
                    EOfficeStatChip(if (lang == AppLanguage.LO) "ຄັງຖາວອນ" else "Archived", "$archivedCount", AmberWarning, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRegisterClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = SovereignNavyDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("eoffice_register_button")
                    ) {
                        Icon(Icons.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ລົງທະບຽນໃໝ່" else "Register Doc")
                    }
                    OutlinedButton(
                        onClick = onQrQuickClick,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("eoffice_qr_verify_shortcut")
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ກວດສອບ QR" else "Verify QR")
                    }
                }
            }
        }
    }
}

@Composable
private fun EOfficeStatChip(label: String, count: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            Text(count, style = MaterialTheme.typography.titleMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun RegisterDocumentFormCard(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    var direction by remember { mutableStateOf("Incoming") }
    var title by remember { mutableStateOf("") }
    var counterparty by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("EXEC") }
    var classification by remember { mutableStateOf("Restricted") }

    val previewCode = when (direction) {
        "Incoming" -> "LHSE/IN/2026-AUTO"
        "Outgoing" -> "LHSE/OUT/2026-AUTO"
        else -> "LHSE/INT/2026-AUTO"
    }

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
                    text = if (lang == AppLanguage.LO) "ລົງທະບຽນເອກະສານໃໝ່" else "Register New Official Document",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = previewCode, toneColor = SovereignNavy)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Incoming", "Outgoing", "Internal").forEach { dir ->
                    FilterChip(
                        selected = direction == dir,
                        onClick = { direction = dir },
                        label = { Text(dir) },
                        modifier = Modifier.testTag("reg_dir_${dir.lowercase()}")
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ເອກະສານ" else "Document Subject / Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_doc_title_input")
            )
            OutlinedTextField(
                value = counterparty,
                onValueChange = { counterparty = it },
                label = {
                    Text(
                        if (direction == "Incoming") "Sender (e.g. Ministry of Finance)"
                        else if (direction == "Outgoing") "Recipient Organization"
                        else "Target Departments"
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_doc_counterparty_input")
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT").forEach { dept ->
                    FilterChip(
                        selected = department == dept,
                        onClick = { department = dept },
                        label = { Text(dept, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Internal", "Restricted", "Confidential").forEach { cls ->
                    FilterChip(
                        selected = classification == cls,
                        onClick = { classification = cls },
                        label = { Text(cls, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel") }
                Button(
                    onClick = { onSubmit(direction, title, department, classification, counterparty) },
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("reg_doc_submit_button")
                ) { Text(if (lang == AppLanguage.LO) "ອອກເລກທີ & QR" else "Assign No. & QR") }
            }
        }
    }
}

@Composable
private fun EOfficeDocumentCard(
    doc: DemoDocument,
    lang: AppLanguage,
    onOpenDetail: () -> Unit,
    onVerifyQr: () -> Unit
) {
    val isSigned = doc.status.contains("Signed", ignoreCase = true)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("doc_card_${doc.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = doc.direction, toneColor = directionAccent(doc.direction))
                    StatusBadge(text = doc.docNumber, toneColor = SovereignNavy)
                }
                StatusBadge(text = doc.version, toneColor = SovereignGold)
            }
            Text(doc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "${doc.counterparty} • ${doc.departmentCode} • ${doc.classification}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = doc.status,
                    toneColor = if (isSigned) EmeraldOperational else AmberWarning
                )
                Text(
                    text = doc.qrHash,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenDetail,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("doc_open_sign_${doc.id}")
                ) {
                    Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSigned) (if (lang == AppLanguage.LO) "ເບິ່ງລາຍເຊັນ" else "View Seal") else (if (lang == AppLanguage.LO) "ເປີດ & ເຊັນ" else "Open & Sign"))
                }
                OutlinedButton(
                    onClick = onVerifyQr,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("doc_verify_qr_${doc.id}")
                ) {
                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("QR")
                }
            }
        }
    }
}

@Composable
private fun QrVerificationPanel(
    lang: AppLanguage,
    docs: List<DemoDocument>,
    tokenInput: String,
    evaluatedToken: String?,
    matchedDoc: DemoDocument?,
    onTokenChange: (String) -> Unit,
    onVerify: (String) -> Unit,
    onOpenMatched: (DemoDocument) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = if (lang == AppLanguage.LO) "ກວດສອບຄວາມຖືກຕ້ອງເອກະສານຜ່ານ QR & SHA-256" else "LHSE QR & SHA-256 Authenticity Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (lang == AppLanguage.LO)
                    "ປ້ອນລະຫັດ QR ຫຼື ເລກທີເອກະສານ ເພື່ອກວດສອບກັບທະບຽນກາງ LHSE"
                else
                    "Enter a QR verification token or LHSE document number to verify seal integrity against the central registry.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DeterministicQrCanvas(
                    seed = tokenInput.ifBlank { "QR-LHSE" },
                    modifier = Modifier.size(84.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = onTokenChange,
                        label = { Text("QR Token / Doc No.") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_verify_input")
                    )
                    Button(
                        onClick = { onVerify(tokenInput) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("qr_verify_submit_button")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ກວດສອບຄວາມຖືກຕ້ອງ" else "Verify Authenticity")
                    }
                }
            }

            // Quick test tokens
            Text(
                text = if (lang == AppLanguage.LO) "ທົດສອບລະຫັດດ່ວນ:" else "Quick Test Tokens:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                docs.take(3).forEach { d ->
                    AssistChip(
                        onClick = {
                            onTokenChange(d.qrHash)
                            onVerify(d.qrHash)
                        },
                        label = { Text(d.qrHash, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily) }
                    )
                }
                AssistChip(
                    onClick = {
                        val fake = "QR-FORGED-0000-XXXX"
                        onTokenChange(fake)
                        onVerify(fake)
                    },
                    label = { Text("Test Forged QR", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert) },
                    modifier = Modifier.testTag("qr_test_forged_chip")
                )
            }

            // Verification Verdict Card
            if (evaluatedToken != null) {
                if (matchedDoc != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldOperational.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, EmeraldOperational),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_result_authentic")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Authentic Document", tint = EmeraldOperational)
                                Text(
                                    text = if (lang == AppLanguage.LO) "ເອກະສານແທ້ • ກົງກັບທະບຽນ LHSE" else "AUTHENTIC • SHA-256 REGISTRY MATCH",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldOperational,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("${matchedDoc.docNumber} (${matchedDoc.version}) • ${matchedDoc.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Status: ${matchedDoc.status} • Signature: ${matchedDoc.signatureType} • Signer: ${matchedDoc.signedBy ?: "Pending"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "SHA-256: ${matchedDoc.sha256Digest}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily
                            )
                            TextButton(
                                onClick = { onOpenMatched(matchedDoc) },
                                modifier = Modifier.testTag("qr_open_matched_doc_button")
                            ) {
                                Text(if (lang == AppLanguage.LO) "ເປີດລາຍລະອຽດ ແລະ ລາຍເຊັນ ›" else "Open Document & Signature ›")
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, CrimsonAlert),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_result_invalid")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.GppMaybe, contentDescription = "Invalid Token", tint = CrimsonAlert)
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ພົບໃນທະບຽນ • ອາດຖືກປອມແປງ" else "UNVERIFIED / POSSIBLE TAMPER DETECTED",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Token '$evaluatedToken' does not match any official LHSE document hash. Security audit entry logged.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDocumentsCard(lang: AppLanguage) {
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
            Icon(Icons.Filled.FolderOff, contentDescription = "No Documents", modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = if (lang == AppLanguage.LO) "ບໍ່ພົບເອກະສານທີ່ກົງກັບເງື່ອນໄຂ" else "No matching documents found",
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun DeterministicQrCanvas(
    seed: String,
    modifier: Modifier = Modifier
) {
    val hash = remember(seed) { seed.hashCode() }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(5.dp)
    ) {
        val cells = 9
        val cellSize = size.minDimension / cells
        fun drawFinder(startX: Int, startY: Int) {
            for (dx in 0..2) {
                for (dy in 0..2) {
                    val isBorder = dx == 0 || dx == 2 || dy == 0 || dy == 2
                    val isCenter = dx == 1 && dy == 1
                    if (isBorder || isCenter) {
                        drawRect(
                            color = SovereignNavyDeep,
                            topLeft = Offset((startX + dx) * cellSize, (startY + dy) * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(cells - 3, 0)
        drawFinder(0, cells - 3)

        for (x in 0 until cells) {
            for (y in 0 until cells) {
                val inFinder = (x < 3 && y < 3) || (x >= cells - 3 && y < 3) || (x < 3 && y >= cells - 3)
                if (!inFinder) {
                    val bit = abs((hash * 31 + x * 17 + y * 13) % 7)
                    if (bit < 3) {
                        drawRect(
                            color = SovereignNavy,
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LhseDigitalSealCanvas(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val tone = if (active) EmeraldOperational else Color(0xFF94A3B8)
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f - 4f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = tone.copy(alpha = 0.12f), radius = radius, center = center)
        drawCircle(color = tone, radius = radius, center = center, style = Stroke(width = 3f))
        drawCircle(
            color = SovereignGold,
            radius = radius * 0.76f,
            center = center,
            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        )
        drawCircle(color = tone, radius = radius * 0.28f, center = center)
    }
}

private fun directionAccent(direction: String): Color = when (direction) {
    "Incoming" -> SapphireInfo
    "Outgoing" -> SovereignGold
    else -> EmeraldOperational
}
