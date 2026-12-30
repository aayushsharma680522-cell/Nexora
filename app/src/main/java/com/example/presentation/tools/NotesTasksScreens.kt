package com.example.presentation.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.NoteEntity
import com.example.data.local.TaskEntity
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraEmptyState
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PulseAmber
import com.example.ui.theme.SignalEmerald
import com.example.utils.Formatters

private val noteAccentColors = listOf(
    ElectricCyan, CosmicViolet, SignalEmerald, PulseAmber, NeonMagenta, ElectricBlue
)

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onSaveNote: (id: String?, title: String, content: String, category: String, pinned: Boolean, colorIndex: Int) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (String) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(notes, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) notes
        else notes.filter {
            it.title.lowercase().contains(q) ||
                it.content.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingNote = null; showCreateDialog = true },
                containerColor = ElectricCyan,
                contentColor = Color(0xFF05030B),
                modifier = Modifier.testTag("notes_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create note")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            NexoraTopBar(
                title = "Notes",
                subtitle = "${notes.size} saved · ${notes.count { it.pinned }} pinned",
                onBack = onBack
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search notes…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("notes_search_input")
            )

            Spacer(Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                NexoraEmptyState(
                    icon = Icons.Rounded.EditNote,
                    title = if (notes.isEmpty()) "No notes yet" else "No matching notes",
                    description = "Capture ideas, snippets, and reminders securely offline.",
                    actionText = "Create Note",
                    onAction = { editingNote = null; showCreateDialog = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { note ->
                        val accent = noteAccentColors[note.colorIndex.coerceIn(0, noteAccentColors.lastIndex)]
                        NexoraGlassCard(
                            onClick = { editingNote = note; showCreateDialog = true },
                            borderColor = accent.copy(alpha = if (note.pinned) 0.7f else 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonStatusBadge(note.category, accent)
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { onTogglePin(note) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (note.pinned) "Unpin" else "Pin",
                                        tint = if (note.pinned) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete note",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (note.content.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Formatters.formatRelativeTime(note.updatedAtMillis) +
                                    if (note.syncedToCloud) " · Cloud synced" else " · Local",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        val editing = editingNote
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var content by remember(editing) { mutableStateOf(editing?.content ?: "") }
        var category by remember(editing) { mutableStateOf(editing?.category ?: "Personal") }
        var pinned by remember(editing) { mutableStateOf(editing?.pinned ?: false) }
        var colorIndex by remember(editing) { mutableIntStateOf(editing?.colorIndex ?: 0) }
        var validationError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (editing == null) "New Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("note_dialog_title")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it; validationError = null },
                        label = { Text("Content") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("note_dialog_content")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Personal", "Work", "Study", "Ideas")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        noteAccentColors.forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(
                                        width = if (colorIndex == idx) 3.dp else 0.dp,
                                        color = if (colorIndex == idx) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorIndex = idx }
                            )
                        }
                    }
                    if (validationError != null) {
                        Text(validationError.orEmpty(), color = AlertCoral, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isBlank() && content.isBlank()) {
                            validationError = "Please enter a title or content."
                        } else {
                            onSaveNote(editing?.id, title, content, category, pinned, colorIndex)
                            showCreateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("note_dialog_save")
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TodoListScreen(
    tasks: List<TaskEntity>,
    onSaveTask: (id: String?, title: String, description: String, priority: String, category: String) -> Unit,
    onToggleCompleted: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf("All") } // All, Active, Done
    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val filtered = remember(tasks, filter) {
        when (filter) {
            "Active" -> tasks.filter { !it.completed }
            "Done" -> tasks.filter { it.completed }
            else -> tasks
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingTask = null; showDialog = true },
                containerColor = PulseAmber,
                contentColor = Color(0xFF05030B),
                modifier = Modifier.testTag("tasks_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add task")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            NexoraTopBar(
                title = "To-Do List",
                subtitle = "${tasks.count { it.completed }} of ${tasks.size} completed",
                onBack = onBack
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Active", "Done").forEach { tab ->
                    FilterChip(
                        selected = filter == tab,
                        onClick = { filter = tab },
                        label = { Text(tab) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                NexoraEmptyState(
                    icon = Icons.Rounded.TaskAlt,
                    title = if (tasks.isEmpty()) "No tasks yet" else "No $filter tasks",
                    description = "Plan your day with prioritized checklists stored locally and synced when signed in.",
                    actionText = "Add Task",
                    onAction = { editingTask = null; showDialog = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { task ->
                        val pColor = when (task.priority) {
                            "HIGH" -> AlertCoral
                            "LOW" -> SignalEmerald
                            else -> PulseAmber
                        }
                        NexoraGlassCard(
                            onClick = { editingTask = task; showDialog = true },
                            borderColor = if (task.completed) null else pColor.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IconButton(onClick = { onToggleCompleted(task) }) {
                                    Icon(
                                        imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (task.completed) "Mark incomplete" else "Mark completed",
                                        tint = if (task.completed) SignalEmerald else pColor
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                        color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        NeonStatusBadge(task.priority, pColor)
                                        NeonStatusBadge(task.category, CosmicViolet)
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete task", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val editing = editingTask
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var desc by remember(editing) { mutableStateOf(editing?.description ?: "") }
        var priority by remember(editing) { mutableStateOf(editing?.priority ?: "MEDIUM") }
        var category by remember(editing) { mutableStateOf(editing?.category ?: "Personal") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editing == null) "New Task" else "Edit Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; error = null },
                        label = { Text("Task title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("task_dialog_title")
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Details (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Priority", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("LOW", "MEDIUM", "HIGH").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Personal", "Work", "Study", "Health")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    if (error != null) {
                        Text(error.orEmpty(), color = AlertCoral, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            error = "Task title is required."
                        } else {
                            onSaveTask(editing?.id, title, desc, priority, category)
                            showDialog = false
                        }
                    },
                    modifier = Modifier.testTag("task_dialog_save")
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}
