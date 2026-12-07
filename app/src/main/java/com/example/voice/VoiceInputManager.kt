package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.ai.AssistantLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "VoiceInputManager"

sealed interface VoiceListeningState {
    data object Idle : VoiceListeningState
    data class Listening(
        val partialText: String = "",
        val rmsLevel: Float = 0f
    ) : VoiceListeningState
    data class Error(val message: String) : VoiceListeningState
}

class VoiceInputManager(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<VoiceListeningState>(VoiceListeningState.Idle)
    val state: StateFlow<VoiceListeningState> = _state.asStateFlow()

    fun isSpeechRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun startListening(
        preferredLanguage: AssistantLanguage,
        onFinalResult: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = VoiceListeningState.Error(
                "No speech recognition service is installed on this device. You can type your message below."
            )
            return
        }

        stopListeningInternal()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = VoiceListeningState.Listening()
            }

            override fun onBeginningOfSpeech() {
                // Keep listening state active
            }

            override fun onRmsChanged(rmsdB: Float) {
                val current = _state.value
                if (current is VoiceListeningState.Listening) {
                    // Normalize typical SpeechRecognizer rmsdB (-2..10) to 0f..1f
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _state.value = current.copy(rmsLevel = normalized)
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                // Wait for final results callback
            }

            override fun onError(error: Int) {
                val message = mapSpeechError(error)
                Log.w(TAG, "SpeechRecognizer error code=$error: $message")
                _state.value = if (error == SpeechRecognizer.ERROR_CLIENT) {
                    VoiceListeningState.Idle
                } else {
                    VoiceListeningState.Error(message)
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull().orEmpty().trim()
                _state.value = VoiceListeningState.Idle
                if (transcript.isNotEmpty()) {
                    onFinalResult(transcript)
                } else {
                    _state.value = VoiceListeningState.Error("I didn't catch that. Please try speaking again.")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull().orEmpty()
                val current = _state.value
                if (current is VoiceListeningState.Listening && partial.isNotBlank()) {
                    _state.value = current.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, preferredLanguage.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, preferredLanguage.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        try {
            _state.value = VoiceListeningState.Listening()
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _state.value = VoiceListeningState.Error(
                e.localizedMessage ?: "Unable to start microphone listener."
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.w(TAG, "stopListening ignored", e)
        }
        _state.value = VoiceListeningState.Idle
    }

    fun cancelListening() {
        stopListeningInternal()
        _state.value = VoiceListeningState.Idle
    }

    fun clearError() {
        if (_state.value is VoiceListeningState.Error) {
            _state.value = VoiceListeningState.Idle
        }
    }

    fun release() {
        stopListeningInternal()
    }

    private fun stopListeningInternal() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "SpeechRecognizer destroy error", e)
        }
        speechRecognizer = null
    }

    private fun mapSpeechError(code: Int): String = when (code) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please check your microphone."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required to listen."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice recognition needs an internet connection on this device."
        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch any words. Tap the mic and speak clearly."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Try again in a moment."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the mic when you're ready."
        else -> "Voice input could not complete (error $code)."
    }
}
