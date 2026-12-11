package com.example.util

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.CloudBackupRetentionPolicy
import com.example.data.CloudBackupRetentionRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class WorkManagerScheduleInfo(
    val isScheduled: Boolean = false,
    val stateLabel: String = "NOT_SCHEDULED",
    val nextRunLabel: String = "--",
    val nextRunEpochMs: Long? = null
)

/**
 * Play-policy compliant Android WorkManager CoroutineWorker that executes automated daily
 * Cloud Firestore backups and automatic enterprise data retention pruning for the signed-in user.
 */
class DailyFirestoreBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val currentUid = Firebase.auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            Log.i(TAG, "Skipping daily backup worker: no authenticated Google session.")
            return Result.success()
        }

        return try {
            val db = FirebaseFirestore.getInstance(
                applicationContext.getString(R.string.firestore_database_id)
            )
            val repo = CloudBackupRetentionRepository(db = db, auth = Firebase.auth)
            val policy = repo.getOrCreateDefaultPolicy().getOrElse {
                return Result.retry()
            }
            if (!policy.dailyBackupEnabled) {
                Log.i(TAG, "Daily backup disabled in cloud policy; exiting cleanly.")
                return Result.success()
            }

            val snapshotResult = repo.createCloudBackupSnapshot(
                triggerType = "SCHEDULED_DAILY",
                notes = "Automated daily WorkManager cloud backup (${policy.formattedScheduleTime})",
                policyOverride = policy
            )
            if (snapshotResult.isFailure) {
                return if (runAttemptCount < 3) Result.retry() else Result.failure()
            }

            if (policy.autoPurgeExpired) {
                repo.enforceRetentionPolicies(policyOverride = policy)
            }
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Daily Firestore backup worker failed (attempt $runAttemptCount): ${e.message}")
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "DailyFirestoreBackup"
    }
}

/**
 * Schedules, updates, cancels, and observes the real Android WorkManager periodic 24-hour
 * Cloud Firestore backup job aligned with the user's CloudBackupRetentionPolicy.
 */
class DailyBackupWorkScheduler(
    private val context: Context
) {
    private val workManager: WorkManager
        get() = WorkManager.getInstance(context.applicationContext)

    fun syncScheduleWithPolicy(policy: CloudBackupRetentionPolicy) {
        if (!policy.dailyBackupEnabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val initialDelayMs = computeInitialDelayMillis(
            targetHour = policy.scheduleHour.coerceIn(0, 23),
            targetMinute = policy.scheduleMinute.coerceIn(0, 59)
        )

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (policy.wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            )
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<DailyFirestoreBackupWorker>(
            repeatInterval = 24L,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag(WORK_TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun observeScheduleInfo(): Flow<WorkManagerScheduleInfo> =
        workManager.getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME)
            .map { infos ->
                val active = infos.firstOrNull {
                    it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING
                } ?: infos.firstOrNull()

                if (active == null || active.state == WorkInfo.State.CANCELLED) {
                    WorkManagerScheduleInfo(
                        isScheduled = false,
                        stateLabel = "PAUSED",
                        nextRunLabel = "Disabled",
                        nextRunEpochMs = null
                    )
                } else {
                    val nextMs = active.nextScheduleTimeMillis.takeIf { it > 0L && it != Long.MAX_VALUE }
                    val formatted = nextMs?.let {
                        SimpleDateFormat("dd MMM HH:mm", Locale.US).format(Date(it))
                    } ?: "Scheduled (24h)"
                    WorkManagerScheduleInfo(
                        isScheduled = active.state == WorkInfo.State.ENQUEUED || active.state == WorkInfo.State.RUNNING,
                        stateLabel = active.state.name,
                        nextRunLabel = formatted,
                        nextRunEpochMs = nextMs
                    )
                }
            }

    companion object {
        const val UNIQUE_WORK_NAME = "lhse_daily_firestore_backup"
        const val WORK_TAG = "lhse_cloud_backup"

        fun computeInitialDelayMillis(targetHour: Int, targetMinute: Int): Long {
            val now = Calendar.getInstance()
            val next = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (!after(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            return (next.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
        }
    }
}
