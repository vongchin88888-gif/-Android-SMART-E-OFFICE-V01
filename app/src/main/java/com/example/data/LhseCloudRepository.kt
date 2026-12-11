package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BlueprintDeliverable
import com.example.model.DemoApprovalItem
import com.example.model.RbacRole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val VALID_ROLE_IDS = setOf(
    "SUPER_ADMIN", "SYSTEM_ADMIN", "EXECUTIVE", "DEPT_HEAD",
    "HR_OFFICER", "FINANCE_OFFICER", "PROCUREMENT_OFFICER",
    "FLEET_OFFICER", "DOCUMENT_OFFICER", "EMPLOYEE", "AUDITOR"
)
private val VALID_LANGUAGE_CODES = setOf("EN", "LO")
private val VALID_APPROVAL_STATUSES = setOf("Pending", "Approved", "Rejected", "Returned")
private val VALID_TASK_PRIORITIES = setOf("Low", "Medium", "High", "Critical")
private val VALID_TASK_STATUSES = setOf("Open", "In Progress", "Completed")
private val VALID_BLUEPRINT_STATUSES = setOf("Draft", "In Review", "Approved", "Exported")
private val VALID_DELIVERABLE_CODES = setOf(
    "A", "B", "C", "D", "E", "F", "G", "H", "I",
    "J", "K", "L", "M", "N", "O", "P", "Q", "R"
)
private val VALID_MODULE_KEYS = EnterpriseModuleKey.entries.map { it.name }.toSet()
private val DOC_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

@Keep
@IgnoreExtraProperties
data class UserWorkspaceProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val roleId: String = RbacRole.EXECUTIVE.name,
    val departmentCode: String = "EXEC",
    val languageCode: String = AppLanguage.EN.name,
    val darkMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAuditLogEntry(
    val id: String = "",
    val userId: String = "",
    val actor: String = "",
    val role: String = "",
    val action: String = "",
    val target: String = "",
    val scopeCheck: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudApprovalRecord(
    val id: String = "",
    val userId: String = "",
    val refCode: String = "",
    val moduleName: String = "",
    val title: String = "",
    val requester: String = "",
    val departmentCode: String = "",
    val amountMlak: Double = 0.0,
    val status: String = "Pending",
    val decisionComment: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudEnterpriseTask(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val departmentCode: String = "",
    val assigneeName: String = "",
    val dueDate: String = "",
    val priority: String = "Medium",
    val status: String = "Open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudModuleState(
    val userId: String = "",
    val moduleKey: String = "",
    val moduleNumber: Int = 1,
    val moduleTitle: String = "",
    val recordCount: Int = 0,
    val lastAction: String = "",
    val revision: Int = 1,
    val payloadJson: String = "{}",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Real-time Firestore snapshot wrapper exposing document-level & collection-level
 * SnapshotMetadata (pending writes and local cache state) for all 19 LHSE modules.
 */
data class ModuleSyncSnapshot(
    val modules: List<CloudModuleState> = emptyList(),
    val pendingWriteKeys: Set<EnterpriseModuleKey> = emptySet(),
    val fromCacheKeys: Set<EnterpriseModuleKey> = emptySet(),
    val isCollectionFromCache: Boolean = false,
    val hasCollectionPendingWrites: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class CloudBlueprintDeliverable(
    val userId: String = "",
    val deliverableCode: String = "",
    val titleEn: String = "",
    val titleLo: String = "",
    val category: String = "",
    val version: String = "v1.0-Phase0",
    val reviewStatus: String = "Draft",
    val bookmarked: Boolean = false,
    val signOffNotes: String = "",
    val exportCount: Int = 0,
    val lastExportSha256: String? = null,
    val sectionCount: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Cloud Firestore repository for LHSE Smart Office.
 * Targets the provisioned named database (`R.string.firestore_database_id`) and enforces strict
 * 1:1 field and validation parity with `/firestore.rules`.
 */
class LhseCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Not signed in")

    private fun sanitize(input: String, maxLen: Int, fallback: String): String {
        val trimmed = input.trim().take(maxLen)
        return if (trimmed.isNotEmpty()) trimmed else fallback
    }

    private fun sanitizeDept(input: String): String {
        val trimmed = input.trim().take(24)
        return if (trimmed.length >= 2) trimmed else "EXEC"
    }

    private fun sanitizeDocId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return if (cleaned.isNotEmpty() && DOC_ID_REGEX.matches(cleaned)) {
            cleaned
        } else {
            "${fallbackPrefix}_${System.currentTimeMillis()}"
        }
    }

    // -------------------------------------------------------------------------
    // REAL-TIME SNAPSHOT LISTENERS (with ESTIMATE timestamps & error unwrapping)
    // -------------------------------------------------------------------------

    fun observeUserProfile(userId: String): Flow<UserWorkspaceProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        UserWorkspaceProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.GET, "users/$userId")
                }
                throw (fsEx ?: cause)
            }

    fun observeAuditLogs(userId: String): Flow<List<CloudAuditLogEntry>> =
        db.collection("users").document(userId).collection("auditLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(200)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudAuditLogEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(id = doc.id)
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/auditLogs")
                }
                throw (fsEx ?: cause)
            }

    fun observeApprovals(userId: String): Flow<List<CloudApprovalRecord>> =
        db.collection("users").document(userId).collection("approvals")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(60)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudApprovalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(id = doc.id)
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/approvals")
                }
                throw (fsEx ?: cause)
            }

    fun observeTasks(userId: String): Flow<List<CloudEnterpriseTask>> =
        db.collection("users").document(userId).collection("tasks")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(60)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudEnterpriseTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(id = doc.id)
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/tasks")
                }
                throw (fsEx ?: cause)
            }

    // -------------------------------------------------------------------------
    // CRASH-SAFE MUTATIONS (exact parity with /firestore.rules)
    // -------------------------------------------------------------------------

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        roleId: String,
        departmentCode: String,
        languageCode: String,
        darkMode: Boolean
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = sanitize(displayName, 120, "LHSE Officer")
            val safeEmail = email.trim().take(200).let { if (it.length >= 3) it else "user@lhse.la" }
            val safeRole = if (roleId in VALID_ROLE_IDS) roleId else RbacRole.EXECUTIVE.name
            val safeDept = sanitizeDept(departmentCode)
            val safeLang = if (languageCode in VALID_LANGUAGE_CODES) languageCode else AppLanguage.EN.name

            if (!snap.exists()) {
                val createPayload = mapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "roleId" to safeRole,
                    "departmentCode" to safeDept,
                    "languageCode" to safeLang,
                    "darkMode" to darkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkspacePreferences(
        roleId: String,
        departmentCode: String,
        languageCode: String,
        darkMode: Boolean
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val safeRole = if (roleId in VALID_ROLE_IDS) roleId else RbacRole.EXECUTIVE.name
            val safeDept = sanitizeDept(departmentCode)
            val safeLang = if (languageCode in VALID_LANGUAGE_CODES) languageCode else AppLanguage.EN.name
            val payload = mapOf<String, Any>(
                "roleId" to safeRole,
                "departmentCode" to safeDept,
                "languageCode" to safeLang,
                "darkMode" to darkMode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun appendAuditLog(
        actor: String,
        role: String,
        action: String,
        target: String,
        scopeCheck: String
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/auditLogs"
        return try {
            val payload = mapOf<String, Any>(
                "userId" to uid,
                "actor" to sanitize(actor, 120, "LHSE Officer"),
                "role" to sanitize(role, 60, "EXECUTIVE"),
                "action" to sanitize(action, 100, "WORKSPACE_ACTION"),
                "target" to sanitize(target, 160, "LHSE Smart Office"),
                "scopeCheck" to sanitize(scopeCheck, 240, "Cloud Verified"),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("auditLogs")
                .add(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialApprovalsIfEmpty(seedItems: List<DemoApprovalItem>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val colRef = db.collection("users").document(uid).collection("approvals")
        val path = "users/$uid/approvals"
        return try {
            val existing = colRef.limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            seedItems.take(6).forEach { item ->
                val docId = sanitizeDocId(item.id, "ap")
                val parsedAmount = extractAmountMlak(item.amountLabel)
                val safeStatus = if (item.status in VALID_APPROVAL_STATUSES) item.status else "Pending"
                val payload = mapOf<String, Any>(
                    "userId" to uid,
                    "refCode" to sanitize(item.refCode, 40, docId),
                    "moduleName" to sanitize(item.moduleName, 80, "Enterprise Approval"),
                    "title" to sanitize(item.title, 200, "Approval Request"),
                    "requester" to sanitize(item.requester, 120, "LHSE Officer"),
                    "departmentCode" to sanitizeDept(item.departmentCode),
                    "amountMlak" to parsedAmount.coerceIn(0.0, 100_000_000.0),
                    "status" to safeStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                colRef.document(docId).set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateApprovalDecision(
        item: DemoApprovalItem,
        newStatus: String,
        decisionComment: String?
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(item.id, "ap")
        val path = "users/$uid/approvals/$docId"
        val safeStatus = if (newStatus in VALID_APPROVAL_STATUSES) newStatus else "Pending"
        val cleanComment = decisionComment?.trim()?.take(400)?.takeIf { it.isNotEmpty() }

        return try {
            val docRef = db.collection("users").document(uid)
                .collection("approvals").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val currentStatus = snap.getString("status") ?: "Pending"
                if (currentStatus !in setOf("Pending", "Returned")) {
                    // Terminal state lock enforced by firestore.rules
                    return Result.success(Unit)
                }
                val updatePayload = mutableMapOf<String, Any>(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanComment != null) {
                    updatePayload["decisionComment"] = cleanComment
                }
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "refCode" to sanitize(item.refCode, 40, docId),
                    "moduleName" to sanitize(item.moduleName, 80, "Enterprise Approval"),
                    "title" to sanitize(item.title, 200, "Approval Request"),
                    "requester" to sanitize(item.requester, 120, "LHSE Officer"),
                    "departmentCode" to sanitizeDept(item.departmentCode),
                    "amountMlak" to extractAmountMlak(item.amountLabel).coerceIn(0.0, 100_000_000.0),
                    "status" to safeStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanComment != null) {
                    createPayload["decisionComment"] = cleanComment
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createTask(
        title: String,
        departmentCode: String,
        assigneeName: String,
        dueDate: String,
        priority: String
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/tasks"
        return try {
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty" }
            val safePriority = if (priority in VALID_TASK_PRIORITIES) priority else "Medium"
            val payload = mapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "departmentCode" to sanitizeDept(departmentCode),
                "assigneeName" to sanitize(assigneeName, 120, "LHSE Officer"),
                "dueDate" to sanitize(dueDate, 40, "2026-12-31"),
                "priority" to safePriority,
                "status" to "Open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("tasks")
                .add(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(taskId: String, newStatus: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val safeId = sanitizeDocId(taskId, "task")
        val path = "users/$uid/tasks/$safeId"
        return try {
            val safeStatus = if (newStatus in VALID_TASK_STATUSES) newStatus else "Open"
            val payload = mapOf<String, Any>(
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("tasks")
                .document(safeId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val safeId = sanitizeDocId(taskId, "task")
        val path = "users/$uid/tasks/$safeId"
        return try {
            db.collection("users").document(uid).collection("tasks")
                .document(safeId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // 19 ENTERPRISE MODULES (M01-M19) REAL-TIME SYNC & PERSISTENCE
    // -------------------------------------------------------------------------

    fun observeModuleStates(userId: String): Flow<ModuleSyncSnapshot> =
        db.collection("users").document(userId).collection("modules")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                val pendingKeys = mutableSetOf<EnterpriseModuleKey>()
                val cacheKeys = mutableSetOf<EnterpriseModuleKey>()
                val list = snapshot.documents.mapNotNull { doc ->
                    val moduleKeyEnum = EnterpriseModuleKey.entries.firstOrNull { it.name == doc.id }
                    if (moduleKeyEnum != null) {
                        if (doc.metadata.hasPendingWrites()) pendingKeys += moduleKeyEnum
                        if (doc.metadata.isFromCache()) cacheKeys += moduleKeyEnum
                    }
                    doc.toObject(
                        CloudModuleState::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(moduleKey = doc.id)
                }.sortedBy { it.moduleNumber }

                ModuleSyncSnapshot(
                    modules = list,
                    pendingWriteKeys = pendingKeys,
                    fromCacheKeys = cacheKeys,
                    isCollectionFromCache = snapshot.metadata.isFromCache(),
                    hasCollectionPendingWrites = snapshot.metadata.hasPendingWrites()
                )
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/modules")
                }
                throw (fsEx ?: cause)
            }

    suspend fun setFirestoreNetworkEnabled(enabled: Boolean): Result<Unit> {
        return try {
            if (enabled) {
                db.enableNetwork().await()
            } else {
                db.disableNetwork().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "firestore/network")
            Result.failure(e)
        }
    }

    suspend fun seedMissingModules(snapshots: List<EncodedModuleSnapshot>): Result<Int> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val colRef = db.collection("users").document(uid).collection("modules")
        val path = "users/$uid/modules"
        return try {
            val existingIds = colRef.get().await().documents.map { it.id }.toSet()
            val missing = snapshots.filter { it.key.name in VALID_MODULE_KEYS && it.key.name !in existingIds }
            if (missing.isEmpty()) return Result.success(0)

            val batch = db.batch()
            missing.forEach { snap ->
                val payloadJson = snap.payloadJson.take(260_000).ifBlank { "{}" }
                val docPayload = mapOf<String, Any>(
                    "userId" to uid,
                    "moduleKey" to snap.key.name,
                    "moduleNumber" to snap.key.moduleNumber.coerceIn(1, 19),
                    "moduleTitle" to sanitize(snap.key.titleEn, 120, snap.key.name),
                    "recordCount" to snap.recordCount.coerceIn(0, 100_000),
                    "lastAction" to "INITIAL_CLOUD_SEED",
                    "revision" to 1,
                    "payloadJson" to payloadJson,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(colRef.document(snap.key.name), docPayload)
            }
            batch.commit().await()
            Result.success(missing.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertModuleState(
        snapshot: EncodedModuleSnapshot,
        lastAction: String,
        currentRevision: Int
    ): Result<Int> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val key = snapshot.key.name
        if (key !in VALID_MODULE_KEYS) {
            return Result.failure(IllegalArgumentException("Invalid moduleKey: $key"))
        }
        val path = "users/$uid/modules/$key"
        val payloadJson = snapshot.payloadJson.take(260_000).ifBlank { "{}" }
        val safeTitle = sanitize(snapshot.key.titleEn, 120, key)
        val safeAction = sanitize(lastAction, 160, "MODULE_STATE_SYNC")
        val safeCount = snapshot.recordCount.coerceIn(0, 100_000)

        return try {
            val docRef = db.collection("users").document(uid).collection("modules").document(key)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val remoteRev = (existing.get("revision") as? Number)?.toInt() ?: currentRevision
                val nextRev = (maxOf(remoteRev, currentRevision) + 1).coerceIn(1, 10_000_000)
                val updatePayload = mapOf<String, Any>(
                    "moduleTitle" to safeTitle,
                    "recordCount" to safeCount,
                    "lastAction" to safeAction,
                    "revision" to nextRev,
                    "payloadJson" to payloadJson,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
                Result.success(nextRev)
            } else {
                val createPayload = mapOf<String, Any>(
                    "userId" to uid,
                    "moduleKey" to key,
                    "moduleNumber" to snapshot.key.moduleNumber.coerceIn(1, 19),
                    "moduleTitle" to safeTitle,
                    "recordCount" to safeCount,
                    "lastAction" to safeAction,
                    "revision" to 1,
                    "payloadJson" to payloadJson,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
                Result.success(1)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // PHASE 0 BLUEPRINT DELIVERABLES (A-R) REAL-TIME SYNC & PERSISTENCE
    // -------------------------------------------------------------------------

    fun observeBlueprintDeliverables(userId: String): Flow<List<CloudBlueprintDeliverable>> =
        db.collection("users").document(userId).collection("blueprints")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudBlueprintDeliverable::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(deliverableCode = doc.id)
                }.sortedBy { it.deliverableCode }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/blueprints")
                }
                throw (fsEx ?: cause)
            }

    suspend fun seedMissingBlueprints(deliverables: List<BlueprintDeliverable>): Result<Int> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val colRef = db.collection("users").document(uid).collection("blueprints")
        val path = "users/$uid/blueprints"
        return try {
            val existingCodes = colRef.get().await().documents.map { it.id }.toSet()
            val missing = deliverables.filter {
                it.id.code in VALID_DELIVERABLE_CODES && it.id.code !in existingCodes
            }
            if (missing.isEmpty()) return Result.success(0)

            val batch = db.batch()
            missing.forEach { doc ->
                val code = doc.id.code
                val payload = mapOf<String, Any>(
                    "userId" to uid,
                    "deliverableCode" to code,
                    "titleEn" to sanitize(doc.id.title.en, 160, "Deliverable $code"),
                    "titleLo" to sanitize(doc.id.title.lo, 160, "ເອກະສານ $code"),
                    "category" to sanitize(doc.id.category.en, 80, "Architecture"),
                    "version" to sanitize(doc.version, 40, "v1.0-Phase0"),
                    "reviewStatus" to "Draft",
                    "bookmarked" to false,
                    "signOffNotes" to "",
                    "exportCount" to 0,
                    "sectionCount" to doc.sections.size.coerceIn(1, 100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(colRef.document(code), payload)
            }
            batch.commit().await()
            Result.success(missing.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBlueprintDeliverable(
        deliverable: BlueprintDeliverable,
        reviewStatus: String? = null,
        bookmarked: Boolean? = null,
        signOffNotes: String? = null,
        incrementExport: Boolean = false,
        lastExportSha256: String? = null
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val code = deliverable.id.code
        if (code !in VALID_DELIVERABLE_CODES) {
            return Result.failure(IllegalArgumentException("Invalid deliverable code: $code"))
        }
        val path = "users/$uid/blueprints/$code"
        val cleanSha = lastExportSha256?.trim()?.take(64)?.takeIf { it.isNotEmpty() }
        val safeStatus = reviewStatus?.takeIf { it in VALID_BLUEPRINT_STATUSES }
        val safeNotes = signOffNotes?.trim()?.take(1000)

        return try {
            val docRef = db.collection("users").document(uid).collection("blueprints").document(code)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val updatePayload = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeStatus != null) updatePayload["reviewStatus"] = safeStatus
                if (bookmarked != null) updatePayload["bookmarked"] = bookmarked
                if (safeNotes != null) updatePayload["signOffNotes"] = safeNotes
                if (incrementExport) updatePayload["exportCount"] = FieldValue.increment(1L)
                if (cleanSha != null) updatePayload["lastExportSha256"] = cleanSha
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "deliverableCode" to code,
                    "titleEn" to sanitize(deliverable.id.title.en, 160, "Deliverable $code"),
                    "titleLo" to sanitize(deliverable.id.title.lo, 160, "ເອກະສານ $code"),
                    "category" to sanitize(deliverable.id.category.en, 80, "Architecture"),
                    "version" to sanitize(deliverable.version, 40, "v1.0-Phase0"),
                    "reviewStatus" to (safeStatus ?: "Draft"),
                    "bookmarked" to (bookmarked ?: false),
                    "signOffNotes" to (safeNotes ?: ""),
                    "exportCount" to if (incrementExport) 1 else 0,
                    "sectionCount" to deliverable.sections.size.coerceIn(1, 100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanSha != null) createPayload["lastExportSha256"] = cleanSha
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun extractAmountMlak(amountLabel: String?): Double {
        if (amountLabel.isNullOrBlank()) return 0.0
        val match = Regex("(\\d+(?:\\.\\d+)?)").find(amountLabel.replace(",", ""))
        return match?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.0
    }
}
