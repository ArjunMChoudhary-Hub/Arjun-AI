package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStreamEvent
import com.example.ai.ArjunAiRepository
import com.example.ai.AssistantLanguage
import com.example.ai.ChatHistoryTurn
import com.example.ai.FirebaseArjunAiRepository
import com.example.ai.LanguageDetector
import com.example.data.ArjunDataRepository
import com.example.data.NetworkMonitor
import com.example.data.local.ArjunDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.SavedNoteEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.phone.ActionLaunchResult
import com.example.phone.PhoneActionType
import com.example.phone.PhoneAssistantManager
import com.example.phone.PhoneShortcutInfo
import com.example.phone.SuggestedPhoneAction
import com.example.voice.TextToSpeechManager
import com.example.voice.TtsState
import com.example.voice.VoiceInputManager
import com.example.voice.VoiceListeningState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "ArjunViewModel"

sealed interface AiReplyUiState {
    data object Idle : AiReplyUiState
    data object Thinking : AiReplyUiState
    data class Streaming(
        val text: String,
        val detectedLanguage: AssistantLanguage
    ) : AiReplyUiState
    data class Error(val message: String) : AiReplyUiState
}

enum class OrbVisualMode {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    OFFLINE
}

data class ArjunUiState(
    val messages: List<ChatMessageEntity> = emptyList(),
    val savedNotes: List<SavedNoteEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val isDeviceOnline: Boolean = true,
    val isEffectiveOffline: Boolean = false,
    val aiReplyState: AiReplyUiState = AiReplyUiState.Idle,
    val voiceState: VoiceListeningState = VoiceListeningState.Idle,
    val ttsState: TtsState = TtsState(),
    val lastDetectedLanguage: AssistantLanguage = AssistantLanguage.ENGLISH,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val shortcuts: List<PhoneShortcutInfo> = emptyList(),
    val isSpeechAvailable: Boolean = true
) {
    val orbMode: OrbVisualMode
        get() = when {
            voiceState is VoiceListeningState.Listening -> OrbVisualMode.LISTENING
            aiReplyState is AiReplyUiState.Thinking || aiReplyState is AiReplyUiState.Streaming -> OrbVisualMode.THINKING
            ttsState.isSpeaking -> OrbVisualMode.SPEAKING
            isEffectiveOffline -> OrbVisualMode.OFFLINE
            else -> OrbVisualMode.IDLE
        }
}

class ArjunViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ArjunDatabase.getInstance(application)
    private val dataRepository = ArjunDataRepository(database.arjunDao())
    private val preferencesRepository = UserPreferencesRepository(application)
    private val networkMonitor = NetworkMonitor(application)
    private val aiRepository: ArjunAiRepository = FirebaseArjunAiRepository()
    private val voiceInputManager = VoiceInputManager(application)
    private val ttsManager = TextToSpeechManager(application)
    private val phoneAssistantManager = PhoneAssistantManager(application)

    private val _aiReplyState = MutableStateFlow<AiReplyUiState>(AiReplyUiState.Idle)
    private val _lastDetectedLanguage = MutableStateFlow(AssistantLanguage.ENGLISH)
    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _shortcuts = MutableStateFlow(phoneAssistantManager.getAvailableShortcuts())

    private var activeGenerationJob: Job? = null

    val uiState: StateFlow<ArjunUiState> = combine(
        dataRepository.messages,
        dataRepository.savedNotes,
        preferencesRepository.preferencesFlow,
        networkMonitor.isDeviceOnline,
        _aiReplyState,
        voiceInputManager.state,
        ttsManager.state,
        _lastDetectedLanguage,
        _currentTimeMillis,
        _shortcuts
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val messages = values[0] as List<ChatMessageEntity>
        @Suppress("UNCHECKED_CAST")
        val notes = values[1] as List<SavedNoteEntity>
        val prefs = values[2] as UserPreferences
        val deviceOnline = values[3] as Boolean
        val aiState = values[4] as AiReplyUiState
        val voiceState = values[5] as VoiceListeningState
        val ttsState = values[6] as TtsState
        val lastLang = values[7] as AssistantLanguage
        val nowMillis = values[8] as Long
        @Suppress("UNCHECKED_CAST")
        val shortcuts = values[9] as List<PhoneShortcutInfo>

        val effectiveOffline = !deviceOnline || prefs.forceOfflineMode

        ArjunUiState(
            messages = messages,
            savedNotes = notes,
            preferences = prefs,
            isDeviceOnline = deviceOnline,
            isEffectiveOffline = effectiveOffline,
            aiReplyState = aiState,
            voiceState = voiceState,
            ttsState = ttsState,
            lastDetectedLanguage = lastLang,
            currentTimeMillis = nowMillis,
            shortcuts = shortcuts,
            isSpeechAvailable = voiceInputManager.isSpeechRecognitionAvailable()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArjunUiState(
            shortcuts = phoneAssistantManager.getAvailableShortcuts(),
            isSpeechAvailable = voiceInputManager.isSpeechRecognitionAvailable()
        )
    )

    init {
        viewModelScope.launch {
            while (true) {
                _currentTimeMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun sendVoiceMessage(rawText: String, spokenLanguage: AssistantLanguage) {
        _lastDetectedLanguage.value = spokenLanguage
        sendMessage(rawText = rawText, fromVoice = true)
    }

    fun sendMessage(rawText: String, fromVoice: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        ttsManager.stop()
        voiceInputManager.clearError()

        val stateSnapshot = uiState.value
        val detectedInputLang = if (stateSnapshot.preferences.preferredLanguage == AssistantLanguage.AUTO) {
            LanguageDetector.detectFromText(text, AssistantLanguage.ENGLISH)
        } else {
            LanguageDetector.detectFromText(text, stateSnapshot.preferences.preferredLanguage)
        }
        _lastDetectedLanguage.value = detectedInputLang

        val suggestedAction = phoneAssistantManager.suggestActionForQuery(text)

        viewModelScope.launch {
            dataRepository.saveMessage(
                ChatMessageEntity(
                    isUser = true,
                    text = text,
                    languageCode = detectedInputLang.code
                )
            )
        }

        if (stateSnapshot.isEffectiveOffline) {
            handleOfflineMessage(text, detectedInputLang, suggestedAction, stateSnapshot, fromVoice)
            return
        }

        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            _aiReplyState.value = AiReplyUiState.Thinking

            val historyTurns = stateSnapshot.messages.map {
                ChatHistoryTurn(isUser = it.isUser, text = it.text)
            }

            try {
                aiRepository.streamReply(
                    userMessage = text,
                    history = historyTurns,
                    preferredLanguage = stateSnapshot.preferences.preferredLanguage,
                    userName = stateSnapshot.preferences.userName
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Chunk -> {
                            _lastDetectedLanguage.value = event.detectedLanguage
                            _aiReplyState.value = AiReplyUiState.Streaming(
                                text = event.text,
                                detectedLanguage = event.detectedLanguage
                            )
                        }
                        is AiStreamEvent.Completed -> {
                            _lastDetectedLanguage.value = event.detectedLanguage
                            _aiReplyState.value = AiReplyUiState.Idle

                            val insertedId = dataRepository.saveMessage(
                                ChatMessageEntity(
                                    isUser = false,
                                    text = event.fullText,
                                    languageCode = event.detectedLanguage.code,
                                    suggestedActionType = suggestedAction?.actionType?.name,
                                    suggestedActionTitle = suggestedAction?.title,
                                    suggestedActionDesc = suggestedAction?.description,
                                    suggestedActionHour = suggestedAction?.hour,
                                    suggestedActionMinute = suggestedAction?.minute,
                                    suggestedActionLabel = suggestedAction?.label,
                                    suggestedActionTimerSeconds = suggestedAction?.timerSeconds
                                )
                            )

                            if (fromVoice || stateSnapshot.preferences.autoSpeakReplies) {
                                ttsManager.speak(
                                    text = event.fullText,
                                    language = event.detectedLanguage,
                                    speechRate = stateSnapshot.preferences.speechRate,
                                    messageId = insertedId
                                )
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                _aiReplyState.value = AiReplyUiState.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI reply failed", e)
                val friendly = e.localizedMessage
                    ?: "Could not reach Gemini AI. Check your internet connection and try again."
                _aiReplyState.value = AiReplyUiState.Error(friendly)
            }
        }
    }

    private fun handleOfflineMessage(
        query: String,
        lang: AssistantLanguage,
        suggestedAction: SuggestedPhoneAction?,
        snapshot: ArjunUiState,
        fromVoice: Boolean
    ) {
        viewModelScope.launch {
            val nowFormatted = SimpleDateFormat("hh:mm a, EEE dd MMM", Locale.getDefault())
                .format(Date(System.currentTimeMillis()))

            val lower = query.lowercase(Locale.ROOT)
            val isTimeQuery = listOf("time", "date", "समय", "तारीख", "वेळ", "टाइम", "बजे").any { lower.contains(it) }
            val isSavedInfoQuery = listOf("saved", "note", "info", "profile", "reminder", "नोट", "माहिती").any { lower.contains(it) }

            val replyText = when {
                suggestedAction != null -> {
                    localizedOfflineActionMessage(lang, suggestedAction.title)
                }
                isTimeQuery -> {
                    localizedTimeMessage(lang, nowFormatted)
                }
                isSavedInfoQuery -> {
                    buildSavedInfoSummary(lang, snapshot)
                }
                else -> {
                    localizedOfflineUnavailableMessage(lang, nowFormatted)
                }
            }

            val insertedId = dataRepository.saveMessage(
                ChatMessageEntity(
                    isUser = false,
                    text = replyText,
                    languageCode = lang.code,
                    suggestedActionType = suggestedAction?.actionType?.name,
                    suggestedActionTitle = suggestedAction?.title,
                    suggestedActionDesc = suggestedAction?.description,
                    suggestedActionHour = suggestedAction?.hour,
                    suggestedActionMinute = suggestedAction?.minute,
                    suggestedActionLabel = suggestedAction?.label,
                    suggestedActionTimerSeconds = suggestedAction?.timerSeconds,
                    isOfflineReply = true
                )
            )

            if (fromVoice || snapshot.preferences.autoSpeakReplies) {
                ttsManager.speak(
                    text = replyText,
                    language = lang,
                    speechRate = snapshot.preferences.speechRate,
                    messageId = insertedId
                )
            }
        }
    }

    fun startVoiceListening() {
        ttsManager.stop()
        val lang = uiState.value.preferences.preferredLanguage
        voiceInputManager.startListening(lang) { transcript ->
            sendMessage(transcript, fromVoice = true)
        }
    }

    fun stopVoiceListening() {
        voiceInputManager.stopListening()
    }

    fun cancelVoiceListening() {
        voiceInputManager.cancelListening()
    }

    fun dismissVoiceError() {
        voiceInputManager.clearError()
    }

    fun dismissAiError() {
        if (_aiReplyState.value is AiReplyUiState.Error) {
            _aiReplyState.value = AiReplyUiState.Idle
        }
    }

    fun toggleSpeakMessage(message: ChatMessageEntity) {
        val currentTts = uiState.value.ttsState
        if (currentTts.isSpeaking && currentTts.speakingMessageId == message.id) {
            ttsManager.stop()
        } else {
            val lang = AssistantLanguage.fromCode(message.languageCode)
            ttsManager.speak(
                text = message.text,
                language = lang,
                speechRate = uiState.value.preferences.speechRate,
                messageId = message.id
            )
        }
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun executeSuggestedAction(message: ChatMessageEntity) {
        val typeName = message.suggestedActionType ?: return
        val actionType = runCatching { PhoneActionType.valueOf(typeName) }.getOrNull() ?: return
        val action = SuggestedPhoneAction(
            actionType = actionType,
            title = message.suggestedActionTitle ?: actionType.label,
            description = message.suggestedActionDesc ?: actionType.permissionNote,
            hour = message.suggestedActionHour,
            minute = message.suggestedActionMinute,
            label = message.suggestedActionLabel,
            timerSeconds = message.suggestedActionTimerSeconds
        )
        when (val result = phoneAssistantManager.launchAction(action)) {
            is ActionLaunchResult.Launched -> _snackbarEvents.tryEmit(result.message)
            is ActionLaunchResult.Unavailable -> _snackbarEvents.tryEmit(result.message)
        }
    }

    fun executeShortcut(actionType: PhoneActionType) {
        when (val result = phoneAssistantManager.launchShortcut(actionType)) {
            is ActionLaunchResult.Launched -> _snackbarEvents.tryEmit(result.message)
            is ActionLaunchResult.Unavailable -> _snackbarEvents.tryEmit(result.message)
        }
    }

    fun refreshShortcuts() {
        _shortcuts.value = phoneAssistantManager.getAvailableShortcuts()
    }

    fun addSavedNote(title: String, detail: String, isReminder: Boolean, reminderTime: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dataRepository.addSavedNote(title, detail, isReminder, reminderTime)
            _snackbarEvents.tryEmit(if (isReminder) "Offline reminder saved." else "Saved note added.")
        }
    }

    fun toggleSavedNote(note: SavedNoteEntity) {
        viewModelScope.launch {
            dataRepository.toggleNoteDone(note.id, !note.isDone)
        }
    }

    fun deleteSavedNote(noteId: Long) {
        viewModelScope.launch {
            dataRepository.deleteNote(noteId)
        }
    }

    fun setPreferredLanguage(language: AssistantLanguage) {
        viewModelScope.launch {
            preferencesRepository.setPreferredLanguage(language)
        }
    }

    fun setAutoSpeakReplies(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoSpeakReplies(enabled)
        }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch {
            preferencesRepository.setSpeechRate(rate)
        }
    }

    fun setForceOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setForceOfflineMode(enabled)
        }
    }

    fun updateSavedPersonalInfo(name: String, city: String, quickNote: String) {
        viewModelScope.launch {
            preferencesRepository.updateSavedPersonalInfo(name, city, quickNote)
            _snackbarEvents.tryEmit("Offline profile info saved on device.")
        }
    }

    fun clearChatHistory() {
        activeGenerationJob?.cancel()
        _aiReplyState.value = AiReplyUiState.Idle
        ttsManager.stop()
        viewModelScope.launch {
            dataRepository.clearHistory()
            _snackbarEvents.tryEmit("Chat history cleared.")
        }
    }

    fun notifyMessage(text: String) {
        _snackbarEvents.tryEmit(text)
    }

    override fun onCleared() {
        super.onCleared()
        voiceInputManager.release()
        ttsManager.release()
    }

    private fun localizedTimeMessage(lang: AssistantLanguage, nowFormatted: String): String =
        when (lang) {
            AssistantLanguage.HINDI -> "अभी ऑफलाइन मोड में समय और तारीख है: $nowFormatted।"
            AssistantLanguage.MARATHI -> "ऑफलाइन मोडमध्ये आत्ताची वेळ आणि तारीख आहे: $nowFormatted."
            AssistantLanguage.MARWARI -> "ऑफलाइन मोड में अबरारो टेम अर तारीख है: $nowFormatted सा।"
            else -> "In Offline Mode, the current local time and date is $nowFormatted."
        }

    private fun localizedOfflineActionMessage(lang: AssistantLanguage, actionTitle: String): String =
        when (lang) {
            AssistantLanguage.HINDI -> "आप अभी ऑफलाइन हैं, लेकिन आप नीचे दिए गए कार्ड से \"$actionTitle\" को सुरक्षित रूप से खोल सकते हैं।"
            AssistantLanguage.MARATHI -> "तुम्ही सध्या ऑफलाइन आहात, तरीही तुम्ही खालील कार्डवरून \"$actionTitle\" सुरक्षितपणे उघडू शकता."
            AssistantLanguage.MARWARI -> "थे अभी ऑफलाइन हो सा, पण नीचे दिए कार्ड सूं \"$actionTitle\" खोल सको हो।"
            else -> "You're currently offline, but this phone action works without internet. Confirm \"$actionTitle\" below to launch it safely."
        }

    private fun localizedOfflineUnavailableMessage(lang: AssistantLanguage, nowFormatted: String): String =
        when (lang) {
            AssistantLanguage.HINDI -> "ऑफलाइन मोड सक्रिय है। Gemini AI उत्तरों के लिए इंटरनेट आवश्यक है।\n\nस्थानीय समय: $nowFormatted\nआप 'Phone & Offline' टैब में सेव की गई जानकारी, नोट्स और फोन शॉर्टकट उपयोग कर सकते हैं।"
            AssistantLanguage.MARATHI -> "ऑफलाइन मोड सुरू आहे. Gemini AI उत्तरांसाठी इंटरनेट आवश्यक आहे.\n\nसध्याची वेळ: $nowFormatted\nतुम्ही 'Phone & Offline' टॅबमध्ये जतन केलेली माहिती, नोट्स आणि फोन शॉर्टकट वापरू शकता."
            AssistantLanguage.MARWARI -> "ऑफलाइन मोड चालू है सा। Gemini AI जवाब खातिर इंटरनेट जरूरी है।\n\nअबरारो टेम: $nowFormatted\nथे 'Phone & Offline' टैब में सेव जानकारी अर फोन शॉर्टकट काम में ले सको हो।"
            else -> "Offline Mode is active. An internet connection is required for Gemini AI responses.\n\nLocal time: $nowFormatted\nYou can still view saved info, local reminders, and safe phone shortcuts in the Phone & Offline tab."
        }

    private fun buildSavedInfoSummary(lang: AssistantLanguage, snapshot: ArjunUiState): String {
        val prefs = snapshot.preferences
        val name = prefs.userName.ifBlank { "Not set" }
        val city = prefs.userCity.ifBlank { "Not set" }
        val bio = prefs.quickBioNote.ifBlank { "None" }
        val notesCount = snapshot.savedNotes.count { !it.isDone }
        return when (lang) {
            AssistantLanguage.HINDI -> "आपकी ऑफलाइन सेव जानकारी:\n• नाम: $name\n• शहर: $city\n• क्विक नोट: $bio\n• सक्रिय रिमाइंडर/नोट्स: $notesCount"
            AssistantLanguage.MARATHI -> "तुमची ऑफलाइन जतन केलेली माहिती:\n• नाव: $name\n• शहर: $city\n• टीप: $bio\n• सक्रिय रिमाइंडर्स/नोट्स: $notesCount"
            AssistantLanguage.MARWARI -> "थारी ऑफलाइन सेव जानकारी सा:\n• नाम: $name\n• शहर: $city\n• खास बात: $bio\n• सक्रिय नोट्स/रिमाइंडर: $notesCount"
            else -> "Your Saved Offline Info:\n• Name: $name\n• City: $city\n• Quick Note: $bio\n• Active Notes & Reminders: $notesCount"
        }
    }
}
