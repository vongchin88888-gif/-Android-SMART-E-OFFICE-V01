package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BlueprintDeliverablesAtoI
import com.example.data.BlueprintDeliverablesJtoR
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.BlueprintPdfExportConfig
import com.example.util.BlueprintPdfExporter
import com.example.util.BlueprintPdfScope
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class BlueprintViewerTab(val label: BiText, val icon: ImageVector) {
    SUMMARY_CARDS(BiText("Summary (A–R)", "ສະຫຼຸບ (A–R)"), Icons.Filled.ViewAgenda),
    DOC_VIEWER(BiText("Doc Reader", "ອ່ານເອກະສານ"), Icons.Filled.MenuBook),
    DIAGRAMS(BiText("Diagrams (5)", "ແຜນຜັງ (5)"), Icons.Filled.AccountTree)
}

/**
 * Dedicated Phase 0 Enterprise Architecture Blueprint Deliverables (A–R) Document Viewer.
 * Features filterable A–R Summary Cards, Interactive Document Reader with contextual
 * architectural diagrams, standalone 5-Diagram Topology Gallery, and native A4 PDF Export Options.
 */
@Composable
fun BlueprintHubScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val context = LocalContext.current
    val lang = state.language
    val selectedDeliverable = state.selectedDeliverable
    val allDeliverables = remember { BlueprintDeliverablesJtoR.allDeliverables }
    val currentDoc = remember(selectedDeliverable) {
        allDeliverables.firstOrNull { it.id == selectedDeliverable } ?: allDeliverables.first()
    }

    var activeTab by remember { mutableStateOf(BlueprintViewerTab.SUMMARY_CARDS) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var subTab by remember(selectedDeliverable) { mutableIntStateOf(0) }
    var selectedDiagram by remember { mutableStateOf(BlueprintDiagramType.SYSTEM_5_LAYER) }

    // PDF export sheet state
    var showPdfSheet by remember { mutableStateOf(false) }
    var pdfConfig by remember { mutableStateOf(BlueprintPdfExportConfig()) }

    BackHandler(enabled = activeTab != BlueprintViewerTab.SUMMARY_CARDS) {
        activeTab = BlueprintViewerTab.SUMMARY_CARDS
    }

    // Zero-permission Storage Access Framework PDF creator
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val res = BlueprintPdfExporter.exportToUri(
                context = context,
                uri = uri,
                deliverables = allDeliverables,
                selected = currentDoc,
                config = pdfConfig,
                lang = lang
            )
            if (res.success) {
                vm.recordBlueprintPdfExport(
                    fileName = res.fileName,
                    scopeLabel = pdfConfig.scope.name,
                    pageCount = res.pageCount,
                    sizeKb = res.sizeKb,
                    sha256Short = res.sha256Short,
                    savedToUserStorage = true
                )
            }
        }
    }

    val categories = remember {
        allDeliverables.map { it.id.category.en }.distinct()
    }
    val filteredDeliverables = remember(searchQuery, selectedCategory, lang) {
        allDeliverables.filter { doc ->
            val matchesCat = selectedCategory == null || doc.id.category.en == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                doc.id.code.lowercase().contains(q) ||
                doc.id.title.en.lowercase().contains(q) ||
                doc.id.title.lo.lowercase().contains(q) ||
                doc.executiveSummary.en.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    fun openPdfOptionsFor(doc: BlueprintDeliverable, scope: BlueprintPdfScope = BlueprintPdfScope.SINGLE_DELIVERABLE) {
        vm.selectDeliverable(doc.id)
        pdfConfig = pdfConfig.copy(scope = scope)
        showPdfSheet = true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("phase0_blueprint_viewer_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Hero Banner with KPIs & Quick PDF Export CTA
        item {
            BlueprintHeroBannerCard(
                lang = lang,
                syncedCount = state.blueprintCloudMap.size,
                onOpenMasterPdfOptions = {
                    openPdfOptionsFor(currentDoc, BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R)
                }
            )
        }

        // Top-Level 3-Mode Pill Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BlueprintViewerTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("blueprint_mode_${tab.name.lowercase()}"),
                        leadingIcon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label.get(lang),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SovereignNavy,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = SovereignGold
                        )
                    )
                }
            }
        }

        when (activeTab) {
            BlueprintViewerTab.SUMMARY_CARDS -> {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blueprint_search_input"),
                        placeholder = {
                            Text(
                                BiText(
                                    "Search Deliverables A–R (e.g., SRS, ERD, RBAC, ZKTeco)...",
                                    "ຄົ້ນຫາເອກະສານ A–R (ເຊັ່ນ: SRS, ERD, RBAC, ZKTeco)..."
                                ).get(lang)
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Deliverables") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear Search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("blueprint_cat_all"),
                            label = { Text(BiText("All (18)", "ທັງໝົດ (18)").get(lang)) }
                        )
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("blueprint_cat_${cat.lowercase().replace(" ", "_")}"),
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = BiText("Phase 0 Deliverables Catalog (A–R)", "ລາຍການເອກະສານແຜນແມ່ບົດ Phase 0 (A–R)").get(lang),
                        subtitle = BiText(
                            "Showing ${filteredDeliverables.size} of 18 executive architecture specifications",
                            "ສະແດງ ${filteredDeliverables.size} ຈາກທັງໝົດ 18 ເອກະສານສະຖາປັດຕະຍະກຳ"
                        ).get(lang)
                    )
                }

                items(filteredDeliverables, key = { it.id.code }) { doc ->
                    BlueprintDeliverableSummaryCard(
                        doc = doc,
                        lang = lang,
                        isActive = doc.id == selectedDeliverable,
                        onReadDocument = {
                            vm.selectDeliverable(doc.id)
                            activeTab = BlueprintViewerTab.DOC_VIEWER
                        },
                        onQuickExportPdf = {
                            openPdfOptionsFor(doc, BlueprintPdfScope.SINGLE_DELIVERABLE)
                        }
                    )
                }
            }

            BlueprintViewerTab.DOC_VIEWER -> {
                // Quick A–R horizontal switcher
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(DeliverableId.entries) { item ->
                            val selected = item == selectedDeliverable
                            FilterChip(
                                selected = selected,
                                onClick = { vm.selectDeliverable(item) },
                                label = {
                                    Text(
                                        text = "${item.code}. ${item.title.get(lang)}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("deliverable_chip_${item.code.lowercase()}")
                            )
                        }
                    }
                }

                // Active Deliverable Header + Export PDF & Diagram Actions
                item {
                    val linkedDiagram = diagramForDeliverable(currentDoc.id)
                    Card(
                        shape = MaterialTheme.shapes.medium,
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
                                StatusBadge(
                                    text = "DELIVERABLE ${currentDoc.id.code} • ${currentDoc.id.category.get(lang)}",
                                    toneColor = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = currentDoc.version,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFamily = MonoFontFamily
                                )
                            }
                            Text(
                                text = currentDoc.id.title.get(lang),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentDoc.executiveSummary.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { openPdfOptionsFor(currentDoc, BlueprintPdfScope.SINGLE_DELIVERABLE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("doc_viewer_export_pdf_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(BiText("Export PDF", "ສົ່ງອອກ PDF").get(lang), fontWeight = FontWeight.Bold)
                                }
                                if (linkedDiagram != null) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedDiagram = linkedDiagram
                                            activeTab = BlueprintViewerTab.DIAGRAMS
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("doc_viewer_open_diagram_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.AccountTree, contentDescription = "View Diagram", modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(BiText("Full Diagram", "ເບິ່ງແຜນຜັງ").get(lang), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Cloud Firestore Governance Card (Bookmark, Review Status, Sign-Off Notes, PDF Audit)
                if (state.cloudSyncConnected) {
                    item {
                        BlueprintCloudGovernanceCard(
                            doc = currentDoc,
                            cloudDoc = state.blueprintCloudMap[currentDoc.id.code],
                            lang = lang,
                            onToggleBookmark = { vm.toggleBlueprintBookmark(currentDoc) },
                            onUpdateReviewStatus = { nextStatus ->
                                vm.updateBlueprintReviewStatus(currentDoc, nextStatus)
                            },
                            onSaveSignOffNotes = { notes ->
                                vm.saveBlueprintSignOffNotes(currentDoc, notes)
                            }
                        )
                    }
                }

                // Contextual Embedded Architectural Diagram
                val embeddedDiagram = diagramForDeliverable(selectedDeliverable)
                if (embeddedDiagram != null && subTab == 0) {
                    item {
                        BlueprintDiagramCanvasCard(
                            diagramType = embeddedDiagram,
                            lang = lang,
                            onExportDiagramPdf = {
                                openPdfOptionsFor(currentDoc, BlueprintPdfScope.DIAGRAMS_COMPENDIUM)
                            }
                        )
                    }
                }

                // Interactive Deep Explorers for DB (D/E/F), API (G/H), RBAC (K/L)
                if (selectedDeliverable in listOf(DeliverableId.D_ERD, DeliverableId.E_SCHEMA, DeliverableId.F_DICT)) {
                    item {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf("Specification", "16-Domain Dictionary", "PostgreSQL DDL").forEachIndexed { idx, lbl ->
                                SegmentedButton(
                                    selected = subTab == idx,
                                    onClick = { subTab = idx },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                    modifier = Modifier.testTag("db_subtab_$idx")
                                ) { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                    if (subTab == 1) {
                        items(BlueprintDeliverablesAtoI.databaseTables) { table ->
                            DatabaseTableSpecCard(table = table)
                        }
                    } else if (subTab == 2) {
                        item {
                            CodeSpecBlock(
                                title = "PostgreSQL 16 Physical Schema (UUID + Locks + GIST)",
                                code = BlueprintDeliverablesAtoI.physicalPostgresDdl
                            )
                        }
                    }
                }

                if (selectedDeliverable in listOf(DeliverableId.G_API, DeliverableId.H_OPENAPI)) {
                    item {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf("Overview", "22 Endpoints (/api/v1)", "OpenAPI 3.1 YAML").forEachIndexed { idx, lbl ->
                                SegmentedButton(
                                    selected = subTab == idx,
                                    onClick = { subTab = idx },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                    modifier = Modifier.testTag("api_subtab_$idx")
                                ) { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                    if (subTab == 1) {
                        items(BlueprintDeliverablesAtoI.apiEndpoints) { ep ->
                            ApiEndpointCard(ep = ep)
                        }
                    } else if (subTab == 2) {
                        item {
                            CodeSpecBlock(
                                title = "OpenAPI 3.1 Specification (/api/v1)",
                                code = BlueprintDeliverablesAtoI.openApiSpecYaml
                            )
                        }
                    }
                }

                if (selectedDeliverable in listOf(DeliverableId.K_RBAC, DeliverableId.L_SCOPE)) {
                    item { RbacMatrixExplorerSection() }
                }

                if (subTab == 0) {
                    items(currentDoc.sections) { section ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = section.heading,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = section.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                section.bullets.forEach { bullet ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldOperational,
                                            modifier = Modifier
                                                .padding(top = 3.dp)
                                                .size(16.dp)
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                if (section.codeBlock != null) {
                                    CodeSpecBlock(
                                        title = section.codeLanguage ?: "SPECIFICATION",
                                        code = section.codeBlock
                                    )
                                }
                            }
                        }
                    }
                }

                // Direct launch into related live wireframe
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BiText("Validate in Interactive Prototype", "ທົດສອບໃນ Interactive Prototype").get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = BiText("Jump directly to the live wireframe for this deliverable.", "ເປີດໜ້າຈໍ Wireframe ທີ່ກ່ຽວຂ້ອງ").get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Button(
                                onClick = {
                                    val target = when (selectedDeliverable) {
                                        DeliverableId.K_RBAC, DeliverableId.L_SCOPE, DeliverableId.N_SECURITY -> WireframeRoute.SECURITY_RBAC
                                        DeliverableId.M_WORKFLOW -> WireframeRoute.WORKFLOW_DESIGNER
                                        DeliverableId.O_INTEGRATION -> WireframeRoute.ATTENDANCE
                                        else -> WireframeRoute.MASTER_DASHBOARD
                                    }
                                    vm.navigateTo(target)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("launch_related_wireframe_button")
                            ) {
                                Text(BiText("Open Wireframe", "ເປີດ Wireframe").get(lang))
                            }
                        }
                    }
                }
            }

            BlueprintViewerTab.DIAGRAMS -> {
                item {
                    SectionHeaderRow(
                        title = BiText("Enterprise Architectural Diagrams", "ແຜນຜັງສະຖາປັດຕະຍະກຳລະບົບອົງກອນ").get(lang),
                        subtitle = BiText(
                            "Tap any tier or node below each diagram to inspect protocols, SLAs & linked deliverables",
                            "ແຕະໃສ່ແຕ່ລະຊັ້ນ ຫຼື ໂນດ ເພື່ອກວດສອບໂປຣໂຕຄໍ, SLA ແລະ ເອກະສານທີ່ກ່ຽວຂ້ອງ"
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
                        BlueprintDiagramType.entries.forEach { d ->
                            val sel = d == selectedDiagram
                            FilterChip(
                                selected = sel,
                                onClick = { selectedDiagram = d },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("diagram_selector_${d.code.lowercase()}"),
                                label = { Text("${d.code} • ${d.title.get(lang)}", maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SovereignNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                item {
                    BlueprintDiagramCanvasCard(
                        diagramType = selectedDiagram,
                        lang = lang,
                        onOpenLinkedDeliverable = { id ->
                            vm.selectDeliverable(id)
                            activeTab = BlueprintViewerTab.DOC_VIEWER
                        },
                        onExportDiagramPdf = {
                            openPdfOptionsFor(currentDoc, BlueprintPdfScope.DIAGRAMS_COMPENDIUM)
                        }
                    )
                }

                // Show remaining diagrams below for rapid scrolling review
                items(BlueprintDiagramType.entries.filter { it != selectedDiagram }, key = { it.code }) { d ->
                    BlueprintDiagramCanvasCard(
                        diagramType = d,
                        lang = lang,
                        onOpenLinkedDeliverable = { id ->
                            vm.selectDeliverable(id)
                            activeTab = BlueprintViewerTab.DOC_VIEWER
                        },
                        onExportDiagramPdf = {
                            openPdfOptionsFor(currentDoc, BlueprintPdfScope.DIAGRAMS_COMPENDIUM)
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showPdfSheet) {
        BlueprintPdfExportModalSheet(
            lang = lang,
            selectedDoc = currentDoc,
            config = pdfConfig,
            onUpdateConfig = { pdfConfig = it },
            onDismiss = { showPdfSheet = false },
            onExportToAppVault = {
                showPdfSheet = false
                val res = BlueprintPdfExporter.exportToVault(
                    context = context,
                    deliverables = allDeliverables,
                    selected = currentDoc,
                    config = pdfConfig,
                    lang = lang
                )
                if (res.success) {
                    vm.recordBlueprintPdfExport(
                        fileName = res.fileName,
                        scopeLabel = pdfConfig.scope.name,
                        pageCount = res.pageCount,
                        sizeKb = res.sizeKb,
                        sha256Short = res.sha256Short,
                        savedToUserStorage = false
                    )
                }
            },
            onSaveToDeviceStorage = {
                showPdfSheet = false
                val suggested = BlueprintPdfExporter.suggestedFileName(currentDoc, pdfConfig.scope)
                createPdfLauncher.launch(suggested)
            }
        )
    }
}

@Composable
private fun BlueprintHeroBannerCard(
    lang: AppLanguage,
    syncedCount: Int,
    onOpenMasterPdfOptions: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blueprint_hero_banner"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy, SovereignNavyLight)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = "PHASE 0 • DELIVERABLES A–R",
                    toneColor = SovereignGoldBright
                )
                Text(
                    text = if (syncedCount > 0) "CLOUD $syncedCount/18 SYNCED" else "18 SPECS • 19 MODULES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (syncedCount > 0) Color(0xFF8EF0D6) else Color.White.copy(alpha = 0.8f),
                        fontFamily = MonoFontFamily
                    )
                )
            }
            Text(
                text = BiText(
                    "Enterprise Architecture Blueprint Viewer",
                    "ແຜນແມ່ບົດສະຖາປັດຕະຍະກຳລະບົບ (Phase 0 A–R)"
                ).get(lang),
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = BiText(
                    "Explore all 18 pre-development deliverables (A–R), interactive architectural topologies, 16-domain PostgreSQL DDL, OpenAPI 3.1 & native A4 PDF exports.",
                    "ກວດສອບເອກະສານວິເຄາະ ແລະ ອອກແບບຄົບ 18 ລາຍການ (A–R), ແຜນຜັງສະຖາປັດຕະຍະກຳ, ໂຄງສ້າງ PostgreSQL ແລະ ສົ່ງອອກໄຟລ໌ PDF A4."
                ).get(lang),
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.84f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroBlueprintMetric(Modifier.weight(1f), "18", BiText("Specs A–R", "ເອກະສານ").get(lang), SovereignGold)
                HeroBlueprintMetric(Modifier.weight(1f), "5", BiText("Diagrams", "ແຜນຜັງ").get(lang), EmeraldOperational)
                HeroBlueprintMetric(Modifier.weight(1f), "16", BiText("DB Domains", "ໂດເມນ DB").get(lang), SapphireInfo)
            }

            Button(
                onClick = onOpenMasterPdfOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("blueprint_hero_export_pdf_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = SovereignNavyDeep
                )
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export Master Blueprint PDF", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = BiText("Export Phase 0 PDF Pack (Options)", "ສົ່ງອອກຊຸດ PDF ແຜນແມ່ບົດ (ຕັ້ງຄ່າ)").get(lang),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HeroBlueprintMetric(
    modifier: Modifier,
    value: String,
    label: String,
    tone: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = tone,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
