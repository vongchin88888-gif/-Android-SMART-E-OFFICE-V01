package com.example.data

import androidx.annotation.Keep
import com.example.model.BiText
import com.example.model.RbacRole
import com.example.model.WireframeRoute
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

enum class RoleAccessTier(val label: BiText, val shortBadge: String) {
    EXECUTIVE_ADMIN(BiText("Executive / Admin", "ຜູ້ບໍລິຫານ / ແອັດມິນ"), "EXEC"),
    OFFICER(BiText("Department Officer", "ພະນັກງານວິຊາການ"), "OFFICER"),
    STAFF(BiText("General Staff", "ພະນັກງານທົ່ວໄປ"), "STAFF");

    companion object {
        fun fromRole(role: RbacRole): RoleAccessTier = when (role) {
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.DEPT_HEAD -> EXECUTIVE_ADMIN
            RbacRole.HR_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FLEET_OFFICER,
            RbacRole.DOCUMENT_OFFICER,
            RbacRole.AUDITOR -> OFFICER
            RbacRole.EMPLOYEE -> STAFF
        }

        fun fromRaw(raw: String): RoleAccessTier =
            entries.firstOrNull { it.name == raw } ?: STAFF
    }
}

enum class ModuleAccessLevel(val badge: String, val label: BiText) {
    EXECUTIVE_ONLY("EXEC ONLY", BiText("Executive Only", "ສະເພາະຜູ້ບໍລິຫານ")),
    STAFF_READ_ONLY("STAFF READ", BiText("Staff Read-Only", "ພະນັກງານອ່ານເທົ່ານັ້ນ")),
    STAFF_READ_WRITE("STAFF R/W", BiText("Staff Read & Write", "ພະນັກງານອ່ານ/ແກ້ໄຂ"))
}

enum class MatrixCellPermission(val code: String, val shortLabel: String, val label: BiText) {
    DENY("DENY", "DENY", BiText("Deny Access", "ປິດກັ້ນ")),
    READ("READ", "READ", BiText("Read Only", "ອ່ານຢ່າງດຽວ")),
    RW("RW", "R/W", BiText("Read & Write", "ອ່ານ & ແກ້ໄຂ"));

    fun next(): MatrixCellPermission = when (this) {
        DENY -> READ
        READ -> RW
        RW -> DENY
    }

    companion object {
        fun fromCode(raw: String?): MatrixCellPermission? =
            entries.firstOrNull { it.code == raw }
    }
}

data class ModuleAccessDecision(
    val canRead: Boolean,
    val canWrite: Boolean,
    val isExecutiveOnly: Boolean,
    val badge: String,
    val reason: BiText
)

val DEFAULT_EXECUTIVE_ONLY_MODULES: List<String> = listOf(
    EnterpriseModuleKey.M01_EXEC_GOV.name,
    EnterpriseModuleKey.M03_FIN_MGMT.name,
    EnterpriseModuleKey.M06_PAYROLL.name,
    EnterpriseModuleKey.M09_BUDGET_HSE.name,
    EnterpriseModuleKey.M13_ASSETS_ERM.name,
    EnterpriseModuleKey.M14_TASKS_CYBER.name
)

val DEFAULT_STAFF_READABLE_MODULES: List<String> = listOf(
    EnterpriseModuleKey.M02_PPM_ORG.name,
    EnterpriseModuleKey.M04_ATTENDANCE.name,
    EnterpriseModuleKey.M05_LEAVE_HR.name,
    EnterpriseModuleKey.M07_EOFFICE.name,
    EnterpriseModuleKey.M08_WORKFLOW.name,
    EnterpriseModuleKey.M10_PROC_ESG.name,
    EnterpriseModuleKey.M11_FLEET.name,
    EnterpriseModuleKey.M12_MEETINGS_LEGAL.name,
    EnterpriseModuleKey.M15_HR_NOTIF.name,
    EnterpriseModuleKey.M16_SUPPLY_CHAIN.name,
    EnterpriseModuleKey.M17_ASSET_INTEL.name,
    EnterpriseModuleKey.M18_FLEET_AI.name,
    EnterpriseModuleKey.M19_SMART_IOT.name
)

val DEFAULT_STAFF_WRITABLE_MODULES: List<String> = listOf(
    EnterpriseModuleKey.M04_ATTENDANCE.name,
    EnterpriseModuleKey.M05_LEAVE_HR.name,
    EnterpriseModuleKey.M07_EOFFICE.name,
    EnterpriseModuleKey.M11_FLEET.name,
    EnterpriseModuleKey.M12_MEETINGS_LEGAL.name,
    EnterpriseModuleKey.M15_HR_NOTIF.name
)

@Keep
@IgnoreExtraProperties
data class CloudRbacSecurityPolicy(
    val userId: String = "",
    val enforceRoleRestrictions: Boolean = true,
    val strictExecutiveWriteOnly: Boolean = false,
    val requireMfaForSensitiveModules: Boolean = true,
    val allowStaffExportReports: Boolean = false,
    val executiveOnlyModules: List<String> = DEFAULT_EXECUTIVE_ONLY_MODULES,
    val staffReadableModules: List<String> = DEFAULT_STAFF_READABLE_MODULES,
    val staffWritableModules: List<String> = DEFAULT_STAFF_WRITABLE_MODULES,
    val roleModuleMatrix: Map<String, String> = emptyMap(),
    val rulesRevision: Int = 1,
    val policyNotes: String = "LHSE Zero-Trust Executive vs Staff Firestore RBAC Policy",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun accessLevelFor(moduleKey: EnterpriseModuleKey): ModuleAccessLevel {
        val k = moduleKey.name
        return when {
            k in executiveOnlyModules -> ModuleAccessLevel.EXECUTIVE_ONLY
            k in staffWritableModules -> ModuleAccessLevel.STAFF_READ_WRITE
            k in staffReadableModules -> ModuleAccessLevel.STAFF_READ_ONLY
            else -> ModuleAccessLevel.EXECUTIVE_ONLY
        }
    }

    fun explicitMatrixCell(role: RbacRole, moduleKey: EnterpriseModuleKey): MatrixCellPermission? =
        MatrixCellPermission.fromCode(roleModuleMatrix[RbacAccessEvaluator.matrixCellKey(role, moduleKey)])
}

@Keep
@IgnoreExtraProperties
data class CloudUserPermission(
    val id: String = "",
    val userId: String = "",
    val memberEmail: String = "",
    val memberName: String = "",
    val roleId: String = RbacRole.EMPLOYEE.name,
    val roleTier: String = RoleAccessTier.STAFF.name,
    val departmentCode: String = "OPS-IT",
    val allowedModules: List<String> = DEFAULT_STAFF_READABLE_MODULES,
    val canApprove: Boolean = false,
    val canExportReports: Boolean = false,
    val activeStatus: String = "ACTIVE",
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedRole: RbacRole
        get() = RbacRole.entries.firstOrNull { it.name == roleId } ?: RbacRole.EMPLOYEE

    val resolvedTier: RoleAccessTier
        get() = RoleAccessTier.fromRaw(roleTier)
}

/**
 * Mirrors the exact server-side Firestore security rules predicates (`canReadModuleByRole`,
 * `canWriteModuleByRole`, `canManageSecurityPolicies`) for 1:1 UI & Cloud parity.
 */
object RbacAccessEvaluator {

    private val VALID_MODULE_KEYS: Set<String> = EnterpriseModuleKey.entries.map { it.name }.toSet()
    private val VALID_ROLE_IDS: Set<String> = RbacRole.entries.map { it.name }.toSet()
    private val VALID_MATRIX_VALUES: Set<String> = MatrixCellPermission.entries.map { it.code }.toSet()

    fun matrixCellKey(role: RbacRole, moduleKey: EnterpriseModuleKey): String =
        "${role.name}__${moduleKey.name}"

    fun sanitizeRoleModuleMatrix(raw: Map<String, String>): Map<String, String> =
        raw.entries
            .asSequence()
            .filter { (key, value) ->
                val parts = key.split("__")
                parts.size == 2 &&
                    parts[0] in VALID_ROLE_IDS &&
                    parts[0] != RbacRole.SUPER_ADMIN.name &&
                    parts[1] in VALID_MODULE_KEYS &&
                    value in VALID_MATRIX_VALUES
            }
            .take(209)
            .associate { it.key to it.value }

    fun isExecutiveOrAdmin(role: RbacRole): Boolean =
        RoleAccessTier.fromRole(role) == RoleAccessTier.EXECUTIVE_ADMIN

    fun isOfficerSpecialtyModule(role: RbacRole, moduleKey: EnterpriseModuleKey): Boolean = when (role) {
        RbacRole.FINANCE_OFFICER -> moduleKey in setOf(
            EnterpriseModuleKey.M03_FIN_MGMT,
            EnterpriseModuleKey.M09_BUDGET_HSE
        )
        RbacRole.HR_OFFICER -> moduleKey in setOf(
            EnterpriseModuleKey.M04_ATTENDANCE,
            EnterpriseModuleKey.M05_LEAVE_HR,
            EnterpriseModuleKey.M06_PAYROLL,
            EnterpriseModuleKey.M15_HR_NOTIF
        )
        RbacRole.PROCUREMENT_OFFICER -> moduleKey in setOf(
            EnterpriseModuleKey.M10_PROC_ESG,
            EnterpriseModuleKey.M16_SUPPLY_CHAIN
        )
        RbacRole.FLEET_OFFICER -> moduleKey in setOf(
            EnterpriseModuleKey.M11_FLEET,
            EnterpriseModuleKey.M18_FLEET_AI
        )
        RbacRole.DOCUMENT_OFFICER -> moduleKey in setOf(
            EnterpriseModuleKey.M07_EOFFICE,
            EnterpriseModuleKey.M08_WORKFLOW,
            EnterpriseModuleKey.M12_MEETINGS_LEGAL
        )
        else -> false
    }

    /**
     * Baseline tier-derived permission before any explicit `roleModuleMatrix` cell override.
     */
    fun baselineCellPermission(
        role: RbacRole,
        moduleKey: EnterpriseModuleKey,
        policy: CloudRbacSecurityPolicy
    ): MatrixCellPermission {
        if (!policy.enforceRoleRestrictions || role == RbacRole.SUPER_ADMIN) {
            return MatrixCellPermission.RW
        }
        if (isExecutiveOrAdmin(role)) return MatrixCellPermission.RW
        if (role == RbacRole.AUDITOR) return MatrixCellPermission.READ
        if (isOfficerSpecialtyModule(role, moduleKey)) {
            return if (policy.strictExecutiveWriteOnly) MatrixCellPermission.READ else MatrixCellPermission.RW
        }
        val key = moduleKey.name
        val canRead = (key !in policy.executiveOnlyModules) && (key in policy.staffReadableModules)
        val canWrite = canRead && !policy.strictExecutiveWriteOnly && (key in policy.staffWritableModules)
        return when {
            !canRead -> MatrixCellPermission.DENY
            canWrite -> MatrixCellPermission.RW
            else -> MatrixCellPermission.READ
        }
    }

    /**
     * Effective Role x Module permission considering both explicit `roleModuleMatrix` cells
     * and global `strictExecutiveWriteOnly` / `enforceRoleRestrictions` guards.
     */
    fun effectiveCellPermission(
        role: RbacRole,
        moduleKey: EnterpriseModuleKey,
        policy: CloudRbacSecurityPolicy,
        overrideMap: Map<String, String> = policy.roleModuleMatrix
    ): MatrixCellPermission {
        if (!policy.enforceRoleRestrictions || role == RbacRole.SUPER_ADMIN) {
            return MatrixCellPermission.RW
        }
        val explicit = MatrixCellPermission.fromCode(overrideMap[matrixCellKey(role, moduleKey)])
        if (explicit != null) {
            return if (
                explicit == MatrixCellPermission.RW &&
                !isExecutiveOrAdmin(role) &&
                policy.strictExecutiveWriteOnly
            ) {
                MatrixCellPermission.READ
            } else {
                explicit
            }
        }
        return baselineCellPermission(role, moduleKey, policy)
    }

    fun evaluate(
        role: RbacRole,
        moduleKey: EnterpriseModuleKey,
        policy: CloudRbacSecurityPolicy
    ): ModuleAccessDecision {
        val key = moduleKey.name
        val execOnly = key in policy.executiveOnlyModules
        if (!policy.enforceRoleRestrictions) {
            return ModuleAccessDecision(
                canRead = true,
                canWrite = true,
                isExecutiveOnly = execOnly,
                badge = "OPEN",
                reason = BiText(
                    "Role enforcement is in advisory mode — full module access granted.",
                    "ໂໝດແຈ້ງເຕືອນ — ອະນຸຍາດການເຂົ້າເຖິງໂມດູນທັງໝົດ"
                )
            )
        }
        if (role == RbacRole.SUPER_ADMIN) {
            return ModuleAccessDecision(
                canRead = true,
                canWrite = true,
                isExecutiveOnly = execOnly,
                badge = "SUPER R/W",
                reason = BiText(
                    "Super Admin retains permanent anti-lockout Read & Write clearance in Firestore Rules.",
                    "Super Admin ມີສິດອ່ານ ແລະ ແກ້ໄຂຖາວອນ (ປ້ອງກັນການລັອກລະບົບ) ໃນ Firestore Rules"
                )
            )
        }

        // Direct Role x Module Matrix Cell Evaluation (matches `hasMatrixCell` in firestore.rules)
        val explicitCell = policy.explicitMatrixCell(role, moduleKey)
        if (explicitCell != null) {
            val effective = effectiveCellPermission(role, moduleKey, policy)
            return when (effective) {
                MatrixCellPermission.DENY -> ModuleAccessDecision(
                    canRead = false,
                    canWrite = false,
                    isExecutiveOnly = true,
                    badge = "MATRIX DENY",
                    reason = BiText(
                        "Explicit RBAC Matrix rule denies ${role.name} access to ${moduleKey.titleEn}.",
                        "ກົດ RBAC Matrix ປິດກັ້ນບົດບາດ ${role.name} ບໍ່ໃຫ້ເຂົ້າເຖິງ ${moduleKey.titleLo}"
                    )
                )
                MatrixCellPermission.READ -> ModuleAccessDecision(
                    canRead = true,
                    canWrite = false,
                    isExecutiveOnly = execOnly,
                    badge = "MATRIX READ",
                    reason = BiText(
                        if (explicitCell == MatrixCellPermission.RW && policy.strictExecutiveWriteOnly)
                            "Matrix grants R/W, clamped to Read-Only by global Strict Executive Writes."
                        else
                            "Explicit RBAC Matrix rule grants ${role.name} Read-Only access to ${moduleKey.titleEn}.",
                        if (explicitCell == MatrixCellPermission.RW && policy.strictExecutiveWriteOnly)
                            "Matrix ອະນຸຍາດ R/W ແຕ່ຖືກຈຳກັດເປັນອ່ານຢ່າງດຽວໂດຍໂໝດ Strict Executive Writes"
                        else
                            "ກົດ RBAC Matrix ອະນຸຍາດ ${role.name} ອ່ານຢ່າງດຽວສຳລັບ ${moduleKey.titleLo}"
                    )
                )
                MatrixCellPermission.RW -> ModuleAccessDecision(
                    canRead = true,
                    canWrite = true,
                    isExecutiveOnly = execOnly,
                    badge = "MATRIX R/W",
                    reason = BiText(
                        "Explicit RBAC Matrix rule grants ${role.name} Read & Write access to ${moduleKey.titleEn}.",
                        "ກົດ RBAC Matrix ອະນຸຍາດ ${role.name} ອ່ານ ແລະ ແກ້ໄຂ ${moduleKey.titleLo}"
                    )
                )
            }
        }

        if (isExecutiveOrAdmin(role)) {
            return ModuleAccessDecision(
                canRead = true,
                canWrite = true,
                isExecutiveOnly = execOnly,
                badge = "EXEC R/W",
                reason = BiText(
                    "Executive/Admin role (${role.name}) has full Read & Write clearance in Firestore Rules.",
                    "ບົດບາດຜູ້ບໍລິຫານ (${role.name}) ມີສິດອ່ານ ແລະ ແກ້ໄຂຄົບຖ້ວນໃນ Firestore Rules"
                )
            )
        }
        if (role == RbacRole.AUDITOR) {
            return ModuleAccessDecision(
                canRead = true,
                canWrite = false,
                isExecutiveOnly = execOnly,
                badge = "AUDIT READ",
                reason = BiText(
                    "Internal Auditor role has read-only inspection access; mutations are denied by Firestore Rules.",
                    "ບົດບາດຜູ້ກວດສອບພາຍໃນສາມາດອ່ານໄດ້ຢ່າງດຽວ ບໍ່ອະນຸຍາດໃຫ້ແກ້ໄຂຂໍ້ມູນ"
                )
            )
        }
        if (isOfficerSpecialtyModule(role, moduleKey)) {
            val writable = !policy.strictExecutiveWriteOnly
            return ModuleAccessDecision(
                canRead = true,
                canWrite = writable,
                isExecutiveOnly = execOnly,
                badge = if (writable) "DEPT R/W" else "DEPT READ",
                reason = BiText(
                    if (writable) "Department Officer specialty clearance granted for ${moduleKey.titleEn}."
                    else "Strict Executive-Only Writes enabled: Officer access is read-only.",
                    if (writable) "ອະນຸຍາດສິດພະນັກງານວິຊາການສະເພາະພະແນກສຳລັບ ${moduleKey.titleLo}"
                    else "ເປີດໂໝດສະເພາະຜູ້ບໍລິຫານແກ້ໄຂ: ພະນັກງານວິຊາການອ່ານໄດ້ຢ່າງດຽວ"
                )
            )
        }

        val canRead = !execOnly && (key in policy.staffReadableModules)
        val canWrite = canRead && !policy.strictExecutiveWriteOnly && (key in policy.staffWritableModules)
        return when {
            !canRead -> ModuleAccessDecision(
                canRead = false,
                canWrite = false,
                isExecutiveOnly = true,
                badge = "RESTRICTED",
                reason = BiText(
                    "Restricted by Firestore Security Rules: ${moduleKey.titleEn} requires Executive/Admin clearance.",
                    "ຖືກຈຳກັດໂດຍ Firestore Security Rules: ${moduleKey.titleLo} ຕ້ອງໃຊ້ສິດຜູ້ບໍລິຫານ"
                )
            )
            !canWrite -> ModuleAccessDecision(
                canRead = true,
                canWrite = false,
                isExecutiveOnly = false,
                badge = "READ ONLY",
                reason = BiText(
                    "Staff role (${role.name}) has read-only access; cloud writes require Executive approval.",
                    "ບົດບາດພະນັກງານ (${role.name}) ອ່ານໄດ້ຢ່າງດຽວ ບໍ່ສາມາດບັນທຶກແກ້ໄຂຂຶ້ນ Cloud"
                )
            )
            else -> ModuleAccessDecision(
                canRead = true,
                canWrite = true,
                isExecutiveOnly = false,
                badge = "STAFF R/W",
                reason = BiText(
                    "Staff role (${role.name}) is authorized to view and update this module.",
                    "ບົດບາດພະນັກງານ (${role.name}) ໄດ້ຮັບອະນຸຍາດໃຫ້ເບິ່ງ ແລະ ອັບເດດໂມດູນນີ້"
                )
            )
        }
    }

    fun moduleKeyForRoute(route: WireframeRoute): EnterpriseModuleKey? = when (route) {
        WireframeRoute.EXECUTIVE_GOVERNANCE -> EnterpriseModuleKey.M01_EXEC_GOV
        WireframeRoute.PROJECT_PORTFOLIO,
        WireframeRoute.ORGANIZATION -> EnterpriseModuleKey.M02_PPM_ORG
        WireframeRoute.FINANCIAL_MANAGEMENT -> EnterpriseModuleKey.M03_FIN_MGMT
        WireframeRoute.ATTENDANCE -> EnterpriseModuleKey.M04_ATTENDANCE
        WireframeRoute.LEAVE_HR -> EnterpriseModuleKey.M05_LEAVE_HR
        WireframeRoute.PAYROLL -> EnterpriseModuleKey.M06_PAYROLL
        WireframeRoute.EOFFICE_REGISTRY,
        WireframeRoute.DOCUMENT_SIGNATURE -> EnterpriseModuleKey.M07_EOFFICE
        WireframeRoute.WORKFLOW_DESIGNER,
        WireframeRoute.APPROVAL_INBOX -> EnterpriseModuleKey.M08_WORKFLOW
        WireframeRoute.BUDGET,
        WireframeRoute.HSE_MANAGEMENT -> EnterpriseModuleKey.M09_BUDGET_HSE
        WireframeRoute.PROCUREMENT,
        WireframeRoute.ESG_SUSTAINABILITY -> EnterpriseModuleKey.M10_PROC_ESG
        WireframeRoute.FLEET -> EnterpriseModuleKey.M11_FLEET
        WireframeRoute.MEETING_ROOMS,
        WireframeRoute.LEGAL_COMPLIANCE -> EnterpriseModuleKey.M12_MEETINGS_LEGAL
        WireframeRoute.ASSETS,
        WireframeRoute.ENTERPRISE_RISK -> EnterpriseModuleKey.M13_ASSETS_ERM
        WireframeRoute.TASKS_PROJECTS,
        WireframeRoute.IT_CYBER_OPS -> EnterpriseModuleKey.M14_TASKS_CYBER
        WireframeRoute.EMPLOYEE_LIST,
        WireframeRoute.EMPLOYEE_PROFILE,
        WireframeRoute.HR_PAYROLL_HUB -> EnterpriseModuleKey.M15_HR_NOTIF
        WireframeRoute.SUPPLY_CHAIN_LOGISTICS,
        WireframeRoute.REPORTS -> EnterpriseModuleKey.M16_SUPPLY_CHAIN
        WireframeRoute.ASSET_INTELLIGENCE,
        WireframeRoute.AI_ASSISTANT -> EnterpriseModuleKey.M17_ASSET_INTEL
        WireframeRoute.FLEET_AI_DISPATCH -> EnterpriseModuleKey.M18_FLEET_AI
        WireframeRoute.SMART_BUILDING_IOT,
        WireframeRoute.SYSTEM_ADMIN -> EnterpriseModuleKey.M19_SMART_IOT
        // Core shell / security / dashboard routes remain reachable so users can always switch role or view security policy
        WireframeRoute.LOGIN,
        WireframeRoute.MFA,
        WireframeRoute.MASTER_DASHBOARD,
        WireframeRoute.EA_AI_ARCHITECT,
        WireframeRoute.PHASE0_BLUEPRINT,
        WireframeRoute.SECURITY_RBAC,
        WireframeRoute.CLOUD_AUDIT_LOGS -> null
    }

    fun defaultAllowedModulesForRole(
        role: RbacRole,
        policy: CloudRbacSecurityPolicy
    ): List<String> = EnterpriseModuleKey.entries
        .filter { evaluate(role, it, policy).canRead }
        .map { it.name }

    fun sanitizeModuleList(raw: List<String>): List<String> =
        raw.filter { it in VALID_MODULE_KEYS }.distinct().take(19)

    fun generateCellFirestoreRuleSnippet(
        role: RbacRole,
        moduleKey: EnterpriseModuleKey,
        cell: MatrixCellPermission,
        isExplicitOverride: Boolean,
        policy: CloudRbacSecurityPolicy
    ): String {
        val mapKey = matrixCellKey(role, moduleKey)
        val canRead = cell != MatrixCellPermission.DENY || !policy.enforceRoleRestrictions || role == RbacRole.SUPER_ADMIN
        val canWrite = (cell == MatrixCellPermission.RW && (isExecutiveOrAdmin(role) || !policy.strictExecutiveWriteOnly)) ||
            !policy.enforceRoleRestrictions || role == RbacRole.SUPER_ADMIN
        val modeTag = when {
            role == RbacRole.SUPER_ADMIN -> "SUPER_ADMIN anti-lockout guard"
            isExplicitOverride -> "Explicit matrix cell: roleModuleMatrix['$mapKey'] == '${cell.code}'"
            else -> "Tier baseline rule (no cell override)"
        }
        return """
// Target: /users/{uid}/modules/${moduleKey.name}
// Role:   ${role.name} (${RoleAccessTier.fromRole(role).shortBadge})
// Source: $modeTag
allow get:    ${if (canRead) "ALLOW" else "DENY"} // canReadModuleByRole(uid, '${moduleKey.name}')
allow create: ${if (canWrite) "ALLOW" else "DENY"} // canWriteModuleByRole(uid, '${moduleKey.name}')
allow update: ${if (canWrite) "ALLOW" else "DENY"} // canWriteModuleByRole(uid, '${moduleKey.name}')
        """.trimIndent()
    }

    fun generateLiveRulesPreview(
        policy: CloudRbacSecurityPolicy,
        overrideMatrix: Map<String, String> = policy.roleModuleMatrix
    ): String {
        val execList = policy.executiveOnlyModules.joinToString(", ") { "'$it'" }
        val staffRead = policy.staffReadableModules.joinToString(", ") { "'$it'" }
        val staffWrite = policy.staffWritableModules.joinToString(", ") { "'$it'" }
        val matrixPreview = if (overrideMatrix.isEmpty()) {
            "  // (No explicit cell overrides — using tier baseline)"
        } else {
            overrideMatrix.entries.sortedBy { it.key }.take(18).joinToString("\n") { (k, v) ->
                "  //   '$k': '$v'"
            } + if (overrideMatrix.size > 18) "\n  //   ... (+${overrideMatrix.size - 18} more cell rules)" else ""
        }
        return """
// LHSE Firestore Security Rules — Revision v${policy.rulesRevision}
// Enforcement: ${if (policy.enforceRoleRestrictions) "ACTIVE (SERVER-ENFORCED)" else "ADVISORY"}
// Strict Exec-Only Writes: ${policy.strictExecutiveWriteOnly}
// Explicit Role x Module Matrix Overrides (${overrideMatrix.size} cells):
$matrixPreview

function hasMatrixCell(userId, roleId, moduleKey) {
  return ('roleModuleMatrix' in rbacPolicyData(userId)) &&
         ((roleId + '__' + moduleKey) in rbacPolicyData(userId).roleModuleMatrix);
}

function canReadModuleByRole(userId, moduleKey) {
  return !rbacPolicyData(userId).enforceRoleRestrictions ||
         userRoleId(userId) == 'SUPER_ADMIN' ||
         (hasMatrixCell(userId, userRoleId(userId), moduleKey)
           ? rbacPolicyData(userId).roleModuleMatrix[userRoleId(userId) + '__' + moduleKey] in ['READ', 'RW']
           : (isExecutiveRoleName(userRoleId(userId)) ||
              userRoleId(userId) == 'AUDITOR' ||
              isOfficerSpecialtyModule(userRoleId(userId), moduleKey) ||
              (!(moduleKey in [$execList]) && (moduleKey in [$staffRead]))));
}

function canWriteModuleByRole(userId, moduleKey) {
  return !rbacPolicyData(userId).enforceRoleRestrictions ||
         userRoleId(userId) == 'SUPER_ADMIN' ||
         (hasMatrixCell(userId, userRoleId(userId), moduleKey)
           ? (rbacPolicyData(userId).roleModuleMatrix[userRoleId(userId) + '__' + moduleKey] == 'RW' &&
              (isExecutiveRoleName(userRoleId(userId)) || !rbacPolicyData(userId).strictExecutiveWriteOnly))
           : (isExecutiveRoleName(userRoleId(userId)) ||
              (userRoleId(userId) != 'AUDITOR' &&
               !rbacPolicyData(userId).strictExecutiveWriteOnly &&
               (isOfficerSpecialtyModule(userRoleId(userId), moduleKey) ||
                (!(moduleKey in [$execList]) && (moduleKey in [$staffWrite]))))));
}

match /users/{userId}/modules/{moduleKey} {
  allow get: if isOwner(userId) && canReadModuleByRole(userId, moduleKey);
  allow create, update: if isOwner(userId) && canWriteModuleByRole(userId, moduleKey);
}
match /users/{userId}/securityConfig/rbac_policy {
  allow update: if isOwner(userId) && canManageSecurityPolicies(userId)
                && isValidRoleModuleMatrix(request.resource.data.roleModuleMatrix);
}
        """.trimIndent()
    }
}

/**
 * Cloud Firestore repository for `/users/{uid}/securityConfig/rbac_policy` and
 * `/users/{uid}/userPermissions/{memberId}` with 1:1 schema & security rules parity.
 */
class CloudRbacSecurityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Not signed in")

    private fun policyRef(uid: String) =
        db.collection("users").document(uid).collection("securityConfig").document("rbac_policy")

    private fun permissionsCol(uid: String) =
        db.collection("users").document(uid).collection("userPermissions")

    private fun sanitize(value: String, maxLen: Int, fallback: String): String {
        val cleaned = value.trim().take(maxLen)
        return if (cleaned.isNotEmpty()) cleaned else fallback
    }

    private fun sanitizeDept(value: String): String {
        val cleaned = value.trim().take(24)
        return if (cleaned.length >= 2) cleaned else "EXEC"
    }

    private fun sanitizeMemberId(raw: String): String {
        val cleaned = raw.lowercase(Locale.US).replace(Regex("[^a-z0-9_\\-]"), "_").take(80)
        return if (cleaned.isNotEmpty()) "usr_$cleaned" else "usr_${System.currentTimeMillis()}"
    }

    fun observeSecurityPolicy(userId: String): Flow<CloudRbacSecurityPolicy?> =
        policyRef(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        CloudRbacSecurityPolicy::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.GET, "users/$userId/securityConfig/rbac_policy")
                }
                throw (fsEx ?: cause)
            }

    fun observeUserPermissions(userId: String): Flow<List<CloudUserPermission>> =
        permissionsCol(userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudUserPermission::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(id = doc.id)
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/userPermissions")
                }
                throw (fsEx ?: cause)
            }

    suspend fun ensureDefaultPolicyAndDirectorySeeded(
        ownerName: String,
        ownerEmail: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = policyRef(uid)
            val existingPolicy = ref.get().await()
            val basePolicy = CloudRbacSecurityPolicy(userId = uid)
            if (!existingPolicy.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "enforceRoleRestrictions" to basePolicy.enforceRoleRestrictions,
                    "strictExecutiveWriteOnly" to basePolicy.strictExecutiveWriteOnly,
                    "requireMfaForSensitiveModules" to basePolicy.requireMfaForSensitiveModules,
                    "allowStaffExportReports" to basePolicy.allowStaffExportReports,
                    "executiveOnlyModules" to basePolicy.executiveOnlyModules,
                    "staffReadableModules" to basePolicy.staffReadableModules,
                    "staffWritableModules" to basePolicy.staffWritableModules,
                    "roleModuleMatrix" to emptyMap<String, String>(),
                    "rulesRevision" to 1,
                    "policyNotes" to basePolicy.policyNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(createMap).await()
            }

            val existingUsers = permissionsCol(uid).limit(1).get().await()
            if (existingUsers.isEmpty) {
                val safeOwner = sanitize(ownerName, 120, "LHSE Executive")
                val safeEmail = sanitize(ownerEmail, 200, "executive@lhse.gov.la")
                val defaultDirectory = listOf(
                    CloudUserPermission(
                        id = "usr_exec_owner",
                        userId = uid,
                        memberEmail = safeEmail,
                        memberName = safeOwner,
                        roleId = RbacRole.EXECUTIVE.name,
                        roleTier = RoleAccessTier.EXECUTIVE_ADMIN.name,
                        departmentCode = "EXEC",
                        allowedModules = EnterpriseModuleKey.entries.map { it.name },
                        canApprove = true,
                        canExportReports = true,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    ),
                    CloudUserPermission(
                        id = "usr_sys_admin",
                        userId = uid,
                        memberEmail = "souksavanh.admin@lhse.gov.la",
                        memberName = "Souksavanh Phommachanh",
                        roleId = RbacRole.SUPER_ADMIN.name,
                        roleTier = RoleAccessTier.EXECUTIVE_ADMIN.name,
                        departmentCode = "OPS-IT",
                        allowedModules = EnterpriseModuleKey.entries.map { it.name },
                        canApprove = true,
                        canExportReports = true,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    ),
                    CloudUserPermission(
                        id = "usr_fin_officer",
                        userId = uid,
                        memberEmail = "vanhxay.fin@lhse.gov.la",
                        memberName = "Vanhxay Luangpraseuth",
                        roleId = RbacRole.FINANCE_OFFICER.name,
                        roleTier = RoleAccessTier.OFFICER.name,
                        departmentCode = "FIN-BDG",
                        allowedModules = RbacAccessEvaluator.defaultAllowedModulesForRole(RbacRole.FINANCE_OFFICER, basePolicy),
                        canApprove = true,
                        canExportReports = true,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    ),
                    CloudUserPermission(
                        id = "usr_hr_officer",
                        userId = uid,
                        memberEmail = "chanthala.hr@lhse.gov.la",
                        memberName = "Chanthala Sisouvong",
                        roleId = RbacRole.HR_OFFICER.name,
                        roleTier = RoleAccessTier.OFFICER.name,
                        departmentCode = "HR-ADM",
                        allowedModules = RbacAccessEvaluator.defaultAllowedModulesForRole(RbacRole.HR_OFFICER, basePolicy),
                        canApprove = false,
                        canExportReports = true,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    ),
                    CloudUserPermission(
                        id = "usr_staff_emp",
                        userId = uid,
                        memberEmail = "anousone.staff@lhse.gov.la",
                        memberName = "Anousone Phengsavat",
                        roleId = RbacRole.EMPLOYEE.name,
                        roleTier = RoleAccessTier.STAFF.name,
                        departmentCode = "OPS-IT",
                        allowedModules = RbacAccessEvaluator.defaultAllowedModulesForRole(RbacRole.EMPLOYEE, basePolicy),
                        canApprove = false,
                        canExportReports = false,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    ),
                    CloudUserPermission(
                        id = "usr_auditor",
                        userId = uid,
                        memberEmail = "thongkham.audit@lhse.gov.la",
                        memberName = "Thongkham Douangmala",
                        roleId = RbacRole.AUDITOR.name,
                        roleTier = RoleAccessTier.OFFICER.name,
                        departmentCode = "AUDIT",
                        allowedModules = EnterpriseModuleKey.entries.map { it.name },
                        canApprove = false,
                        canExportReports = true,
                        activeStatus = "ACTIVE",
                        assignedBy = safeOwner
                    )
                )
                val batch = db.batch()
                defaultDirectory.forEach { member ->
                    val docRef = permissionsCol(uid).document(member.id)
                    batch.set(
                        docRef,
                        mapOf(
                            "userId" to uid,
                            "memberEmail" to member.memberEmail,
                            "memberName" to member.memberName,
                            "roleId" to member.roleId,
                            "roleTier" to member.roleTier,
                            "departmentCode" to member.departmentCode,
                            "allowedModules" to RbacAccessEvaluator.sanitizeModuleList(member.allowedModules),
                            "canApprove" to member.canApprove,
                            "canExportReports" to member.canExportReports,
                            "activeStatus" to member.activeStatus,
                            "assignedBy" to member.assignedBy,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/securityConfig")
            Result.failure(e)
        }
    }

    suspend fun saveSecurityPolicy(policy: CloudRbacSecurityPolicy): Result<Int> {
        return try {
            val uid = requireUserId()
            val ref = policyRef(uid)
            val snap = ref.get().await()
            val existingRev = (snap.get("rulesRevision") as? Number)?.toInt() ?: 0
            val nextRevision = maxOf(existingRev + 1, policy.rulesRevision)

            val safeExec = RbacAccessEvaluator.sanitizeModuleList(policy.executiveOnlyModules)
            val safeStaffRead = RbacAccessEvaluator.sanitizeModuleList(policy.staffReadableModules)
            val safeStaffWrite = RbacAccessEvaluator.sanitizeModuleList(policy.staffWritableModules)
                .filter { it in safeStaffRead && it !in safeExec }
            val safeMatrix = RbacAccessEvaluator.sanitizeRoleModuleMatrix(policy.roleModuleMatrix)
            val safeNotes = policy.policyNotes.trim().take(300)

            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "enforceRoleRestrictions" to policy.enforceRoleRestrictions,
                        "strictExecutiveWriteOnly" to policy.strictExecutiveWriteOnly,
                        "requireMfaForSensitiveModules" to policy.requireMfaForSensitiveModules,
                        "allowStaffExportReports" to policy.allowStaffExportReports,
                        "executiveOnlyModules" to safeExec,
                        "staffReadableModules" to safeStaffRead,
                        "staffWritableModules" to safeStaffWrite,
                        "roleModuleMatrix" to safeMatrix,
                        "rulesRevision" to nextRevision,
                        "policyNotes" to safeNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "enforceRoleRestrictions" to policy.enforceRoleRestrictions,
                        "strictExecutiveWriteOnly" to policy.strictExecutiveWriteOnly,
                        "requireMfaForSensitiveModules" to policy.requireMfaForSensitiveModules,
                        "allowStaffExportReports" to policy.allowStaffExportReports,
                        "executiveOnlyModules" to safeExec,
                        "staffReadableModules" to safeStaffRead,
                        "staffWritableModules" to safeStaffWrite,
                        "roleModuleMatrix" to safeMatrix,
                        "rulesRevision" to nextRevision,
                        "policyNotes" to safeNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(nextRevision)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/securityConfig/rbac_policy")
            Result.failure(e)
        }
    }

    suspend fun upsertUserPermission(
        record: CloudUserPermission,
        isNew: Boolean,
        assignedBy: String
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val safeEmail = sanitize(record.memberEmail, 200, "member@lhse.gov.la")
            val safeName = sanitize(record.memberName, 120, "LHSE User")
            val safeRole = RbacRole.entries.firstOrNull { it.name == record.roleId } ?: RbacRole.EMPLOYEE
            val safeTier = RoleAccessTier.fromRole(safeRole).name
            val safeDept = sanitizeDept(record.departmentCode)
            val safeModules = RbacAccessEvaluator.sanitizeModuleList(record.allowedModules)
            val safeStatus = if (record.activeStatus in setOf("ACTIVE", "RESTRICTED", "SUSPENDED")) {
                record.activeStatus
            } else {
                "ACTIVE"
            }
            val safeAssignedBy = sanitize(assignedBy, 120, "LHSE Executive")

            val docId = if (isNew || record.id.isBlank()) {
                sanitizeMemberId("${safeEmail.substringBefore("@")}_${System.currentTimeMillis() % 10000}")
            } else {
                record.id
            }
            val docRef = permissionsCol(uid).document(docId)

            if (isNew || !docRef.get().await().exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "memberEmail" to safeEmail,
                        "memberName" to safeName,
                        "roleId" to safeRole.name,
                        "roleTier" to safeTier,
                        "departmentCode" to safeDept,
                        "allowedModules" to safeModules,
                        "canApprove" to record.canApprove,
                        "canExportReports" to record.canExportReports,
                        "activeStatus" to safeStatus,
                        "assignedBy" to safeAssignedBy,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "memberName" to safeName,
                        "roleId" to safeRole.name,
                        "roleTier" to safeTier,
                        "departmentCode" to safeDept,
                        "allowedModules" to safeModules,
                        "canApprove" to record.canApprove,
                        "canExportReports" to record.canExportReports,
                        "activeStatus" to safeStatus,
                        "assignedBy" to safeAssignedBy,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/userPermissions")
            Result.failure(e)
        }
    }

    suspend fun updateUserStatus(
        memberId: String,
        activeStatus: String,
        assignedBy: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val safeStatus = if (activeStatus in setOf("ACTIVE", "RESTRICTED", "SUSPENDED")) {
                activeStatus
            } else {
                "ACTIVE"
            }
            permissionsCol(uid).document(memberId).update(
                mapOf(
                    "activeStatus" to safeStatus,
                    "assignedBy" to sanitize(assignedBy, 120, "LHSE Executive"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/userPermissions/$memberId")
            Result.failure(e)
        }
    }

    suspend fun deleteUserPermission(memberId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            permissionsCol(uid).document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/userPermissions/$memberId")
            Result.failure(e)
        }
    }
}
