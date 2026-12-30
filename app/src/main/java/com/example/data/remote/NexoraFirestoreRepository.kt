package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.NoteEntity
import com.example.data.local.TaskEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NexoraFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to use cloud sync.")

    fun observeProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    snap.toObject(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fe ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProfile(
        displayName: String,
        email: String?,
        photoUrl: String?,
        bio: String,
        language: String,
        themeMode: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val safeName = displayName.trim().take(80).ifBlank { "NEXORA User" }
            val safeBio = bio.trim().take(300)
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "bio" to safeBio,
                    "language" to language.take(40),
                    "themeMode" to if (themeMode in listOf("DARK", "LIGHT", "SYSTEM")) themeMode else "DARK",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) updateMap["email"] = email.take(160)
                if (!photoUrl.isNullOrBlank()) updateMap["photoUrl"] = photoUrl.take(500)
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bio" to safeBio,
                    "language" to language.take(40),
                    "themeMode" to if (themeMode in listOf("DARK", "LIGHT", "SYSTEM")) themeMode else "DARK",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) createMap["email"] = email.take(160)
                if (!photoUrl.isNullOrBlank()) createMap["photoUrl"] = photoUrl.take(500)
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

    suspend fun backupNote(note: NoteEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeDocId(note.id)
        val path = "users/$uid/notes/$safeId"
        return try {
            val docRef = db.collection("users").document(uid).collection("notes").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to note.title.take(160),
                        "content" to note.content.take(20000),
                        "category" to note.category.take(40).ifBlank { "Personal" },
                        "pinned" to note.pinned,
                        "colorIndex" to note.colorIndex.coerceIn(0, 5),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to note.title.take(160),
                        "content" to note.content.take(20000),
                        "category" to note.category.take(40).ifBlank { "Personal" },
                        "pinned" to note.pinned,
                        "colorIndex" to note.colorIndex.coerceIn(0, 5),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeDocId(noteId)
        val path = "users/$uid/notes/$safeId"
        return try {
            db.collection("users").document(uid).collection("notes").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun backupTask(task: TaskEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeDocId(task.id)
        val path = "users/$uid/tasks/$safeId"
        return try {
            val priority = if (task.priority in listOf("LOW", "MEDIUM", "HIGH")) task.priority else "MEDIUM"
            val docRef = db.collection("users").document(uid).collection("tasks").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val map = mutableMapOf<String, Any>(
                    "title" to task.title.take(200).ifBlank { "Untitled task" },
                    "description" to task.description.take(2000),
                    "priority" to priority,
                    "completed" to task.completed,
                    "category" to task.category.take(40).ifBlank { "Personal" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                task.dueDateMillis?.let { map["dueDateMillis"] = it }
                docRef.update(map).await()
            } else {
                val map = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "title" to task.title.take(200).ifBlank { "Untitled task" },
                    "description" to task.description.take(2000),
                    "priority" to priority,
                    "completed" to task.completed,
                    "category" to task.category.take(40).ifBlank { "Personal" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                task.dueDateMillis?.let { map["dueDateMillis"] = it }
                docRef.set(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeDocId(taskId)
        val path = "users/$uid/tasks/$safeId"
        return try {
            db.collection("users").document(uid).collection("tasks").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun backupAllNotesAndTasks(notes: List<NoteEntity>, tasks: List<TaskEntity>): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            for (note in notes) {
                backupNote(note).getOrThrow()
                count++
            }
            for (task in tasks) {
                backupTask(task).getOrThrow()
                count++
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreNotes(): Result<List<NoteEntity>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notes"
        return try {
            val snap = db.collection("users").document(uid).collection("notes").get().await()
            val items = snap.toObjects(FirestoreNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { fn ->
                    NoteEntity(
                        id = fn.id,
                        title = fn.title,
                        content = fn.content,
                        category = fn.category,
                        pinned = fn.pinned,
                        colorIndex = fn.colorIndex.toInt(),
                        createdAtMillis = fn.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        updatedAtMillis = fn.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                        syncedToCloud = true
                    )
                }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun restoreTasks(): Result<List<TaskEntity>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/tasks"
        return try {
            val snap = db.collection("users").document(uid).collection("tasks").get().await()
            val items = snap.toObjects(FirestoreTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { ft ->
                    TaskEntity(
                        id = ft.id,
                        title = ft.title,
                        description = ft.description,
                        priority = ft.priority,
                        completed = ft.completed,
                        category = ft.category,
                        dueDateMillis = ft.dueDateMillis,
                        createdAtMillis = ft.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        updatedAtMillis = ft.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                        syncedToCloud = true
                    )
                }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveChatSessionAndMessage(
        sessionId: String,
        title: String,
        preview: String,
        messageCount: Int,
        messageId: String,
        role: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeSession = sanitizeDocId(sessionId)
        val safeMsg = sanitizeDocId(messageId)
        val sessionPath = "users/$uid/chatSessions/$safeSession"
        return try {
            val sessionRef = db.collection("users").document(uid)
                .collection("chatSessions").document(safeSession)
            val existing = sessionRef.get().await()
            if (existing.exists()) {
                sessionRef.update(
                    mapOf(
                        "title" to title.take(120).ifBlank { "New Conversation" },
                        "preview" to preview.take(240),
                        "messageCount" to messageCount.coerceIn(0, 5000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                sessionRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to title.take(120).ifBlank { "New Conversation" },
                        "preview" to preview.take(240),
                        "messageCount" to messageCount.coerceIn(0, 5000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val safeRole = if (role == "model") "model" else "user"
            sessionRef.collection("messages").document(safeMsg).set(
                mapOf(
                    "userId" to uid,
                    "role" to safeRole,
                    "text" to text.take(30000).ifBlank { " " },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, sessionPath)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_item" }
}
