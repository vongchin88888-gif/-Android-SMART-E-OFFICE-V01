package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.model.AppLanguage
import com.example.model.BlueprintDeliverable
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

enum class BlueprintPdfScope {
    SINGLE_DELIVERABLE,
    FULL_EXECUTIVE_PACK_A_TO_R,
    DIAGRAMS_COMPENDIUM
}

data class BlueprintPdfExportConfig(
    val scope: BlueprintPdfScope = BlueprintPdfScope.SINGLE_DELIVERABLE,
    val landscape: Boolean = false,
    val includeDiagrams: Boolean = true,
    val includeCodeBlocks: Boolean = true,
    val bilingualHeader: Boolean = true,
    val sovereignWatermark: Boolean = true
)

data class BlueprintPdfExportResult(
    val fileName: String,
    val pageCount: Int,
    val sizeKb: Int,
    val sha256Short: String,
    val savedToUserStorage: Boolean,
    val success: Boolean,
    val errorMessage: String? = null
)

/**
 * Generates real A4 PDF documents for LHSE Phase 0 Blueprint Deliverables (A–R)
 * using Android's native PdfDocument engine without requiring storage permissions.
 */
object BlueprintPdfExporter {

    private const val NAVY_HEX = 0xFF0A2463.toInt()
    private const val GOLD_HEX = 0xFFC59B27.toInt()
    private const val EMERALD_HEX = 0xFF059669.toInt()
    private const val SLATE_DARK = 0xFF1E293B.toInt()
    private const val SLATE_MUTED = 0xFF64748B.toInt()
    private const val CODE_BG = 0xFFF1F5F9.toInt()

    fun suggestedFileName(
        deliverable: BlueprintDeliverable,
        scope: BlueprintPdfScope
    ): String = when (scope) {
        BlueprintPdfScope.SINGLE_DELIVERABLE ->
            "LHSE_Phase0_Deliverable_${deliverable.id.code}_${deliverable.version}.pdf"
        BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R ->
            "LHSE_Phase0_Enterprise_Blueprint_A_to_R_Pack.pdf"
        BlueprintPdfScope.DIAGRAMS_COMPENDIUM ->
            "LHSE_Phase0_Architectural_Diagrams_Pack.pdf"
    }

    fun exportToVault(
        context: Context,
        deliverables: List<BlueprintDeliverable>,
        selected: BlueprintDeliverable,
        config: BlueprintPdfExportConfig,
        lang: AppLanguage
    ): BlueprintPdfExportResult {
        val fileName = suggestedFileName(selected, config.scope)
        return try {
            val (bytes, pageCount) = renderPdfBytes(deliverables, selected, config, lang)
            val exportDir = File(context.filesDir, "blueprint_exports").apply { mkdirs() }
            val outFile = File(exportDir, fileName)
            outFile.writeBytes(bytes)
            BlueprintPdfExportResult(
                fileName = fileName,
                pageCount = pageCount,
                sizeKb = ((bytes.size + 1023) / 1024).coerceAtLeast(1),
                sha256Short = sha256Short(bytes),
                savedToUserStorage = false,
                success = true
            )
        } catch (e: Exception) {
            BlueprintPdfExportResult(
                fileName = fileName,
                pageCount = 0,
                sizeKb = 0,
                sha256Short = "ERR",
                savedToUserStorage = false,
                success = false,
                errorMessage = e.message ?: "PDF generation failed"
            )
        }
    }

    fun exportToUri(
        context: Context,
        uri: Uri,
        deliverables: List<BlueprintDeliverable>,
        selected: BlueprintDeliverable,
        config: BlueprintPdfExportConfig,
        lang: AppLanguage
    ): BlueprintPdfExportResult {
        val fileName = suggestedFileName(selected, config.scope)
        return try {
            val (bytes, pageCount) = renderPdfBytes(deliverables, selected, config, lang)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(bytes)
                stream.flush()
            } ?: throw IllegalStateException("Unable to open target document stream")
            BlueprintPdfExportResult(
                fileName = fileName,
                pageCount = pageCount,
                sizeKb = ((bytes.size + 1023) / 1024).coerceAtLeast(1),
                sha256Short = sha256Short(bytes),
                savedToUserStorage = true,
                success = true
            )
        } catch (e: Exception) {
            BlueprintPdfExportResult(
                fileName = fileName,
                pageCount = 0,
                sizeKb = 0,
                sha256Short = "ERR",
                savedToUserStorage = true,
                success = false,
                errorMessage = e.message ?: "Unable to write PDF to selected location"
            )
        }
    }

    private fun renderPdfBytes(
        allDeliverables: List<BlueprintDeliverable>,
        selected: BlueprintDeliverable,
        config: BlueprintPdfExportConfig,
        lang: AppLanguage
    ): Pair<ByteArray, Int> {
        val pageW = if (config.landscape) 842 else 595
        val pageH = if (config.landscape) 595 else 842
        val margin = 36f
        val contentW = pageW - margin * 2

        val pdf = PdfDocument()
        var pageNum = 0

        val docsToRender = when (config.scope) {
            BlueprintPdfScope.SINGLE_DELIVERABLE -> listOf(selected)
            BlueprintPdfScope.FULL_EXECUTIVE_PACK_A_TO_R -> allDeliverables
            BlueprintPdfScope.DIAGRAMS_COMPENDIUM -> allDeliverables.filter {
                it.id.code in setOf("C", "D", "M", "P", "R")
            }
        }

        val bannerPaint = Paint().apply { color = NAVY_HEX; style = Paint.Style.FILL }
        val goldPaint = Paint().apply { color = GOLD_HEX; style = Paint.Style.FILL }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subBannerPaint = Paint().apply {
            color = 0xFFDCE7FF.toInt()
            textSize = 9.5f
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = NAVY_HEX
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = SLATE_DARK
            textSize = 9.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = SLATE_MUTED
            textSize = 8.5f
            isAntiAlias = true
        }
        val codeBgPaint = Paint().apply { color = CODE_BG; style = Paint.Style.FILL }
        val codeTextPaint = Paint().apply {
            color = SLATE_DARK
            textSize = 7.8f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val watermarkPaint = Paint().apply {
            color = 0x120A2463
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        docsToRender.forEach { doc ->
            pageNum++
            val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()
            var page = pdf.startPage(pageInfo)
            var canvas = page.canvas

            fun drawHeaderAndWatermark() {
                if (config.sovereignWatermark) {
                    canvas.save()
                    canvas.rotate(-28f, pageW / 2f, pageH / 2f)
                    canvas.drawText("LHSE SOVEREIGN BLUEPRINT", pageW * 0.14f, pageH * 0.54f, watermarkPaint)
                    canvas.restore()
                }
                canvas.drawRect(0f, 0f, pageW.toFloat(), 72f, bannerPaint)
                canvas.drawRect(0f, 72f, pageW.toFloat(), 76f, goldPaint)
                canvas.drawText(
                    "LHSE SMART-OFFICE-COMPLEX • PHASE 0 DELIVERABLE ${doc.id.code}",
                    margin,
                    28f,
                    subBannerPaint
                )
                val headerTitle = if (config.bilingualHeader) {
                    "${doc.id.title.en} (${doc.id.title.lo})"
                } else {
                    doc.id.title.get(lang)
                }
                canvas.drawText(headerTitle.take(66), margin, 50f, titlePaint)
                canvas.drawText(
                    "Category: ${doc.id.category.en}  |  Version: ${doc.version}  |  Page $pageNum",
                    margin,
                    65f,
                    subBannerPaint
                )
            }

            fun drawFooter() {
                canvas.drawText(
                    "Lao State Enterprise Holding (LHSE) • Phase 0 Architecture Specification • Confidential",
                    margin,
                    pageH - 18f,
                    mutedPaint
                )
            }

            drawHeaderAndWatermark()
            drawFooter()

            var y = 96f

            fun ensureSpace(needed: Float) {
                if (y + needed > pageH - 36f) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                    canvas = page.canvas
                    drawHeaderAndWatermark()
                    drawFooter()
                    y = 96f
                }
            }

            // Executive Summary
            canvas.drawText("EXECUTIVE SUMMARY", margin, y, headingPaint)
            y += 14f
            wrapText(doc.executiveSummary.get(lang), bodyPaint, contentW).forEach { line ->
                ensureSpace(14f)
                canvas.drawText(line, margin, y, bodyPaint)
                y += 12.5f
            }
            y += 8f

            // Optional Vector Diagram Block
            if (config.includeDiagrams) {
                ensureSpace(94f)
                val box = RectF(margin, y, margin + contentW, y + 82f)
                canvas.drawRoundRect(box, 8f, 8f, bannerPaint)
                canvas.drawText(
                    "ARCHITECTURAL DIAGRAM — DELIVERABLE ${doc.id.code} (${doc.id.category.en.uppercase()})",
                    margin + 12f,
                    y + 18f,
                    subBannerPaint
                )
                val tiers = listOf("Client Tier", "API / RBAC", "Workflow / Core", "PostgreSQL 16")
                val nodeW = (contentW - 48f) / tiers.size
                val nodePaint = Paint().apply { color = EMERALD_HEX; style = Paint.Style.FILL }
                val nodeTextPaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 8.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                tiers.forEachIndexed { idx, label ->
                    val nx = margin + 12f + idx * (nodeW + 8f)
                    val rect = RectF(nx, y + 32f, nx + nodeW, y + 66f)
                    canvas.drawRoundRect(rect, 5f, 5f, if (idx % 2 == 0) goldPaint else nodePaint)
                    canvas.drawText(label, nx + 8f, y + 52f, nodeTextPaint)
                }
                y += 96f
            }

            // Sections (rendered in concise mode when exporting all 18 docs or full in single mode)
            val sectionsToPrint = if (config.scope == BlueprintPdfScope.DIAGRAMS_COMPENDIUM) {
                doc.sections.take(1)
            } else {
                doc.sections
            }

            sectionsToPrint.forEach { sec ->
                ensureSpace(28f)
                canvas.drawText(sec.heading, margin, y, headingPaint)
                y += 13f
                wrapText(sec.summary, bodyPaint, contentW).forEach { line ->
                    ensureSpace(13f)
                    canvas.drawText(line, margin, y, bodyPaint)
                    y += 12f
                }
                sec.bullets.forEach { bullet ->
                    wrapText("• $bullet", bodyPaint, contentW - 10f).forEach { line ->
                        ensureSpace(13f)
                        canvas.drawText(line, margin + 8f, y, bodyPaint)
                        y += 12f
                    }
                }
                if (config.includeCodeBlocks && sec.codeBlock != null && config.scope == BlueprintPdfScope.SINGLE_DELIVERABLE) {
                    val codeLines = sec.codeBlock.lines().take(16)
                    val boxH = codeLines.size * 10.5f + 16f
                    ensureSpace(boxH + 8f)
                    canvas.drawRoundRect(
                        RectF(margin, y, margin + contentW, y + boxH),
                        6f,
                        6f,
                        codeBgPaint
                    )
                    var cy = y + 12f
                    codeLines.forEach { cl ->
                        canvas.drawText(cl.take(92), margin + 8f, cy, codeTextPaint)
                        cy += 10.5f
                    }
                    y += boxH + 8f
                }
                y += 6f
            }

            pdf.finishPage(page)
        }

        val out = ByteArrayOutputStream()
        pdf.writeTo(out)
        pdf.close()
        return out.toByteArray() to pageNum
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun sha256Short(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.take(6).joinToString("") { "%02x".format(it) }.uppercase()
    }
}
