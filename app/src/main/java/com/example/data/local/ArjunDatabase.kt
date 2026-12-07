package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val isUser: Boolean,
    val text: String,
    val languageCode: String,
    val suggestedActionType: String? = null,
    val suggestedActionTitle: String? = null,
    val suggestedActionDesc: String? = null,
    val suggestedActionHour: Int? = null,
    val suggestedActionMinute: Int? = null,
    val suggestedActionLabel: String? = null,
    val suggestedActionTimerSeconds: Int? = null,
    val isOfflineReply: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_notes")
data class SavedNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val detail: String = "",
    val isReminder: Boolean = false,
    val reminderTimeLabel: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ArjunDao {

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM saved_notes ORDER BY isDone ASC, createdAt DESC")
    fun observeSavedNotes(): Flow<List<SavedNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SavedNoteEntity): Long

    @Query("UPDATE saved_notes SET isDone = :isDone WHERE id = :id")
    suspend fun updateNoteDone(id: Long, isDone: Boolean)

    @Query("DELETE FROM saved_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}

@Database(
    entities = [ChatMessageEntity::class, SavedNoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ArjunDatabase : RoomDatabase() {
    abstract fun arjunDao(): ArjunDao

    companion object {
        @Volatile
        private var INSTANCE: ArjunDatabase? = null

        fun getInstance(context: Context): ArjunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArjunDatabase::class.java,
                    "arjun_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
