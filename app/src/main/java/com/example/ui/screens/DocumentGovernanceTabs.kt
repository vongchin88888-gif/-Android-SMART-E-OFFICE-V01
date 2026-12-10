package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

// =============================================================================
// VERSION CONTROL & REVISION LEDGER COMPONENTS
// =============================================================================
@Composable
fun DocumentVersionControlSection(
    lang: AppLanguage,
    docs: List<DemoDocument>,
    selectedDocId: String,
    onSelectDoc: (String) -> Unit,
    onCommitVersion: (DemoDocument, String) -> Unit,
    onOpenSignature: (DemoDocument) -> Unit
) {
    val activeDoc = remember(docs, selectedDocId) {
        docs.firstOrNull { it.id == selectedDocId } ?: docs.firstOrNull()
    }
    var changeNote by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeaderRow(
            title = if (lang == AppLanguage.LO) "ຄວບຄຸມເວີຊັ່ນເອກະສານ (Version Control)" else "Document Version Control Ledger",
            subtitle = if (lang == AppLanguage.LO)
                "ບັນທຶກປະຫວັດການແກ້ໄຂ ແລະ ຍົກເລີກລາຍເຊັນເກົ່າອັດຕະໂນມັດເມື່ອອັບເດດເວີຊັ່ນ"
            else
                "Immutable revision tracking • Auto-invalidates prior signatures on revision bump"
        )

        // Document Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            docs.forEach { doc ->
                FilterChip(
                    selected = activeDoc?.id == doc.id,
                    onClick = { onSelectDoc(doc.id) },
                    label = {
                        Text(
                            text = "${doc.docNumber} (${doc.version})",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ver_pick_${doc.id}")
                )
            }
        }

        if (activeDoc != null) {
            val isSigned = activeDoc.status.contains("Signed", ignoreCase = true)
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f))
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
                                text = "${activeDoc.docNumber} • ${activeDoc.departmentCode}",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MonoFontFamily,
                                color = SovereignNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeDoc.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(
                            text = activeDoc.version,
                            toneColor = SovereignGold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = activeDoc.status,
                            toneColor = if (isSigned) EmeraldOperational else AmberWarning
                        )
                        StatusBadge(
                            text = activeDoc.classification,
                            toneColor = if (activeDoc.classification == "Confidential") CrimsonAlert else SapphireInfo
                        )
                    }

                    Text(
                        text = "SHA-256: ${activeDoc.sha256Digest}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Commit Next Version Form
                    OutlinedTextField(
                        value = changeNote,
                        onValueChange = { changeNote = it },
                        label = {
                            Text(
                                if (lang == AppLanguage.LO) "ບັນທຶກການປ່ຽນແປງສຳລັບເວີຊັ່ນໃໝ່..."
                                else "Revision summary / change log note..."
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ver_change_note_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onCommitVersion(activeDoc, changeNote)
                                changeNote = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ver_commit_btn")
                        ) {
                            Icon(Icons.Filled.HistoryEdu, contentDescription = "Commit Revision", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ອອກເວີຊັ່ນໃໝ່" else "Check-In Revision")
                        }
                        OutlinedButton(
                            onClick = { onOpenSignature(activeDoc) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ver_open_esign_btn")
                        ) {
                            Icon(Icons.Filled.Draw, contentDescription = "Open Digital Signature", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ເປີດໜ້າເຊັນ" else "Sign / Seal")
                        }
                    }
                }
            }

            // Revision History Timeline Card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ປະຫວັດການແກ້ໄຂ (${activeDoc.versionNotes.size} ລາຍການ)"
                        else
                            "Revision History Timeline (${activeDoc.versionNotes.size} entries)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    activeDoc.versionNotes.reversed().forEachIndexed { idx, note ->
                        val isLatest = idx == 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isLatest) EmeraldOperational else MaterialTheme.colorScheme.outline)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isLatest) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isLatest) {
                                        StatusBadge(text = "CURRENT", toneColor = EmeraldOperational)
                                    }
                                }
                            }
                        }
                        if (idx < activeDoc.versionNotes.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// SECURE ARCHIVING VAULT & RETENTION GOVERNANCE COMPONENTS
// =============================================================================
@Composable
fun ArchiveDocumentToVaultComposer(
    lang: AppLanguage,
    eligibleDocs: List<DemoDocument>,
    onCancel: () -> Unit,
    onSeal: (DemoDocument, String, Boolean) -> Unit
) {
    var selectedDocId by remember(eligibleDocs) { mutableStateOf(eligibleDocs.firstOrNull()?.id ?: "") }
    var retentionPolicy by remember { mutableStateOf("10-Year State Audit") }
    var legalHold by remember { mutableStateOf(false) }

    val targetDoc = eligibleDocs.firstOrNull { it.id == selectedDocId } ?: eligibleDocs.firstOrNull()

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
                text = if (lang == AppLanguage.LO) "ຈັດເກັບເອກະສານເຂົ້າຄັງຖາວອນ (WORM Vault)" else "Seal Document into WORM Archive Vault",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (eligibleDocs.isEmpty()) {
                Text(
                    text = if (lang == AppLanguage.LO)
                        "ເອກະສານທັງໝົດຖືກຈັດເກັບແລ້ວ."
                    else
                        "All active registry documents are already sealed in the archive vault.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eligibleDocs.forEach { d ->
                        FilterChip(
                            selected = targetDoc?.id == d.id,
                            onClick = { selectedDocId = d.id },
                            label = { Text(d.docNumber, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                if (targetDoc != null) {
                    Text(
                        text = "${targetDoc.title} (${targetDoc.version})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("5-Year Operational", "10-Year State Audit", "Permanent Charter").forEach { pol ->
                        FilterChip(
                            selected = retentionPolicy == pol,
                            onClick = { retentionPolicy = pol },
                            label = { Text(pol, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ເປີດ Legal Hold (ຫ້າມທຳລາຍ)" else "Apply Legal / Audit Hold",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Prevents scheduled retention expiry disposal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = legalHold,
                        onCheckedChange = { legalHold = it },
                        modifier = Modifier.testTag("archive_composer_legal_hold_switch")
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
                            if (targetDoc != null) onSeal(targetDoc, retentionPolicy, legalHold)
                        },
                        enabled = targetDoc != null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("archive_composer_seal_btn")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Seal to Vault", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ຈັດເກັບຖາວອນ" else "Seal to Vault")
                    }
                }
            }
        }
    }
}

@Composable
fun ArchivedVaultRecordCard(
    item: DemoArchivedDocument,
    lang: AppLanguage,
    onVerifyIntegrity: () -> Unit,
    onToggleLegalHold: () -> Unit
) {
    val policyTone = when (item.retentionPolicy) {
        "Permanent Charter" -> SovereignNavy
        "10-Year State Audit" -> SovereignGold
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.legalHold) AmberWarning.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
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
                        text = "${item.archiveCode} • ${item.docNumber} (${item.finalVersion})",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (item.legalHold) {
                    StatusBadge(text = "LEGAL HOLD", toneColor = CrimsonAlert)
                } else {
                    StatusBadge(text = "WORM SEALED", toneColor = EmeraldOperational)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = item.retentionPolicy, toneColor = policyTone)
                StatusBadge(text = item.departmentCode, toneColor = SapphireInfo)
                Text(
                    text = "Until ${item.retentionUntil}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${item.encryptionStandard} • Archived ${item.archivedDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "SHA-256: ${item.sha256Checksum}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onVerifyIntegrity,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("archive_verify_${item.id}")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = "Verify SHA-256 Checksum", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ກວດ SHA-256" else "Verify Hash")
                }
                OutlinedButton(
                    onClick = onToggleLegalHold,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (item.legalHold) AmberWarning else SovereignNavy
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("archive_hold_${item.id}")
                ) {
                    Icon(
                        imageVector = if (item.legalHold) Icons.Filled.LockOpen else Icons.Filled.Gavel,
                        contentDescription = "Toggle Legal Hold",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (item.legalHold)
                            (if (lang == AppLanguage.LO) "ປົດ Hold" else "Release Hold")
                        else
                            (if (lang == AppLanguage.LO) "Legal Hold" else "Legal Hold")
                    )
                }
            }
        }
    }
}
