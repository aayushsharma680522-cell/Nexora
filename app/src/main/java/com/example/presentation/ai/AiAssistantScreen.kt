package com.example.presentation.ai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.presentation.AiGenerationState
import com.example.ui.components.MarkdownText
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraAnimatedLogo
import com.example.ui.components.NexoraGlassCard
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NexoraAiGradient
import com.example.utils.Formatters

private val starterPrompts = listOf(
    "Explain quantum computing simply",
    "Write a Kotlin Flow debounce example",
    "Give me 5 productivity habits",
    "Brainstorm 3 creative app ideas",
    "Draft a polite project update email"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    sessions: List<ChatSessionEntity>,
    activeSessionId: String?,
    messages: List<ChatMessageEntity>,
    aiState: AiGenerationState,
    isOnline: Boolean,
    pendingPrompt: String?,
    onConsumePendingPrompt: () -> String?,
    onSendMessage: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearConversation: () -> Unit,
    onDismissError: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val isGenerating = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming
    val activeTitle = remember(sessions, activeSessionId) {
        sessions.firstOrNull { it.id == activeSessionId }?.title ?: "NEXORA AI"
    }

    LaunchedEffect(pendingPrompt) {
        if (!pendingPrompt.isNullOrBlank()) {
            val consumed = onConsumePendingPrompt()
            if (!consumed.isNullOrBlank()) {
                onNewChat()
                onSendMessage(consumed)
            }
        }
    }

    LaunchedEffect(messages.size, aiState) {
        val target = messages.size + (if (aiState is AiGenerationState.Streaming || aiState is AiGenerationState.Loading) 1 else 0)
        if (target > 0) {
            runCatching { listState.animateScrollToItem(target - 1) }
        }
    }

    fun copyText(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("NEXORA AI", text))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NexoraAiGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                NeonStatusBadge(
                    label = if (isOnline) "Gemini Connected" else "Offline",
                    color = if (isOnline) ElectricCyan else AlertCoral
                )
            }
            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("ai_history_button")
            ) {
                Icon(Icons.Rounded.History, contentDescription = "Chat history")
            }
            IconButton(
                onClick = onNewChat,
                modifier = Modifier.testTag("ai_new_chat_button")
            ) {
                Icon(Icons.Rounded.AddComment, contentDescription = "New conversation")
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = onClearConversation,
                    modifier = Modifier.testTag("ai_clear_chat_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear conversation")
                }
            }
        }

        // Messages Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty() && aiState is AiGenerationState.Idle) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    NexoraAnimatedLogo(size = 86.dp, animate = true)
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "How can I help today?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Ask about coding, study topics, writing, science, or brainstorming.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(starterPrompts) { prompt ->
                            SuggestionChip(
                                onClick = { onSendMessage(prompt) },
                                label = { Text(prompt) }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            isUser = msg.role == "user",
                            text = msg.text,
                            onCopy = { copyText(msg.text) }
                        )
                    }

                    if (aiState is AiGenerationState.Loading) {
                        item(key = "ai_loading") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ElectricCyan
                                )
                                Text(
                                    "NEXORA AI is thinking…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }

                    if (aiState is AiGenerationState.Streaming) {
                        item(key = "ai_streaming") {
                            ChatBubble(
                                isUser = false,
                                text = aiState.partialText,
                                onCopy = { copyText(aiState.partialText) },
                                isStreaming = true
                            )
                        }
                    }

                    if (aiState is AiGenerationState.Error) {
                        item(key = "ai_error") {
                            Surface(
                                color = AlertCoral.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, AlertCoral.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = AlertCoral)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("AI Request Failed", style = MaterialTheme.typography.titleSmall, color = AlertCoral)
                                        Spacer(Modifier.height(2.dp))
                                        Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        TextButton(onClick = onDismissError) { Text("Dismiss") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prompt Input Composer
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask Gemini anything…") },
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                val canSend = inputText.isNotBlank() && !isGenerating
                IconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend)
                    },
                    enabled = canSend,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) Brush.linearGradient(listOf(ElectricCyan, CosmicViolet))
                            else Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.3f), Color.Gray.copy(alpha = 0.3f)))
                        )
                        .testTag("ai_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send prompt",
                        tint = Color.White
                    )
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Conversations", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = {
                        onNewChat()
                        showHistorySheet = false
                    }) {
                        Text("+ New Chat", color = ElectricCyan)
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (sessions.isEmpty()) {
                    Text(
                        "No saved conversations yet. Start chatting to build your history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    sessions.forEach { s ->
                        NexoraGlassCard(
                            onClick = {
                                onSelectSession(s.id)
                                showHistorySheet = false
                            },
                            borderColor = if (s.id == activeSessionId) ElectricCyan else null,
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${s.messageCount} msgs · ${Formatters.formatRelativeTime(s.updatedAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteSession(s.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete chat", tint = AlertCoral)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    text: String,
    onCopy: () -> Unit,
    isStreaming: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = if (isUser) ElectricBlue.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
                1.dp,
                if (isUser) ElectricCyan.copy(alpha = 0.45f) else CosmicViolet.copy(alpha = 0.3f)
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isUser) "You" else "NEXORA AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUser) ElectricCyan else CosmicViolet,
                        fontWeight = FontWeight.Bold
                    )
                    AnimatedVisibility(visible = isStreaming) {
                        Text("● streaming", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (isUser) {
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                } else {
                    MarkdownText(markdown = text, textColor = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onCopy) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy response",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
