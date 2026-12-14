package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EaAuditReport
import com.example.data.EaTelemetrySnapshot
import com.example.data.EnterpriseArchitectureAiRepository
import com.example.model.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "EaAiViewModel"

sealed interface EaAuditUiState {
    data object Idle : EaAuditUiState
    data object Loading : EaAuditUiState
    data class Success(val report: EaAuditReport) : EaAuditUiState
    data class Error(val message: String) : EaAuditUiState
}

data class EaChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelTag: String? = null
)

data class EaArchitectUiState(
    val auditState: EaAuditUiState = EaAuditUiState.Idle,
    val chatMessages: List<EaChatMessage> = emptyList(),
    val streamingReply: String? = null,
    val isChatGenerating: Boolean = false,
    val chatErrorMessage: String? = null,
    val activeModelName: String = "gemini-4-hydrogen"
)

class EnterpriseArchitectureAiViewModel(
    private val repository: EnterpriseArchitectureAiRepository = EnterpriseArchitectureAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EaArchitectUiState())
    val uiState: StateFlow<EaArchitectUiState> = _uiState.asStateFlow()

    fun runEnterpriseArchitectureAudit(
        snapshot: EaTelemetrySnapshot,
        language: AppLanguage
    ) {
        if (_uiState.value.auditState is EaAuditUiState.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(auditState = EaAuditUiState.Loading) }
            try {
                val report = repository.runStructuredEaAudit(snapshot, language)
                _uiState.update {
                    it.copy(
                        auditState = EaAuditUiState.Success(report),
                        activeModelName = report.modelUsed
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "EA audit timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        auditState = EaAuditUiState.Error(
                            if (language == AppLanguage.LO)
                                "ການວິເຄາະ AI ໝົດເວລາ. ກະລຸນາລອງກົດວິເຄາະໃໝ່."
                            else
                                "Architecture audit timed out after retry. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "EA structured audit failed", e)
                _uiState.update {
                    it.copy(
                        auditState = EaAuditUiState.Error(
                            e.localizedMessage ?: "Enterprise Architecture AI audit failed."
                        )
                    )
                }
            }
        }
    }

    fun sendEaQuestion(
        question: String,
        snapshot: EaTelemetrySnapshot,
        language: AppLanguage
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _uiState.value.isChatGenerating) return

        val existingHistory = _uiState.value.chatMessages.map { msg ->
            (if (msg.isUser) "user" else "model") to msg.text
        }

        val userMsg = EaChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                streamingReply = null,
                isChatGenerating = true,
                chatErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val (replyText, modelUsed) = repository.streamEaConsultation(
                    history = existingHistory,
                    userMessage = trimmed,
                    snapshot = snapshot,
                    language = language,
                    onChunk = { accumulated, activeModel ->
                        _uiState.update {
                            it.copy(
                                streamingReply = accumulated,
                                activeModelName = activeModel
                            )
                        }
                    }
                )
                if (replyText.isNotBlank()) {
                    val aiMsg = EaChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = replyText,
                        modelTag = modelUsed
                    )
                    _uiState.update {
                        it.copy(
                            chatMessages = it.chatMessages + aiMsg,
                            streamingReply = null,
                            isChatGenerating = false,
                            activeModelName = modelUsed
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            streamingReply = null,
                            isChatGenerating = false,
                            chatErrorMessage = "Model returned an empty response."
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "EA chat streaming timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        streamingReply = null,
                        isChatGenerating = false,
                        chatErrorMessage = if (language == AppLanguage.LO)
                            "ການຕອບກັບ AI ໝົດເວລາ. ກະລຸນາລອງໃໝ່."
                        else
                            "AI consultation timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "EA consultation streaming failed", e)
                _uiState.update {
                    it.copy(
                        streamingReply = null,
                        isChatGenerating = false,
                        chatErrorMessage = e.localizedMessage ?: "EA AI consultation failed."
                    )
                }
            }
        }
    }

    fun clearChat() {
        _uiState.update {
            it.copy(
                chatMessages = emptyList(),
                streamingReply = null,
                chatErrorMessage = null
            )
        }
    }
}
