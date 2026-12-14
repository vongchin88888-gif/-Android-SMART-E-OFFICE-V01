package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudRbacSecurityPolicy
import com.example.data.CloudUserPermission
import com.example.data.EnterpriseModuleKey
import com.example.data.ModuleAccessDecision
import com.example.data.ModuleAccessLevel
import com.example.data.RbacAccessEvaluator
import com.example.data.RoleAccessTier
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.RbacRole
import com.example.model.WireframeRoute
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

/**
 * Firestore Security Rules Configuration & Enterprise User Permission Management Screen.
 * Backed by real-time Firestore collections `/users/{uid}/securityConfig/rbac_policy` and
 * `/users/{uid}/userPermissions/{memberId}`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityPermissionsConfigScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    BackHandler { vm.navigateBack() }

    val lang = state.language
    val context = LocalContext.current
    val policy = state.rbacSecurityPolicy
    val activeRole = state.currentRole
    val activeTier = RoleAccessTier.fromRole(activeRole)
    val canManagePolicies = RbacAccessEvaluator.isExecutiveOrAdmin(activeRole)

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTierFilter by remember { mutableStateOf<RoleAccessTier?>(null) }
    var editingUser by remember { mutableStateOf<CloudUserPermission?>(null) }
    var creatingNewUser by remember { mutableStateOf(false) }
    var copiedRulesNotice by remember { mutableStateOf(false) }

    // Live Role Simulator state
    var simRole by remember { mutableStateOf(RbacRole.EMPLOYEE) }
    var simModule by remember { mutableStateOf(EnterpriseModuleKey.M06_PAYROLL) }

    val filteredUsers = remember(state.managedUserPermissions, selectedTierFilter) {
        if (selectedTierFilter == null) {
            state.managedUserPermissions
        } else {
            state.managedUserPermissions.filter { it.resolvedTier == selectedTierFilter }
        }
    }

    if (creatingNewUser || editingUser != null) {
        UserPermissionEditorDialog(
            lang = lang,
            initial = editingUser,
            policy = policy,
            isNew = creatingNewUser,
            onDismiss = {
                creatingNewUser = false
                editingUser = null
            },
            onSave = { updated ->
                vm.saveManagedUserPermission(updated, isNew = creatingNewUser)
                creatingNewUser = false
                editingUser = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("security_permissions_config_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sovereign Executive Security Governance Hero Card
            item(key = "rbac_hero") {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(SovereignNavyDeep, SovereignNavy, SovereignNavyLight)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SovereignGold.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.65f)),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = SovereignGoldBright,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = BiText(
                                            "Firestore Security Rules & RBAC",
                                            "ກົດຄວາມປອດໄພ Firestore & ສິດຜູ້ໃຊ້"
                                        ).get(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = BiText(
                                            "Executive vs Staff Role-Based Module Restrictions",
                                            "ຈຳກັດສິດການເຂົ້າເຖິງ 19 ໂມດູນຕາມບົດບາດຜູ້ບໍລິຫານ & ພະນັກງານ"
                                        ).get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            StatusBadge(
                                text = if (policy.enforceRoleRestrictions) "ENFORCED v${policy.rulesRevision}" else "ADVISORY v${policy.rulesRevision}",
                                toneColor = if (policy.enforceRoleRestrictions) EmeraldOperational else AmberWarning
                            )
                        }

                        // Active Role Clearance Banner
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.1f),
                            border = BorderStroke(
                                1.dp,
                                if (canManagePolicies) EmeraldOperational.copy(alpha = 0.65f) else AmberWarning.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (canManagePolicies) Icons.Filled.VerifiedUser else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (canManagePolicies) EmeraldOperational else AmberWarning,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${activeRole.title.get(lang)} (${activeTier.shortBadge})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (canManagePolicies) {
                                            BiText(
                                                "Executive/Admin clearance: Full edit rights on Firestore Rules & User Directory.",
                                                "ສິດຜູ້ບໍລິຫານ: ສາມາດຕັ້ງຄ່າ Firestore Rules ແລະ ຈັດການສິດຜູ້ໃຊ້ໄດ້ຄົບຖ້ວນ"
                                            ).get(lang)
                                        } else {
                                            BiText(
                                                "Restricted Staff/Officer mode: Rules & User edits are locked by Firestore Security Rules.",
                                                "ໂໝດພະນັກງານ: ການແກ້ໄຂ Rules & ສິດຜູ້ໃຊ້ຖືກລັອກໂດຍ Firestore Security Rules"
                                            ).get(lang)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                }
                            }
                        }

                        // 4-Column KPI Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SecurityKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "${policy.roleModuleMatrix.size}",
                                label = BiText("Matrix Rules", "ກົດ Matrix").get(lang),
                                accent = SovereignGoldBright
                            )
                            SecurityKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "${state.managedUserPermissions.size}",
                                label = BiText("Users", "ຜູ້ໃຊ້").get(lang),
                                accent = Color.White
                            )
                            SecurityKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "${policy.executiveOnlyModules.size}",
                                label = BiText("Exec Only", "ສະເພາະ EXEC").get(lang),
                                accent = SapphireInfo
                            )
                            SecurityKpiBox(
                                modifier = Modifier.weight(1f),
                                value = "${policy.staffWritableModules.size}",
                                label = BiText("Staff R/W", "ພະນັກງານແກ້").get(lang),
                                accent = EmeraldOperational
                            )
                        }

                        // Quick Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { vm.setRoleSwitcherOpen(true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SovereignGold,
                                    contentColor = SovereignNavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("rbac_switch_role_btn")
                            ) {
                                Icon(Icons.Filled.SwitchAccount, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = BiText("Switch Role", "ປ່ຽນບົດບາດ").get(lang),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { vm.navigateTo(WireframeRoute.CLOUD_AUDIT_LOGS) },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("rbac_open_audit_btn")
                            ) {
                                Icon(Icons.Filled.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = BiText("Audit Logs", "ບັນທຶກ Audit").get(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Feedback Banner
            state.securityActionFeedback?.let { feedback ->
                item(key = "rbac_feedback") {
                    val isDenied = feedback.contains("Denied", ignoreCase = true) ||
                        feedback.contains("failed", ignoreCase = true) ||
                        feedback.contains("ປະຕິເສດ")
                    val tone = if (isDenied) CrimsonAlert else EmeraldOperational
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = tone.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, tone.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isDenied) Icons.Filled.GppBad else Icons.Filled.Verified,
                                contentDescription = null,
                                tint = tone,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { vm.clearSecurityActionFeedback() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss feedback", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 2. Navigation Tabs (4-Tab Governance Workspace: Visual Matrix, Users, Modules, Rules)
            item(key = "rbac_tabs") {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rbac_tab_matrix"),
                        text = {
                            Text(
                                BiText("Matrix", "ຕາຕະລາງ").get(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.GridOn, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rbac_tab_users"),
                        text = {
                            Text(
                                BiText("Users", "ຜູ້ໃຊ້").get(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.ManageAccounts, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rbac_tab_modules"),
                        text = {
                            Text(
                                BiText("Modules", "ໂມດູນ").get(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Apps, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rbac_tab_rules"),
                        text = {
                            Text(
                                BiText("Rules", "ກົດ Rules").get(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            // TAB 0: INTERACTIVE VISUAL 11x19 RBAC PERMISSION MATRIX EDITOR
            if (selectedTab == 0) {
                item(key = "rbac_visual_matrix_tab") {
                    RbacVisualMatrixEditorSection(
                        state = state,
                        vm = vm,
                        canManagePolicies = canManagePolicies
                    )
                }
            }

            // TAB 1: USER PERMISSION MANAGEMENT DIRECTORY
            if (selectedTab == 1) {
                item(key = "users_toolbar") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BiText("User Permission Directory", "ບັນຊີຈັດການສິດຜູ້ໃຊ້").get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { creatingNewUser = true },
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("rbac_add_user_btn")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(BiText("Add User", "ເພີ່ມຜູ້ໃຊ້").get(lang))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedTierFilter == null,
                                onClick = { selectedTierFilter = null },
                                label = { Text(BiText("All (${state.managedUserPermissions.size})", "ທັງໝົດ (${state.managedUserPermissions.size})").get(lang)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            RoleAccessTier.entries.forEach { tier ->
                                val cnt = state.managedUserPermissions.count { it.resolvedTier == tier }
                                FilterChip(
                                    selected = selectedTierFilter == tier,
                                    onClick = { selectedTierFilter = tier },
                                    label = { Text("${tier.label.get(lang)} ($cnt)") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                items(filteredUsers, key = { it.id.ifBlank { it.memberEmail } }) { member ->
                    ManagedUserPermissionCard(
                        member = member,
                        lang = lang,
                        canManage = canManagePolicies,
                        onEdit = { editingUser = member },
                        onToggleStatus = { vm.toggleManagedUserStatus(member) },
                        onDelete = { vm.deleteManagedUserPermission(member) }
                    )
                }
            }

            // TAB 2: 19-MODULE ACCESS TIER CONTROLS
            if (selectedTab == 2) {
                item(key = "policy_switches") {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = BiText("Global Firestore Access Controls", "ການຕັ້ງຄ່າການບັງຄັບໃຊ້ສິດ Firestore").get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            PolicyToggleRow(
                                title = BiText("Enforce Role-Based Module Restrictions", "ບັງຄັບໃຊ້ການຈຳກັດໂມດູນຕາມບົດບາດ").get(lang),
                                subtitle = BiText(
                                    "Blocks Staff from reading or updating Executive-only modules in both UI and Firestore Rules.",
                                    "ບລັອກພະນັກງານບໍ່ໃຫ້ເຂົ້າເຖິງໂມດູນສະເພາະຜູ້ບໍລິຫານທັງໃນແອັບ ແລະ Firestore Rules"
                                ).get(lang),
                                checked = policy.enforceRoleRestrictions,
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                testTag = "policy_toggle_enforce",
                                onCheckedChange = { enabled ->
                                    vm.updateRbacSecurityPolicy(
                                        policy.copy(enforceRoleRestrictions = enabled),
                                        "Set enforceRoleRestrictions=$enabled"
                                    )
                                }
                            )
                            HorizontalDivider()
                            PolicyToggleRow(
                                title = BiText("Strict Executive-Only Cloud Writes", "ຈຳກັດການບັນທຶກຂໍ້ມູນສະເພາະຜູ້ບໍລິຫານ").get(lang),
                                subtitle = BiText(
                                    "Switches all Staff and Department Officers to read-only cloud mode across all modules.",
                                    "ປ່ຽນພະນັກງານທົ່ວໄປ ແລະ ວິຊາການເປັນໂໝດອ່ານຢ່າງດຽວທຸກໂມດູນ"
                                ).get(lang),
                                checked = policy.strictExecutiveWriteOnly,
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                testTag = "policy_toggle_strict_write",
                                onCheckedChange = { enabled ->
                                    vm.updateRbacSecurityPolicy(
                                        policy.copy(strictExecutiveWriteOnly = enabled),
                                        "Set strictExecutiveWriteOnly=$enabled"
                                    )
                                }
                            )
                            HorizontalDivider()
                            PolicyToggleRow(
                                title = BiText("Require MFA for Sensitive Modules", "ບັງຄັບ MFA ສຳລັບໂມດູນສຳຄັນ").get(lang),
                                subtitle = BiText(
                                    "Enforces 2FA verification check for Payroll, Finance, Budget & Governance.",
                                    "ບັງຄັບຢືນຢັນ 2 ຂັ້ນຕອນສຳລັບເງິນເດືອນ, ການເງິນ, ງົບປະມານ ແລະ ທຳມະພິບານ"
                                ).get(lang),
                                checked = policy.requireMfaForSensitiveModules,
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                testTag = "policy_toggle_mfa",
                                onCheckedChange = { enabled ->
                                    vm.updateRbacSecurityPolicy(
                                        policy.copy(requireMfaForSensitiveModules = enabled),
                                        "Set requireMfaForSensitiveModules=$enabled"
                                    )
                                }
                            )
                            HorizontalDivider()
                            PolicyToggleRow(
                                title = BiText("Allow Staff Report Exports (PDF/CSV)", "ອະນຸຍາດໃຫ້ພະນັກງານສົ່ງອອກລາຍງານ").get(lang),
                                subtitle = BiText(
                                    "Controls whether non-Executive Staff roles may export compliance reports.",
                                    "ຄວບຄຸມສິດການສົ່ງອອກລາຍງານ PDF/CSV ຂອງພະນັກງານທົ່ວໄປ"
                                ).get(lang),
                                checked = policy.allowStaffExportReports,
                                enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                testTag = "policy_toggle_staff_export",
                                onCheckedChange = { enabled ->
                                    vm.updateRbacSecurityPolicy(
                                        policy.copy(allowStaffExportReports = enabled),
                                        "Set allowStaffExportReports=$enabled"
                                    )
                                }
                            )

                            HorizontalDivider()
                            Text(
                                text = BiText("One-Tap Security Presets", "ຊຸດນະໂຍບາຍຄວາມປອດໄພດ່ວນ").get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { vm.applySecurityPolicyPreset("STRICT_EXEC") },
                                    enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("preset_strict_exec")
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(BiText("Strict Executive", "ເຂັ້ມງວດຜູ້ບໍລິຫານ").get(lang))
                                }
                                FilledTonalButton(
                                    onClick = { vm.applySecurityPolicyPreset("BALANCED") },
                                    enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("preset_balanced")
                                ) {
                                    Icon(Icons.Filled.Balance, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(BiText("Balanced Enterprise", "ມາດຕະຖານອົງກອນ").get(lang))
                                }
                                OutlinedButton(
                                    onClick = { vm.applySecurityPolicyPreset("ADVISORY_OPEN") },
                                    enabled = canManagePolicies && !state.isSavingSecurityPolicy,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("preset_advisory")
                                ) {
                                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(BiText("Advisory Mode", "ໂໝດຕິດຕາມ").get(lang))
                                }
                            }
                        }
                    }
                }

                items(EnterpriseModuleKey.entries, key = { it.name }) { modKey ->
                    val level = policy.accessLevelFor(modKey)
                    val activeDecision = RbacAccessEvaluator.evaluate(activeRole, modKey, policy)
                    ModuleRestrictionMatrixRow(
                        moduleKey = modKey,
                        currentLevel = level,
                        activeDecision = activeDecision,
                        lang = lang,
                        canManage = canManagePolicies && !state.isSavingSecurityPolicy,
                        onSelectLevel = { newLevel -> vm.setModuleAccessLevel(modKey, newLevel) }
                    )
                }
            }

            // TAB 3: FIRESTORE SECURITY RULES SIMULATOR & LIVE RULES INSPECTOR
            if (selectedTab == 3) {
                item(key = "rules_simulator") {
                    val simDecision = remember(simRole, simModule, policy) {
                        RbacAccessEvaluator.evaluate(simRole, simModule, policy)
                    }
                    val simCanManage = RbacAccessEvaluator.isExecutiveOrAdmin(simRole)

                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Science, contentDescription = null, tint = SovereignNavy)
                                Text(
                                    text = BiText("Live Firestore Rules Simulator", "ຈຳລອງການກວດສອບ Firestore Rules").get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = BiText("Test Role:", "ທົດສອບບົດບາດ:").get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    RbacRole.EXECUTIVE,
                                    RbacRole.SUPER_ADMIN,
                                    RbacRole.FINANCE_OFFICER,
                                    RbacRole.HR_OFFICER,
                                    RbacRole.AUDITOR,
                                    RbacRole.EMPLOYEE
                                ).forEach { role ->
                                    FilterChip(
                                        selected = simRole == role,
                                        onClick = { simRole = role },
                                        label = { Text(role.name.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }

                            Text(
                                text = BiText("Target Module:", "ໂມດູນເປົ້າໝາຍ:").get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EnterpriseModuleKey.entries.forEach { mod ->
                                    val code = "M${mod.moduleNumber.toString().padStart(2, '0')}"
                                    FilterChip(
                                        selected = simModule == mod,
                                        onClick = { simModule = mod },
                                        label = { Text("$code ${mod.titleEn.take(14)}", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RuleVerdictPill("GET MODULE", simDecision.canRead, Modifier.weight(1f))
                                RuleVerdictPill("UPDATE", simDecision.canWrite, Modifier.weight(1f))
                                RuleVerdictPill("EDIT RULES", simCanManage, Modifier.weight(1f))
                            }

                            Text(
                                text = simDecision.reason.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item(key = "live_rules_code") {
                    val rulesText = remember(policy) {
                        RbacAccessEvaluator.generateLiveRulesPreview(policy)
                    }
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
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
                                Column {
                                    Text(
                                        text = "firestore.rules (Deployed Zero-Trust)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SovereignGoldBright,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "10 Collections • Server-Enforced Role Gates",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                                StatusBadge(text = "LIVE", toneColor = EmeraldOperational)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF061326),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = rulesText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = Color(0xFFD8E6FF),
                                    modifier = Modifier
                                        .horizontalScroll(rememberScrollState())
                                        .padding(12.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("LHSE firestore.rules", rulesText))
                                        copiedRulesNotice = true
                                    },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_firestore_rules_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (copiedRulesNotice) BiText("Copied!", "ຄັດລອກແລ້ວ!").get(lang)
                                        else BiText("Copy Rules", "ຄັດລອກ Rules").get(lang)
                                    )
                                }
                                Button(
                                    onClick = {
                                        vm.logAdminComplianceEvent(
                                            actionCode = "FIRESTORE_RULES_VERIFIED",
                                            target = "RBAC Policy v${policy.rulesRevision} (${policy.executiveOnlyModules.size} Exec-Only)",
                                            scopeNote = "Verified Executive vs Staff Firestore Security Rules"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SovereignGold,
                                        contentColor = SovereignNavyDeep
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("attest_firestore_rules_btn")
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        BiText("Attest Rules", "ຢືນຢັນ Rules").get(lang),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/**
 * Runtime Module Access Guard displayed when the active role is restricted from viewing
 * an Executive-only or unauthorized module under the live Firestore RBAC Security Policy.
 */
@Composable
fun ModuleAccessRestrictedScreen(
    route: WireframeRoute,
    moduleKey: EnterpriseModuleKey,
    activeRole: RbacRole,
    decision: ModuleAccessDecision,
    lang: AppLanguage,
    onSwitchRole: () -> Unit,
    onOpenSecurityConfig: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    BackHandler { onBackToDashboard() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .testTag("module_access_restricted_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, CrimsonAlert.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CrimsonAlert.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.LockPerson,
                            contentDescription = null,
                            tint = CrimsonAlert,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                StatusBadge(
                    text = "FIRESTORE RBAC • ${decision.badge}",
                    toneColor = CrimsonAlert
                )

                Text(
                    text = BiText(
                        "Module Access Restricted",
                        "ການເຂົ້າເຖິງໂມດູນຖືກຈຳກັດ"
                    ).get(lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${route.title.get(lang)} (M${moduleKey.moduleNumber.toString().padStart(2, '0')})",
                    style = MaterialTheme.typography.titleSmall,
                    color = SovereignNavy,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = decision.reason.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = BiText("Current Role: ${activeRole.title.en}", "ບົດບາດປັດຈຸບັນ: ${activeRole.title.lo}").get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText(
                                "Required Tier: Executive / Admin (or Dept Specialist)",
                                "ສິດທີ່ຕ້ອງການ: ຜູ້ບໍລິຫານ / ແອັດມິນ"
                            ).get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onSwitchRole,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("restricted_switch_role_btn")
                ) {
                    Icon(Icons.Filled.SwitchAccount, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(BiText("Switch to Executive Role", "ປ່ຽນເປັນບົດບາດຜູ້ບໍລິຫານ").get(lang))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSecurityConfig,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("restricted_open_rules_btn")
                    ) {
                        Text(BiText("View Rules", "ເບິ່ງ Rules").get(lang))
                    }
                    OutlinedButton(
                        onClick = onBackToDashboard,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("restricted_back_home_btn")
                    ) {
                        Text(BiText("Dashboard", "ໜ້າຫຼັກ").get(lang))
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityKpiBox(
    modifier: Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PolicyToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ManagedUserPermissionCard(
    member: CloudUserPermission,
    lang: AppLanguage,
    canManage: Boolean,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val tier = member.resolvedTier
    val tierColor = when (tier) {
        RoleAccessTier.EXECUTIVE_ADMIN -> SovereignGold
        RoleAccessTier.OFFICER -> SapphireInfo
        RoleAccessTier.STAFF -> EmeraldOperational
    }
    val statusColor = when (member.activeStatus) {
        "ACTIVE" -> EmeraldOperational
        "RESTRICTED" -> AmberWarning
        else -> CrimsonAlert
    }

    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_perm_card_${member.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = tierColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.6f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = member.memberName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = tierColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.memberName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${member.memberEmail} • ${member.departmentCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(text = member.activeStatus, toneColor = statusColor)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(text = "${tier.shortBadge} • ${member.resolvedRole.title.get(lang)}", toneColor = tierColor)
                StatusBadge(text = "${member.allowedModules.size}/19 Modules", toneColor = SovereignNavy)
                if (member.canApprove) {
                    StatusBadge(text = "APPROVE", toneColor = EmeraldOperational)
                }
                if (member.canExportReports) {
                    StatusBadge(text = "EXPORT", toneColor = SapphireInfo)
                }
            }

            if (canManage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("edit_user_perm_${member.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Edit", "ແກ້ໄຂ").get(lang))
                    }
                    OutlinedButton(
                        onClick = onToggleStatus,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("status_user_perm_${member.id}")
                    ) {
                        Icon(Icons.Filled.ToggleOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(BiText("Status", "ສະຖານະ").get(lang))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_user_perm_${member.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove user permission",
                            tint = CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleRestrictionMatrixRow(
    moduleKey: EnterpriseModuleKey,
    currentLevel: ModuleAccessLevel,
    activeDecision: ModuleAccessDecision,
    lang: AppLanguage,
    canManage: Boolean,
    onSelectLevel: (ModuleAccessLevel) -> Unit
) {
    val modCode = "M${moduleKey.moduleNumber.toString().padStart(2, '0')}"
    val levelColor = when (currentLevel) {
        ModuleAccessLevel.EXECUTIVE_ONLY -> CrimsonAlert
        ModuleAccessLevel.STAFF_READ_ONLY -> SapphireInfo
        ModuleAccessLevel.STAFF_READ_WRITE -> EmeraldOperational
    }

    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, levelColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("module_rule_row_${moduleKey.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$modCode • ${if (lang == AppLanguage.LO) moduleKey.titleLo else moduleKey.titleEn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Your Role: ${activeDecision.badge}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = if (activeDecision.canRead) EmeraldOperational else CrimsonAlert
                    )
                }
                StatusBadge(text = currentLevel.badge, toneColor = levelColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModuleAccessLevel.entries.forEach { option ->
                    val selected = currentLevel == option
                    val chipTone = when (option) {
                        ModuleAccessLevel.EXECUTIVE_ONLY -> CrimsonAlert
                        ModuleAccessLevel.STAFF_READ_ONLY -> SapphireInfo
                        ModuleAccessLevel.STAFF_READ_WRITE -> EmeraldOperational
                    }
                    FilterChip(
                        selected = selected,
                        enabled = canManage,
                        onClick = { onSelectLevel(option) },
                        label = {
                            Text(
                                text = option.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipTone,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("module_level_${moduleKey.name}_${option.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleVerdictPill(
    label: String,
    allowed: Boolean,
    modifier: Modifier = Modifier
) {
    val tone = if (allowed) EmeraldOperational else CrimsonAlert
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = tone.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (allowed) "ALLOW" else "DENY",
                style = MaterialTheme.typography.labelLarge,
                color = tone,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UserPermissionEditorDialog(
    lang: AppLanguage,
    initial: CloudUserPermission?,
    policy: CloudRbacSecurityPolicy,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (CloudUserPermission) -> Unit
) {
    var name by remember { mutableStateOf(initial?.memberName ?: "") }
    var email by remember { mutableStateOf(initial?.memberEmail ?: "") }
    var department by remember { mutableStateOf(initial?.departmentCode ?: "OPS-IT") }
    var selectedRole by remember { mutableStateOf(initial?.resolvedRole ?: RbacRole.EMPLOYEE) }
    var canApprove by remember { mutableStateOf(initial?.canApprove ?: false) }
    var canExport by remember { mutableStateOf(initial?.canExportReports ?: false) }
    var activeStatus by remember { mutableStateOf(initial?.activeStatus ?: "ACTIVE") }
    var selectedModules by remember {
        mutableStateOf(
            initial?.allowedModules?.toSet()
                ?: RbacAccessEvaluator.defaultAllowedModulesForRole(selectedRole, policy).toSet()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) {
                    BiText("Add Enterprise User Permission", "ເພີ່ມສິດຜູ້ໃຊ້ອົງກອນ").get(lang)
                } else {
                    BiText("Edit User Permissions", "ແກ້ໄຂສິດຜູ້ໃຊ້").get(lang)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(120) },
                    label = { Text(BiText("Full Name", "ຊື່ ແລະ ນາມສະກຸນ").get(lang)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_perm_name_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.take(200) },
                    label = { Text(BiText("Enterprise Email", "ອີເມວອົງກອນ").get(lang)) },
                    enabled = isNew,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_perm_email_input")
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it.take(24) },
                    label = { Text(BiText("Department Code", "ລະຫັດພະແນກ").get(lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = BiText("Role Assignment", "ກຳນົດບົດບາດ").get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RbacRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = {
                                selectedRole = role
                                selectedModules = RbacAccessEvaluator.defaultAllowedModulesForRole(role, policy).toSet()
                                canApprove = RbacAccessEvaluator.isExecutiveOrAdmin(role) || role == RbacRole.FINANCE_OFFICER
                                canExport = role != RbacRole.EMPLOYEE || policy.allowStaffExportReports
                            },
                            label = { Text(role.name.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { canApprove = !canApprove }
                    ) {
                        Checkbox(checked = canApprove, onCheckedChange = { canApprove = it })
                        Text(BiText("Approve", "ອະນຸມັດ").get(lang), style = MaterialTheme.typography.labelMedium)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { canExport = !canExport }
                    ) {
                        Checkbox(checked = canExport, onCheckedChange = { canExport = it })
                        Text(BiText("Export", "ສົ່ງອອກ").get(lang), style = MaterialTheme.typography.labelMedium)
                    }
                }

                Text(
                    text = BiText(
                        "Permitted Modules (${selectedModules.size}/19)",
                        "ໂມດູນທີ່ອະນຸຍາດ (${selectedModules.size}/19)"
                    ).get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    EnterpriseModuleKey.entries.forEach { mod ->
                        val checked = mod.name in selectedModules
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedModules = if (checked) selectedModules - mod.name else selectedModules + mod.name
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedModules = if (isChecked) selectedModules + mod.name else selectedModules - mod.name
                                }
                            )
                            Text(
                                text = "M${mod.moduleNumber.toString().padStart(2, '0')} • ${if (lang == AppLanguage.LO) mod.titleLo else mod.titleEn}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rec = CloudUserPermission(
                        id = initial?.id ?: "",
                        userId = initial?.userId ?: "",
                        memberEmail = email.trim(),
                        memberName = name.trim(),
                        roleId = selectedRole.name,
                        roleTier = RoleAccessTier.fromRole(selectedRole).name,
                        departmentCode = department.trim().ifBlank { "OPS-IT" },
                        allowedModules = selectedModules.toList(),
                        canApprove = canApprove,
                        canExportReports = canExport,
                        activeStatus = activeStatus,
                        assignedBy = initial?.assignedBy ?: ""
                    )
                    onSave(rec)
                },
                enabled = name.isNotBlank() && email.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("user_perm_save_btn")
            ) {
                Text(BiText("Save to Firestore", "ບັນທຶກຂຶ້ນ Firestore").get(lang))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(BiText("Cancel", "ຍົກເລີກ").get(lang))
            }
        }
    )
}
