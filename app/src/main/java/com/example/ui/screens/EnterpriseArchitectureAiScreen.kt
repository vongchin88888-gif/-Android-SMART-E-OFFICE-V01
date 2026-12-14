package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.CloudflareEdgeConnectionStatus
import com.example.data.EaAuditReport
import com.example.data.EaLayerAssessment
import com.example.data.EaTelemetrySnapshot
import com.example.data.EaUxRecommendation
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.EaAuditUiState
import com.example.viewmodel.EnterpriseArchitectureAiViewModel
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

/**
 * Enterprise Architecture AI Command Studio powered by real Firebase AI Logic (`Firebase.ai`).
 * Provides live TOGAF 10 four-layer topology diagnostics, structured Gemini UX/UI & layout
 * modernization audits, and a real-time streaming Enterprise Architect co-pilot.
 */
@Composable
fun EnterpriseArchitectureAiScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    eaViewModel: EnterpriseArchitectureAiViewModel = viewModel()
) {
    val lang = state.language
    val eaState by eaViewModel.uiState.collectAsStateWithLifecycle()
    var questionInput by remember { mutableStateOf("") }

    val snapshot = remember(
        state.currentRole,
        state.syncedModulesMap.size,
        state.pendingWritesCount,
        state.isCloudOnline,
        state.cloudflareEdge.connectionStatus,
        state.cloudflareEdge.edgeColo,
        state.rbacSecurityPolicy.executiveOnlyModules.size,
        state.approvals,
        state.enterpriseRisks.size,
        state.vulnerabilityAlerts,
        state.budgetLines,
        state.darkMode
    ) {
        EaTelemetrySnapshot(
            activeRoleLabel = state.currentRole.title.en,
            syncedModulesCount = state.syncedModulesMap.size,
            pendingWritesCount = state.pendingWritesCount,
            isCloudOnline = state.isCloudOnline,
            cloudflareEdgeStatus = state.cloudflareEdge.connectionStatus.name,
            cloudflareColo = state.cloudflareEdge.edgeColo,
            executiveRestrictedModulesCount = state.rbacSecurityPolicy.executiveOnlyModules.size,
            pendingApprovalsCount = state.approvals.count { it.status == "Pending" },
            activeRisksCount = state.enterpriseRisks.size,
            openVulnerabilitiesCount = state.vulnerabilityAlerts.count { it.status != "Patched" },
            budgetRemainingMlak = state.budgetLines.sumOf { it.remainingMlak },
            isDarkMode = state.darkMode
        )
    }

    // Live deterministic telemetry baseline per TOGAF layer (upgraded by Gemini when audit completes)
    val auditSuccess = eaState.auditState as? EaAuditUiState.Success
    val baselineLayers = remember(snapshot, auditSuccess) {
        if (auditSuccess != null && auditSuccess.report.layers.size >= 4) {
            auditSuccess.report.layers.take(4)
        } else {
            val businessScore = (82 + (if (snapshot.pendingApprovalsCount <= 5) 10 else 4)).coerceIn(0, 100)
            val dataScore = (70 + (snapshot.syncedModulesCount * 30 / 19)).coerceIn(0, 100)
            val appScore = (84 + (if (snapshot.executiveRestrictedModulesCount > 0) 8 else 0)).coerceIn(0, 100)
            val techScore = when (state.cloudflareEdge.connectionStatus) {
                CloudflareEdgeConnectionStatus.AUTH_VERIFIED -> 96
                CloudflareEdgeConnectionStatus.CONNECTED -> 91
                else -> 82
            }
            listOf(
                EaLayerAssessment(
                    layerName = "Business",
                    score = businessScore,
                    status = "STRONG",
                    keyFinding = "5 LHSE departments aligned across 19 modules with ${snapshot.pendingApprovalsCount} active approvals.",
                    actionItem = "Run live Gemini Audit for board-level capability gap scoring."
                ),
                EaLayerAssessment(
                    layerName = "Data",
                    score = dataScore,
                    status = if (snapshot.pendingWritesCount == 0) "OPTIMAL" else "ATTENTION",
                    keyFinding = "${snapshot.syncedModulesCount}/19 modules synced to Cloud Firestore with ${snapshot.pendingWritesCount} pending writes.",
                    actionItem = "Validate cross-module data lineage and retention compliance."
                ),
                EaLayerAssessment(
                    layerName = "Application",
                    score = appScore,
                    status = "STRONG",
                    keyFinding = "Material 3 Bento UX + ${snapshot.executiveRestrictedModulesCount} executive RBAC modules enforced.",
                    actionItem = "Analyze mobile UX flow friction across Executive & Staff personas."
                ),
                EaLayerAssessment(
                    layerName = "Technology",
                    score = techScore,
                    status = if (techScore >= 90) "OPTIMAL" else "STRONG",
                    keyFinding = "Hybrid Cloud Firestore + Cloudflare Workers Edge (${snapshot.cloudflareColo}) + Firebase AI Logic.",
                    actionItem = "Optimize edge TTL policies and zero-trust token verification."
                )
            )
        }
    }

    val overallScore = auditSuccess?.report?.overallScore
        ?: (baselineLayers.sumOf { it.score } / baselineLayers.size.coerceAtLeast(1))

    val quickPrompts = remember(lang) {
        if (lang == AppLanguage.LO) {
            listOf(
                "ວິເຄາະໂຄງສ້າງ TOGAF 19 ໂມດູນ ແລະ ຈຸດທີ່ຄວນປັບປຸງ",
                "ແນະນຳການອອກແບບ UX/UI ມືຖື ແລະ Bento Layout ໃຫ້ຜູ້ບໍລິຫານໃຊ້ງ່າຍຂຶ້ນ",
                "ປະເມີນສະຖາປັດຕະຍະກຳ Hybrid Firestore + Cloudflare Workers Edge",
                "ສະເໜີແຜນ Zero-Trust RBAC ແລະ ຄຸນນະພາບຂໍ້ມູນອົງກອນ"
            )
        } else {
            listOf(
                "Audit TOGAF 10 alignment across all 19 LHSE modules",
                "Recommend modern mobile UX/UI & Bento layout upgrades for executives",
                "Review Hybrid Cloud Firestore + Cloudflare Workers Edge architecture",
                "Design a Zero-Trust RBAC & enterprise data governance roadmap"
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("ea_ai_studio_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp)
    ) {
        // 1. Cinematic EA AI Command Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 216.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ea_ai_hero_banner_1797214965754),
                    contentDescription = "Enterprise Architecture AI backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianCanvas.copy(alpha = 0.78f),
                                    ObsidianCanvas.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                text = "TOGAF 10 • EA AI",
                                toneColor = SovereignGoldBright
                            )
                            StatusBadge(
                                text = eaState.activeModelName.uppercase(),
                                toneColor = AiMintGlow
                            )
                        }
                        EaScoreRing(score = overallScore)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = BiText(
                                "Enterprise Architecture AI Studio",
                                "ສູນ AI ສະຖາປັດຕະຍະກຳອົງກອນ (EA AI)"
                            ).get(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText(
                                "Live Gemini AI diagnostics for 19-module architecture, Cloud Firestore + Cloudflare Edge topology, and modern executive UX/UI.",
                                "ວິເຄາະສະຖາປັດຕະຍະກຳ 19 ໂມດູນ, ໂຄງສ້າງ Firestore + Cloudflare Edge ແລະ ອອກແບບ UX/UI ທັນສະໄໝດ້ວຍ Gemini AI."
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }

                    Button(
                        onClick = { eaViewModel.runEnterpriseArchitectureAudit(snapshot, lang) },
                        enabled = eaState.auditState !is EaAuditUiState.Loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = ObsidianCanvas
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ea_run_live_audit_btn")
                    ) {
                        if (eaState.auditState is EaAuditUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.2.dp,
                                color = ObsidianCanvas
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = BiText(
                                    "Analyzing 4 TOGAF Layers & UX with Gemini...",
                                    "ກຳລັງວິເຄາະ TOGAF 4 ຊັ້ນ & UX ດ້ວຍ Gemini..."
                                ).get(lang),
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = BiText(
                                    "Run Live Gemini EA & UX Audit",
                                    "ເລີ່ມວິເຄາະ EA & UX ດ້ວຍ Gemini AI"
                                ).get(lang),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. TOGAF 4-Layer Architecture Bento Matrix
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = BiText(
                                    "TOGAF 4-Layer Architecture Matrix",
                                    "ໂຄງສ້າງສະຖາປັດຕະຍະກຳ TOGAF 4 ຊັ້ນ"
                                ).get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (auditSuccess != null) {
                                    BiText(
                                        "AI Maturity: ${auditSuccess.report.maturityLevel} • Live Gemini Scoring",
                                        "ລະດັບຄວາມພ້ອມ AI: ${auditSuccess.report.maturityLevel}"
                                    ).get(lang)
                                } else {
                                    BiText(
                                        "Live telemetry baseline • Tap Run Audit for deep Gemini insights",
                                        "ຄ່າພື້ນຖານແບບ Real-Time • ກົດວິເຄາະເພື່ອຮັບຄຳແນະນຳຈາກ AI"
                                    ).get(lang)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Hub,
                            contentDescription = null,
                            tint = SovereignGold
                        )
                    }

                    // 2x2 Bento Layer Grid
                    val layerAccents = listOf(SovereignGold, ElectricCyan, AiIndigo, AiMintGlow)
                    baselineLayers.chunked(2).forEachIndexed { rowIdx, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEachIndexed { colIdx, layer ->
                                val accent = layerAccents.getOrElse(rowIdx * 2 + colIdx) { SovereignNavy }
                                TogafLayerBentoCard(
                                    layer = layer,
                                    accent = accent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Structured Gemini Audit Results OR Error Banner
        item {
            when (val audit = eaState.auditState) {
                is EaAuditUiState.Error -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = CrimsonAlert.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ea_audit_error_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CrimsonAlert)
                                Text(
                                    text = BiText("EA AI Audit Error", "ການວິເຄາະ AI ຂັດຂ້ອງ").get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = audit.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedButton(
                                onClick = { eaViewModel.runEnterpriseArchitectureAudit(snapshot, lang) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ea_audit_retry_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(BiText("Retry Gemini Audit", "ລອງວິເຄາະໃໝ່").get(lang))
                            }
                        }
                    }
                }

                is EaAuditUiState.Success -> {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically()
                    ) {
                        EaAuditReportCard(report = audit.report, lang = lang)
                    }
                }

                else -> Unit
            }
        }

        // 4. Live Streaming Enterprise Architecture & UX Co-Pilot Chat
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ea_ai_copilot_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SovereignNavy,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Psychology,
                                        contentDescription = null,
                                        tint = SovereignGoldBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = BiText(
                                        "EA & UX AI Architect Co-Pilot",
                                        "ຜູ້ຊ່ວຍ AI ອອກແບບ EA & UX/UI"
                                    ).get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = BiText(
                                        "Real-time streaming Gemini advisory grounded in live LHSE telemetry",
                                        "ສົນທະນາແບບ Real-Time ກັບ Gemini ໂດຍອີງໃສ່ຂໍ້ມູນຈິງຂອງ LHSE"
                                    ).get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (eaState.chatMessages.isNotEmpty()) {
                            IconButton(
                                onClick = { eaViewModel.clearChat() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ea_clear_chat_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Clear AI conversation"
                                )
                            }
                        }
                    }

                    // Executive Prompt Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickPrompts.forEachIndexed { idx, promptText ->
                            AssistChip(
                                onClick = {
                                    eaViewModel.sendEaQuestion(promptText, snapshot, lang)
                                },
                                enabled = !eaState.isChatGenerating,
                                label = {
                                    Text(
                                        text = promptText,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = SovereignGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("ea_quick_prompt_$idx")
                            )
                        }
                    }

                    // Conversation History + Live Streaming Bubble
                    if (eaState.chatMessages.isEmpty() && !eaState.isChatGenerating) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = SovereignGold
                                )
                                Text(
                                    text = BiText(
                                        "Tap a quick prompt above or ask anything about LHSE Enterprise Architecture, UX/UI modernization, Firestore RBAC, or Cloudflare Edge scaling.",
                                        "ກົດເລືອກຄຳຖາມດ່ວນດ້ານເທິງ ຫຼື ພິມຖາມກ່ຽວກັບໂຄງສ້າງ EA, ການປັບປຸງ UX/UI, Firestore RBAC ຫຼື Cloudflare Edge ໄດ້ເລີຍ."
                                    ).get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            eaState.chatMessages.forEach { msg ->
                                EaChatBubble(
                                    text = msg.text,
                                    isUser = msg.isUser,
                                    modelTag = msg.modelTag,
                                    isStreaming = false
                                )
                            }
                            if (eaState.isChatGenerating) {
                                val liveText = eaState.streamingReply
                                if (!liveText.isNullOrEmpty()) {
                                    EaChatBubble(
                                        text = liveText,
                                        isUser = false,
                                        modelTag = eaState.activeModelName,
                                        isStreaming = true
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = SovereignGold
                                        )
                                        Text(
                                            text = BiText(
                                                "Gemini Enterprise Architect is thinking...",
                                                "Gemini Enterprise Architect ກຳລັງວິເຄາະ..."
                                            ).get(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    eaState.chatErrorMessage?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonAlert.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Input Composer Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = questionInput,
                            onValueChange = { questionInput = it },
                            placeholder = {
                                Text(
                                    text = BiText(
                                        "Ask Enterprise Architecture AI...",
                                        "ຖາມ AI ສະຖາປັດຕະຍະກຳ & UX/UI..."
                                    ).get(lang),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ea_chat_input_field")
                        )
                        FilledIconButton(
                            onClick = {
                                val toSend = questionInput
                                questionInput = ""
                                eaViewModel.sendEaQuestion(toSend, snapshot, lang)
                            },
                            enabled = questionInput.isNotBlank() && !eaState.isChatGenerating,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = SovereignNavy,
                                contentColor = SovereignGoldBright
                            ),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("ea_chat_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send question to Enterprise Architecture AI"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EaScoreRing(score: Int) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "ea_score_ring"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(56.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = Color.White.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(SovereignGoldBright, AiMintGlow, ElectricCyan, SovereignGoldBright)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "EA",
                style = MaterialTheme.typography.labelSmall,
                color = SovereignGoldBright
            )
        }
    }
}

@Composable
private fun TogafLayerBentoCard(
    layer: EaLayerAssessment,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val barProgress by animateFloatAsState(
        targetValue = (layer.score / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f),
        label = "togaf_layer_${layer.layerName}"
    )
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = layer.layerName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${layer.score}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                drawLine(
                    color = accent.copy(alpha = 0.16f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accent,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width * barProgress, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
            }
            Text(
                text = layer.keyFinding,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EaAuditReportCard(
    report: EaAuditReport,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ea_audit_report_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = EmeraldOperational)
                    Text(
                        text = BiText(
                            "Gemini EA & UX Modernization Report",
                            "ລາຍງານວິເຄາະ EA & UX ຈາກ Gemini"
                        ).get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(text = report.maturityLevel.uppercase(), toneColor = EmeraldOperational)
            }

            Text(
                text = report.executiveSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = BiText(
                    "AI-Recommended UX/UI & Layout Upgrades",
                    "ຄຳແນະນຳປັບປຸງ UX/UI & Layout ຈາກ AI"
                ).get(lang),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )

            report.uxRecommendations.forEach { rec ->
                UxRecommendationRow(rec = rec)
            }
        }
    }
}

@Composable
private fun UxRecommendationRow(rec: EaUxRecommendation) {
    val badgeTone = when (rec.priority.uppercase()) {
        "HIGH" -> CrimsonAlert
        "QUICK WIN" -> EmeraldOperational
        else -> SapphireInfo
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, badgeTone.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rec.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                StatusBadge(text = rec.priority, toneColor = badgeTone)
            }
            Text(
                text = rec.targetArea,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = SovereignGold
            )
            Text(
                text = rec.impactSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EaChatBubble(
    text: String,
    isUser: Boolean,
    modelTag: String?,
    isStreaming: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) SovereignNavy else MaterialTheme.colorScheme.surfaceContainerLow,
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isUser && !modelTag.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SovereignGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isStreaming) "$modelTag • streaming..." else modelTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = SovereignGold
                        )
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
