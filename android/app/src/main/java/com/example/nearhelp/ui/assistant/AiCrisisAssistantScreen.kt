package com.example.nearhelp.ui.assistant

import android.content.ClipData
import android.content.ClipboardManager
import com.example.nearhelp.i18n.LocalizedText as Text
import com.example.nearhelp.i18n.uiText
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nearhelp.data.api.models.AiChatMessageUiModel
import com.example.nearhelp.ui.components.VictimBottomNavBar
import com.example.nearhelp.ui.components.VictimNavTab
import com.example.nearhelp.ui.design.*
import kotlinx.coroutines.delay

@Composable
fun AiCrisisAssistantScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit = onNavigateBack,
    onNavigateToMap: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: AiCrisisAssistantViewModel,
    conditionId: String = "cardiac_arrest",
    sessionId: String = "",
    showBottomBar: Boolean = true,
    modifier: Modifier = Modifier,
    isTabActive: Boolean = true,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf("home") }
    var chatClearTick by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(conditionId, sessionId) {
        viewModel.initialize(conditionId, sessionId.ifBlank { "consultation-${java.util.UUID.randomUUID()}" })
    }
    BackHandler(enabled = isTabActive && page != "home") { page = "home" }

    Column(modifier.fillMaxSize()) {
        if (page == "chat") {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .imePadding()
            ) {
                CareTopBar(
                    title = "AI conversation",
                    onBack = { page = "home" },
                    actions = {
                        if (state.chatHistory.isNotEmpty()) {
                            IconButton(onClick = { page = "history" }) {
                                Icon(
                                    Icons.Outlined.History,
                                    contentDescription = uiText("Your conversations"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                chatClearTick++
                                viewModel.startNewChat()
                            },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New chat", style = MaterialTheme.typography.labelMedium)
                        }
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                CareAiConversation(
                    viewModel = viewModel,
                    fullScreen = true,
                    resetKey = chatClearTick,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        } else {
            CarePage(
                title = if (page == "home") null else when (page) {
                    "topics" -> "First-aid topics"
                    "protocol" -> "Emergency protocol"
                    "history" -> "Your conversations"
                    "handover" -> "Paramedic handover"
                    else -> "AI conversation"
                },
                onBack = if (page != "home") ({ page = "home" }) else null,
                modifier = Modifier.weight(1f),
            ) {
                when (page) {
                    "history" -> {
                        CareButton("New chat", { viewModel.startNewChat(); page = "chat" }, style = CareButtonStyle.PRIMARY, icon = Icons.Outlined.Add)
                        CareHeading("Your conversations")
                        if (state.chatHistory.isEmpty()) CareNote("No conversations yet", "Start a conversation to get help from the assistant.", Icons.Outlined.ChatBubbleOutline)
                        state.chatHistory.forEach { thread ->
                            ChatHistoryRow(
                                thread = thread,
                                onOpen = { viewModel.loadChatSession(thread); page = "chat" },
                                onDelete = { viewModel.deleteChatSession(thread.id) },
                            )
                        }
                    }
                    "handover" -> {
                        val report = state.handoverSummary
                        if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                        if (report == null) CareNote("Report not available", "Try generating the handover again.")
                        else {
                            CareHeading("Paramedic handover")
                            CareMuted("Report ${report.reportId}")
                            CareNote("Clinical summary", report.diagnosticSummary, Icons.Outlined.Description)
                            CareRow("Destination hospital", report.destinationHospital, Icons.Outlined.LocalHospital)
                            CareRow("Incident location", report.emergencyLocation, Icons.Outlined.LocationOn)
                            report.completedProtocolSteps.forEach { CareRow(it, icon = Icons.Outlined.CheckCircle) }
                        }
                        CareButton("Close report", { viewModel.dismissHandoverModal(); page = "protocol" }, style = CareButtonStyle.PRIMARY)
                    }
                    "protocol" -> {
                        EmergencyCallButton()
                        val protocol = state.protocol
                        if (protocol == null) CareNote("Loading protocol", "Please wait for first-aid guidance.")
                        else {
                            CareHeading(protocol.conditionLabel)
                            CareNote("AI-generated guidance", "Follow the emergency operator’s instructions.", Icons.Outlined.Info)
                            val completed = state.completedStepsMap[protocol.conditionId].orEmpty()
                            val step = protocol.steps.firstOrNull { it.stepNumber !in completed }
                            if (step == null) CareNote("All steps completed", icon = Icons.Outlined.CheckCircle)
                            else {
                                CareMuted("Step ${protocol.steps.indexOf(step) + 1} of ${protocol.steps.size}")
                                Text(step.title, style = MaterialTheme.typography.titleMedium)
                                Text(step.actionInstruction, style = MaterialTheme.typography.bodyLarge)
                                step.warningNote?.takeIf { it.isNotBlank() }?.let { CareNote("Precaution", it, Icons.Outlined.WarningAmber, error = true) }
                                CareButton("Mark step complete", { viewModel.toggleStep(protocol.conditionId, step.stepNumber) }, style = CareButtonStyle.PRIMARY, icon = Icons.Outlined.Check)
                            }
                            CareButton("Ask about this step", { page = "chat" }, icon = Icons.Outlined.ChatBubbleOutline)
                            protocol.citations.forEach { CareMuted("${it.authority} · ${it.section}") }
                            CareButton("View handover report", { viewModel.requestHandover(); page = "handover" }, style = CareButtonStyle.QUIET, icon = Icons.AutoMirrored.Outlined.Assignment)
                        }
                    }
                    "topics" -> {
                        CareHeading("First-aid topics")
                        state.protocols.forEach { protocol -> CareRow(protocol.conditionLabel, icon = Icons.AutoMirrored.Outlined.MenuBook) { viewModel.selectProtocol(protocol.conditionId); page = "protocol" } }
                    }
                    else -> {
                        CareHeading("How can I help?", "Ask about first aid or choose a topic.")
                        CareNote("AI guidance may be inaccurate", "For urgent help, call emergency services.")
                        if (state.chatMessages.isNotEmpty()) {
                            CareButton("Continue conversation", { page = "chat" }, style = CareButtonStyle.PRIMARY, icon = Icons.Outlined.ChatBubbleOutline)
                            CareButton("New chat", { viewModel.startNewChat(); page = "chat" }, style = CareButtonStyle.SECONDARY, icon = Icons.Outlined.Add)
                        } else {
                            CareButton("Start a conversation", { page = "chat" }, style = CareButtonStyle.PRIMARY, icon = Icons.Outlined.ChatBubbleOutline)
                        }
                        Text("First-aid topics", style = MaterialTheme.typography.titleMedium)
                        if (state.isLoading && state.protocols.isEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
                        state.protocols.take(4).forEach { protocol -> CareRow(protocol.conditionLabel, icon = Icons.AutoMirrored.Outlined.MenuBook) { viewModel.selectProtocol(protocol.conditionId); page = "protocol" } }
                        CareButton("View all ${state.protocols.size} topics", { page = "topics" }, style = CareButtonStyle.QUIET)
                        CareRow("Recent conversations", "Continue a previous conversation", Icons.Outlined.History) { page = "history" }
                    }
                }
            }
        }
        if (showBottomBar) {
            VictimBottomNavBar(
                VictimNavTab.CHAT,
                {
                    when (it) {
                        VictimNavTab.HOME -> onNavigateToHome()
                        VictimNavTab.CHAT -> {}
                        VictimNavTab.MAP -> onNavigateToMap()
                        VictimNavTab.PROFILE -> onNavigateToProfile()
                    }
                },
            )
        }
    }
}

@Composable
private fun ChatHistoryRow(
    thread: ChatHistorySession,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 66.dp)
                .clickable(onClick = onOpen)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.ChatBubbleOutline, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                androidx.compose.material3.Text(
                    thread.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = listOfNotNull(
                    thread.timestamp.takeIf { it.isNotBlank() },
                    thread.snippet.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    androidx.compose.material3.Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = uiText("Delete conversation"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** The same conversation is used in Assistant and inside an active incident; leaving the panel never clears it. */
@Composable
fun CareAiConversation(
    viewModel: AiCrisisAssistantViewModel,
    emergencyDescription: String? = null,
    fullScreen: Boolean = false,
    resetKey: Int = 0,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var message by rememberSaveable(state.activeThreadId, resetKey) { mutableStateOf("") }

    fun submitMessage() {
        val text = message.trim()
        if (text.isNotBlank() && !state.isLoading) {
            viewModel.sendChatMessage(text, emergencyDescription = emergencyDescription)
            message = ""
        }
    }

    if (fullScreen) {
        val listState = rememberLazyListState()
        val itemCount = (if (state.chatMessages.isEmpty()) 1 else state.chatMessages.size) +
            (if (state.isLoading) 1 else 0) +
            (if (state.error != null) 1 else 0)

        LaunchedEffect(state.chatMessages.size, state.isLoading, state.error) {
            if (itemCount > 0) {
                listState.animateScrollToItem(itemCount - 1)
            }
        }

        Column(modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.chatMessages.isEmpty()) {
                    item(key = "welcome") {
                        AiWelcomeCard(
                            quickQuestions = state.quickQuestions,
                            onQuestionClick = { q ->
                                viewModel.sendChatMessage(q, emergencyDescription = emergencyDescription)
                            },
                        )
                    }
                } else {
                    items(state.chatMessages, key = { it.id }) { msg ->
                        ChatMessageBubble(msg)
                    }
                }
                if (state.isLoading) {
                    item(key = "typing") { AiTypingBubble() }
                }
                state.error?.let { err ->
                    item(key = "error") {
                        ChatErrorBanner(
                            errorText = err,
                            onRetry = { viewModel.retryLastChatMessage() },
                            onDismiss = { viewModel.clearChatError() },
                        )
                    }
                }
            }

            if (state.chatMessages.isNotEmpty() && !state.isLoading && state.quickQuestions.isNotEmpty()) {
                QuickQuestionBar(
                    questions = state.quickQuestions,
                    onQuestionClick = { q ->
                        viewModel.sendChatMessage(q, emergencyDescription = emergencyDescription)
                    },
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ChatComposer(
                    value = message,
                    onValueChange = { message = it.take(4000) },
                    enabled = !state.isLoading,
                    onSend = ::submitMessage,
                )
                Text(
                    "AI guidance may be inaccurate. For urgent help, call emergency services.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.chatMessages.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            message = ""
                            viewModel.startNewChat()
                        },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 34.dp),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("New chat", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (state.chatMessages.isEmpty()) {
                AiWelcomeCard(
                    quickQuestions = state.quickQuestions,
                    onQuestionClick = { q ->
                        viewModel.sendChatMessage(q, emergencyDescription = emergencyDescription)
                    },
                )
            } else {
                state.chatMessages.forEach { msg ->
                    key(msg.id) {
                        ChatMessageBubble(msg)
                    }
                }
            }

            if (state.isLoading) {
                AiTypingBubble()
            }

            state.error?.let { err ->
                ChatErrorBanner(
                    errorText = err,
                    onRetry = { viewModel.retryLastChatMessage() },
                    onDismiss = { viewModel.clearChatError() },
                )
            }

            if (state.chatMessages.isNotEmpty() && !state.isLoading && state.quickQuestions.isNotEmpty()) {
                QuickQuestionBar(
                    questions = state.quickQuestions,
                    onQuestionClick = { q ->
                        viewModel.sendChatMessage(q, emergencyDescription = emergencyDescription)
                    },
                    contentPadding = PaddingValues(0.dp),
                )
            }

            ChatComposer(
                value = message,
                onValueChange = { message = it.take(4000) },
                enabled = !state.isLoading,
                onSend = ::submitMessage,
            )

            Text(
                "AI guidance may be inaccurate. For urgent help, call emergency services.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AiWelcomeCard(
    quickQuestions: List<String>,
    onQuestionClick: (String) -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = c.surfaceContainer,
        border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(c.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.HealthAndSafety, null, tint = c.primary, modifier = Modifier.size(20.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("NearHelp AI", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    Text(
                        "Ask about first aid, symptoms, or emergency steps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                    )
                }
            }
            Text(
                "I’m here to help. Tell me what’s happening.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.onSurface,
            )
            if (quickQuestions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Suggested questions",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurfaceVariant,
                    )
                    quickQuestions.take(4).forEach { question ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = c.background,
                            border = BorderStroke(1.dp, c.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onQuestionClick(question) },
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                androidx.compose.material3.Text(
                                    question,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = c.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickQuestionBar(
    questions: List<String>,
    onQuestionClick: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
) {
    val c = MaterialTheme.colorScheme
    LazyRow(
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(questions) { question ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.surfaceContainer,
                border = BorderStroke(1.dp, c.outlineVariant),
                modifier = Modifier.clip(RoundedCornerShape(18.dp)).clickable { onQuestionClick(question) },
            ) {
                androidx.compose.material3.Text(
                    question,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatComposer(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val canSend = enabled && value.isNotBlank()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surfaceContainer)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(24.dp))
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .weight(1f)
                .heightIn(min = 40.dp)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    "Ask about first aid or symptoms…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                maxLines = 5,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        IconButton(
            onClick = onSend,
            enabled = canSend,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (canSend) c.primary else c.outlineVariant.copy(alpha = 0.5f)),
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.Send,
                contentDescription = uiText("Send message"),
                tint = if (canSend) c.onPrimary else c.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun AiTypingBubble() {
    val c = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "ai_typing")
    val dotAlpha1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "dot1",
    )
    val dotAlpha2 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, delayMillis = 160), RepeatMode.Reverse),
        label = "dot2",
    )
    val dotAlpha3 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, delayMillis = 320), RepeatMode.Reverse),
        label = "dot3",
    )

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
            color = c.surfaceContainer,
            border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.7f)),
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.HealthAndSafety, null, tint = c.primary, modifier = Modifier.size(16.dp))
                Text("Thinking…", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(dotAlpha1, dotAlpha2, dotAlpha3).forEach { alpha ->
                        Box(
                            Modifier
                                .size(6.dp)
                                .alpha(alpha)
                                .clip(CircleShape)
                                .background(c.primary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatErrorBanner(
    errorText: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = c.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.ErrorOutline, null, tint = c.error, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Could not process your message", style = MaterialTheme.typography.titleSmall, color = c.onErrorContainer)
                    androidx.compose.material3.Text(errorText, style = MaterialTheme.typography.bodySmall, color = c.onErrorContainer)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Dismiss", color = c.onErrorContainer)
                }
                TextButton(onClick = onRetry) {
                    Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp), tint = c.error)
                    Spacer(Modifier.width(4.dp))
                    Text("Retry", color = c.error, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(msg: AiChatMessageUiModel) {
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val maxBubbleWidth = maxWidth * if (msg.isUser) 0.82f else 0.92f
        if (msg.isUser) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
                    color = c.primary,
                    contentColor = c.onPrimary,
                    modifier = Modifier.widthIn(max = maxBubbleWidth),
                ) {
                    Column(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        androidx.compose.material3.Text(
                            text = formatInlineMarkdown(msg.text),
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                            color = c.onPrimary,
                        )
                        if (msg.timestamp.isNotBlank()) {
                            androidx.compose.material3.Text(
                                text = msg.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onPrimary.copy(alpha = 0.78f),
                                modifier = Modifier.align(Alignment.End),
                            )
                        }
                    }
                }
            }
        } else {
            val parsed = remember(msg.text) { parseChatMessage(msg.text, extractSources = true) }
            val codeBg = c.outlineVariant.copy(alpha = 0.35f)
            val combinedSources = remember(msg.citations, parsed.inlineSources) {
                val structured = msg.citations.map { citation ->
                    listOf(citation.authority, citation.section)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { citation.source }
                }.filter { it.isNotBlank() }
                (structured + parsed.inlineSources).distinct()
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                    color = c.surfaceContainer,
                    border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.widthIn(max = maxBubbleWidth),
                ) {
                    Column(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Outlined.HealthAndSafety, null, tint = c.primary, modifier = Modifier.size(16.dp))
                            Text("NearHelp AI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = c.primary)
                            Spacer(Modifier.weight(1f))
                            if (msg.timestamp.isNotBlank()) {
                                androidx.compose.material3.Text(
                                    msg.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant,
                                )
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("NearHelp AI", msg.text))
                                        copied = true
                                    }
                                    .padding(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = uiText(if (copied) "Copied" else "Copy response"),
                                    tint = if (copied) c.primary else c.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }

                        msg.highlightBadge?.takeIf { it.isNotBlank() }?.let { badge ->
                            val isAlertBadge = badge.contains("Contraindicat", ignoreCase = true) ||
                                badge.contains("Do Not Stop", ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isAlertBadge) c.errorContainer else c.primaryContainer,
                            ) {
                                androidx.compose.material3.Text(
                                    badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAlertBadge) c.onErrorContainer else c.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            parsed.blocks.forEach { block ->
                                when (block) {
                                    is ChatTextBlock.Heading -> {
                                        androidx.compose.material3.Text(
                                            text = formatInlineMarkdown(block.text, codeBg),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = c.onSurface,
                                        )
                                    }
                                    is ChatTextBlock.Paragraph -> {
                                        androidx.compose.material3.Text(
                                            text = formatInlineMarkdown(block.text, codeBg),
                                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                                            color = c.onSurface,
                                        )
                                    }
                                    is ChatTextBlock.BulletItem -> {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            androidx.compose.material3.Text(
                                                "•",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                color = c.primary,
                                            )
                                            androidx.compose.material3.Text(
                                                text = formatListItemText(block.text, codeBg),
                                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                                                color = c.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                    is ChatTextBlock.NumberedItem -> {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            androidx.compose.material3.Text(
                                                "${block.number}.",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = c.primary,
                                                modifier = Modifier.widthIn(min = 20.dp),
                                            )
                                            androidx.compose.material3.Text(
                                                text = formatListItemText(block.text, codeBg),
                                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                                                color = c.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        msg.contraindications.forEach { alert ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = c.errorContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(Icons.Outlined.WarningAmber, null, tint = c.error, modifier = Modifier.size(18.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        androidx.compose.material3.Text(
                                            alert.warningTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.onErrorContainer,
                                        )
                                        androidx.compose.material3.Text(
                                            "${alert.warningMessage}\n${alert.actionDirective}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.onErrorContainer,
                                        )
                                    }
                                }
                            }
                        }

                        if (combinedSources.isNotEmpty()) {
                            HorizontalDivider(color = c.outlineVariant.copy(alpha = 0.6f))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Sources", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    combinedSources.forEach { source ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = c.background,
                                            border = BorderStroke(1.dp, c.outlineVariant),
                                        ) {
                                            androidx.compose.material3.Text(
                                                source,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = c.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
