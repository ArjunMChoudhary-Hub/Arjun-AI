package com.example.data

import com.example.data.local.ArjunDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.SavedNoteEntity
import kotlinx.coroutines.flow.Flow

class ArjunDataRepository(private val dao: ArjunDao) {

    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()
    val savedNotes: Flow<List<SavedNoteEntity>> = dao.observeSavedNotes()

    suspend fun saveMessage(message: ChatMessageEntity): Long = dao.insertMessage(message)

    suspend fun clearHistory() = dao.clearAllMessages()

    suspend fun addSavedNote(
        title: String,
        detail: String,
        isReminder: Boolean,
        reminderTimeLabel: String
    ): Long {
        return dao.insertNote(
            SavedNoteEntity(
                title = title.trim(),
                detail = detail.trim(),
                isReminder = isReminder,
                reminderTimeLabel = reminderTimeLabel.trim()
            )
        )
    }

    suspend fun toggleNoteDone(id: Long, isDone: Boolean) = dao.updateNoteDone(id, isDone)

    suspend fun deleteNote(id: Long) = dao.deleteNoteById(id)
}
