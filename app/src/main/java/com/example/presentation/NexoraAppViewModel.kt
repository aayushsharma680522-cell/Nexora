package com.example.presentation

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.NexoraDatabase
import com.example.data.local.NoteEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.RecentToolEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.TaskEntity
import com.example.data.local.UserSettings
import com.example.data.remote.NexoraFirestoreRepository
import com.example.data.repository.GeminiAiRepository
import com.example.domain.ToolType
import com.example.services.NetworkMonitor
import com.example.services.NotificationHelper
import com.example.services.authStateFlow
import com.example.ui.theme.ThemePreference
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data object Loading : AiGenerationState
    data class Streaming(val partialText: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NexoraAppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NexoraDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val firestoreRepo = NexoraFirestoreRepository(application)
    private val aiRepo = GeminiAiRepository()
    private val networkMonitor = NetworkMonitor(application)
    private val auth = Firebase.auth

    val settings: StateFlow<UserSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserSettings())

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), networkMonitor.isCurrentlyOnline())

    val currentUser: StateFlow<FirebaseUser?> = auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), auth.currentUser)

    val notes: StateFlow<List<NoteEntity>> = db.noteDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = db.taskDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = db.notificationDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadNotificationCount: StateFlow<Int> = db.notificationDao().observeUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val recentTools: StateFlow<List<RecentToolEntity>> = db.recentToolDao().observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatSessions: StateFlow<List<ChatSessionEntity>> = db.chatDao().observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sid ->
            if (sid == null) flowOf(emptyList()) else db.chatDao().observeMessages(sid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _aiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val aiState: StateFlow<AiGenerationState> = _aiState.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            seedWelcomeNotificationsIfNeeded()
        }
    }

    private suspend fun seedWelcomeNotificationsIfNeeded() {
        val currentSettings = settingsStore.settingsFlow.first()
        if (!currentSettings.notificationsSeeded) {
            val now = System.currentTimeMillis()
            val seeds = listOf(
                NotificationEntity(
                    id = "welcome_nexora",
                    title = "Welcome to NEXORA",
                    message = "Your digital universe is ready. Explore 15 smart tools, Discover insights, and chat with Gemini AI.",
                    type = "WELCOME",
                    read = false,
                    createdAtMillis = now
                ),
                NotificationEntity(
                    id = "tip_offline_tools",
                    title = "Offline-First Tools Enabled",
                    message = "Calculators, Notes, Tasks, QR Generator, Converter, Stopwatch, and Timer all work offline seamlessly.",
                    type = "UPDATE",
                    read = false,
                    createdAtMillis = now - 60_000L
                ),
                NotificationEntity(
                    id = "tip_ai_assistant",
                    title = "Meet Your Gemini AI Assistant",
                    message = "Open the AI tab anytime for coding help, explanations, brainstorming, and Markdown-formatted answers.",
                    type = "ALERT",
                    read = false,
                    createdAtMillis = now - 120_000L
                )
            )
            db.notificationDao().insertAllIgnore(seeds)
            settingsStore.markNotificationsSeeded()
        }
    }

    // ---- Settings & Auth Preferences ----
    fun setTheme(theme: ThemePreference) = viewModelScope.launch {
        settingsStore.setTheme(theme)
        syncProfileIfSignedIn()
    }

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsStore.setSoundEnabled(enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsStore.setHapticsEnabled(enabled)
    }

    fun setFontScale(scale: Float) = viewModelScope.launch {
        settingsStore.setFontScale(scale)
    }

    fun setLanguage(language: String) = viewModelScope.launch {
        settingsStore.setLanguage(language)
        syncProfileIfSignedIn()
    }

    fun completeOnboarding() = viewModelScope.launch {
        settingsStore.setOnboardingCompleted(true)
    }

    fun enterGuestMode() = viewModelScope.launch {
        settingsStore.setGuestMode(true)
    }

    fun exitGuestMode() = viewModelScope.launch {
        settingsStore.setGuestMode(false)
    }

    fun updateProfile(displayName: String, bio: String) = viewModelScope.launch {
        settingsStore.setLocalProfile(displayName, bio)
        val user = auth.currentUser
        if (user != null) {
            val s = settings.value
            val result = firestoreRepo.upsertProfile(
                displayName = displayName,
                email = user.email,
                photoUrl = user.photoUrl?.toString(),
                bio = bio,
                language = s.language,
                themeMode = s.themePreference.name
            )
            _syncMessage.value = if (result.isSuccess) "Profile synced to cloud." else "Saved locally. Cloud sync failed."
        } else {
            _syncMessage.value = "Profile saved locally."
        }
    }

    fun syncProfileIfSignedIn() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            val s = settings.value
            firestoreRepo.upsertProfile(
                displayName = user.displayName ?: s.localDisplayName,
                email = user.email,
                photoUrl = user.photoUrl?.toString(),
                bio = s.localBio,
                language = s.language,
                themeMode = s.themePreference.name
            )
        }
    }

    // ---- Recent Tools ----
    fun recordToolUsed(tool: ToolType) = viewModelScope.launch {
        val existing = db.recentToolDao().getById(tool.id)
        db.recentToolDao().upsert(
            RecentToolEntity(
                toolId = tool.id,
                lastUsedMillis = System.currentTimeMillis(),
                useCount = (existing?.useCount ?: 0) + 1
            )
        )
    }

    // ---- Notes (Room + Optional Firestore Sync) ----
    fun saveNote(
        id: String? = null,
        title: String,
        content: String,
        category: String,
        pinned: Boolean,
        colorIndex: Int
    ) = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val noteId = id ?: "note_${UUID.randomUUID()}"
        val existing = notes.value.firstOrNull { it.id == noteId }
        val entity = NoteEntity(
            id = noteId,
            title = title.trim().ifBlank { "Untitled Note" },
            content = content.trim(),
            category = category.trim().ifBlank { "Personal" },
            pinned = pinned,
            colorIndex = colorIndex.coerceIn(0, 5),
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
            syncedToCloud = false
        )
        db.noteDao().upsert(entity)
        if (auth.currentUser != null) {
            val res = firestoreRepo.backupNote(entity)
            if (res.isSuccess) {
                db.noteDao().upsert(entity.copy(syncedToCloud = true))
            }
        }
    }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch {
        val updated = note.copy(pinned = !note.pinned, updatedAtMillis = System.currentTimeMillis(), syncedToCloud = false)
        db.noteDao().upsert(updated)
        if (auth.currentUser != null) {
            firestoreRepo.backupNote(updated)
        }
    }

    fun deleteNote(noteId: String) = viewModelScope.launch {
        db.noteDao().deleteById(noteId)
        if (auth.currentUser != null) {
            firestoreRepo.deleteNote(noteId)
        }
    }

    // ---- Tasks (Room + Optional Firestore Sync) ----
    fun saveTask(
        id: String? = null,
        title: String,
        description: String,
        priority: String,
        category: String,
        dueDateMillis: Long? = null
    ) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        val now = System.currentTimeMillis()
        val taskId = id ?: "task_${UUID.randomUUID()}"
        val existing = tasks.value.firstOrNull { it.id == taskId }
        val entity = TaskEntity(
            id = taskId,
            title = title.trim(),
            description = description.trim(),
            priority = if (priority in listOf("LOW", "MEDIUM", "HIGH")) priority else "MEDIUM",
            completed = existing?.completed ?: false,
            category = category.trim().ifBlank { "Personal" },
            dueDateMillis = dueDateMillis ?: existing?.dueDateMillis,
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
            syncedToCloud = false
        )
        db.taskDao().upsert(entity)
        if (auth.currentUser != null) {
            val res = firestoreRepo.backupTask(entity)
            if (res.isSuccess) {
                db.taskDao().upsert(entity.copy(syncedToCloud = true))
            }
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) = viewModelScope.launch {
        val updated = task.copy(
            completed = !task.completed,
            updatedAtMillis = System.currentTimeMillis(),
            syncedToCloud = false
        )
        db.taskDao().upsert(updated)
        if (auth.currentUser != null) {
            firestoreRepo.backupTask(updated)
        }
    }

    fun deleteTask(taskId: String) = viewModelScope.launch {
        db.taskDao().deleteById(taskId)
        if (auth.currentUser != null) {
            firestoreRepo.deleteTask(taskId)
        }
    }

    // ---- Cloud Backup & Restore ----
    fun backupToCloud() = viewModelScope.launch {
        if (auth.currentUser == null) {
            _syncMessage.value = "Sign in with Google to back up your data to the cloud."
            return@launch
        }
        _isSyncing.value = true
        val localNotes = db.noteDao().getAllOnce()
        val localTasks = db.taskDao().getAllOnce()
        val res = firestoreRepo.backupAllNotesAndTasks(localNotes, localTasks)
        _isSyncing.value = false
        if (res.isSuccess) {
            settingsStore.setLastBackupMillis(System.currentTimeMillis())
            _syncMessage.value = "Backed up ${res.getOrDefault(0)} notes & tasks to Firestore."
            addNotification("Cloud Backup Complete", "Successfully synced ${localNotes.size} notes and ${localTasks.size} tasks.", "UPDATE")
        } else {
            _syncMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Cloud backup failed."
        }
    }

    fun restoreFromCloud() = viewModelScope.launch {
        if (auth.currentUser == null) {
            _syncMessage.value = "Sign in with Google to restore your cloud backup."
            return@launch
        }
        _isSyncing.value = true
        val notesRes = firestoreRepo.restoreNotes()
        val tasksRes = firestoreRepo.restoreTasks()
        _isSyncing.value = false
        if (notesRes.isSuccess && tasksRes.isSuccess) {
            val rNotes = notesRes.getOrDefault(emptyList())
            val rTasks = tasksRes.getOrDefault(emptyList())
            db.noteDao().upsertAll(rNotes)
            db.taskDao().upsertAll(rTasks)
            _syncMessage.value = "Restored ${rNotes.size} notes & ${rTasks.size} tasks from cloud."
        } else {
            _syncMessage.value = "Could not restore backup. Check your connection."
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    // ---- Notifications ----
    fun addNotification(title: String, message: String, type: String = "REMINDER", pushSystem: Boolean = false) =
        viewModelScope.launch {
            val id = "notif_${UUID.randomUUID()}"
            db.notificationDao().upsert(
                NotificationEntity(
                    id = id,
                    title = title.take(120),
                    message = message.take(600),
                    type = type,
                    read = false,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            if (pushSystem) {
                NotificationHelper.showSystemNotification(
                    getApplication(),
                    id.hashCode(),
                    title,
                    message
                )
            }
        }

    fun markNotificationRead(id: String) = viewModelScope.launch {
        db.notificationDao().markRead(id)
    }

    fun markAllNotificationsRead() = viewModelScope.launch {
        db.notificationDao().markAllRead()
    }

    fun deleteNotification(id: String) = viewModelScope.launch {
        db.notificationDao().deleteById(id)
    }

    fun clearAllNotifications() = viewModelScope.launch {
        db.notificationDao().clearAll()
    }

    // ---- AI Assistant ----
    fun queueAiPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
    }

    fun consumePendingAiPrompt(): String? {
        val p = _pendingAiPrompt.value
        _pendingAiPrompt.value = null
        return p
    }

    fun startNewChat() {
        aiJob?.cancel()
        _activeSessionId.value = null
        _aiState.value = AiGenerationState.Idle
    }

    fun selectChatSession(sessionId: String) {
        aiJob?.cancel()
        _activeSessionId.value = sessionId
        _aiState.value = AiGenerationState.Idle
    }

    fun deleteChatSession(sessionId: String) = viewModelScope.launch {
        if (_activeSessionId.value == sessionId) {
            _activeSessionId.value = null
            _aiState.value = AiGenerationState.Idle
        }
        db.chatDao().deleteSession(sessionId)
    }

    fun clearActiveConversation() = viewModelScope.launch {
        val sid = _activeSessionId.value ?: return@launch
        aiJob?.cancel()
        db.chatDao().clearMessages(sid)
        val existing = chatSessions.value.firstOrNull { it.id == sid }
        if (existing != null) {
            db.chatDao().upsertSession(existing.copy(messageCount = 0, preview = "", updatedAtMillis = System.currentTimeMillis()))
        }
        _aiState.value = AiGenerationState.Idle
    }

    fun sendAiMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) return
        if (_aiState.value is AiGenerationState.Loading || _aiState.value is AiGenerationState.Streaming) return

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val now = System.currentTimeMillis()
            val sid = _activeSessionId.value ?: "chat_${UUID.randomUUID()}".also {
                _activeSessionId.value = it
            }
            val existingMessages = db.chatDao().getMessagesOnce(sid)
            val sessionTitle = chatSessions.value.firstOrNull { it.id == sid }?.title
                ?: prompt.take(42).let { if (prompt.length > 42) "$it…" else it }

            val userMsgId = "msg_${UUID.randomUUID()}"
            val userEntity = ChatMessageEntity(
                id = userMsgId,
                sessionId = sid,
                role = "user",
                text = prompt,
                createdAtMillis = now
            )
            db.chatDao().upsertSession(
                ChatSessionEntity(
                    id = sid,
                    title = sessionTitle,
                    preview = prompt.take(80),
                    messageCount = existingMessages.size + 1,
                    createdAtMillis = chatSessions.value.firstOrNull { it.id == sid }?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            db.chatDao().upsertMessage(userEntity)

            if (auth.currentUser != null) {
                firestoreRepo.saveChatSessionAndMessage(
                    sessionId = sid,
                    title = sessionTitle,
                    preview = prompt.take(80),
                    messageCount = existingMessages.size + 1,
                    messageId = userMsgId,
                    role = "user",
                    text = prompt
                )
            }

            _aiState.value = AiGenerationState.Loading
            val historyPairs = existingMessages.map { it.role to it.text }

            try {
                val result = aiRepo.streamChatReply(
                    historyPairs = historyPairs,
                    userMessage = prompt,
                    onPartialText = { partial ->
                        _aiState.value = AiGenerationState.Streaming(partial)
                    }
                )
                result.onSuccess { reply ->
                    val replyTime = System.currentTimeMillis()
                    val modelMsgId = "msg_${UUID.randomUUID()}"
                    db.chatDao().upsertMessage(
                        ChatMessageEntity(
                            id = modelMsgId,
                            sessionId = sid,
                            role = "model",
                            text = reply,
                            createdAtMillis = replyTime
                        )
                    )
                    db.chatDao().upsertSession(
                        ChatSessionEntity(
                            id = sid,
                            title = sessionTitle,
                            preview = reply.replace(Regex("[#*`]"), "").take(90),
                            messageCount = existingMessages.size + 2,
                            createdAtMillis = chatSessions.value.firstOrNull { it.id == sid }?.createdAtMillis ?: now,
                            updatedAtMillis = replyTime
                        )
                    )
                    if (auth.currentUser != null) {
                        firestoreRepo.saveChatSessionAndMessage(
                            sessionId = sid,
                            title = sessionTitle,
                            preview = reply.take(90),
                            messageCount = existingMessages.size + 2,
                            messageId = modelMsgId,
                            role = "model",
                            text = reply
                        )
                    }
                    _aiState.value = AiGenerationState.Idle
                }.onFailure { err ->
                    Log.e("NexoraAppVM", "AI failed", err)
                    _aiState.value = AiGenerationState.Error(
                        err.localizedMessage ?: "Could not reach Gemini AI. Check your connection and try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NexoraAppVM", "Unexpected AI error", e)
                _aiState.value = AiGenerationState.Error(e.localizedMessage ?: "Unexpected AI error.")
            }
        }
    }

    fun dismissAiError() {
        if (_aiState.value is AiGenerationState.Error) {
            _aiState.value = AiGenerationState.Idle
        }
    }
}
