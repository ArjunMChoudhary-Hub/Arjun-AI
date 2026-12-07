package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.ai.AssistantLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

private const val TAG = "TextToSpeechManager"

data class TtsState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val speakingMessageId: Long? = null
)

class TextToSpeechManager(context: Context) {

    private val _state = MutableStateFlow(TtsState())
    val state: StateFlow<TtsState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                _state.value = _state.value.copy(isReady = true)
                Log.d(TAG, "TextToSpeech initialized successfully.")
            } else {
                Log.e(TAG, "TextToSpeech initialization failed with status=$status")
            }
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.value = _state.value.copy(isSpeaking = true)
                }

                override fun onDone(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        speakingMessageId = null
                    )
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        speakingMessageId = null
                    )
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        speakingMessageId = null
                    )
                }
            })
        }
    }

    fun speak(
        text: String,
        language: AssistantLanguage,
        speechRate: Float = 1.0f,
        messageId: Long? = null
    ) {
        val engine = tts ?: return
        if (!_state.value.isReady) {
            Log.w(TAG, "TTS not ready yet.")
            return
        }

        val cleanText = text
            .replace(Regex("[*#`_]"), "")
            .trim()
        if (cleanText.isEmpty()) return

        val locale = language.toTtsLocale()
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "Locale $locale missing/unsupported, falling back to default.")
            engine.setLanguage(AssistantLanguage.ENGLISH.toTtsLocale())
        }

        engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.6f))
        val utteranceId = UUID.randomUUID().toString()
        _state.value = _state.value.copy(
            isSpeaking = true,
            speakingMessageId = messageId
        )
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        _state.value = _state.value.copy(
            isSpeaking = false,
            speakingMessageId = null
        )
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS", e)
        }
        tts = null
    }
}
