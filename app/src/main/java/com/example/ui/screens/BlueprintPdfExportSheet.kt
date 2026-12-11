package com.example.ui.screens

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
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.BlueprintPdfExportConfig
import com.example.util.BlueprintPdfScope

/**
 * Deliverable Summary Card for the Phase 0 Blueprint Deliverables (A–R) Deck.
 */
@Composable
fun BlueprintDeliverableSummaryCard(
    doc: BlueprintDeliverable,
    lang: AppLanguage,
    isActive: Boolean,
    onReadDocument: () -> Unit,
    onQuickExportPdf: () -> Unit
) {
    val categoryTone = when (doc.id.category.en) {
        "Requirements" -> SapphireInfo
        "Architecture" -> SovereignGold
        "Database" -> EmeraldOperational
        "API & UX" -> SovereignNavyLight
        "Governance" -> CrimsonAlert
        else -> AmberWarning
    }
    val hasDiagram = diagramForDeliverable(doc.id) != null
    val hasCode = doc.sections.any { it.codeBlock != null }

    Card(
        onClick = onReadDocument,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blueprint_summary_card_${doc.id.code.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) SovereignGold else MaterialTheme.colorScheme.outlineVariant
        )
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(categoryTone.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = doc.id.code,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = categoryTone
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(text = doc.id.category.get(lang), toneColor = categoryTone)
                            Text(
                                text = doc.version,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = doc.id.title.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = doc.executiveSummary.get(lang),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Deliverable capability metadata pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniMetaBadge(
                    text = BiText("${doc.sections.size} Sections", "${doc.sections.size} ຫົວຂໍ້").get(lang),
                    tone = MaterialTheme.colorScheme.primary
                )
                if (hasDiagram) {
                    MiniMetaBadge(
                        text = BiText("Vector Diagram", "ແຜນຜັງສະຖາປັດຕະຍະກຳ").get(lang),
                        tone = EmeraldOperational
                    )
                }
                if (hasCode) {
                    MiniMetaBadge(
                        text = BiText("SQL / Spec Code", "ໂຄດ DDL / Spec").get(lang),
                        tone = SapphireInfo
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onReadDocument,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("blueprint_read_btn_${doc.id.code.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "Read Deliverable",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BiText("Read Spec", "ອ່ານເອກະສານ").get(lang),
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onQuickExportPdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("blueprint_pdf_btn_${doc.id.code.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = "PDF Export Options",
                        tint = CrimsonAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "PDF",
                        color = CrimsonAlert,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniMetaBadge(text: String, tone: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = tone.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = tone,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

/**
 * Interactive PDF Export Options Bottom Sheet for Phase 0 Blueprint Deliverables (A–R).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlueprintPdfExportModalSheet(
    lang: AppLanguage,
    selectedDoc: BlueprintDeliverable,
    config: BlueprintPdfExportConfig,
    onUpdateConfig: (BlueprintPdfExportConfig) -> Unit,
    onDismiss: () -> Unit,
    onExportToAppVault: () -> Unit,
    onSaveToDeviceStorage: () -> Unit
) {
    val estimatedPages = when (config.scope) {
        BlueprintPdfScope.SINGLE_DELIVERABLE -> if (config.includeCodeBlocks) 3 else 2
        BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R -> if (config.includeDiagrams) 28 else 22
        BlueprintPdfScope.DIAGRAMS_COMPENDIUM -> 6
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("blueprint_pdf_export_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CrimsonAlert.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = "PDF Export Options",
                            tint = CrimsonAlert
                        )
                    }
                    Column {
                        Text(
                            text = BiText("Phase 0 PDF Export Options", "ຕັ້ງຄ່າສົ່ງອອກ PDF ແຜນແມ່ບົດ").get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = BiText(
                                "Native A4 PDF Generator • ~$estimatedPages pages • Zero-Permission Export",
                                "ສ້າງໄຟລ໌ A4 PDF ແທ້ • ~$estimatedPages ໜ້າ • ປອດໄພ"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = MonoFontFamily
                            )
                        )
                    }
                }
            }

            HorizontalDivider()

            // Export Scope Options
            Text(
                text = BiText("Export Scope", "ຂອບເຂດເອກະສານທີ່ສົ່ງອອກ").get(lang),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ScopeOptionRow(
                    selected = config.scope == BlueprintPdfScope.SINGLE_DELIVERABLE,
                    title = BiText(
                        "Current Deliverable (${selectedDoc.id.code}: ${selectedDoc.id.title.en})",
                        "ເອກະສານປັດຈຸບັນ (${selectedDoc.id.code}: ${selectedDoc.id.title.lo})"
                    ).get(lang),
                    subtitle = BiText("Full specification, bullets, code & embedded diagram", "ຂໍ້ກຳນົດຄົບຖ້ວນ, ໂຄດ ແລະ ແຜນຜັງ").get(lang),
                    testTag = "pdf_scope_single",
                    onClick = { onUpdateConfig(config.copy(scope = BlueprintPdfScope.SINGLE_DELIVERABLE)) }
                )
                ScopeOptionRow(
                    selected = config.scope == BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R,
                    title = BiText("Complete Phase 0 Executive Pack (All 18 A–R)", "ຊຸດແຜນແມ່ບົດຄົບ 18 ເອກະສານ (A–R)").get(lang),
                    subtitle = BiText("Board-ready consolidated LHSE architecture compendium", "ສະຫຼຸບລວມສະຖາປັດຕະຍະກຳ LHSE ສຳລັບສະພາບໍລິຫານ").get(lang),
                    testTag = "pdf_scope_all",
                    onClick = { onUpdateConfig(config.copy(scope = BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R)) }
                )
                ScopeOptionRow(
                    selected = config.scope == BlueprintPdfScope.DIAGRAMS_COMPENDIUM,
                    title = BiText("Architectural Diagrams Pack (C, D, M, P, R)", "ຊຸດແຜນຜັງສະຖາປັດຕະຍະກຳ (C, D, M, P, R)").get(lang),
                    subtitle = BiText("5 core topology blueprints with executive notes", "5 ແຜນຜັງຫຼັກພ້ອມຄຳອະທິບາຍ").get(lang),
                    testTag = "pdf_scope_diagrams",
                    onClick = { onUpdateConfig(config.copy(scope = BlueprintPdfScope.DIAGRAMS_COMPENDIUM)) }
                )
            }

            // Orientation Selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !config.landscape,
                    onClick = { onUpdateConfig(config.copy(landscape = false)) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("pdf_orient_portrait")
                ) {
                    Text(BiText("A4 Portrait", "A4 ແນວຕັ້ງ").get(lang))
                }
                SegmentedButton(
                    selected = config.landscape,
                    onClick = { onUpdateConfig(config.copy(landscape = true)) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("pdf_orient_landscape")
                ) {
                    Text(BiText("A4 Landscape", "A4 ແນວນອນ").get(lang))
                }
            }

            // Content Inclusion Toggles
            ExportOptionToggleRow(
                label = BiText("Include Vector Architectural Diagrams", "ລວມແຜນຜັງສະຖາປັດຕະຍະກຳ").get(lang),
                checked = config.includeDiagrams,
                testTag = "pdf_opt_diagrams",
                onCheckedChange = { onUpdateConfig(config.copy(includeDiagrams = it)) }
            )
            ExportOptionToggleRow(
                label = BiText("Include SQL DDL & OpenAPI Code Blocks", "ລວມໂຄດ SQL DDL & OpenAPI").get(lang),
                checked = config.includeCodeBlocks,
                testTag = "pdf_opt_code",
                onCheckedChange = { onUpdateConfig(config.copy(includeCodeBlocks = it)) }
            )
            ExportOptionToggleRow(
                label = BiText("Bilingual EN/LO Executive Headers", "ຫົວຂໍ້ສອງພາສາ ອັງກິດ/ລາວ").get(lang),
                checked = config.bilingualHeader,
                testTag = "pdf_opt_bilingual",
                onCheckedChange = { onUpdateConfig(config.copy(bilingualHeader = it)) }
            )
            ExportOptionToggleRow(
                label = BiText("Sovereign Confidential Watermark & SHA-256", "ລາຍນ້ຳຄວາມລັບ LHSE & SHA-256").get(lang),
                checked = config.sovereignWatermark,
                testTag = "pdf_opt_watermark",
                onCheckedChange = { onUpdateConfig(config.copy(sovereignWatermark = it)) }
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSaveToDeviceStorage,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_save_device_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = "Save to Device", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Save As...", "ບັນທຶກເປັນ...").get(lang), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onExportToAppVault,
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_generate_vault_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy)
                ) {
                    Icon(
                        Icons.Filled.PictureAsPdf,
                        contentDescription = "Generate PDF",
                        tint = SovereignGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Generate PDF", "ສ້າງໄຟລ໌ PDF").get(lang), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ScopeOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SovereignNavy.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (selected) SovereignNavy else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExportOptionToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
