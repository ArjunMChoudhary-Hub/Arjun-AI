package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedNoteEntity
import com.example.phone.PhoneActionType
import com.example.phone.PhoneShortcutInfo
import com.example.ui.ArjunUiState
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicSurfaceHighest
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.DeepOnAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhoneActionsScreen(
    uiState: ArjunUiState,
    onExecuteShortcut: (PhoneActionType) -> Unit,
    onAddNote: (String, String, Boolean, String) -> Unit,
    onToggleNote: (SavedNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    if (showAddNoteDialog) {
        AddNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { title, detail, isReminder, timeLabel ->
                onAddNote(title, detail, isReminder, timeLabel)
                showAddNoteDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        EditSavedInfoDialog(
            currentName = uiState.preferences.userName,
            currentCity = uiState.preferences.userCity,
            currentNote = uiState.preferences.quickBioNote,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, city, bio ->
                onUpdateProfile(name, city, bio)
                showEditProfileDialog = false
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CosmicVoid, CosmicSurface, CosmicVoid)
                )
            )
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .testTag("phone_actions_list")
        ) {
            item {
                Text(
                    text = "Phone & Offline Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Local clock, saved info, offline reminders, and safe Android shortcuts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live Offline Clock Card
            item {
                OfflineClockCard(
                    currentTimeMillis = uiState.currentTimeMillis,
                    isEffectiveOffline = uiState.isEffectiveOffline
                )
            }

            // Saved Offline Info Card
            item {
                SavedPersonalInfoCard(
                    name = uiState.preferences.userName,
                    city = uiState.preferences.userCity,
                    quickNote = uiState.preferences.quickBioNote,
                    onEdit = { showEditProfileDialog = true }
                )
            }

            // Local Notes & Reminders Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Offline Reminders & Notes",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Stored privately on your device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showAddNoteDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraCyan,
                            contentColor = DeepOnAccent
                        ),
                        modifier = Modifier.testTag("add_offline_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add")
                    }
                }
            }

            if (uiState.savedNotes.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
                        border = BorderStroke(1.dp, CosmicBorder),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = AuroraCyan
                            )
                            Text(
                                text = "No offline notes or reminders yet. Tap Add to save study reminders, quick facts, or checklists available without internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(items = uiState.savedNotes, key = { it.id }) { note ->
                    SavedNoteRow(
                        note = note,
                        onToggle = { onToggleNote(note) },
                        onDelete = { onDeleteNote(note.id) }
                    )
                }
            }

            // Phone Shortcuts Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Safe Phone Shortcuts",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Every shortcut respects Android permissions and opens the target app for your confirmation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    uiState.shortcuts.forEach { shortcut ->
                        PhoneShortcutCard(
                            shortcut = shortcut,
                            onClick = { onExecuteShortcut(shortcut.actionType) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineClockCard(
    currentTimeMillis: Long,
    isEffectiveOffline: Boolean
) {
    val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date(currentTimeMillis))
    val dateStr = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))

    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHighest),
        border = BorderStroke(
            1.dp,
            if (isEffectiveOffline) AuroraAmber.copy(alpha = 0.55f) else AuroraCyan.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_clock_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isEffectiveOffline) {
                    AuroraAmber.copy(alpha = 0.16f)
                } else {
                    AuroraEmerald.copy(alpha = 0.14f)
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = if (isEffectiveOffline) AuroraAmber else AuroraEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEffectiveOffline) "Offline Ready" else "Live Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isEffectiveOffline) AuroraAmber else AuroraEmerald
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedPersonalInfoCard(
    name: String,
    city: String,
    quickNote: String,
    onEdit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.dp, CosmicBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = AuroraIndigo
                    )
                    Text(
                        text = "Saved Offline Info",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_saved_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Name: ${name.ifBlank { "Not set" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "City: ${city.ifBlank { "Not set" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (quickNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Quick Info: $quickNote",
                    style = MaterialTheme.typography.bodySmall,
                    color = AuroraCyan
                )
            }
        }
    }
}

@Composable
private fun SavedNoteRow(
    note: SavedNoteEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.dp, CosmicBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (note.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle completion",
                    tint = if (note.isDone) AuroraEmerald else AuroraCyan
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (note.isDone) TextDecoration.LineThrough else null
                )
                if (note.detail.isNotBlank()) {
                    Text(
                        text = note.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (note.isReminder && note.reminderTimeLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Reminder · ${note.reminderTimeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraAmber
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete note",
                    tint = AuroraRose
                )
            }
        }
    }
}

@Composable
private fun PhoneShortcutCard(
    shortcut: PhoneShortcutInfo,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(
            1.dp,
            if (shortcut.isAvailable) CosmicBorder else CosmicBorder.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .widthIn(min = 160.dp, max = 360.dp)
            .testTag("shortcut_${shortcut.actionType.name}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = iconForAction(shortcut.actionType),
                    contentDescription = null,
                    tint = if (shortcut.isAvailable) AuroraCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = shortcut.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = shortcut.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = shortcut.actionType.permissionNote,
                style = MaterialTheme.typography.labelSmall,
                color = AuroraIndigo
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (shortcut.isAvailable) {
                    AuroraEmerald.copy(alpha = 0.14f)
                } else {
                    AuroraAmber.copy(alpha = 0.14f)
                }
            ) {
                Text(
                    text = if (shortcut.isAvailable) {
                        if (shortcut.worksOffline) "Available · Offline OK" else "Available · Needs Internet"
                    } else {
                        "No App Installed"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (shortcut.isAvailable) AuroraEmerald else AuroraAmber,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

private fun iconForAction(type: PhoneActionType): ImageVector = when (type) {
    PhoneActionType.SET_ALARM -> Icons.Default.Alarm
    PhoneActionType.SHOW_ALARMS -> Icons.Default.AlarmOn
    PhoneActionType.SET_TIMER -> Icons.Default.Timer
    PhoneActionType.ADD_CALENDAR_REMINDER -> Icons.Default.CalendarMonth
    PhoneActionType.OPEN_DIALER -> Icons.Default.Phone
    PhoneActionType.OPEN_MESSAGES -> Icons.AutoMirrored.Filled.Message
    PhoneActionType.OPEN_CAMERA -> Icons.Default.CameraAlt
    PhoneActionType.OPEN_BROWSER -> Icons.Default.Language
    PhoneActionType.OPEN_SETTINGS -> Icons.Default.Settings
}

@Composable
private fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var isReminder by remember { mutableStateOf(true) }
    var timeLabel by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurfaceElevated,
        title = { Text("New Offline Note / Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("Details (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isReminder, onCheckedChange = { isReminder = it })
                    Text("Mark as reminder")
                }
                if (isReminder) {
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("Time / Schedule (e.g., 7:00 PM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, detail, isReminder, timeLabel) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = DeepOnAccent)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditSavedInfoDialog(
    currentName: String,
    currentCity: String,
    currentNote: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var city by remember { mutableStateOf(currentCity) }
    var note by remember { mutableStateOf(currentNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurfaceElevated,
        title = { Text("Saved Offline Info") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City / Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Emergency / Quick Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, city, note) },
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = DeepOnAccent)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
