package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.CloudAuditLogEntry
import com.example.data.CloudBackupRetentionPolicy
import com.example.data.CloudBackupSnapshot
import com.example.data.CloudModuleState
import com.example.data.EnterpriseModuleKey
import com.example.model.AppLanguage
import com.example.model.BiText
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AuditExportFormat(
    val extension: String,
    val mimeType: String,
    val label: BiText
) {
    PDF("pdf", "application/pdf", BiText("PDF Report (A4)", "ລາຍງານ PDF (A4)")),
    CSV("csv", "text/csv", BiText("CSV Spreadsheet", "ຕາຕະລາງ CSV"))
}

enum class AuditExportScope(
    val code: String,
    val label: BiText,
    val description: BiText
) {
    COMBINED_COMPLIANCE(
        "COMBINED",
        BiText("Combined Audit + Sync Report", "ລາຍງານລວມ Audit + ຊິງຄ໌"),
        BiText("Audit trail, 19-module sync states & cloud backup vault", "ບັນທຶກກວດສອບ, ສະຖານະຊິງຄ໌ 19 ໂມດູນ & ຄັງສຳຮອງ")
    ),
    AUDIT_LOGS_ONLY(
        "AUDIT_LOGS",
        BiText("Filtered Cloud Audit Logs", "ສະເພາະບັນທຶກກວດສອບ Cloud"),
        BiText("Immutable Auth, Sync & Admin events matching current filter", "ເຫດການເຂົ້າລະບົບ, ຊິງຄ໌ ແລະ ບໍລິຫານຕາມຕົວກອງ")
    ),
    SYNC_HISTORY_ONLY(
        "SYNC_HISTORY",
        BiText("Sync & Backup History", "ປະຫວັດການຊິງຄ໌ & ສຳຮອງ"),
        BiText("19 LHSE modules, Phase 0 A–R & daily backup snapshots", "19 ໂມດູນ LHSE, ແຜນ A–R ແລະ ສຳເນົາສຳຮອງ")
    )
}

data class AuditSyncReportPayload(
    val auditLogs: List<CloudAuditLogEntry>,
    val syncedModulesMap: Map<EnterpriseModuleKey, CloudModuleState>,
    val pendingModuleKeys: Set<EnterpriseModuleKey>,
    val cachedModuleKeys: Set<EnterpriseModuleKey>,
    val blueprintSyncedCount: Int,
    val backupPolicy: CloudBackupRetentionPolicy,
    val backupSnapshots: List<CloudBackupSnapshot>,
    val accountEmail: String,
    val actorName: String,
    val activeRole: String,
    val isCloudOnline: Boolean,
    val lastSyncTimeLabel: String,
    val filterSummary: String
)

data class AuditReportExportResult(
    val fileName: String,
    val format: AuditExportFormat,
    val scope: AuditExportScope,
    val pageCount: Int,
    val recordCount: Int,
    val sizeKb: Int,
    val sha256Short: String,
    val savedToUserStorage: Boolean,
    val shareUri: Uri? = null,
    val success: Boolean,
    val errorMessage: String? = null
)

/**
 * Generates real A4 PDF documents (via Android native PdfDocument) and RFC-4180 CSV reports
 * for LHSE Cloud Audit Logs and 19-Module Synchronization History without storage permissions.
 */
object AuditSyncReportExporter {

    private const val NAVY_HEX = 0xFF0A2463.toInt()
    private const val GOLD_HEX = 0xFFC59B27.toInt()
    private const val EMERALD_HEX = 0xFF059669.toInt()
    private const val AMBER_HEX = 0xFFD97706.toInt()
    private const val CRIMSON_HEX = 0xFFDC2626.toInt()
    private const val SLATE_DARK = 0xFF1E293B.toInt()
    private const val SLATE_MUTED = 0xFF64748B.toInt()
    private const val PANEL_BG = 0xFFF1F5F9.toInt()
    private const val BORDER_HEX = 0xFFCBD5E1.toInt()

    fun suggestedFileName(format: AuditExportFormat, scope: AuditExportScope): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "LHSE_Cloud_${scope.code}_$stamp.${format.extension}"
    }

    fun exportToUri(
        context: Context,
        uri: Uri,
        format: AuditExportFormat,
        scope: AuditExportScope,
        payload: AuditSyncReportPayload,
        lang: AppLanguage
    ): AuditReportExportResult {
        val fileName = suggestedFileName(format, scope)
        return try {
            val (bytes, pages, records) = generateReportBytes(context, format, scope, payload, lang)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Unable to open target document output stream")

            AuditReportExportResult(
                fileName = fileName,
                format = format,
                scope = scope,
                pageCount = pages,
                recordCount = records,
                sizeKb = ((bytes.size + 1023) / 1024).coerceAtLeast(1),
                sha256Short = sha256Short(bytes),
                savedToUserStorage = true,
                shareUri = uri,
                success = true
            )
        } catch (e: Exception) {
            AuditReportExportResult(
                fileName = fileName,
                format = format,
                scope = scope,
                pageCount = 0,
                recordCount = 0,
                sizeKb = 0,
                sha256Short = "ERR",
                savedToUserStorage = true,
                success = false,
                errorMessage = e.localizedMessage ?: "Export failed"
            )
        }
    }

    fun exportToShareFile(
        context: Context,
        format: AuditExportFormat,
        scope: AuditExportScope,
        payload: AuditSyncReportPayload,
        lang: AppLanguage
    ): AuditReportExportResult {
        val fileName = suggestedFileName(format, scope)
        return try {
            val (bytes, pages, records) = generateReportBytes(context, format, scope, payload, lang)
            val dir = File(context.cacheDir, "audit_reports").apply { mkdirs() }
            val outFile = File(dir, fileName)
            outFile.writeBytes(bytes)
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            AuditReportExportResult(
                fileName = fileName,
                format = format,
                scope = scope,
                pageCount = pages,
                recordCount = records,
                sizeKb = ((bytes.size + 1023) / 1024).coerceAtLeast(1),
                sha256Short = sha256Short(bytes),
                savedToUserStorage = false,
                shareUri = contentUri,
                success = true
            )
        } catch (e: Exception) {
            AuditReportExportResult(
                fileName = fileName,
                format = format,
                scope = scope,
                pageCount = 0,
                recordCount = 0,
                sizeKb = 0,
                sha256Short = "ERR",
                savedToUserStorage = false,
                success = false,
                errorMessage = e.localizedMessage ?: "Failed to prepare share file"
            )
        }
    }

    private fun generateReportBytes(
        context: Context,
        format: AuditExportFormat,
        scope: AuditExportScope,
        payload: AuditSyncReportPayload,
        lang: AppLanguage
    ): Triple<ByteArray, Int, Int> {
        val totalRecords = countRecordsForScope(scope, payload)
        return when (format) {
            AuditExportFormat.CSV -> {
                val csv = buildCsvContent(scope, payload)
                // Prefix UTF-8 BOM for proper Lao/English rendering in Excel & Sheets
                val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) +
                    csv.toByteArray(Charsets.UTF_8)
                Triple(bytes, 1, totalRecords)
            }
            AuditExportFormat.PDF -> {
                val (pdfBytes, pages) = renderPdfBytes(context, scope, payload, lang)
                Triple(pdfBytes, pages, totalRecords)
            }
        }
    }

    private fun countRecordsForScope(scope: AuditExportScope, payload: AuditSyncReportPayload): Int = when (scope) {
        AuditExportScope.AUDIT_LOGS_ONLY -> payload.auditLogs.size
        AuditExportScope.SYNC_HISTORY_ONLY -> EnterpriseModuleKey.entries.size + payload.backupSnapshots.size
        AuditExportScope.COMBINED_COMPLIANCE ->
            payload.auditLogs.size + EnterpriseModuleKey.entries.size + payload.backupSnapshots.size
    }

    private fun buildCsvContent(
        scope: AuditExportScope,
        payload: AuditSyncReportPayload
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val generatedAt = fmt.format(Date())
        val sb = StringBuilder()

        fun esc(v: String): String = "\"${v.replace("\"", "\"\"").replace("\n", " ")}\""

        sb.appendLine("# LHSE SMART-OFFICE — CLOUD AUDIT & SYNCHRONIZATION COMPLIANCE REPORT")
        sb.appendLine("# Generated: $generatedAt | Scope: ${scope.code} | Account: ${payload.accountEmail} | Role: ${payload.activeRole}")
        sb.appendLine("# Cloud Status: ${if (payload.isCloudOnline) "ONLINE" else "OFFLINE/CACHED"} | Last Sync: ${payload.lastSyncTimeLabel} | Legal Hold: ${payload.backupPolicy.legalHoldEnabled}")
        sb.appendLine()

        if (scope == AuditExportScope.AUDIT_LOGS_ONLY || scope == AuditExportScope.COMBINED_COMPLIANCE) {
            sb.appendLine("[SECTION: IMMUTABLE CLOUD AUDIT LOGS (${payload.auditLogs.size})]")
            sb.appendLine("doc_id,timestamp,category,action,actor,role,target,scope_check")
            payload.auditLogs.forEach { entry ->
                val ts = entry.createdAt?.toDate()?.let { fmt.format(it) } ?: "PENDING"
                val cat = classifyActionCode(entry.action)
                sb.appendLine(
                    listOf(
                        esc(entry.id),
                        esc(ts),
                        esc(cat),
                        esc(entry.action),
                        esc(entry.actor),
                        esc(entry.role),
                        esc(entry.target),
                        esc(entry.scopeCheck)
                    ).joinToString(",")
                )
            }
            sb.appendLine()
        }

        if (scope == AuditExportScope.SYNC_HISTORY_ONLY || scope == AuditExportScope.COMBINED_COMPLIANCE) {
            sb.appendLine("[SECTION: 19-MODULE FIRESTORE SYNCHRONIZATION STATE (${payload.syncedModulesMap.size}/19)]")
            sb.appendLine("module_code,module_key,module_title,sync_status,revision,record_count,last_action,last_synced_at")
            EnterpriseModuleKey.entries.forEach { key ->
                val mod = payload.syncedModulesMap[key]
                val status = when {
                    key in payload.pendingModuleKeys -> "PENDING_WRITE"
                    key in payload.cachedModuleKeys -> "CACHED"
                    mod != null -> "SYNCED"
                    else -> "QUEUED"
                }
                val ts = mod?.updatedAt?.toDate()?.let { fmt.format(it) } ?: "--"
                sb.appendLine(
                    listOf(
                        esc("M${key.moduleNumber.toString().padStart(2, '0')}"),
                        esc(key.name),
                        esc(key.titleEn),
                        esc(status),
                        esc((mod?.revision ?: 0).toString()),
                        esc((mod?.recordCount ?: 0).toString()),
                        esc(mod?.lastAction ?: "INITIAL"),
                        esc(ts)
                    ).joinToString(",")
                )
            }
            sb.appendLine()

            sb.appendLine("[SECTION: CLOUD BACKUP SNAPSHOTS VAULT (${payload.backupSnapshots.size})]")
            sb.appendLine("backup_id,created_at,trigger_type,status,modules,blueprints,total_records,size_bytes,legal_hold,sha256,notes")
            payload.backupSnapshots.forEach { snap ->
                val ts = snap.createdAt?.toDate()?.let { fmt.format(it) } ?: "--"
                sb.appendLine(
                    listOf(
                        esc(snap.id),
                        esc(ts),
                        esc(snap.triggerType),
                        esc(snap.status),
                        esc("${snap.moduleCount}/19"),
                        esc("${snap.blueprintCount}/18"),
                        esc(snap.totalRecords.toString()),
                        esc(snap.payloadSizeBytes.toString()),
                        esc(snap.legalHold.toString()),
                        esc(snap.checksumSha256),
                        esc(snap.notes)
                    ).joinToString(",")
                )
            }
        }

        return sb.toString()
    }

    private fun renderPdfBytes(
        context: Context,
        scope: AuditExportScope,
        payload: AuditSyncReportPayload,
        lang: AppLanguage
    ): Pair<ByteArray, Int> {
        val pageW = 595
        val pageH = 842
        val margin = 34f
        val contentW = pageW - margin * 2
        val fmt = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.US)
        val generatedAt = fmt.format(Date())

        val pdf = PdfDocument()
        var pageNum = 0
        lateinit var page: PdfDocument.Page
        lateinit var canvas: android.graphics.Canvas
        var y = 0f

        val navyFill = Paint().apply { color = NAVY_HEX; style = Paint.Style.FILL }
        val goldFill = Paint().apply { color = GOLD_HEX; style = Paint.Style.FILL }
        val panelFill = Paint().apply { color = PANEL_BG; style = Paint.Style.FILL }
        val borderStroke = Paint().apply { color = BORDER_HEX; style = Paint.Style.STROKE; strokeWidth = 0.8f }

        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerSubPaint = Paint().apply {
            color = 0xFFDCE7FF.toInt()
            textSize = 8.8f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = NAVY_HEX
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyBoldPaint = Paint().apply {
            color = SLATE_DARK
            textSize = 8.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = SLATE_DARK
            textSize = 8.3f
            isAntiAlias = true
        }
        val monoPaint = Paint().apply {
            color = SLATE_MUTED
            textSize = 7.6f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = SLATE_MUTED
            textSize = 7.5f
            isAntiAlias = true
        }

        fun drawFooter() {
            canvas.drawLine(margin, pageH - 30f, pageW - margin, pageH - 30f, borderStroke)
            canvas.drawText(
                "LHSE SMART-OFFICE • WORM Firestore Audit & Sync Compliance • Generated $generatedAt",
                margin,
                pageH - 16f,
                footerPaint
            )
            canvas.drawText("Page $pageNum", pageW - margin - 38f, pageH - 16f, footerPaint)
        }

        fun startNewPage(isFirst: Boolean) {
            if (pageNum > 0) {
                drawFooter()
                pdf.finishPage(page)
            }
            pageNum++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            canvas = page.canvas
            if (isFirst) {
                canvas.drawRect(0f, 0f, pageW.toFloat(), 84f, navyFill)
                canvas.drawRect(0f, 84f, pageW.toFloat(), 88f, goldFill)
                runCatching {
                    val bmp = BitmapFactory.decodeResource(
                        context.resources,
                        R.drawable.ic_lhse_official_logo_1796970305696
                    )
                    if (bmp != null) {
                        val logoSize = 54f
                        val cx = pageW - margin - logoSize / 2f
                        val cy = 42f
                        val whiteCircle = Paint().apply { color = Color.WHITE; isAntiAlias = true }
                        canvas.drawCircle(cx, cy, logoSize / 2f + 2f, whiteCircle)
                        val dst = RectF(cx - logoSize / 2f, cy - logoSize / 2f, cx + logoSize / 2f, cy + logoSize / 2f)
                        val src = Rect(0, 0, bmp.width, bmp.height)
                        canvas.drawBitmap(bmp, src, dst, Paint(Paint.FILTER_BITMAP_FLAG))
                        bmp.recycle()
                    }
                }
                canvas.drawText(
                    "LHSE SMART-OFFICE — AUDIT & SYNC COMPLIANCE REPORT",
                    margin,
                    34f,
                    headerTitlePaint
                )
                canvas.drawText(
                    "Lao Holding State Enterprise • Scope: ${scope.label.en} (${payload.filterSummary})",
                    margin,
                    52f,
                    headerSubPaint
                )
                canvas.drawText(
                    "Account: ${payload.accountEmail} • Role: ${payload.activeRole} • Status: ${if (payload.isCloudOnline) "ONLINE" else "CACHED"}",
                    margin,
                    68f,
                    headerSubPaint
                )
                y = 104f
            } else {
                canvas.drawRect(0f, 0f, pageW.toFloat(), 32f, navyFill)
                canvas.drawRect(0f, 32f, pageW.toFloat(), 35f, goldFill)
                canvas.drawText(
                    "LHSE Cloud Audit & Sync Report (Continued)",
                    margin,
                    21f,
                    headerSubPaint
                )
                y = 52f
            }
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageH - 44f) {
                startNewPage(isFirst = false)
            }
        }

        startNewPage(isFirst = true)

        // Executive KPI Summary Box
        val kpiRect = RectF(margin, y, pageW - margin, y + 48f)
        canvas.drawRoundRect(kpiRect, 6f, 6f, panelFill)
        canvas.drawRoundRect(kpiRect, 6f, 6f, borderStroke)
        val authCnt = payload.auditLogs.count { classifyActionCode(it.action) == "AUTH" }
        val syncCnt = payload.auditLogs.count { classifyActionCode(it.action) == "SYNC" }
        val adminCnt = payload.auditLogs.count { classifyActionCode(it.action) == "ADMIN" }
        canvas.drawText(
            "AUDIT EVENTS: ${payload.auditLogs.size} (Auth: $authCnt | Sync: $syncCnt | Admin: $adminCnt)",
            margin + 10f,
            y + 18f,
            bodyBoldPaint
        )
        canvas.drawText(
            "CLOUD SYNC: ${payload.syncedModulesMap.size}/19 Modules • ${payload.blueprintSyncedCount}/18 Phase 0 A-R • ${payload.backupSnapshots.size} Backup Snapshots • Last Sync: ${payload.lastSyncTimeLabel}",
            margin + 10f,
            y + 34f,
            monoPaint
        )
        y += 62f

        // Section 1: Cloud Audit Logs
        if (scope == AuditExportScope.AUDIT_LOGS_ONLY || scope == AuditExportScope.COMBINED_COMPLIANCE) {
            ensureSpace(28f)
            canvas.drawText(
                "1. IMMUTABLE CLOUD AUDIT LOG TRAIL (${payload.auditLogs.size} Events)",
                margin,
                y,
                sectionPaint
            )
            y += 14f

            if (payload.auditLogs.isEmpty()) {
                canvas.drawText("No cloud audit events recorded for this filter.", margin, y + 10f, bodyPaint)
                y += 22f
            } else {
                payload.auditLogs.forEach { entry ->
                    ensureSpace(44f)
                    val cat = classifyActionCode(entry.action)
                    val ts = entry.createdAt?.toDate()?.let { fmt.format(it) } ?: "Pending"
                    val rowRect = RectF(margin, y, pageW - margin, y + 38f)
                    canvas.drawRoundRect(rowRect, 4f, 4f, panelFill)
                    canvas.drawRoundRect(rowRect, 4f, 4f, borderStroke)

                    val badgeColor = when (cat) {
                        "AUTH" -> NAVY_HEX
                        "SYNC" -> EMERALD_HEX
                        else -> AMBER_HEX
                    }
                    val tagPaint = Paint(bodyBoldPaint).apply { color = badgeColor }
                    canvas.drawText("[$cat] ${entry.action.take(46)}", margin + 8f, y + 12f, tagPaint)
                    canvas.drawText(ts, pageW - margin - 108f, y + 12f, monoPaint)

                    canvas.drawText(
                        "Target: ${entry.target.take(78)}",
                        margin + 8f,
                        y + 23f,
                        bodyPaint
                    )
                    canvas.drawText(
                        "Actor: ${entry.actor.take(30)} (${entry.role}) • ${entry.scopeCheck.take(42)} • ID:${entry.id.take(18)}",
                        margin + 8f,
                        y + 33f,
                        monoPaint
                    )
                    y += 43f
                }
            }
            y += 8f
        }

        // Section 2: 19-Module Sync History & Cloud Backups
        if (scope == AuditExportScope.SYNC_HISTORY_ONLY || scope == AuditExportScope.COMBINED_COMPLIANCE) {
            ensureSpace(34f)
            val secNum = if (scope == AuditExportScope.COMBINED_COMPLIANCE) "2" else "1"
            canvas.drawText(
                "$secNum. 19-MODULE FIRESTORE SYNCHRONIZATION STATE (${payload.syncedModulesMap.size}/19 Synced)",
                margin,
                y,
                sectionPaint
            )
            y += 14f

            EnterpriseModuleKey.entries.forEach { key ->
                ensureSpace(22f)
                val mod = payload.syncedModulesMap[key]
                val status = when {
                    key in payload.pendingModuleKeys -> "PENDING"
                    key in payload.cachedModuleKeys -> "CACHED"
                    mod != null -> "SYNCED"
                    else -> "QUEUED"
                }
                val ts = mod?.updatedAt?.toDate()?.let { fmt.format(it) } ?: "--"
                val statusPaint = Paint(bodyBoldPaint).apply {
                    color = when (status) {
                        "SYNCED" -> EMERALD_HEX
                        "PENDING" -> AMBER_HEX
                        "CACHED" -> CRIMSON_HEX
                        else -> SLATE_MUTED
                    }
                }
                val modCode = "M${key.moduleNumber.toString().padStart(2, '0')}"
                canvas.drawText("$modCode  ${key.titleEn.take(36)}", margin + 4f, y + 10f, bodyBoldPaint)
                canvas.drawText("v${mod?.revision ?: 0} • ${mod?.recordCount ?: 0} rec • $ts", margin + 225f, y + 10f, monoPaint)
                canvas.drawText(status, pageW - margin - 52f, y + 10f, statusPaint)
                canvas.drawLine(margin, y + 15f, pageW - margin, y + 15f, borderStroke)
                y += 19f
            }

            y += 12f
            ensureSpace(34f)
            val bkpNum = if (scope == AuditExportScope.COMBINED_COMPLIANCE) "3" else "2"
            canvas.drawText(
                "$bkpNum. CLOUD BACKUP SNAPSHOT VAULT & RETENTION (${payload.backupSnapshots.size} Snapshots)",
                margin,
                y,
                sectionPaint
            )
            y += 14f
            canvas.drawText(
                "Daily Schedule: ${if (payload.backupPolicy.dailyBackupEnabled) payload.backupPolicy.formattedScheduleTime else "PAUSED"} • Backup TTL: ${payload.backupPolicy.backupRetentionDays}d • WORM Audit: ${payload.backupPolicy.auditLogRetentionDays}d",
                margin,
                y + 4f,
                monoPaint
            )
            y += 16f

            if (payload.backupSnapshots.isEmpty()) {
                canvas.drawText("No cloud backup snapshots archived yet.", margin, y + 8f, bodyPaint)
                y += 20f
            } else {
                payload.backupSnapshots.forEach { snap ->
                    ensureSpace(36f)
                    val ts = snap.createdAt?.toDate()?.let { fmt.format(it) } ?: "--"
                    val kb = ((snap.payloadSizeBytes + 1023) / 1024).coerceAtLeast(1)
                    val rowRect = RectF(margin, y, pageW - margin, y + 30f)
                    canvas.drawRoundRect(rowRect, 4f, 4f, panelFill)
                    canvas.drawRoundRect(rowRect, 4f, 4f, borderStroke)
                    canvas.drawText(
                        "${snap.id}  [${snap.triggerType}]  ${snap.status}${if (snap.legalHold) " • LEGAL HOLD" else ""}",
                        margin + 8f,
                        y + 12f,
                        bodyBoldPaint
                    )
                    canvas.drawText(
                        "${snap.moduleCount}/19 mod • ${snap.blueprintCount}/18 A-R • ${snap.totalRecords} rec • ${kb}KB • SHA:${snap.checksumSha256.take(14)} • $ts",
                        margin + 8f,
                        y + 23f,
                        monoPaint
                    )
                    y += 35f
                }
            }
        }

        drawFooter()
        pdf.finishPage(page)

        val baos = ByteArrayOutputStream()
        pdf.writeTo(baos)
        pdf.close()
        return baos.toByteArray() to pageNum
    }

    private fun classifyActionCode(action: String): String {
        val act = action.uppercase(Locale.US)
        return when {
            act.contains("AUTH") || act.contains("SIGN") || act.contains("LOGIN") ||
                act.contains("LOGOUT") || act.contains("MFA") || act.contains("SESSION") -> "AUTH"
            act.contains("SYNC") || act.contains("BACKUP") || act.contains("FIRESTORE_NETWORK") ||
                act.contains("RETENTION") || act.contains("SNAPSHOT") || act.contains("CHECKSUM") -> "SYNC"
            else -> "ADMIN"
        }
    }

    private fun sha256Short(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }.take(12)
    }
}
