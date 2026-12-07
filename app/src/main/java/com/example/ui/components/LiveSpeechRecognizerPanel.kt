package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.AssistantLanguage
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicSurfaceHighest
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.DeepOnAccent
import kotlin.math.sin

private const val TAG = "LiveSpeechPanel"

enum class SpeechRecognitionLocale(
    val languageTag: String,
    val displayLabel: String,
    val hintText: String,
    val assistantLanguage: AssistantLanguage
) {
    ENGLISH(
        languageTag = "en-IN",
        displayLabel = "English",
        hintText = "Speak in English...",
        assistantLanguage = AssistantLanguage.ENGLISH
    ),
    HINDI(
        languageTag = "hi-IN",
        displayLabel = "हिन्दी (Hindi)",
        hintText = "हिन्दी में बोलें...",
        assistantLanguage = AssistantLanguage.HINDI
    )
}

/**
 * Self-contained Jetpack Compose component implementing Android's [SpeechRecognizer] API
 * to capture live audio input with dedicated Hindi (`hi-IN`) and English (`en-IN`) support.
 */
@Composable
fun LiveSpeechRecognizerPanel(
    initialAssistantLanguage: AssistantLanguage,
    autoStartOnOpen: Boolean = true,
    onTranscriptReady: (transcript: String, locale: SpeechRecognitionLocale) -> Unit,
    onListeningStateChanged: (isListening: Boolean, rmsLevel: Float) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedLocale by remember {
        mutableStateOf(
            if (initialAssistantLanguage == AssistantLanguage.HINDI ||
                initialAssistantLanguage == AssistantLanguage.MARWARI
            ) {
                SpeechRecognitionLocale.HINDI
            } else {
                SpeechRecognitionLocale.ENGLISH
            }
        )
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isListening by remember { mutableStateOf(false) }
    var rmsLevel by remember { mutableFloatStateOf(0f) }
    var partialTranscript by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Tap microphone to start listening") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isSpeechSupported = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    val currentLocaleState by rememberUpdatedState(selectedLocale)
    val currentOnTranscript by rememberUpdatedState(onTranscriptReady)
    val currentOnListeningChanged by rememberUpdatedState(onListeningStateChanged)

    val speechRecognizer = remember(context) {
        if (isSpeechSupported) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    fun startSpeechCapture(locale: SpeechRecognitionLocale) {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            errorMessage = "Speech recognition service is unavailable on this device. Ensure Google Speech Services is enabled."
            return
        }
        errorMessage = null
        partialTranscript = ""
        statusMessage = locale.hintText

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        try {
            recognizer.cancel()
            isListening = true
            currentOnListeningChanged(true, 0f)
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            isListening = false
            rmsLevel = 0f
            currentOnListeningChanged(false, 0f)
            errorMessage = e.localizedMessage ?: "Unable to start microphone."
        }
    }

    fun stopSpeechCapture() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.w(TAG, "stopListening ignored", e)
        }
        isListening = false
        rmsLevel = 0f
        currentOnListeningChanged(false, 0f)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startSpeechCapture(currentLocaleState)
        } else {
            errorMessage = "Microphone permission is required for Hindi and English voice input."
        }
    }

    DisposableEffect(speechRecognizer) {
        if (speechRecognizer != null) {
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    errorMessage = null
                    statusMessage = currentLocaleState.hintText
                    currentOnListeningChanged(true, 0.1f)
                }

                override fun onBeginningOfSpeech() {
                    statusMessage = "Capturing live audio..."
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    rmsLevel = normalized
                    if (isListening) {
                        currentOnListeningChanged(true, normalized)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    statusMessage = "Processing speech..."
                }

                override fun onError(error: Int) {
                    isListening = false
                    rmsLevel = 0f
                    currentOnListeningChanged(false, 0f)
                    if (error != SpeechRecognizer.ERROR_CLIENT) {
                        errorMessage = mapSpeechRecognizerError(error)
                        statusMessage = "Tap microphone to retry"
                    }
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    rmsLevel = 0f
                    currentOnListeningChanged(false, 0f)
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val recognized = matches?.firstOrNull().orEmpty().trim()
                    if (recognized.isNotEmpty()) {
                        partialTranscript = recognized
                        currentOnTranscript(recognized, currentLocaleState)
                    } else {
                        errorMessage = "Didn't catch any words. Please try speaking again."
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull().orEmpty().trim()
                    if (partial.isNotEmpty()) {
                        partialTranscript = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }

        onDispose {
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (e: Exception) {
                Log.w(TAG, "Error destroying SpeechRecognizer", e)
            }
            currentOnListeningChanged(false, 0f)
        }
    }

    LaunchedEffect(autoStartOnOpen, hasAudioPermission, isSpeechSupported) {
        if (autoStartOnOpen && hasAudioPermission && isSpeechSupported) {
            startSpeechCapture(selectedLocale)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHighest),
        border = BorderStroke(
            width = 1.dp,
            color = if (isListening) AuroraEmerald.copy(alpha = 0.7f) else CosmicBorder
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("live_speech_recognizer_panel")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header + Close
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
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = if (isListening) AuroraEmerald else AuroraCyan
                    )
                    Column {
                        Text(
                            text = "Live Voice Input",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isListening) AuroraEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        stopSpeechCapture()
                        onClose()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_live_speech_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close live voice input",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hindi & English Language Switcher
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeechRecognitionLocale.entries.forEach { localeOption ->
                    val selected = selectedLocale == localeOption
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (selectedLocale != localeOption) {
                                selectedLocale = localeOption
                                if (hasAudioPermission && isSpeechSupported) {
                                    startSpeechCapture(localeOption)
                                }
                            }
                        },
                        label = { Text(localeOption.displayLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraCyan.copy(alpha = 0.22f),
                            selectedLabelColor = AuroraCyan
                        ),
                        modifier = Modifier.testTag("speech_locale_${localeOption.languageTag}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!hasAudioPermission) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Allow microphone access to use Hindi & English voice recognition. Arjun AI only listens while this panel is active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraCyan,
                                contentColor = DeepOnAccent
                            ),
                            modifier = Modifier.testTag("speech_grant_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Allow Microphone")
                        }
                    }
                }
            } else {
                // Live Audio Waveform Visualizer
                LiveAudioWaveformBars(
                    isListening = isListening,
                    rmsLevel = rmsLevel
                )

                if (partialTranscript.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CosmicVoid.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, CosmicBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = partialTranscript,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("live_speech_partial_text")
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AuroraRose.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = AuroraRose,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isListening) {
                        OutlinedButton(
                            onClick = { stopSpeechCapture() },
                            border = BorderStroke(1.dp, AuroraCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_speech_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = null,
                                tint = AuroraCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop Listening", color = AuroraCyan)
                        }
                    } else {
                        Button(
                            onClick = { startSpeechCapture(selectedLocale) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraCyan,
                                contentColor = DeepOnAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_speech_start_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Speak (${selectedLocale.displayLabel})")
                        }
                    }

                    if (partialTranscript.isNotBlank()) {
                        Button(
                            onClick = {
                                val text = partialTranscript.trim()
                                stopSpeechCapture()
                                if (text.isNotEmpty()) {
                                    onTranscriptReady(text, selectedLocale)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraEmerald,
                                contentColor = DeepOnAccent
                            ),
                            modifier = Modifier.testTag("live_speech_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send voice transcript",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAudioWaveformBars(
    isListening: Boolean,
    rmsLevel: Float
) {
    val barCount = 16
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicVoid.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val waveFactor = 0.45f + 0.55f * kotlin.math.abs(sin((i + 1) * 0.7f + rmsLevel * 4f))
            val targetFraction = if (isListening) {
                (0.22f + rmsLevel * 0.78f * waveFactor).coerceIn(0.18f, 1f)
            } else {
                0.18f
            }
            val animatedFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = spring(stiffness = 420f, dampingRatio = 0.7f),
                label = "waveform_bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(26.dp * animatedFraction)
                    .clip(CircleShape)
                    .background(if (isListening) AuroraEmerald else AuroraCyan.copy(alpha = 0.45f))
            )
        }
    }
}

private fun mapSpeechRecognizerError(code: Int): String = when (code) {
    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Check your phone's microphone."
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required to listen."
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice recognition needs an active internet connection on this phone."
    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch any words. Tap Speak and talk clearly."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a second and try again."
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap Speak when you're ready."
    else -> "Speech recognition error ($code). Please try again."
}
