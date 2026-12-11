package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.BlueprintDeliverablesJtoR
import com.example.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun DatabaseTableSpecCard(table: DatabaseTableSpec) {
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
fun ApiEndpointCard(ep: ApiEndpointSpec) {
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
            Text(
                text = ep.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
fun RbacMatrixExplorerSection() {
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
