package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.AssistantLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arjunDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arjun_ai_preferences"
)

data class UserPreferences(
    val preferredLanguage: AssistantLanguage = AssistantLanguage.AUTO,
    val autoSpeakReplies: Boolean = true,
    val speechRate: Float = 1.0f,
    val forceOfflineMode: Boolean = false,
    val userName: String = "",
    val userCity: String = "",
    val quickBioNote: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val AUTO_SPEAK_REPLIES = booleanPreferencesKey("auto_speak_replies")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val FORCE_OFFLINE_MODE = booleanPreferencesKey("force_offline_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_CITY = stringPreferencesKey("user_city")
        val QUICK_BIO_NOTE = stringPreferencesKey("quick_bio_note")
    }

    val preferencesFlow: Flow<UserPreferences> = context.arjunDataStore.data.map { prefs ->
        UserPreferences(
            preferredLanguage = AssistantLanguage.fromPreferenceCode(prefs[Keys.PREFERRED_LANGUAGE]),
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK_REPLIES] ?: true,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            forceOfflineMode = prefs[Keys.FORCE_OFFLINE_MODE] ?: false,
            userName = prefs[Keys.USER_NAME].orEmpty(),
            userCity = prefs[Keys.USER_CITY].orEmpty(),
            quickBioNote = prefs[Keys.QUICK_BIO_NOTE].orEmpty()
        )
    }

    suspend fun setPreferredLanguage(language: AssistantLanguage) {
        context.arjunDataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language.code }
    }

    suspend fun setAutoSpeakReplies(enabled: Boolean) {
        context.arjunDataStore.edit { it[Keys.AUTO_SPEAK_REPLIES] = enabled }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.arjunDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.75f, 1.4f) }
    }

    suspend fun setForceOfflineMode(enabled: Boolean) {
        context.arjunDataStore.edit { it[Keys.FORCE_OFFLINE_MODE] = enabled }
    }

    suspend fun updateSavedPersonalInfo(name: String, city: String, quickNote: String) {
        context.arjunDataStore.edit {
            it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_CITY] = city.trim()
            it[Keys.QUICK_BIO_NOTE] = quickNote.trim()
        }
    }
}
