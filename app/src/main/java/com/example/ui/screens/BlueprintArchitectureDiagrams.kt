package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.DeliverableId
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

enum class BlueprintDiagramType(
    val code: String,
    val linkedDeliverable: DeliverableId,
    val title: BiText,
    val subtitle: BiText
) {
    SYSTEM_5_LAYER(
        code = "ARCH-01",
        linkedDeliverable = DeliverableId.C_ARCH,
        title = BiText("5-Layer System Architecture", "ສະຖາປັດຕະຍະກຳລະບົບ 5 ຊັ້ນ"),
        subtitle = BiText("Clients -> WAF/API -> Core Modules -> Event Bus -> PostgreSQL 16 + ZKTeco", "ລູກຄ້າ -> API Gateway -> ໂມດູນຫຼັກ -> ຖານຂໍ້ມູນ PostgreSQL 16")
    ),
    DATABASE_ERD_16(
        code = "ERD-02",
        linkedDeliverable = DeliverableId.D_ERD,
        title = BiText("16-Domain PostgreSQL ERD Topology", "ແຜນຜັງຖານຂໍ້ມູນ 16 ໂດເມນ (ERD)"),
        subtitle = BiText("Single Unified DB: org_departments & sec_users hub linking HR, E-Office, Budget & Fleet", "ຖານຂໍ້ມູນດຽວເຊື່ອມຕໍ່ HR, E-Office, ງົບປະມານ, ຈັດຊື້ ແລະ ກອງລົດ")
    ),
    WORKFLOW_ENGINE(
        code = "WFL-03",
        linkedDeliverable = DeliverableId.M_WORKFLOW,
        title = BiText("Central Workflow & Approval Engine", "ກົນໄກຂັ້ນຕອນອະນຸມັດກາງ"),
        subtitle = BiText("Sequential / Parallel (ALL/ANY) -> Atomic Budget Lock -> PKI E-Sign & Immutable Audit", "ອະນຸມັດຕາມລຳດັບ & ຂະໜານ -> ຈອງງົບອັດຕະໂນມັດ -> ລາຍເຊັນ PKI")
    ),
    CLOUD_HA_DEPLOY(
        code = "CLD-04",
        linkedDeliverable = DeliverableId.P_DEPLOYMENT,
        title = BiText("Multi-AZ Sovereign Cloud & Zero-Trust", "ລະບົບ Cloud ຄວາມໝັ້ນຄົງສູງ Multi-AZ"),
        subtitle = BiText("Active-Standby AZs, Sync PostgreSQL Replication, HSM/KMS, WORM S3 & VPN to K50", "Multi-AZ, ຖານຂໍ້ມູນສຳຮອງອັດຕະໂນມັດ, KMS & VPN ຫາເຄື່ອງ ZKTeco")
    ),
    PHASE_ROADMAP(
        code = "RMP-05",
        linkedDeliverable = DeliverableId.R_ROADMAP,
        title = BiText("Phase 0–4 Delivery Roadmap Gantt", "ແຜນການພັດທະນາໄລຍະ 0–4"),
        subtitle = BiText("Structured rollout from Phase 0 Blueprint to Core HR, E-Office, Finance & AI/IoT Go-Live", "ແຜນການຈັດຕັ້ງປະຕິບັດແຕ່ Phase 0 ຈົນເຖິງ AI/IoT Go-Live")
    )
}

fun diagramForDeliverable(id: DeliverableId): BlueprintDiagramType? = when (id) {
    DeliverableId.C_ARCH, DeliverableId.G_API, DeliverableId.H_OPENAPI -> BlueprintDiagramType.SYSTEM_5_LAYER
    DeliverableId.D_ERD, DeliverableId.E_SCHEMA, DeliverableId.F_DICT -> BlueprintDiagramType.DATABASE_ERD_16
    DeliverableId.M_WORKFLOW, DeliverableId.I_SITEMAP, DeliverableId.J_WIREFRAMES -> BlueprintDiagramType.WORKFLOW_ENGINE
    DeliverableId.P_DEPLOYMENT, DeliverableId.N_SECURITY, DeliverableId.O_INTEGRATION -> BlueprintDiagramType.CLOUD_HA_DEPLOY
    DeliverableId.R_ROADMAP, DeliverableId.Q_TESTING -> BlueprintDiagramType.PHASE_ROADMAP
    else -> null
}

private data class DiagramNodeInfo(
    val tag: String,
    val title: String,
    val spec: String,
    val accent: Color
)

@Composable
fun BlueprintDiagramCanvasCard(
    diagramType: BlueprintDiagramType,
    lang: AppLanguage,
    onOpenLinkedDeliverable: ((DeliverableId) -> Unit)? = null,
    onExportDiagramPdf: () -> Unit
) {
    val nodes = remember(diagramType) { diagramNodesFor(diagramType) }
    var selectedNodeIdx by remember(diagramType) { mutableIntStateOf(0) }
    val activeNode = nodes.getOrElse(selectedNodeIdx) { nodes.first() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blueprint_diagram_card_${diagramType.code.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(text = diagramType.code, toneColor = SovereignGold)
                        Text(
                            text = "DELIVERABLE ${diagramType.linkedDeliverable.code}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = SapphireInfo,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = diagramType.title.get(lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = diagramType.subtitle.get(lang),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                IconButton(
                    onClick = onExportDiagramPdf,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("diagram_export_pdf_${diagramType.code.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = "Export Diagram to PDF",
                        tint = CrimsonAlert
                    )
                }
            }

            // Interactive Vector Architecture Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SovereignNavyDeep)
                    .padding(12.dp)
            ) {
                when (diagramType) {
                    BlueprintDiagramType.SYSTEM_5_LAYER -> System5LayerCanvas(selectedNodeIdx)
                    BlueprintDiagramType.DATABASE_ERD_16 -> DatabaseErdTopologyCanvas(selectedNodeIdx)
                    BlueprintDiagramType.WORKFLOW_ENGINE -> WorkflowEngineFlowCanvas(selectedNodeIdx)
                    BlueprintDiagramType.CLOUD_HA_DEPLOY -> CloudHaDeployCanvas(selectedNodeIdx)
                    BlueprintDiagramType.PHASE_ROADMAP -> PhaseRoadmapGanttCanvas(selectedNodeIdx)
                }

                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "${activeNode.tag} • ACTIVE",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = activeNode.accent,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Tappable Layer / Node Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                nodes.forEachIndexed { idx, node ->
                    val selected = idx == selectedNodeIdx
                    FilterChip(
                        selected = selected,
                        onClick = { selectedNodeIdx = idx },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("diagram_node_${diagramType.code.lowercase()}_$idx"),
                        label = {
                            Text(
                                text = "${node.tag} ${node.title}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SovereignNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Selected Node Technical Spec Inspector
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, activeNode.accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(activeNode.accent)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activeNode.tag} — ${activeNode.title}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = activeNode.spec,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    if (onOpenLinkedDeliverable != null) {
                        TextButton(
                            onClick = { onOpenLinkedDeliverable(diagramType.linkedDeliverable) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("diagram_open_doc_${diagramType.code.lowercase()}")
                        ) {
                            Text(
                                text = BiText("Doc ${diagramType.linkedDeliverable.code}", "ເອກະສານ ${diagramType.linkedDeliverable.code}").get(lang),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun System5LayerCanvas(selectedIdx: Int) {
    val layers = listOf(
        "L1: Android Compose + Web Portal + Biometric K50" to SapphireInfo,
        "L2: WAF + TLS 1.3 + /api/v1 Gateway + Argon2/MFA" to SovereignGold,
        "L3: 19 Domain Services + 11-Role RBAC + Workflow Engine" to EmeraldOperational,
        "L4: Event Bus + Redis Cache + Atomic Budget Locks" to AmberWarning,
        "L5: PostgreSQL 16 (16 Domains) + WORM S3 + Audit Trail" to Color(0xFF93C5FD)
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val rowH = (h - 24f) / 5f
        layers.forEachIndexed { i, (_, accent) ->
            val top = 8f + i * (rowH + 3f)
            val sel = i == selectedIdx
            drawRoundRect(
                color = if (sel) accent.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.08f),
                topLeft = Offset(12f, top),
                size = Size(w - 24f, rowH - 5f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = if (sel) accent else accent.copy(alpha = 0.45f),
                topLeft = Offset(12f, top),
                size = Size(w - 24f, rowH - 5f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = if (sel) 3.5f else 1.5f)
            )
            // Left accent bar
            drawRoundRect(
                color = accent,
                topLeft = Offset(12f, top),
                size = Size(8f, rowH - 5f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Inter-layer vertical data arrows
            if (i < 4) {
                val midX = w * 0.5f
                drawLine(
                    color = SovereignGold.copy(alpha = 0.7f),
                    start = Offset(midX, top + rowH - 5f),
                    end = Offset(midX, top + rowH + 3f),
                    strokeWidth = 2.5f
                )
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        layers.forEachIndexed { i, (label, accent) ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (i == selectedIdx) Color.White else Color.White.copy(alpha = 0.78f),
                    fontFamily = MonoFontFamily,
                    fontWeight = if (i == selectedIdx) FontWeight.Bold else FontWeight.Normal
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DatabaseErdTopologyCanvas(selectedIdx: Int) {
    val satellites = listOf(
        Triple("ORG + SEC Hub", Offset(0.50f, 0.50f), SovereignGold),
        Triple("HR & Payroll", Offset(0.18f, 0.24f), EmeraldOperational),
        Triple("E-Office & WF", Offset(0.82f, 0.24f), SapphireInfo),
        Triple("Budget & Proc", Offset(0.18f, 0.78f), AmberWarning),
        Triple("Fleet, IoT & AI", Offset(0.82f, 0.78f), Color(0xFF93C5FD))
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val hub = Offset(w * 0.50f, h * 0.50f)

        satellites.drop(1).forEachIndexed { idx, (_, normPos, color) ->
            val target = Offset(w * normPos.x, h * normPos.y)
            val isSel = (idx + 1) == selectedIdx || selectedIdx == 0
            drawLine(
                color = if (isSel) SovereignGold else color.copy(alpha = 0.4f),
                start = hub,
                end = target,
                strokeWidth = if (isSel) 3.5f else 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
            )
        }

        satellites.forEachIndexed { idx, (_, normPos, color) ->
            val center = Offset(w * normPos.x, h * normPos.y)
            val isSel = idx == selectedIdx
            val boxW = if (idx == 0) w * 0.34f else w * 0.28f
            val boxH = if (idx == 0) 44f else 36f
            drawRoundRect(
                color = if (isSel) color.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.1f),
                topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = if (isSel) color else color.copy(alpha = 0.55f),
                topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = if (isSel) 3.5f else 1.5f)
            )
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        val alignments = listOf(
            Alignment.Center,
            Alignment.TopStart,
            Alignment.TopEnd,
            Alignment.BottomStart,
            Alignment.BottomEnd
        )
        satellites.forEachIndexed { idx, (label, _, accent) ->
            Text(
                text = label,
                modifier = Modifier
                    .align(alignments[idx])
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (idx == selectedIdx) Color.White else accent,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun WorkflowEngineFlowCanvas(selectedIdx: Int) {
    val stages = listOf(
        "1. Draft" to SapphireInfo,
        "2. Seq Gate" to SovereignGold,
        "3. Parallel" to AmberWarning,
        "4. Budget Lock" to EmeraldOperational,
        "5. PKI + Audit" to Color(0xFF93C5FD)
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cy = h * 0.52f
        val stepX = w / (stages.size + 0.4f)

        // Connecting backbone pipeline
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(stepX * 0.7f, cy),
            end = Offset(w - stepX * 0.5f, cy),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )

        stages.forEachIndexed { i, (_, tone) ->
            val cx = stepX * (i + 0.7f)
            val sel = i == selectedIdx
            if (sel) {
                drawCircle(color = tone.copy(alpha = 0.28f), radius = 34f, center = Offset(cx, cy))
            }
            drawCircle(color = tone, radius = if (sel) 22f else 17f, center = Offset(cx, cy))
            drawCircle(color = SovereignNavyDeep, radius = if (sel) 12f else 9f, center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = 4f, center = Offset(cx, cy))
        }
    }
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        stages.forEachIndexed { idx, (label, tone) ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (idx == selectedIdx) Color.White else tone,
                    fontFamily = MonoFontFamily,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal
                )
            )
        }
    }
}

@Composable
private fun CloudHaDeployCanvas(selectedIdx: Int) {
    val zones = listOf(
        "Primary AZ (API + App)" to EmeraldOperational,
        "Standby AZ (Failover)" to SapphireInfo,
        "PG16 Sync Replica + Redis" to SovereignGold,
        "KMS / HSM + WORM S3" to AmberWarning,
        "IPSec VPN -> ZKTeco K50" to Color(0xFF93C5FD)
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val rects = listOf(
            Offset(12f, 18f) to Size(w * 0.44f, h * 0.36f),
            Offset(w * 0.52f, 18f) to Size(w * 0.44f, h * 0.36f),
            Offset(12f, h * 0.60f) to Size(w * 0.30f, h * 0.32f),
            Offset(w * 0.35f, h * 0.60f) to Size(w * 0.30f, h * 0.32f),
            Offset(w * 0.68f, h * 0.60f) to Size(w * 0.28f, h * 0.32f)
        )
        // Replication link between Primary & Standby
        drawLine(
            color = SovereignGold,
            start = Offset(w * 0.46f, h * 0.36f),
            end = Offset(w * 0.52f, h * 0.36f),
            strokeWidth = 4f
        )
        rects.forEachIndexed { idx, (pos, sz) ->
            val tone = zones[idx].second
            val sel = idx == selectedIdx
            drawRoundRect(
                color = if (sel) tone.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.08f),
                topLeft = pos,
                size = sz,
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = if (sel) tone else tone.copy(alpha = 0.5f),
                topLeft = pos,
                size = sz,
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = if (sel) 3.5f else 1.5f)
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "AZ-1 Primary (99.95%)",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "AZ-2 Hot Standby",
                style = MaterialTheme.typography.labelSmall.copy(color = SapphireInfo, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("PG16 Sync", style = MaterialTheme.typography.labelSmall.copy(color = SovereignGold, fontFamily = MonoFontFamily))
            Text("HSM + WORM", style = MaterialTheme.typography.labelSmall.copy(color = AmberWarning, fontFamily = MonoFontFamily))
            Text("VPN -> K50", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF93C5FD), fontFamily = MonoFontFamily))
        }
    }
}

@Composable
private fun PhaseRoadmapGanttCanvas(selectedIdx: Int) {
    val phases = listOf(
        Triple("P0 Blueprint", 0.00f to 0.22f, SovereignGold),
        Triple("P1 Core+HR", 0.18f to 0.45f, EmeraldOperational),
        Triple("P2 E-Office", 0.40f to 0.68f, SapphireInfo),
        Triple("P3 Fin+Fleet", 0.62f to 0.86f, AmberWarning),
        Triple("P4 AI+IoT", 0.80f to 1.00f, Color(0xFF93C5FD))
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val rowH = (h - 24f) / 5f
        for (q in 1..4) {
            val qx = w * q / 4f
            drawLine(
                color = Color.White.copy(alpha = 0.09f),
                start = Offset(qx, 0f),
                end = Offset(qx, h),
                strokeWidth = 1f
            )
        }
        phases.forEachIndexed { idx, (_, span, tone) ->
            val top = 8f + idx * (rowH + 3f)
            val sel = idx == selectedIdx
            val left = 8f + (w - 16f) * span.first
            val barW = ((w - 16f) * (span.second - span.first)).coerceAtLeast(36f)
            drawRoundRect(
                color = if (sel) tone else tone.copy(alpha = 0.55f),
                topLeft = Offset(left, top + 2f),
                size = Size(barW, rowH - 8f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        phases.forEachIndexed { idx, (label, _, _) ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (idx == selectedIdx) Color.White else Color.White.copy(alpha = 0.85f),
                    fontFamily = MonoFontFamily,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal
                )
            )
        }
    }
}

private fun diagramNodesFor(type: BlueprintDiagramType): List<DiagramNodeInfo> = when (type) {
    BlueprintDiagramType.SYSTEM_5_LAYER -> listOf(
        DiagramNodeInfo("L1", "Experience Tier", "Jetpack Compose Android App, Responsive Web Portal & ZKTeco K50 Biometric Lobby Terminal.", SapphireInfo),
        DiagramNodeInfo("L2", "Zero-Trust Gateway", "WAF, TLS 1.3 mTLS, /api/v1 REST Gateway, Rate Limiting, Argon2id Auth & Hardware MFA.", SovereignGold),
        DiagramNodeInfo("L3", "Domain Micro-Modular Core", "19 LHSE Business Modules, 11-Role Server-Side RBAC Guard & Central Workflow Engine.", EmeraldOperational),
        DiagramNodeInfo("L4", "Concurrency & Messaging", "Redis Distributed Locks, Atomic Budget Reservation Queue & Async Notification Workers.", AmberWarning),
        DiagramNodeInfo("L5", "Sovereign Data Tier", "Single PostgreSQL 16 (16 Domains, UUID + GIST), WORM S3 Archive & Append-Only Audit Log.", Color(0xFF93C5FD))
    )
    BlueprintDiagramType.DATABASE_ERD_16 -> listOf(
        DiagramNodeInfo("HUB", "Org & Security Core", "org_departments (5 LHSE Depts) & sec_users/sec_roles enforce row-level department isolation.", SovereignGold),
        DiagramNodeInfo("D3–6", "HR, Biometrics & Payroll", "hr_employees, att_zkteco_logs, hr_leave_requests & encrypted confidential payroll ledgers.", EmeraldOperational),
        DiagramNodeInfo("D7–8", "E-Office & Workflow", "doc_documents, doc_signatures (PKI QR Seal), wf_templates, wf_instances & SLA escalations.", SapphireInfo),
        DiagramNodeInfo("D9–10", "Budget & Procurement", "bdg_allocations with SELECT FOR UPDATE atomic reservations linked to PR/RFQ/PO lifecycle.", AmberWarning),
        DiagramNodeInfo("D11–16", "Fleet, Assets, IoT & AI", "flt_vehicles, ast_registry, iot_bms_sensors, ai_advisory_flags & monthly partitioned sec_audit_logs.", Color(0xFF93C5FD))
    )
    BlueprintDiagramType.WORKFLOW_ENGINE -> listOf(
        DiagramNodeInfo("S1", "Draft & Validation", "Schema validation, RBAC scope verification & mandatory attachments check before submission.", SapphireInfo),
        DiagramNodeInfo("S2", "Sequential Gate", "Ordered Dept Head / Functional Officer endorsements with SLA countdown and Return-for-Correction.", SovereignGold),
        DiagramNodeInfo("S3", "Parallel ALL / ANY", "Concurrent multi-department review supporting unanimous (ALL) or quorum (ANY) approval policies.", AmberWarning),
        DiagramNodeInfo("S4", "Atomic Budget Lock", "Transactional budget reservation preventing double-spend across Finance & Procurement queues.", EmeraldOperational),
        DiagramNodeInfo("S5", "PKI E-Sign & WORM", "Cryptographic QR seal stamping + append-only SHA-256 audit snapshot with before/after JSONB.", Color(0xFF93C5FD))
    )
    BlueprintDiagramType.CLOUD_HA_DEPLOY -> listOf(
        DiagramNodeInfo("AZ1", "Primary Sovereign AZ", "Active Kubernetes/Container cluster serving 99.95% SLA with auto-scaling API pods.", EmeraldOperational),
        DiagramNodeInfo("AZ2", "Hot Standby AZ", "Automated health-checked failover nodes with RPO < 1 min and RTO < 5 min disaster recovery.", SapphireInfo),
        DiagramNodeInfo("DB", "PostgreSQL 16 + Redis", "Synchronous streaming replication with PgBouncer pooling and Redis Sentinel lock HA.", SovereignGold),
        DiagramNodeInfo("SEC", "HSM / KMS & WORM", "AES-256-GCM envelope encryption for payroll/PII and immutable S3 Object Lock compliance archive.", AmberWarning),
        DiagramNodeInfo("VPN", "HQ Biometric Tunnel", "Dedicated IPSec site-to-site VPN bridging LHSE Vientiane Lobby ZKTeco K50 ADMS push.", Color(0xFF93C5FD))
    )
    BlueprintDiagramType.PHASE_ROADMAP -> listOf(
        DiagramNodeInfo("P0", "Phase 0: Blueprint (A–R)", "Weeks 1–3: SRS, BRD, ERD/DDL, OpenAPI 3.1, 19×11 RBAC Matrix & Executive Sign-Off.", SovereignGold),
        DiagramNodeInfo("P1", "Phase 1: Core, Auth & HR", "Weeks 4–9: Identity/MFA, Org Hierarchy, Employee Master Excel Import & ZKTeco/GPS Attendance.", EmeraldOperational),
        DiagramNodeInfo("P2", "Phase 2: E-Office & Flow", "Weeks 10–15: In/Out Registry, PKI E-Signature QR Seals, Sequential/Parallel Workflow Designer.", SapphireInfo),
        DiagramNodeInfo("P3", "Phase 3: Finance & Ops", "Weeks 16–22: Atomic Budget Control, Procurement Tenders, Fleet Dispatch, Rooms & Asset Custody.", AmberWarning),
        DiagramNodeInfo("P4", "Phase 4: AI, IoT & Cutover", "Weeks 23–28: Asset Intelligence, Fleet AI, Smart Building IoT, SOC Pen-Test & Production Go-Live.", Color(0xFF93C5FD))
    )
}
