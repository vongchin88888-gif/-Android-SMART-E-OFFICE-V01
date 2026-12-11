package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
internal fun ResolutionsLifecycleSummaryCard(
    resolutions: List<DemoCorporateResolution>,
    lang: AppLanguage
) {
    val total = resolutions.size.coerceAtLeast(1)
    val enacted = resolutions.count { it.status == "Enacted" }
    val ratified = resolutions.count { it.status == "Ratified" }
    val inVoting = resolutions.count { it.status == "In Voting" }
    val proposed = resolutions.count { it.status == "Proposed" }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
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
                    text = if (lang == AppLanguage.LO) "ສະຖານະມະຕິຕົກລົງສະພາບໍລິຫານ" else "Board Resolutions Lifecycle",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                StatusBadge(text = "${enacted + ratified}/${resolutions.size} Passed", toneColor = EmeraldOperational)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                var x = 0f
                listOf(
                    enacted to EmeraldOperational,
                    ratified to SapphireInfo,
                    inVoting to SovereignGold,
                    proposed to AmberWarning
                ).forEach { (cnt, col) ->
                    val segW = w * (cnt.toFloat() / total)
                    if (segW > 0f) {
                        drawRect(color = col, topLeft = Offset(x, 0f), size = Size(segW, h))
                        x += segW
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Enacted: $enacted", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = EmeraldOperational)
                Text("Ratified: $ratified", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = SapphireInfo)
                Text("Voting: $inVoting", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = SovereignGold)
                Text("Proposed: $proposed", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = AmberWarning)
            }
        }
    }
}

@Composable
internal fun CorporateResolutionCard(
    resolution: DemoCorporateResolution,
    lang: AppLanguage,
    onVoteFor: () -> Unit,
    onVoteAbstain: () -> Unit,
    onAdvanceStage: () -> Unit
) {
    val stColor = when (resolution.status) {
        "Enacted" -> EmeraldOperational
        "Ratified" -> SapphireInfo
        "In Voting" -> SovereignGold
        else -> AmberWarning
    }
    val totalVotes = (resolution.votesFor + resolution.votesAgainst + resolution.votesAbstain).coerceAtLeast(1)
    val nextStageLabel = when (resolution.status) {
        "Proposed" -> if (lang == AppLanguage.LO) "ເປີດລົງຄະແນນ" else "Open Vote"
        "In Voting" -> if (lang == AppLanguage.LO) "ຮັບຮອງມະຕິ" else "Ratify"
        "Ratified" -> if (lang == AppLanguage.LO) "ປະກາດໃຊ້ມະຕິ" else "Enact Seal"
        else -> null
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (resolution.status == "In Voting") SovereignGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gov_res_card_${resolution.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${resolution.resolutionCode} • ${resolution.sponsorDept}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = resolution.category, toneColor = SapphireInfo)
                }
                StatusBadge(text = resolution.status, toneColor = stColor)
            }

            Text(
                text = resolution.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Vote distribution Canvas bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val w = size.width
                val h = size.height
                val forW = w * (resolution.votesFor.toFloat() / totalVotes)
                val againstW = w * (resolution.votesAgainst.toFloat() / totalVotes)
                val abstW = w * (resolution.votesAbstain.toFloat() / totalVotes)
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
                if (forW > 0f) {
                    drawRoundRect(
                        color = EmeraldOperational,
                        topLeft = Offset.Zero,
                        size = Size(forW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }
                if (againstW > 0f) {
                    drawRect(color = CrimsonAlert, topLeft = Offset(forW, 0f), size = Size(againstW, h))
                }
                if (abstW > 0f) {
                    drawRect(color = AmberWarning, topLeft = Offset(forW + againstW, 0f), size = Size(abstW, h))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "For: ${resolution.votesFor}  •  Against: ${resolution.votesAgainst}  •  Abstain: ${resolution.votesAbstain}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Eff. ${resolution.effectiveDate}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = resolution.implementationNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (resolution.status != "Enacted") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (resolution.status == "Proposed" || resolution.status == "In Voting") {
                        FilledTonalButton(
                            onClick = onVoteFor,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = EmeraldOperational.copy(alpha = 0.14f),
                                contentColor = EmeraldOperational
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gov_vote_for_${resolution.id}")
                        ) {
                            Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.LO) "ເຫັນດີ" else "Vote For", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onVoteAbstain,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("gov_vote_abstain_${resolution.id}")
                        ) {
                            Text(if (lang == AppLanguage.LO) "ງົດ" else "Abstain")
                        }
                    }
                    if (nextStageLabel != null) {
                        Button(
                            onClick = onAdvanceStage,
                            colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gov_advance_res_${resolution.id}")
                        ) {
                            Text(nextStageLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ExecutiveReportsCommandCard(
    reports: List<DemoExecutiveReport>,
    lang: AppLanguage,
    onExportAll: () -> Unit
) {
    val published = reports.count { it.status == "Published" }
    val pending = reports.count { it.status == "Pending Sign-Off" }
    val ready = reports.count { it.status == "Board Ready" }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
        modifier = Modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BOARD PORTAL BRIEFING PACKS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຊຸດລາຍງານສະຫຼຸບຜູ້ບໍລິຫານ LHSE" else "Consolidated Executive Reports",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Published: $published • Board Ready: $ready • Sign-Off: $pending",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                Button(
                    onClick = onExportAll,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = SovereignNavyDeep),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gov_export_all_reports")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ຊຸດລວມ" else "Pack", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun ExecutiveReportCard(
    report: DemoExecutiveReport,
    lang: AppLanguage,
    onPublishOrExport: () -> Unit
) {
    val stColor = when (report.status) {
        "Published" -> EmeraldOperational
        "Board Ready" -> SapphireInfo
        else -> AmberWarning
    }
    val classColor = when (report.classification) {
        "Board Confidential" -> CrimsonAlert
        "Restricted" -> SovereignGold
        else -> SovereignNavy
    }

    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gov_report_card_${report.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${report.reportCode} • ${report.period}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    StatusBadge(text = report.classification, toneColor = classColor)
                }
                StatusBadge(text = report.status, toneColor = stColor)
            }

            Text(
                text = report.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = report.executiveSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${report.preparedBy} (${report.ownerDept})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${report.formatLabel} • ${report.updatedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onPublishOrExport,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (report.status == "Published") SovereignNavy else EmeraldOperational,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gov_report_action_${report.id}")
                ) {
                    Icon(
                        imageVector = if (report.status == "Published") Icons.Filled.PictureAsPdf else Icons.Filled.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (report.status == "Published") {
                            if (lang == AppLanguage.LO) "ສົ່ງອອກ" else "Export"
                        } else {
                            if (lang == AppLanguage.LO) "ອະນຸມັດ & ເຜີຍແຜ່" else "Publish"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
