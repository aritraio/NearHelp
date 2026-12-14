package com.example.nearhelp.ui.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearhelp.data.api.models.AiChatMessageUiModel
import com.example.nearhelp.data.api.models.CitationDto
import com.example.nearhelp.data.api.models.ClinicalHandoverSummaryDto
import com.example.nearhelp.data.api.models.ContraindicationAlertDto
import com.example.nearhelp.data.api.models.GroundedProtocolDto
import com.example.nearhelp.data.repository.IAiAgentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatHistorySession(
  val id: String,
  val title: String,
  val snippet: String,
  val timestamp: String,
  val group: String,
  val messages: List<AiChatMessageUiModel> = emptyList()
)

fun defaultChatHistory(): List<ChatHistorySession> = emptyList()

data class AiCrisisAssistantUiState(
  val sessionId: String = "DEMO-SESSION-001",
  val activeThreadId: String? = null,
  val conditionId: String = "cardiac_arrest",
  val protocol: GroundedProtocolDto? = null,
  val protocols: List<GroundedProtocolDto> = emptyList(),
  val completedSteps: List<Int> = emptyList(),
  val completedStepsMap: Map<String, Set<Int>> = emptyMap(),
  val currentStepIndex: Int = 0,
  val chatMessages: List<AiChatMessageUiModel> = emptyList(),
  val activeContraindication: ContraindicationAlertDto? = null,
  val isChatDrawerOpen: Boolean = false,
  val isHistorySidePanelOpen: Boolean = false,
  val isHandoverModalOpen: Boolean = false,
  val handoverSummary: ClinicalHandoverSummaryDto? = null,
  val isLoading: Boolean = false,
  val error: String? = null,
  val chatHistory: List<ChatHistorySession> = defaultChatHistory(),
  val quickQuestions: List<String> = listOf(
    "Can I give water or oral medicine?",
    "How deep should chest compressions be?",
    "When and how do I use the AED?",
    "What if ribs crack during CPR?",
    "Am I legally protected if I help?"
  )
)

class AiCrisisAssistantViewModel(
  private val repository: IAiAgentRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(AiCrisisAssistantUiState())
  val uiState: StateFlow<AiCrisisAssistantUiState> = _uiState.asStateFlow()

  private var initializationRequest: Pair<String, String>? = null
  private var initializationJob: Job? = null
  private val inFlightThreads = mutableSetOf<String>()
  private var lastFailedRequest: FailedChatRequest? = null

  private data class FailedChatRequest(
    val threadId: String,
    val text: String,
    val imageBase64: String?,
    val emergencyDescription: String?,
    val messagesWithUser: List<AiChatMessageUiModel>,
    val timestamp: String
  )

  fun initialize(conditionId: String = "cardiac_arrest", sessionId: String = "DEMO-SESSION-001") {
    val request = conditionId to sessionId
    // Returning to a composed tab must not reload or replace the user's selected protocol.
    if (initializationRequest == request) return
    initializationRequest = request
    initializationJob?.cancel()
    _uiState.update { it.copy(conditionId = conditionId, sessionId = sessionId, isLoading = true) }
    initializationJob = viewModelScope.launch {
      val all = repository.getAllProtocols()
      val activeProto = if (conditionId == "general_emergency") null else all.firstOrNull { it.conditionId == conditionId } ?: all.firstOrNull() ?: repository.getProtocol(conditionId)
      _uiState.update { state ->
        state.copy(
          protocols = all,
          protocol = activeProto,
          isLoading = false
        )
      }
    }.also { job ->
      job.invokeOnCompletion { cause ->
        if (cause != null && initializationRequest == request) {
          initializationRequest = null
          _uiState.update { it.copy(isLoading = false) }
        }
      }
    }
  }

  fun toggleStep(stepNumber: Int) {
    val activeCond = _uiState.value.conditionId
    toggleStep(activeCond, stepNumber)
  }

  fun toggleStep(conditionId: String, stepNumber: Int) {
    _uiState.update { state ->
      val currentSet = state.completedStepsMap[conditionId] ?: emptySet()
      val updatedSet = if (currentSet.contains(stepNumber)) {
        currentSet - stepNumber
      } else {
        currentSet + stepNumber
      }
      val updatedMap = state.completedStepsMap + (conditionId to updatedSet)
      val legacyCompleted = if (conditionId == state.conditionId) updatedSet.toList() else state.completedSteps
      val nextIdx = minOf(updatedSet.size, (state.protocol?.steps?.size ?: 1) - 1)
      state.copy(
        completedStepsMap = updatedMap,
        completedSteps = legacyCompleted,
        currentStepIndex = nextIdx
      )
    }
  }

  fun selectProtocol(conditionId: String) {
    val found = _uiState.value.protocols.firstOrNull { it.conditionId == conditionId }
    if (found != null) {
      val questions = (repository as? com.example.nearhelp.data.repository.AiAgentRepository)?.getQuickQuestionsForCondition(conditionId)
      _uiState.update { state ->
        state.copy(
          conditionId = conditionId,
          protocol = found,
          quickQuestions = questions ?: state.quickQuestions
        )
      }
    }
  }

  fun setChatDrawerOpen(isOpen: Boolean) {
    if (!isOpen) {
      closeChatDrawer()
    } else {
      _uiState.update { it.copy(isChatDrawerOpen = true) }
    }
  }

  fun closeChatDrawer() {
    _uiState.update { state ->
      val updatedHistory = if (state.chatMessages.isNotEmpty() && state.activeThreadId != null) {
        updateHistoryWithThread(
          history = state.chatHistory,
          threadId = state.activeThreadId,
          messages = state.chatMessages,
          timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        )
      } else {
        state.chatHistory
      }
      state.copy(
        isChatDrawerOpen = false,
        activeThreadId = null,
        chatMessages = emptyList(),
        chatHistory = updatedHistory
      )
    }
  }

  fun setHistorySidePanelOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isHistorySidePanelOpen = isOpen) }
  }

  fun loadChatSession(session: ChatHistorySession) {
    lastFailedRequest = null
    _uiState.update {
      it.copy(
        activeThreadId = session.id,
        chatMessages = session.messages,
        error = null,
        activeContraindication = null,
        isLoading = session.id in inFlightThreads,
        isHistorySidePanelOpen = false,
        isChatDrawerOpen = true
      )
    }
  }

  fun startNewChat() {
    lastFailedRequest = null
    val defaultQuestions = (repository as? com.example.nearhelp.data.repository.AiAgentRepository)
      ?.getQuickQuestionsForCondition(_uiState.value.conditionId)
      ?: AiCrisisAssistantUiState().quickQuestions
    _uiState.update {
      it.copy(
        activeThreadId = null,
        chatMessages = emptyList(),
        error = null,
        activeContraindication = null,
        isLoading = false,
        quickQuestions = defaultQuestions,
        isHistorySidePanelOpen = false,
        isChatDrawerOpen = true
      )
    }
  }

  fun deleteChatSession(threadId: String) {
    if (lastFailedRequest?.threadId == threadId) lastFailedRequest = null
    _uiState.update { state ->
      val updatedHistory = state.chatHistory.filterNot { it.id == threadId }
      val isCurrent = state.activeThreadId == threadId
      state.copy(
        chatHistory = updatedHistory,
        chatMessages = if (isCurrent) emptyList() else state.chatMessages,
        activeThreadId = if (isCurrent) null else state.activeThreadId,
        error = if (isCurrent) null else state.error,
        activeContraindication = if (isCurrent) null else state.activeContraindication,
        isLoading = if (isCurrent) false else state.isLoading
      )
    }
  }

  fun dismissContraindication() {
    _uiState.update { it.copy(activeContraindication = null) }
  }

  fun clearChatError() {
    _uiState.update { it.copy(error = null) }
  }

  fun retryLastChatMessage() {
    val failed = lastFailedRequest ?: return
    if (failed.threadId in inFlightThreads) return
    dispatchChatRequest(failed)
  }

  private fun updateHistoryWithThread(
    history: List<ChatHistorySession>,
    threadId: String,
    messages: List<AiChatMessageUiModel>,
    timestamp: String
  ): List<ChatHistorySession> {
    if (messages.isEmpty()) return history
    val firstUserMsg = messages.firstOrNull { it.isUser }?.text ?: messages.first().text
    val title = firstUserMsg.take(36).let { if (it.length >= 36) "$it..." else it }
    val snippet = messages.lastOrNull()?.text?.take(60) ?: ""
    val existing = history.firstOrNull { it.id == threadId }
    val group = existing?.group ?: "Today"
    val updatedSession = ChatHistorySession(
      id = threadId,
      title = existing?.title ?: title,
      snippet = snippet,
      timestamp = "Today, $timestamp",
      group = group,
      messages = messages
    )
    val remaining = history.filterNot { it.id == threadId }
    return listOf(updatedSession) + remaining
  }

  fun sendChatMessage(text: String, imageBase64: String? = null, emergencyDescription: String? = null) {
    if (text.isBlank()) return

    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val nowStr = timeFormat.format(Date())

    val currentState = _uiState.value
    val initialUuidSession = currentState.sessionId.takeIf {
      runCatching { java.util.UUID.fromString(it) }.isSuccess &&
        currentState.chatHistory.none { history -> history.id == it }
    }
    val threadId = currentState.activeThreadId ?: initialUuidSession ?: "thread-${java.util.UUID.randomUUID()}"

    val userMsg = AiChatMessageUiModel(
      id = "user-${java.util.UUID.randomUUID()}",
      isUser = true,
      senderName = "Bystander",
      text = text,
      timestamp = nowStr
    )

    val updatedMessages = currentState.chatMessages + userMsg
    val pending = FailedChatRequest(
      threadId = threadId,
      text = text,
      imageBase64 = imageBase64,
      emergencyDescription = emergencyDescription,
      messagesWithUser = updatedMessages,
      timestamp = nowStr
    )
    _uiState.update {
      it.copy(
        activeThreadId = threadId,
        isChatDrawerOpen = true,
        chatMessages = updatedMessages,
        error = null,
        chatHistory = updateHistoryWithThread(it.chatHistory, threadId, updatedMessages, nowStr)
      )
    }
    dispatchChatRequest(pending)
  }

  private fun dispatchChatRequest(request: FailedChatRequest) {
    val threadId = request.threadId
    lastFailedRequest = null
    inFlightThreads.add(threadId)
    _uiState.update { state ->
      state.copy(
        isLoading = state.activeThreadId == threadId || state.isLoading,
        error = if (state.activeThreadId == threadId) null else state.error
      )
    }

    viewModelScope.launch {
      try {
        val question = request.emergencyDescription?.trim()?.takeIf(String::isNotBlank)?.let {
          "Reported medical emergency: ${it.take(1000)}\n\nUser question: ${request.text}"
        } ?: request.text
        val inputText = if (request.imageBase64 == null) question else {
          val imageDescription = repository.describeImage(request.imageBase64).getOrThrow()
          "$question\n\nImage description from automated analysis (may be inaccurate): $imageDescription"
        }
        val response = repository.chatWithAgent(
          sessionId = threadId,
          text = inputText,
          currentStepIndex = _uiState.value.currentStepIndex,
          completedSteps = _uiState.value.completedSteps
        )

        val responseTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val aiMsg = AiChatMessageUiModel(
          id = "ai-${java.util.UUID.randomUUID()}",
          isUser = false,
          senderName = "NearHelp Emergency Agent",
          text = response.replyText,
          timestamp = responseTime,
          highlightBadge = response.highlightText,
          citations = response.citations,
          contraindications = response.contraindications
        )

        val finalMessages = request.messagesWithUser + aiMsg
        inFlightThreads.remove(threadId)
        _uiState.update { state ->
          val stillLoading = state.activeThreadId != null && state.activeThreadId in inFlightThreads
          if (state.activeThreadId == threadId) {
            state.copy(
              chatMessages = finalMessages,
              activeContraindication = response.contraindications.firstOrNull(),
              quickQuestions = if (response.suggestedQuickQuestions.isNotEmpty()) response.suggestedQuickQuestions else state.quickQuestions,
              isLoading = stillLoading,
              chatHistory = updateHistoryWithThread(state.chatHistory, threadId, finalMessages, responseTime)
            )
          } else {
            state.copy(
              isLoading = stillLoading,
              chatHistory = updateHistoryWithThread(state.chatHistory, threadId, finalMessages, responseTime)
            )
          }
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        inFlightThreads.remove(threadId)
        throw e
      } catch (e: Exception) {
        inFlightThreads.remove(threadId)
        lastFailedRequest = request
        _uiState.update { state ->
          val stillLoading = state.activeThreadId != null && state.activeThreadId in inFlightThreads
          if (state.activeThreadId == threadId) {
            state.copy(
              isLoading = stillLoading,
              error = e.message ?: "Your message could not be processed. Please try again."
            )
          } else {
            state.copy(isLoading = stillLoading)
          }
        }
      }
    }
  }

  fun requestHandover() {
    _uiState.update { it.copy(isLoading = true) }
    viewModelScope.launch {
      val handover = repository.generateHandover(_uiState.value.sessionId)
      _uiState.update { it.copy(handoverSummary = handover, isHandoverModalOpen = true, isLoading = false) }
    }
  }

  fun dismissHandoverModal() {
    _uiState.update { it.copy(isHandoverModalOpen = false) }
  }

  override fun onCleared() {
    super.onCleared()
  }
}
