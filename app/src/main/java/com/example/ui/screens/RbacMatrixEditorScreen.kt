package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CloudRbacSecurityPolicy
import com.example.data.EnterpriseModuleKey
import com.example.data.MatrixCellPermission
import com.example.data.RbacAccessEvaluator
import com.example.data.RoleAccessTier
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.RbacRole
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class MatrixRoleGroupFilter(val label: BiText) {
    ALL(BiText("All 11 Roles", "ທັງໝົດ 11 ບົດບາດ")),
    EXECUTIVE(BiText("Executive (4)", "ຜູ້ບໍລິຫານ (4)")),
    OFFICERS(BiText("Officers (5)", "ວິຊາການ (5)")),
    STAFF_AUDIT(BiText("Staff & Audit (2)", "ພະນັກງານ & ກວດສອບ (2)"))
}

private enum class MatrixModuleFilter(val label: BiText) {
    ALL(BiText("All 19", "ທັງໝົດ 19")),
    OVERRIDES(BiText("Custom Rules", "ກົດທີ່ປັບແຕ່ງ")),
    EXEC_SENSITIVE(BiText("Sensitive", "ຂໍ້ມູນສຳຄັນ")),
    OPERATIONS(BiText("Operations", "ປະຕິບັດການ"))
}

private fun roleShortCode(role: RbacRole): String = when (role) {
    RbacRole.SUPER_ADMIN -> "SUP"
    RbacRole.SYSTEM_ADMIN -> "SYS"
    RbacRole.EXECUTIVE -> "EXC"
    RbacRole.DEPT_HEAD -> "DPT"
    RbacRole.HR_OFFICER -> "HR"
    RbacRole.FINANCE_OFFICER -> "FIN"
    RbacRole.PROCUREMENT_OFFICER -> "PRC"
    RbacRole.FLEET_OFFICER -> "FLT"
    RbacRole.DOCUMENT_OFFICER -> "DOC"
    RbacRole.EMPLOYEE -> "EMP"
    RbacRole.AUDITOR -> "AUD"
}

private fun roleTierAccent(role: RbacRole): Color = when {
    role == RbacRole.SUPER_ADMIN -> SovereignGoldBright
    RbacAccessEvaluator.isExecutiveOrAdmin(role) -> SovereignGold
    role == RbacRole.AUDITOR -> AmberWarning
    RoleAccessTier.fromRole(role) == RoleAccessTier.OFFICER -> SapphireInfo
    else -> EmeraldOperational
}

private fun cellTone(perm: MatrixCellPermission): Color = when (perm) {
    MatrixCellPermission.RW -> EmeraldOperational
    MatrixCellPermission.READ -> SapphireInfo
    MatrixCellPermission.DENY -> CrimsonAlert
}

private fun cellIcon(perm: MatrixCellPermission): ImageVector = when (perm) {
    MatrixCellPermission.RW -> Icons.Filled.Edit
    MatrixCellPermission.READ -> Icons.Filled.Visibility
    MatrixCellPermission.DENY -> Icons.Filled.Block
}

/**
 * Interactive Visual 11-Role x 19-Module RBAC Permission Matrix Editor linked directly
 * to Cloud Firestore Security Rules (`/users/{uid}/securityConfig/rbac_policy.roleModuleMatrix`).
 */
@Composable
fun RbacVisualMatrixEditorSection(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    canManagePolicies: Boolean
) {
    val lang = state.language
    val policy = state.rbacSecurityPolicy

    // Local staged draft matrix keyed by "<ROLE_ID>__<MODULE_KEY>" -> "DENY" | "READ" | "RW"
    var draftMatrix by remember(policy.rulesRevision, policy.roleModuleMatrix) {
        mutableStateOf(policy.roleModuleMatrix)
    }
    var roleGroupFilter by remember { mutableStateOf(MatrixRoleGroupFilter.ALL) }
    var moduleFilter by remember { mutableStateOf(MatrixModuleFilter.ALL) }
    var showRulesDiffPreview by remember { mutableStateOf(false) }

    // Currently inspected cell in the Live Firestore Rule Inspector
    var inspectedRole by remember { mutableStateOf(RbacRole.EMPLOYEE) }
    var inspectedModule by remember { mutableStateOf(EnterpriseModuleKey.M06_PAYROLL) }

    // Batch editor dialog targets
    var batchRoleColumn by remember { mutableStateOf<RbacRole?>(null) }
    var batchModuleRow by remember { mutableStateOf<EnterpriseModuleKey?>(null) }

    val horizontalScrollState = rememberScrollState()

    // Compute exact normalized diff between live cloud policy and staged draft
    val stagedDiffKeys = remember(draftMatrix, policy) {
        val changed = mutableSetOf<String>()
        RbacRole.entries.forEach { role ->
            if (role == RbacRole.SUPER_ADMIN) return@forEach
            EnterpriseModuleKey.entries.forEach { mod ->
                val livePerm = RbacAccessEvaluator.effectiveCellPermission(role, mod, policy, policy.roleModuleMatrix)
                val draftPerm = RbacAccessEvaluator.effectiveCellPermission(role, mod, policy, draftMatrix)
                if (livePerm != draftPerm) {
                    changed += RbacAccessEvaluator.matrixCellKey(role, mod)
                }
            }
        }
        changed
    }

    val visibleRoles = remember(roleGroupFilter) {
        when (roleGroupFilter) {
            MatrixRoleGroupFilter.ALL -> RbacRole.entries
            MatrixRoleGroupFilter.EXECUTIVE -> listOf(
                RbacRole.SUPER_ADMIN,
                RbacRole.SYSTEM_ADMIN,
                RbacRole.EXECUTIVE,
                RbacRole.DEPT_HEAD
            )
            MatrixRoleGroupFilter.OFFICERS -> listOf(
                RbacRole.FINANCE_OFFICER,
                RbacRole.HR_OFFICER,
                RbacRole.PROCUREMENT_OFFICER,
                RbacRole.FLEET_OFFICER,
                RbacRole.DOCUMENT_OFFICER
            )
            MatrixRoleGroupFilter.STAFF_AUDIT -> listOf(
                RbacRole.EMPLOYEE,
                RbacRole.AUDITOR
            )
        }
    }

    val visibleModules = remember(moduleFilter, draftMatrix, policy) {
        when (moduleFilter) {
            MatrixModuleFilter.ALL -> EnterpriseModuleKey.entries
            MatrixModuleFilter.OVERRIDES -> EnterpriseModuleKey.entries.filter { mod ->
                RbacRole.entries.any { role ->
                    val k = RbacAccessEvaluator.matrixCellKey(role, mod)
                    val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, policy)
                    val current = RbacAccessEvaluator.effectiveCellPermission(role, mod, policy, draftMatrix)
                    k in draftMatrix || baseline != current
                }
            }.ifEmpty { EnterpriseModuleKey.entries }
            MatrixModuleFilter.EXEC_SENSITIVE -> EnterpriseModuleKey.entries.filter {
                it.name in policy.executiveOnlyModules || it in setOf(
                    EnterpriseModuleKey.M01_EXEC_GOV,
                    EnterpriseModuleKey.M03_FIN_MGMT,
                    EnterpriseModuleKey.M06_PAYROLL,
                    EnterpriseModuleKey.M09_BUDGET_HSE,
                    EnterpriseModuleKey.M13_ASSETS_ERM,
                    EnterpriseModuleKey.M14_TASKS_CYBER
                )
            }
            MatrixModuleFilter.OPERATIONS -> EnterpriseModuleKey.entries.filter {
                it in setOf(
                    EnterpriseModuleKey.M04_ATTENDANCE,
                    EnterpriseModuleKey.M05_LEAVE_HR,
                    EnterpriseModuleKey.M07_EOFFICE,
                    EnterpriseModuleKey.M08_WORKFLOW,
                    EnterpriseModuleKey.M10_PROC_ESG,
                    EnterpriseModuleKey.M11_FLEET,
                    EnterpriseModuleKey.M12_MEETINGS_LEGAL,
                    EnterpriseModuleKey.M16_SUPPLY_CHAIN,
                    EnterpriseModuleKey.M18_FLEET_AI,
                    EnterpriseModuleKey.M19_SMART_IOT
                )
            }
        }
    }

    // Matrix Summary Metrics across all 11 x 19 = 209 cells
    val matrixSummary = remember(draftMatrix, policy) {
        var rw = 0
        var read = 0
        var deny = 0
        var customOverrides = 0
        RbacRole.entries.forEach { role ->
            EnterpriseModuleKey.entries.forEach { mod ->
                val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, policy)
                val eff = RbacAccessEvaluator.effectiveCellPermission(role, mod, policy, draftMatrix)
                when (eff) {
                    MatrixCellPermission.RW -> rw++
                    MatrixCellPermission.READ -> read++
                    MatrixCellPermission.DENY -> deny++
                }
                if (role != RbacRole.SUPER_ADMIN && eff != baseline) customOverrides++
            }
        }
        MatrixStats(rw = rw, read = read, deny = deny, overrides = customOverrides)
    }

    fun setCellInDraft(role: RbacRole, mod: EnterpriseModuleKey, target: MatrixCellPermission) {
        if (!canManagePolicies || role == RbacRole.SUPER_ADMIN) return
        val key = RbacAccessEvaluator.matrixCellKey(role, mod)
        val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, policy)
        val mutable = draftMatrix.toMutableMap()
        if (target == baseline) {
            mutable.remove(key)
        } else {
            mutable[key] = target.code
        }
        draftMatrix = mutable
    }

    // Batch Role Column Dialog
    batchRoleColumn?.let { role ->
        RoleColumnBatchDialog(
            role = role,
            lang = lang,
            canManagePolicies = canManagePolicies,
            onDismiss = { batchRoleColumn = null },
            onApplyAll = { perm ->
                val mutable = draftMatrix.toMutableMap()
                EnterpriseModuleKey.entries.forEach { mod ->
                    val key = RbacAccessEvaluator.matrixCellKey(role, mod)
                    val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, policy)
                    if (perm == null || perm == baseline) {
                        mutable.remove(key)
                    } else {
                        mutable[key] = perm.code
                    }
                }
                draftMatrix = mutable
                inspectedRole = role
                batchRoleColumn = null
            }
        )
    }

    // Batch Module Row Dialog
    batchModuleRow?.let { mod ->
        ModuleRowBatchDialog(
            moduleKey = mod,
            lang = lang,
            canManagePolicies = canManagePolicies,
            onDismiss = { batchModuleRow = null },
            onApplyRow = { targetRoles, perm ->
                val mutable = draftMatrix.toMutableMap()
                targetRoles.filter { it != RbacRole.SUPER_ADMIN }.forEach { role ->
                    val key = RbacAccessEvaluator.matrixCellKey(role, mod)
                    val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, policy)
                    if (perm == null || perm == baseline) {
                        mutable.remove(key)
                    } else {
                        mutable[key] = perm.code
                    }
                }
                draftMatrix = mutable
                inspectedModule = mod
                batchModuleRow = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rbac_visual_matrix_editor"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Matrix Header & Quick Templates Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText(
                                "Visual RBAC Permission Matrix (11 × 19)",
                                "ຕາຕະລາງກຳນົດສິດ RBAC ແບບໂຕ້ຕອບ (11 × 19)"
                            ).get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText(
                                "Tap any cell to cycle DENY → READ → R/W • Tap a role or module header for batch rules",
                                "ແຕະຊ່ອງໃດໜຶ່ງເພື່ອປ່ຽນ DENY → READ → R/W • ແຕະຫົວຂໍ້ເພື່ອຕັ້ງຄ່າທັງແຖວ/ຄໍລຳ"
                            ).get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = "${matrixSummary.overrides} Custom",
                        toneColor = if (matrixSummary.overrides > 0) SovereignGold else SapphireInfo
                    )
                }

                // Live 209-cell Breakdown Pill Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MatrixLegendPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Edit,
                        label = "R/W (${matrixSummary.rw})",
                        tone = EmeraldOperational
                    )
                    MatrixLegendPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Visibility,
                        label = "READ (${matrixSummary.read})",
                        tone = SapphireInfo
                    )
                    MatrixLegendPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Block,
                        label = "DENY (${matrixSummary.deny})",
                        tone = CrimsonAlert
                    )
                }

                // 1-Tap Enterprise Matrix Templates
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = BiText(
                            "One-Tap Firestore Matrix Templates",
                            "ແມ່ແບບຕາຕະລາງສິດ Firestore ແບບແຕະດຽວ"
                        ).get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { vm.applyMatrixTemplate("ZERO_TRUST_LOCKDOWN") },
                            enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                            leadingIcon = {
                                Icon(Icons.Filled.GppGood, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(BiText("Zero-Trust", "Zero-Trust").get(lang)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_template_zero_trust")
                        )
                        AssistChip(
                            onClick = { vm.applyMatrixTemplate("DEPT_AUTONOMY") },
                            enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                            leadingIcon = {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = SapphireInfo, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(BiText("Dept Autonomy", "ອິດສະຫຼະພະແນກ").get(lang)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_template_dept")
                        )
                        AssistChip(
                            onClick = { vm.applyMatrixTemplate("AUDIT_HARDENED") },
                            enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                            leadingIcon = {
                                Icon(Icons.Filled.FactCheck, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(BiText("Audit SoD", "ແຍກໜ້າທີ່ Audit").get(lang)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_template_audit")
                        )
                        AssistChip(
                            onClick = { vm.applyMatrixTemplate("RESET_BASELINE") },
                            enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                            leadingIcon = {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = SovereignNavy, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(BiText("Reset Baseline", "ຣີເຊັດຄ່າເລີ່ມຕົ້ນ").get(lang)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_template_reset")
                        )
                    }
                }
            }
        }

        // 2. Animated Staged Draft Publish Bar (Direct Link to Firestore Security Rules)
        AnimatedVisibility(
            visible = stagedDiffKeys.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
                border = BorderStroke(1.5.dp, SovereignGoldBright),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matrix_publish_bar")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = SovereignGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = BiText(
                                        "${stagedDiffKeys.size} Unsaved Matrix Rule Changes",
                                        "ມີ ${stagedDiffKeys.size} ການປ່ຽນແປງກົດ RBAC ທີ່ຍັງບໍ່ໄດ້ບັນທຶກ"
                                    ).get(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = BiText(
                                        "Syncs immediately to /securityConfig/rbac_policy & enforces Firestore rules",
                                        "ຊິງຄ໌ຂຶ້ນ /securityConfig/rbac_policy ແລະ ບັງຄັບໃຊ້ກົດ Firestore ທັນທີ"
                                    ).get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        TextButton(
                            onClick = { showRulesDiffPreview = !showRulesDiffPreview },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_toggle_rules_diff_btn")
                        ) {
                            Text(
                                text = if (showRulesDiffPreview) BiText("Hide CEL", "ເຊື່ອງ CEL").get(lang)
                                else BiText("View CEL", "ເບິ່ງ CEL").get(lang),
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(visible = showRulesDiffPreview) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = RbacAccessEvaluator.generateLiveRulesPreview(policy, draftMatrix),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = Color(0xFFD6F5E3),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { draftMatrix = policy.roleModuleMatrix },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("matrix_discard_btn")
                        ) {
                            Icon(Icons.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(BiText("Discard", "ຍົກເລີກ").get(lang))
                        }
                        Button(
                            onClick = {
                                vm.publishRbacMatrixOverrides(
                                    rawMatrix = draftMatrix,
                                    summaryNote = "Visual RBAC Matrix published (${stagedDiffKeys.size} cell edits)"
                                )
                            },
                            enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SovereignGold,
                                contentColor = SovereignNavyDeep
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.6f)
                                .heightIn(min = 48.dp)
                                .testTag("matrix_publish_firestore_btn")
                        ) {
                            Icon(Icons.Filled.PublishedWithChanges, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = BiText("Publish to Firestore Rules", "ເຜີຍແຜ່ຂຶ້ນ Firestore Rules").get(lang),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Role Column & Module Row Filter Chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MatrixRoleGroupFilter.entries.forEach { group ->
                    FilterChip(
                        selected = roleGroupFilter == group,
                        onClick = { roleGroupFilter = group },
                        label = { Text(group.label.get(lang), style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("matrix_role_filter_${group.name.lowercase()}")
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MatrixModuleFilter.entries.forEach { mf ->
                    FilterChip(
                        selected = moduleFilter == mf,
                        onClick = { moduleFilter = mf },
                        label = { Text(mf.label.get(lang), style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("matrix_mod_filter_${mf.name.lowercase()}")
                    )
                }
            }
        }

        // 4. Interactive 2D Visual RBAC Matrix Grid (Pinned Module Column + Synced Horizontal Scroll Role Columns)
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rbac_matrix_grid_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Sticky-style Matrix Column Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SovereignNavy)
                ) {
                    // Top-left Frozen Corner Cell
                    Box(
                        modifier = Modifier
                            .width(136.dp)
                            .height(64.dp)
                            .background(SovereignNavyDeep)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "MODULE \\ ROLE",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = SovereignGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${visibleModules.size}M × ${visibleRoles.size}R",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }

                    // Horizontally Scrollable Role Column Headers
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        visibleRoles.forEach { role ->
                            val tierColor = roleTierAccent(role)
                            val allowedCount = EnterpriseModuleKey.entries.count { mod ->
                                RbacAccessEvaluator.effectiveCellPermission(role, mod, policy, draftMatrix) != MatrixCellPermission.DENY
                            }
                            val isSelectedCol = inspectedRole == role
                            Column(
                                modifier = Modifier
                                    .width(78.dp)
                                    .height(64.dp)
                                    .background(
                                        if (isSelectedCol) Color.White.copy(alpha = 0.14f) else Color.Transparent
                                    )
                                    .clickable {
                                        inspectedRole = role
                                        if (canManagePolicies && role != RbacRole.SUPER_ADMIN) {
                                            batchRoleColumn = role
                                        }
                                    }
                                    .testTag("matrix_col_header_${role.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .background(tierColor)
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = roleShortCode(role),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = MonoFontFamily,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (role == RbacRole.SUPER_ADMIN) {
                                            Icon(
                                                imageVector = Icons.Filled.Shield,
                                                contentDescription = "Protected Super Admin",
                                                tint = SovereignGoldBright,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$allowedCount/19",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = tierColor,
                                        fontSize = 10.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }

                HorizontalDivider(color = SovereignGold.copy(alpha = 0.5f))

                // 19 Module Rows
                visibleModules.forEachIndexed { rowIdx, modKey ->
                    val modCode = "M${modKey.moduleNumber.toString().padStart(2, '0')}"
                    val rowHasCustom = RbacRole.entries.any { role ->
                        role != RbacRole.SUPER_ADMIN &&
                            RbacAccessEvaluator.effectiveCellPermission(role, modKey, policy, draftMatrix) !=
                            RbacAccessEvaluator.baselineCellPermission(role, modKey, policy)
                    }
                    val rowBg = if (rowIdx % 2 == 0) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Frozen Left Module Header Cell
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .heightIn(min = 56.dp)
                                .background(
                                    if (inspectedModule == modKey) SovereignNavy.copy(alpha = 0.08f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow
                                )
                                .clickable {
                                    inspectedModule = modKey
                                    if (canManagePolicies) {
                                        batchModuleRow = modKey
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("matrix_row_header_${modKey.name.lowercase()}"),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = modCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = SovereignNavy
                                )
                                if (rowHasCustom) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(SovereignGold)
                                    )
                                }
                            }
                            Text(
                                text = if (lang == AppLanguage.LO) modKey.titleLo else modKey.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 13.sp
                            )
                        }

                        // Horizontally Scrollable Interactive Permission Cells
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(horizontalScrollState),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            visibleRoles.forEach { role ->
                                val cellKey = RbacAccessEvaluator.matrixCellKey(role, modKey)
                                val baseline = RbacAccessEvaluator.baselineCellPermission(role, modKey, policy)
                                val effective = RbacAccessEvaluator.effectiveCellPermission(role, modKey, policy, draftMatrix)
                                val isOverridden = role != RbacRole.SUPER_ADMIN && effective != baseline
                                val isStaged = cellKey in stagedDiffKeys
                                val isInspected = inspectedRole == role && inspectedModule == modKey
                                val isSuperLocked = role == RbacRole.SUPER_ADMIN
                                val tone = cellTone(effective)

                                Box(
                                    modifier = Modifier
                                        .width(78.dp)
                                        .height(56.dp)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(tone.copy(alpha = if (isSuperLocked) 0.10f else 0.15f))
                                        .border(
                                            width = if (isStaged || isInspected) 2.dp else 1.dp,
                                            color = when {
                                                isStaged -> SovereignGoldBright
                                                isInspected -> SovereignNavy
                                                isOverridden -> SovereignGold.copy(alpha = 0.85f)
                                                else -> tone.copy(alpha = 0.35f)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            inspectedRole = role
                                            inspectedModule = modKey
                                            if (canManagePolicies && !isSuperLocked) {
                                                setCellInDraft(role, modKey, effective.next())
                                            }
                                        }
                                        .testTag("matrix_cell_${role.name.lowercase()}_${modKey.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSuperLocked) Icons.Filled.VerifiedUser else cellIcon(effective),
                                            contentDescription = "${role.name} ${modKey.name} ${effective.shortLabel}",
                                            tint = if (isSuperLocked) SovereignGold else tone,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (isSuperLocked) "SUPER" else effective.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSuperLocked) SovereignNavy else tone,
                                            fontSize = 10.sp
                                        )
                                    }

                                    // Corner Override / Staged Indicator Dot
                                    if (isStaged || isOverridden) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isStaged) SovereignGoldBright else SovereignGold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (rowIdx < visibleModules.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }

        // 5. Live Selected Cell Firestore Security Rules Inspector
        val inspectedKey = RbacAccessEvaluator.matrixCellKey(inspectedRole, inspectedModule)
        val inspectedBaseline = RbacAccessEvaluator.baselineCellPermission(inspectedRole, inspectedModule, policy)
        val inspectedEffective = RbacAccessEvaluator.effectiveCellPermission(inspectedRole, inspectedModule, policy, draftMatrix)
        val inspectedIsExplicit = inspectedRole != RbacRole.SUPER_ADMIN &&
            (inspectedKey in draftMatrix || inspectedEffective != inspectedBaseline)

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("matrix_cell_inspector_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText(
                                "Live Cell Rule Inspector",
                                "ຕົວກວດສອບກົດ Firestore ປະຈຳຊ່ອງ"
                            ).get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${inspectedRole.title.get(lang)} × M${inspectedModule.moduleNumber.toString().padStart(2, '0')} ${if (lang == AppLanguage.LO) inspectedModule.titleLo else inspectedModule.titleEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SovereignNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    StatusBadge(
                        text = if (inspectedRole == RbacRole.SUPER_ADMIN) "LOCKED R/W" else inspectedEffective.shortLabel,
                        toneColor = cellTone(inspectedEffective)
                    )
                }

                // Direct 3-Way Cell Selector + Reset to Baseline
                if (inspectedRole != RbacRole.SUPER_ADMIN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MatrixCellPermission.entries.forEach { perm ->
                            val selected = inspectedEffective == perm
                            val tone = cellTone(perm)
                            FilterChip(
                                selected = selected,
                                onClick = { setCellInDraft(inspectedRole, inspectedModule, perm) },
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                leadingIcon = {
                                    Icon(
                                        imageVector = cellIcon(perm),
                                        contentDescription = null,
                                        tint = if (selected) tone else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = perm.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("inspector_set_${perm.code.lowercase()}")
                            )
                        }
                        if (inspectedIsExplicit && canManagePolicies) {
                            IconButton(
                                onClick = { setCellInDraft(inspectedRole, inspectedModule, inspectedBaseline) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("inspector_reset_cell_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = "Reset cell to baseline",
                                    tint = SovereignNavy
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = BiText(
                            "SUPER_ADMIN is protected by Firestore Security Rules anti-lockout logic and retains permanent Read & Write access.",
                            "SUPER_ADMIN ໄດ້ຮັບການປົກປ້ອງຈາກການລັອກລະບົບໃນ Firestore Security Rules ແລະ ມີສິດອ່ານ/ແກ້ໄຂຖາວອນ"
                        ).get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Live Firestore Security Rules CEL Evaluation Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SovereignNavyDeep,
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = RbacAccessEvaluator.generateCellFirestoreRuleSnippet(
                            role = inspectedRole,
                            moduleKey = inspectedModule,
                            cell = inspectedEffective,
                            isExplicitOverride = inspectedIsExplicit,
                            policy = policy
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = Color(0xFFD6F5E3),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

private data class MatrixStats(
    val rw: Int,
    val read: Int,
    val deny: Int,
    val overrides: Int
)

@Composable
private fun MatrixLegendPill(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    tone: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = tone.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tone, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = tone,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoleColumnBatchDialog(
    role: RbacRole,
    lang: AppLanguage,
    canManagePolicies: Boolean,
    onDismiss: () -> Unit,
    onApplyAll: (MatrixCellPermission?) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.ViewColumn, contentDescription = null, tint = SovereignNavy) },
        title = {
            Text(
                text = "${role.title.get(lang)} (${roleShortCode(role)})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = BiText(
                        "Batch-apply permission across all 19 enterprise modules for this role:",
                        "ກຳນົດສິດພ້ອມກັນທັງ 19 ໂມດູນສຳລັບບົດບາດນີ້:"
                    ).get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MatrixCellPermission.entries.forEach { perm ->
                    val tone = cellTone(perm)
                    OutlinedButton(
                        onClick = { onApplyAll(perm) },
                        enabled = canManagePolicies,
                        border = BorderStroke(1.dp, tone.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("batch_col_${perm.code.lowercase()}")
                    ) {
                        Icon(cellIcon(perm), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText(
                                "Set All 19 Modules → ${perm.shortLabel}",
                                "ຕັ້ງທັງ 19 ໂມດູນ → ${perm.shortLabel}"
                            ).get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                TextButton(
                    onClick = { onApplyAll(null) },
                    enabled = canManagePolicies,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("batch_col_reset")
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Reset Column to Tier Baseline", "ຣີເຊັດຄໍລຳກັບຄ່າເລີ່ມຕົ້ນ").get(lang))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(BiText("Close", "ປິດ").get(lang))
            }
        }
    )
}

@Composable
private fun ModuleRowBatchDialog(
    moduleKey: EnterpriseModuleKey,
    lang: AppLanguage,
    canManagePolicies: Boolean,
    onDismiss: () -> Unit,
    onApplyRow: (List<RbacRole>, MatrixCellPermission?) -> Unit
) {
    val nonExecRoles = remember {
        RbacRole.entries.filter { !RbacAccessEvaluator.isExecutiveOrAdmin(it) }
    }
    val allEditableRoles = remember {
        RbacRole.entries.filter { it != RbacRole.SUPER_ADMIN }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.TableRows, contentDescription = null, tint = SovereignNavy) },
        title = {
            Text(
                text = "M${moduleKey.moduleNumber.toString().padStart(2, '0')} • ${if (lang == AppLanguage.LO) moduleKey.titleLo else moduleKey.titleEn}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = BiText(
                        "Batch-apply Firestore access rules across roles for this module:",
                        "ກຳນົດກົດການເຂົ້າເຖິງ Firestore ແບບກຸ່ມສຳລັບໂມດູນນີ້:"
                    ).get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { onApplyRow(nonExecRoles, MatrixCellPermission.DENY) },
                    enabled = canManagePolicies,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("batch_row_lock_non_exec")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(BiText("Lock to Executives Only (Deny Staff/Officers)", "ລັອກສະເພາະຜູ້ບໍລິຫານ").get(lang))
                }
                OutlinedButton(
                    onClick = { onApplyRow(nonExecRoles, MatrixCellPermission.READ) },
                    enabled = canManagePolicies,
                    border = BorderStroke(1.dp, SapphireInfo.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SapphireInfo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("batch_row_readonly_non_exec")
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(BiText("Read-Only for Staff & Officers", "ອ່ານຢ່າງດຽວສຳລັບພະນັກງານ & ວິຊາການ").get(lang))
                }
                OutlinedButton(
                    onClick = { onApplyRow(allEditableRoles, MatrixCellPermission.RW) },
                    enabled = canManagePolicies,
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldOperational),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("batch_row_rw_all")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(BiText("Grant R/W to All Roles", "ອະນຸຍາດ R/W ທຸກບົດບາດ").get(lang))
                }
                TextButton(
                    onClick = { onApplyRow(allEditableRoles, null) },
                    enabled = canManagePolicies,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("batch_row_reset")
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(BiText("Reset Row to Tier Baseline", "ຣີເຊັດແຖວກັບຄ່າເລີ່ມຕົ້ນ").get(lang))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(BiText("Close", "ປິດ").get(lang))
            }
        }
    )
}
