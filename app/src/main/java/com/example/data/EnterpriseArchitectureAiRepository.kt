package com.example.data

import android.util.Log
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "EaAiRepository"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class EaTelemetrySnapshot(
    val activeRoleLabel: String,
    val syncedModulesCount: Int,
    val totalModules: Int = 19,
    val pendingWritesCount: Int,
    val isCloudOnline: Boolean,
    val cloudflareEdgeStatus: String,
    val cloudflareColo: String,
    val executiveRestrictedModulesCount: Int,
    val pendingApprovalsCount: Int,
    val activeRisksCount: Int,
    val openVulnerabilitiesCount: Int,
    val budgetRemainingMlak: Double,
    val isDarkMode: Boolean
)

data class EaLayerAssessment(
    val layerName: String,
    val score: Int,
    val status: String,
    val keyFinding: String,
    val actionItem: String
)

data class EaUxRecommendation(
    val title: String,
    val targetArea: String,
    val priority: String,
    val impactSummary: String
)

data class EaAuditReport(
    val overallScore: Int,
    val maturityLevel: String,
    val executiveSummary: String,
    val layers: List<EaLayerAssessment>,
    val uxRecommendations: List<EaUxRecommendation>,
    val modelUsed: String
)

/**
 * Real Firebase AI Logic (`Firebase.ai`) repository powering LHSE's Enterprise Architecture AI.
 * Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic split-timeout failover to
 * `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) on transient availability failures.
 */
class EnterpriseArchitectureAiRepository {

    private val eaSystemInstruction: Content = content {
        text(
            "You are the Principal Enterprise Architect & Executive UX/UI Design Director for " +
                "LHSE (Lao Holding State Enterprise) SMART-OFFICE-COMPLEX. " +
                "The platform integrates 19 enterprise modules across 5 departments, backed by " +
                "Cloud Firestore (RBAC security rules + 11x19 visual matrix), Cloudflare Workers " +
                "edge caching & RS256 Auth proxy, and Jetpack Compose Material 3 mobile UX. " +
                "Provide concrete, concise, board-ready TOGAF 10 architecture advice and modern " +
                "mobile UX/UI layout guidance. Match the requested output language strictly."
        )
    }

    private val auditSchema: Schema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Overall EA maturity score from 0 to 100"),
            "maturityLevel" to Schema.string(description = "Short maturity level label e.g. Optimized, Managed, Defined"),
            "executiveSummary" to Schema.string(description = "2-3 sentence executive summary of EA & UX posture"),
            "layers" to Schema.array(
                description = "Exactly 4 TOGAF layers: Business, Data, Application, Technology",
                items = Schema.obj(
                    properties = mapOf(
                        "layerName" to Schema.string(description = "Layer name: Business, Data, Application, or Technology"),
                        "score" to Schema.integer(description = "Score from 0 to 100"),
                        "status" to Schema.string(description = "OPTIMAL, STRONG, or ATTENTION"),
                        "keyFinding" to Schema.string(description = "Concise 1-sentence finding"),
                        "actionItem" to Schema.string(description = "Concise 1-sentence concrete recommendation")
                    )
                )
            ),
            "uxRecommendations" to Schema.array(
                description = "3 concrete modern UX/UI & layout improvements for LHSE mobile enterprise workspace",
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short recommendation title"),
                        "targetArea" to Schema.string(description = "Target screen or module area"),
                        "priority" to Schema.string(description = "HIGH, MEDIUM, or QUICK WIN"),
                        "impactSummary" to Schema.string(description = "Concise 1-2 sentence UX impact description")
                    )
                )
            )
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = eaSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createAuditModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = eaSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = auditSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private val primaryAuditModel by lazy {
        createAuditModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackAuditModel by lazy {
        createAuditModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (model: GenerativeModel, modelLabel: String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                block(primary, PRIMARY_MODEL_NAME)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            block(fallback, FALLBACK_MODEL_NAME)
        }
    }

    /**
     * Streams a structured TOGAF 4-layer Enterprise Architecture & UX Modernization Audit JSON response.
     */
    suspend fun runStructuredEaAudit(
        snapshot: EaTelemetrySnapshot,
        language: AppLanguage
    ): EaAuditReport {
        val langInstruction = if (language == AppLanguage.LO) {
            "Respond strictly in natural, professional Lao language (ພາສາລາວ) for all text fields, keeping status codes (OPTIMAL/STRONG/ATTENTION) and priority codes (HIGH/MEDIUM/QUICK WIN) in English."
        } else {
            "Respond strictly in concise, executive English."
        }

        val prompt = buildString {
            appendLine("Conduct a live TOGAF 10 Enterprise Architecture & Mobile UX/UI Audit for LHSE SMART-OFFICE-COMPLEX.")
            appendLine(langInstruction)
            appendLine("Live Platform Telemetry:")
            appendLine("- Active User Role: ${snapshot.activeRoleLabel}")
            appendLine("- Cloud Firestore Modules Synced: ${snapshot.syncedModulesCount}/${snapshot.totalModules} (Online=${snapshot.isCloudOnline}, PendingWrites=${snapshot.pendingWritesCount})")
            appendLine("- Cloudflare Workers Edge Gateway: Status=${snapshot.cloudflareEdgeStatus}, PoP=${snapshot.cloudflareColo}")
            appendLine("- Zero-Trust RBAC Policy: ${snapshot.executiveRestrictedModulesCount} executive-restricted modules enforced")
            appendLine("- Pending Executive Approvals: ${snapshot.pendingApprovalsCount}")
            appendLine("- Active ERM Risks: ${snapshot.activeRisksCount}, Open Cyber CVEs: ${snapshot.openVulnerabilitiesCount}")
            appendLine("- Remaining Enterprise Budget: ${"%.0f".format(snapshot.budgetRemainingMlak)}M LAK")
            appendLine("- Active Visual Theme: ${if (snapshot.isDarkMode) "Dark Obsidian Sovereign" else "Light Executive Sovereign"}")
        }

        val (jsonString, usedModel) = runWithFallback(
            primary = primaryAuditModel,
            fallback = fallbackAuditModel
        ) { model, label ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString() to label
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Enterprise Architecture AI returned an empty structured response.")
        }

        val root = JSONObject(jsonString)
        val layersArr = root.optJSONArray("layers")
        val layers = buildList {
            if (layersArr != null) {
                for (i in 0 until layersArr.length()) {
                    val obj = layersArr.getJSONObject(i)
                    add(
                        EaLayerAssessment(
                            layerName = obj.optString("layerName", "Layer ${i + 1}"),
                            score = obj.optInt("score", 80).coerceIn(0, 100),
                            status = obj.optString("status", "STRONG").uppercase(),
                            keyFinding = obj.optString("keyFinding", ""),
                            actionItem = obj.optString("actionItem", "")
                        )
                    )
                }
            }
        }

        val uxArr = root.optJSONArray("uxRecommendations")
        val uxRecs = buildList {
            if (uxArr != null) {
                for (i in 0 until uxArr.length()) {
                    val obj = uxArr.getJSONObject(i)
                    add(
                        EaUxRecommendation(
                            title = obj.optString("title", "UX Enhancement"),
                            targetArea = obj.optString("targetArea", "Dashboard"),
                            priority = obj.optString("priority", "HIGH").uppercase(),
                            impactSummary = obj.optString("impactSummary", "")
                        )
                    )
                }
            }
        }

        return EaAuditReport(
            overallScore = root.optInt("overallScore", 84).coerceIn(0, 100),
            maturityLevel = root.optString("maturityLevel", "Managed"),
            executiveSummary = root.optString("executiveSummary", ""),
            layers = layers,
            uxRecommendations = uxRecs,
            modelUsed = usedModel
        )
    }

    /**
     * Streams a multi-turn Enterprise Architecture & UX consultation reply via Gemini.
     */
    suspend fun streamEaConsultation(
        history: List<Pair<String, String>>,
        userMessage: String,
        snapshot: EaTelemetrySnapshot,
        language: AppLanguage,
        onChunk: (accumulatedText: String, modelUsed: String) -> Unit
    ): Pair<String, String> {
        val chatHistory = history.takeLast(8).map { (role, text) ->
            content(role) { text(text) }
        }
        val contextualMessage = buildString {
            appendLine("[Context: Role=${snapshot.activeRoleLabel}, Synced=${snapshot.syncedModulesCount}/19, EdgeCF=${snapshot.cloudflareEdgeStatus}/${snapshot.cloudflareColo}, PendingApprovals=${snapshot.pendingApprovalsCount}, Risks=${snapshot.activeRisksCount}, Language=${if (language == AppLanguage.LO) "Lao (ພາສາລາວ)" else "English"}]")
            appendLine("Please respond concisely with clear bullet points in ${if (language == AppLanguage.LO) "Lao (ພາສາລາວ)" else "English"}.")
            append(userMessage)
        }

        return runWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel
        ) { model, label ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString(), label)
                }
            }
            accumulated.toString() to label
        }
    }
}
