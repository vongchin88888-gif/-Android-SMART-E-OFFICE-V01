package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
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
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val VALID_COMPLIANCE_TIERS = setOf("STANDARD_30D", "ENTERPRISE_365D", "SOVEREIGN_7YR")
private val VALID_BACKUP_TRIGGERS = setOf("SCHEDULED_DAILY", "MANUAL", "PRE_RETENTION")
private val VALID_BACKUP_STATUSES = setOf("COMPLETED", "VERIFIED", "EXPIRED", "FAILED")
private val BACKUP_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
private const val MILLIS_PER_DAY = 86_400_000L

@Keep
@IgnoreExtraProperties
data class CloudBackupRetentionPolicy(
    val userId: String = "",
    val dailyBackupEnabled: Boolean = true,
    val scheduleHour: Int = 2,
    val scheduleMinute: Int = 0,
    val wifiOnly: Boolean = true,
    val includeBlueprints: Boolean = true,
    val backupRetentionDays: Int = 30,
    val maxSnapshotsRetained: Int = 30,
    val auditLogRetentionDays: Int = 365,
    val approvalRetentionDays: Int = 365,
    val taskRetentionDays: Int = 180,
    val autoPurgeExpired: Boolean = true,
    val legalHoldEnabled: Boolean = false,
    val complianceTier: String = "ENTERPRISE_365D",
    val lastPurgeSummary: String = "Policy initialized • 0 expired records",
    @ServerTimestamp val lastBackupRunAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val formattedScheduleTime: String
        get() = String.format(Locale.US, "%02d:%02d", scheduleHour.coerceIn(0, 23), scheduleMinute.coerceIn(0, 59))
}

@Keep
@IgnoreExtraProperties
data class CloudBackupSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val triggerType: String = "MANUAL",
    val status: String = "COMPLETED",
    val moduleCount: Int = 0,
    val blueprintCount: Int = 0,
    val totalRecords: Int = 0,
    val payloadSizeBytes: Int = 0,
    val checksumSha256: String = "",
    val retentionDays: Int = 30,
    val expiresAtEpochMs: Long = 0L,
    val legalHold: Boolean = false,
    val manifestJson: String = "{}",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RetentionEnforcementReport(
    val purgedBackupsCount: Int = 0,
    val purgedTasksCount: Int = 0,
    val purgedApprovalsCount: Int = 0,
    val heldBackupsProtectedCount: Int = 0,
    val immutableAuditLogsRetainedCount: Int = 0,
    val skippedDueToLegalHold: Boolean = false,
    val summary: String = ""
)

/**
 * Cloud Firestore repository for Automated Daily Backup Scheduling & Enterprise Data Retention Policies.
 * Enforces strict 1:1 field parity with `/firestore.rules` (rules 7 & 8) and targets the provisioned
 * named database (`R.string.firestore_database_id`).
 */
class CloudBackupRetentionRepository(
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

    private fun policyDocRef(uid: String) =
        db.collection("users").document(uid).collection("backupPolicy").document("default")

    private fun backupsCollection(uid: String) =
        db.collection("users").document(uid).collection("backups")

    fun observeBackupRetentionPolicy(userId: String): Flow<CloudBackupRetentionPolicy?> =
        policyDocRef(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        CloudBackupRetentionPolicy::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.GET, "users/$userId/backupPolicy/default")
                }
                throw (fsEx ?: cause)
            }

    fun observeBackupSnapshots(userId: String): Flow<List<CloudBackupSnapshot>> =
        backupsCollection(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudBackupSnapshot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.copy(id = doc.id)
                }
            }
            .catch { cause ->
                val fsEx = cause as? FirebaseFirestoreException
                    ?: cause.cause as? FirebaseFirestoreException
                if (cause is CancellationException && fsEx == null) throw cause
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsEx ?: cause, OperationType.LIST, "users/$userId/backups")
                }
                throw (fsEx ?: cause)
            }

    suspend fun getOrCreateDefaultPolicy(): Result<CloudBackupRetentionPolicy> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/backupPolicy/default"
        return try {
            val snap = policyDocRef(uid).get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    CloudBackupRetentionPolicy::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: CloudBackupRetentionPolicy(userId = uid)
                Result.success(existing)
            } else {
                val defaults = CloudBackupRetentionPolicy(userId = uid)
                saveBackupRetentionPolicy(defaults).getOrThrow()
                Result.success(defaults)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveBackupRetentionPolicy(policy: CloudBackupRetentionPolicy): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/backupPolicy/default"
        val safeHour = policy.scheduleHour.coerceIn(0, 23)
        val safeMinute = policy.scheduleMinute.coerceIn(0, 59)
        val safeBackupRet = policy.backupRetentionDays.coerceIn(7, 3650)
        val safeMaxSnaps = policy.maxSnapshotsRetained.coerceIn(3, 365)
        val safeAuditRet = policy.auditLogRetentionDays.coerceIn(30, 3650)
        val safeApprovalRet = policy.approvalRetentionDays.coerceIn(30, 3650)
        val safeTaskRet = policy.taskRetentionDays.coerceIn(14, 1825)
        val safeTier = if (policy.complianceTier in VALID_COMPLIANCE_TIERS) policy.complianceTier else "ENTERPRISE_365D"
        val safeSummary = policy.lastPurgeSummary.trim().take(240)

        return try {
            val docRef = policyDocRef(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "dailyBackupEnabled" to policy.dailyBackupEnabled,
                    "scheduleHour" to safeHour,
                    "scheduleMinute" to safeMinute,
                    "wifiOnly" to policy.wifiOnly,
                    "includeBlueprints" to policy.includeBlueprints,
                    "backupRetentionDays" to safeBackupRet,
                    "maxSnapshotsRetained" to safeMaxSnaps,
                    "auditLogRetentionDays" to safeAuditRet,
                    "approvalRetentionDays" to safeApprovalRet,
                    "taskRetentionDays" to safeTaskRet,
                    "autoPurgeExpired" to policy.autoPurgeExpired,
                    "legalHoldEnabled" to policy.legalHoldEnabled,
                    "complianceTier" to safeTier,
                    "lastPurgeSummary" to safeSummary,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                val createMap = mapOf<String, Any>(
                    "userId" to uid,
                    "dailyBackupEnabled" to policy.dailyBackupEnabled,
                    "scheduleHour" to safeHour,
                    "scheduleMinute" to safeMinute,
                    "wifiOnly" to policy.wifiOnly,
                    "includeBlueprints" to policy.includeBlueprints,
                    "backupRetentionDays" to safeBackupRet,
                    "maxSnapshotsRetained" to safeMaxSnaps,
                    "auditLogRetentionDays" to safeAuditRet,
                    "approvalRetentionDays" to safeApprovalRet,
                    "taskRetentionDays" to safeTaskRet,
                    "autoPurgeExpired" to policy.autoPurgeExpired,
                    "legalHoldEnabled" to policy.legalHoldEnabled,
                    "complianceTier" to safeTier,
                    "lastPurgeSummary" to safeSummary,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Captures a point-in-time Cloud Firestore backup snapshot across all live synced enterprise
     * modules (M01-M19) and Phase 0 Blueprint deliverables (A-R), computes a real SHA-256 integrity
     * checksum over the canonical JSON manifest, stores the snapshot under `/users/{uid}/backups/`,
     * and updates `lastBackupRunAt` on the policy document.
     */
    suspend fun createCloudBackupSnapshot(
        triggerType: String,
        notes: String = "",
        policyOverride: CloudBackupRetentionPolicy? = null
    ): Result<CloudBackupSnapshot> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val safeTrigger = if (triggerType in VALID_BACKUP_TRIGGERS) triggerType else "MANUAL"
        val timestampSlug = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val backupId = "bkp_${timestampSlug}_${(System.currentTimeMillis() % 1000L).toString().padStart(3, '0')}"
        val path = "users/$uid/backups/$backupId"

        return try {
            val activePolicy = policyOverride ?: getOrCreateDefaultPolicy().getOrElse {
                CloudBackupRetentionPolicy(userId = uid)
            }

            // Read live cloud documents for all 19 modules and Phase 0 blueprints
            val moduleSnaps = db.collection("users").document(uid)
                .collection("modules")
                .get()
                .await()
            val moduleDocs = moduleSnaps.documents.mapNotNull { doc ->
                doc.toObject(CloudModuleState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.copy(moduleKey = doc.id)
            }.sortedBy { it.moduleNumber }

            val blueprintDocs = if (activePolicy.includeBlueprints) {
                db.collection("users").document(uid)
                    .collection("blueprints")
                    .get()
                    .await()
                    .documents
                    .mapNotNull { doc ->
                        doc.toObject(
                            CloudBlueprintDeliverable::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.copy(deliverableCode = doc.id)
                    }
                    .sortedBy { it.deliverableCode }
            } else {
                emptyList()
            }

            val totalRecords = moduleDocs.sumOf { it.recordCount.coerceAtLeast(0) } + blueprintDocs.size
            val rawPayloadBytes = moduleDocs.sumOf { it.payloadJson.toByteArray(Charsets.UTF_8).size } +
                blueprintDocs.sumOf { (it.titleEn.length + it.signOffNotes.length + 64) }

            val manifestJson = buildCanonicalManifestJson(
                backupId = backupId,
                triggerType = safeTrigger,
                tier = activePolicy.complianceTier,
                modules = moduleDocs,
                blueprints = blueprintDocs
            ).take(260_000)

            val checksumSha256 = sha256Hex(manifestJson)
            val retentionDays = activePolicy.backupRetentionDays.coerceIn(7, 3650)
            val expiresAtEpochMs = System.currentTimeMillis() + retentionDays.toLong() * MILLIS_PER_DAY
            val safeNotes = notes.trim().ifEmpty {
                "LHSE Cloud Snapshot ($safeTrigger • ${moduleDocs.size}/19 modules • ${blueprintDocs.size}/18 blueprints)"
            }.take(300)

            val payload = mapOf<String, Any>(
                "userId" to uid,
                "triggerType" to safeTrigger,
                "status" to "COMPLETED",
                "moduleCount" to moduleDocs.size.coerceIn(0, 19),
                "blueprintCount" to blueprintDocs.size.coerceIn(0, 18),
                "totalRecords" to totalRecords.coerceIn(0, 1_000_000),
                "payloadSizeBytes" to rawPayloadBytes.coerceIn(0, 10_485_760),
                "checksumSha256" to checksumSha256,
                "retentionDays" to retentionDays,
                "expiresAtEpochMs" to expiresAtEpochMs,
                "legalHold" to activePolicy.legalHoldEnabled,
                "manifestJson" to manifestJson,
                "notes" to safeNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            backupsCollection(uid).document(backupId).set(payload).await()

            // Stamp lastBackupRunAt on policy document
            val policyRef = policyDocRef(uid)
            val policySnap = policyRef.get().await()
            if (policySnap.exists()) {
                policyRef.update(
                    mapOf(
                        "lastBackupRunAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Append immutable audit log entry
            appendBackupAuditEvent(
                uid = uid,
                action = if (safeTrigger == "SCHEDULED_DAILY") "DAILY_BACKUP_COMPLETED" else "MANUAL_BACKUP_COMPLETED",
                target = "$backupId (${moduleDocs.size}/19 mod, SHA:${checksumSha256.take(12)})",
                scopeCheck = "Tier:${activePolicy.complianceTier} Ret:${retentionDays}d"
            )

            val created = CloudBackupSnapshot(
                id = backupId,
                userId = uid,
                triggerType = safeTrigger,
                status = "COMPLETED",
                moduleCount = moduleDocs.size.coerceIn(0, 19),
                blueprintCount = blueprintDocs.size.coerceIn(0, 18),
                totalRecords = totalRecords,
                payloadSizeBytes = rawPayloadBytes,
                checksumSha256 = checksumSha256,
                retentionDays = retentionDays,
                expiresAtEpochMs = expiresAtEpochMs,
                legalHold = activePolicy.legalHoldEnabled,
                manifestJson = manifestJson,
                notes = safeNotes
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Recomputes SHA-256 over the stored manifestJson in Firestore and updates status to VERIFIED
     * when the cryptographic digest matches.
     */
    suspend fun verifySnapshotIntegrity(backupId: String): Result<Boolean> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        if (!BACKUP_ID_REGEX.matches(backupId)) {
            return Result.failure(IllegalArgumentException("Invalid backupId"))
        }
        val path = "users/$uid/backups/$backupId"
        return try {
            val docRef = backupsCollection(uid).document(backupId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Backup snapshot not found"))
            }
            val model = snap.toObject(CloudBackupSnapshot::class.java)
                ?: return Result.failure(IllegalStateException("Corrupt snapshot document"))
            val recomputed = sha256Hex(model.manifestJson)
            val isIntact = recomputed.equals(model.checksumSha256, ignoreCase = true)
            val nextStatus = if (isIntact) "VERIFIED" else "FAILED"
            val verificationNote = if (isIntact) {
                "SHA-256 verified OK (${recomputed.take(12)}) at ${SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())}"
            } else {
                "Checksum mismatch detected"
            }
            docRef.update(
                mapOf(
                    "status" to nextStatus,
                    "notes" to verificationNote.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendBackupAuditEvent(
                uid = uid,
                action = "BACKUP_CHECKSUM_VERIFIED",
                target = "$backupId -> $nextStatus",
                scopeCheck = "SHA-256 Digest Verified"
            )
            Result.success(isIntact)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setSnapshotLegalHold(backupId: String, legalHold: Boolean): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        if (!BACKUP_ID_REGEX.matches(backupId)) {
            return Result.failure(IllegalArgumentException("Invalid backupId"))
        }
        val path = "users/$uid/backups/$backupId"
        return try {
            backupsCollection(uid).document(backupId).update(
                mapOf(
                    "legalHold" to legalHold,
                    "notes" to (if (legalHold) "Legal Hold LOCKED by Enterprise Admin" else "Legal Hold released"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendBackupAuditEvent(
                uid = uid,
                action = if (legalHold) "BACKUP_LEGAL_HOLD_LOCKED" else "BACKUP_LEGAL_HOLD_RELEASED",
                target = backupId,
                scopeCheck = "Firestore Rule Delete Guard Updated"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBackupSnapshot(backupId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        if (!BACKUP_ID_REGEX.matches(backupId)) {
            return Result.failure(IllegalArgumentException("Invalid backupId"))
        }
        val path = "users/$uid/backups/$backupId"
        return try {
            val docRef = backupsCollection(uid).document(backupId)
            val snap = docRef.get().await()
            val held = snap.getBoolean("legalHold") ?: false
            if (held) {
                return Result.failure(IllegalStateException("Snapshot is protected by Legal Hold"))
            }
            docRef.delete().await()
            appendBackupAuditEvent(
                uid = uid,
                action = "BACKUP_SNAPSHOT_DELETED",
                target = backupId,
                scopeCheck = "Owner Delete Verified (Not Held)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Executes enterprise retention policy enforcement across Cloud Firestore:
     * - Honors global `legalHoldEnabled` (blocks all deletions) and per-snapshot `legalHold`.
     * - Purges expired or over-quota backup snapshots (`/users/{uid}/backups`).
     * - Purges completed tasks older than `taskRetentionDays` and finalized approvals older than `approvalRetentionDays`.
     * - Preserves immutable WORM `/users/{uid}/auditLogs` (never deleted).
     */
    suspend fun enforceRetentionPolicies(
        policyOverride: CloudBackupRetentionPolicy? = null
    ): Result<RetentionEnforcementReport> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/backupPolicy/default"
        return try {
            val policy = policyOverride ?: getOrCreateDefaultPolicy().getOrElse {
                CloudBackupRetentionPolicy(userId = uid)
            }
            val nowMs = System.currentTimeMillis()
            val timeStampLabel = SimpleDateFormat("dd MMM HH:mm", Locale.US).format(Date(nowMs))

            val auditCount = db.collection("users").document(uid)
                .collection("auditLogs")
                .get()
                .await()
                .size()

            if (policy.legalHoldEnabled) {
                val backupDocs = backupsCollection(uid).get().await()
                val summary = "Legal Hold ACTIVE ($timeStampLabel) • 0 purged • ${backupDocs.size()} snapshots & $auditCount WORM logs preserved"
                updateLastPurgeSummary(uid, summary)
                appendBackupAuditEvent(
                    uid = uid,
                    action = "RETENTION_SKIPPED_LEGAL_HOLD",
                    target = "${backupDocs.size()} snapshots protected",
                    scopeCheck = "Enterprise Legal Hold Lock Enforced"
                )
                return Result.success(
                    RetentionEnforcementReport(
                        heldBackupsProtectedCount = backupDocs.size(),
                        immutableAuditLogsRetainedCount = auditCount,
                        skippedDueToLegalHold = true,
                        summary = summary
                    )
                )
            }

            // 1. Evaluate cloud backup snapshots against expiresAtEpochMs & maxSnapshotsRetained
            val backupSnaps = backupsCollection(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            var purgedBackups = 0
            var heldProtected = 0
            backupSnaps.documents.forEachIndexed { index, doc ->
                val isHeld = doc.getBoolean("legalHold") ?: false
                val expiresAt = (doc.get("expiresAtEpochMs") as? Number)?.toLong() ?: Long.MAX_VALUE
                val isExpired = expiresAt > 0L && nowMs > expiresAt
                val exceedsQuota = index >= policy.maxSnapshotsRetained
                if (isHeld) {
                    heldProtected++
                } else if (isExpired || exceedsQuota) {
                    doc.reference.delete().await()
                    purgedBackups++
                }
            }

            // 2. Purge completed tasks older than taskRetentionDays
            val taskCutoffMs = nowMs - policy.taskRetentionDays.toLong() * MILLIS_PER_DAY
            val taskSnaps = db.collection("users").document(uid).collection("tasks").get().await()
            var purgedTasks = 0
            taskSnaps.documents.forEach { doc ->
                val status = doc.getString("status") ?: ""
                val updatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: nowMs
                if (status == "Completed" && updatedAtMs < taskCutoffMs) {
                    doc.reference.delete().await()
                    purgedTasks++
                }
            }

            // 3. Purge finalized approvals older than approvalRetentionDays
            val approvalCutoffMs = nowMs - policy.approvalRetentionDays.toLong() * MILLIS_PER_DAY
            val approvalSnaps = db.collection("users").document(uid).collection("approvals").get().await()
            var purgedApprovals = 0
            approvalSnaps.documents.forEach { doc ->
                val status = doc.getString("status") ?: ""
                val updatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: nowMs
                if ((status == "Approved" || status == "Rejected") && updatedAtMs < approvalCutoffMs) {
                    doc.reference.delete().await()
                    purgedApprovals++
                }
            }

            val summary = "Run $timeStampLabel: purged $purgedBackups backups, $purgedTasks tasks, $purgedApprovals approvals • $heldProtected held • $auditCount WORM logs kept"
            updateLastPurgeSummary(uid, summary)
            appendBackupAuditEvent(
                uid = uid,
                action = "RETENTION_POLICY_ENFORCED",
                target = "Bkp:-$purgedBackups Tsk:-$purgedTasks Apr:-$purgedApprovals",
                scopeCheck = "Ret:${policy.backupRetentionDays}d/${policy.auditLogRetentionDays}d WORM"
            )

            Result.success(
                RetentionEnforcementReport(
                    purgedBackupsCount = purgedBackups,
                    purgedTasksCount = purgedTasks,
                    purgedApprovalsCount = purgedApprovals,
                    heldBackupsProtectedCount = heldProtected,
                    immutableAuditLogsRetainedCount = auditCount,
                    skippedDueToLegalHold = false,
                    summary = summary
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun updateLastPurgeSummary(uid: String, summary: String) {
        val ref = policyDocRef(uid)
        val snap = ref.get().await()
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "lastPurgeSummary" to summary.take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private suspend fun appendBackupAuditEvent(
        uid: String,
        action: String,
        target: String,
        scopeCheck: String
    ) {
        val logId = "aud_bkp_${System.currentTimeMillis()}"
        val actor = auth.currentUser?.displayName?.take(120)?.ifBlank { "LHSE Backup Service" }
            ?: "LHSE Backup Service"
        val payload = mapOf<String, Any>(
            "userId" to uid,
            "actor" to actor,
            "role" to "SYSTEM_ADMIN",
            "action" to action.take(100),
            "target" to target.take(160),
            "scopeCheck" to scopeCheck.take(240),
            "createdAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("users").document(uid).collection("auditLogs").document(logId).set(payload).await()
        }
    }

    private fun buildCanonicalManifestJson(
        backupId: String,
        triggerType: String,
        tier: String,
        modules: List<CloudModuleState>,
        blueprints: List<CloudBlueprintDeliverable>
    ): String {
        val modEntries = modules.joinToString(",") { m ->
            val modHash = sha256Hex(m.payloadJson).take(16)
            "{\"k\":\"${m.moduleKey}\",\"n\":${m.moduleNumber},\"r\":${m.revision},\"c\":${m.recordCount},\"h\":\"$modHash\"}"
        }
        val bpEntries = blueprints.joinToString(",") { b ->
            "{\"code\":\"${b.deliverableCode}\",\"st\":\"${b.reviewStatus}\",\"exp\":${b.exportCount}}"
        }
        return "{\"id\":\"$backupId\",\"trigger\":\"$triggerType\",\"tier\":\"$tier\",\"modules\":[$modEntries],\"blueprints\":[$bpEntries]}"
    }

    companion object {
        fun sha256Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
