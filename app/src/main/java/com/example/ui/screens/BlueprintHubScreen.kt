package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlueprintDeliverablesAtoI
import com.example.data.BlueprintDeliverablesJtoR
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun BlueprintHubScreen(
    selectedDeliverable: DeliverableId,
    lang: AppLanguage,
    onSelectDeliverable: (DeliverableId) -> Unit,
    onOpenPrototype: (WireframeRoute) -> Unit
) {
    val allDeliverables = remember { BlueprintDeliverablesJtoR.allDeliverables }
    val currentDoc = remember(selectedDeliverable) {
        allDeliverables.firstOrNull { it.id == selectedDeliverable } ?: allDeliverables.first()
    }
    var subTab by remember(selectedDeliverable) { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            text = "19 MODULES • 1 POSTGRESQL DB",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            fontFamily = MonoFontFamily
                        )
                    }
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ແຜນແມ່ບົດສະຖາປັດຕະຍະກຳລະບົບ SMART-OFFICE-COMPLEX (LHSE)"
                        else
                            "LHSE SMART-OFFICE-COMPLEX Enterprise Architecture Blueprint",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ເອກະສານວິເຄາະ ແລະ ອອກແບບຄົບ 18 ລາຍການ (A–R) ກ່ອນເລີ່ມພັດທະນາລະບົບຈິງ"
                        else
                            "Complete pre-development system blueprint: SRS, BRD, 5-Layer Architecture, 16-Domain PostgreSQL ERD/DDL, /api/v1 OpenAPI 3.1, 19×11 RBAC Matrix, Workflow, Security & Roadmap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Deliverable A-R horizontal quick selector
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DeliverableId.entries) { item ->
                    val selected = item == selectedDeliverable
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDeliverable(item) },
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

        // Active Deliverable Header + Executive Summary
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentDoc.executiveSummary.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
            item {
                RbacMatrixExplorerSection()
            }
        }

        // Standard Specification Sections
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
                            text = if (lang == AppLanguage.LO) "ທົດສອບໃນ Interactive Prototype" else "Validate in Interactive Prototype",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (lang == AppLanguage.LO) "ເປີດໜ້າຈໍ Wireframe ທີ່ກ່ຽວຂ້ອງ" else "Jump directly to the live wireframe for this deliverable.",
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
                                DeliverableId.J_WIREFRAMES, DeliverableId.I_SITEMAP -> WireframeRoute.MASTER_DASHBOARD
                                else -> WireframeRoute.MASTER_DASHBOARD
                            }
                            onOpenPrototype(target)
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("launch_related_wireframe_button")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ເປີດ Wireframe" else "Open Wireframe")
                    }
                }
            }
        }
    }
}

@Composable
private fun DatabaseTableSpecCard(table: DatabaseTableSpec) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = table.domainName, toneColor = SovereignGold)
                Text(
                    text = "${table.columns.size} key cols",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = table.tableName,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = table.purpose,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider()
            table.columns.forEach { col ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = col.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1.3f)
                    )
                    Text(
                        text = col.dataType,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SapphireInfo,
                        modifier = Modifier.weight(0.9f)
                    )
                    Text(
                        text = col.keyConstraint,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldOperational,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(
                text = "Indexes: ${table.indexes.joinToString(" • ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Relations: ${table.relationships.joinToString(" | ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ApiEndpointCard(ep: ApiEndpointSpec) {
    val methodColor = when (ep.method) {
        "GET" -> SapphireInfo
        "POST" -> EmeraldOperational
        "PUT" -> AmberWarning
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(text = ep.method, toneColor = methodColor)
                Text(
                    text = ep.path,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(text = ep.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(text = "Perm: ${ep.permission}", toneColor = SovereignNavy)
                StatusBadge(text = "Scope: ${ep.scope}", toneColor = SovereignGold)
            }
            Text(
                text = "Req: ${ep.requestSummary}  |  Res: ${ep.responseSummary}  |  Err: ${ep.errorCodes}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RbacMatrixExplorerSection() {
    var selectedRoleFilter by remember { mutableStateOf<RbacRole?>(null) }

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
                text = "Complete 19-Module × 11-Role RBAC Matrix",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Legend: V=View, C=Create, U=Update, D=Delete(soft), A=Approve, E=Export, M=Manage. Filter by role or scroll horizontally.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { selectedRoleFilter = null },
                    label = { Text("All 11 Roles") }
                )
                RbacRole.entries.forEach { r ->
                    FilterChip(
                        selected = selectedRoleFilter == r,
                        onClick = { selectedRoleFilter = r },
                        label = { Text(r.title.en) }
                    )
                }
            }
            HorizontalDivider()
            val rolesToShow = selectedRoleFilter?.let { listOf(it) } ?: RbacRole.entries
            BlueprintDeliverablesJtoR.rbacMatrix.forEach { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = entry.moduleName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rolesToShow.forEach { r ->
                            val perm = entry.rolePermissions[r] ?: "DENY"
                            val tone = when {
                                perm.startsWith("DENY") -> CrimsonAlert
                                perm.contains("M") || perm.contains("A") -> EmeraldOperational
                                else -> SapphireInfo
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tone.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, tone.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text(
                                        text = r.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = perm,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tone,
                                        fontFamily = MonoFontFamily
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = entry.confidentialityNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}
