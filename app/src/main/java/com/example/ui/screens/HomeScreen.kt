package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AssistantLanguage
import com.example.data.local.ChatMessageEntity
import com.example.ui.AiReplyUiState
import com.example.ui.ArjunUiState
import com.example.ui.OrbVisualMode
import androidx.compose.runtime.mutableFloatStateOf
import com.example.ui.components.ArjunOrb
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.LiveSpeechRecognizerPanel
import com.example.ui.components.StreamingReplyBubble
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraSapphire
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicSurfaceHighest
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.DeepOnAccent
import com.example.voice.VoiceListeningState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class StarterPrompt(
    val languageLabel: String,
    val prompt: String
)

private val starterPrompts = listOf(
    StarterPrompt("English", "Explain photosynthesis in simple words for school homework"),
    StarterPrompt("हिन्दी", "न्यूटन के गति के नियम आसान भाषा में समझाओ"),
    StarterPrompt("मराठी", "मला गणिताचा अभ्यास करण्यासाठी ५ मिनिटांचा टाइमर लाव"),
    StarterPrompt("मारवाड़ी", "खम्मा घणी सा! राजस्थान के इतिहास के बारे में बताओ")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: ArjunUiState,
    onSendMessage: (String) -> Unit,
    onVoiceTranscriptReady: (String, AssistantLanguage) -> Unit,
    onStopSpeaking: () -> Unit,
    onStopListening: () -> Unit,
    onCancelListening: () -> Unit,
    onDismissVoiceError: () -> Unit,
    onDismissAiError: () -> Unit,
    onToggleSpeakMessage: (ChatMessageEntity) -> Unit,
    onExecuteSuggestedAction: (ChatMessageEntity) -> Unit,
    onClearHistory: () -> Unit,
    onToggleOfflinePreview: (Boolean) -> Unit,
    onOpenPhoneTab: () -> Unit,
    onCopiedToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showLiveSpeechPanel by rememberSaveable { mutableStateOf(false) }
    var liveComposableListening by remember { mutableStateOf(false) }
    var liveComposableRms by remember { mutableFloatStateOf(0f) }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    val isAnyListening = liveComposableListening || uiState.voiceState is VoiceListeningState.Listening
    val rmsLevel = if (liveComposableListening) {
        liveComposableRms
    } else {
        (uiState.voiceState as? VoiceListeningState.Listening)?.rmsLevel ?: 0f
    }
    val effectiveOrbMode = if (liveComposableListening) OrbVisualMode.LISTENING else uiState.orbMode

    LaunchedEffect(uiState.messages.size, uiState.aiReplyState) {
        val totalItems = uiState.messages.size +
            if (uiState.aiReplyState is AiReplyUiState.Thinking || uiState.aiReplyState is AiReplyUiState.Streaming) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CosmicSurfaceElevated,
            title = { Text(stringResource(R.string.clear_history_title)) },
            text = { Text(stringResource(R.string.clear_history_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraRose,
                        contentColor = DeepOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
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
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
        ) {
            // Top Status Header
            HomeHeaderBar(
                uiState = uiState,
                onToggleOfflinePreview = onToggleOfflinePreview,
                onClearClick = { showClearDialog = true }
            )

            // Offline Mode Banner
            AnimatedVisibility(
                visible = uiState.isEffectiveOffline,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                OfflineModeBanner(
                    currentTimeMillis = uiState.currentTimeMillis,
                    savedName = uiState.preferences.userName,
                    activeNotesCount = uiState.savedNotes.count { !it.isDone },
                    onOpenPhoneTab = onOpenPhoneTab
                )
            }

            // Main Chat / Hero Content
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (uiState.messages.isEmpty() && uiState.aiReplyState is AiReplyUiState.Idle) {
                    EmptyAssistantHero(
                        orbMode = effectiveOrbMode,
                        uiState = uiState,
                        rmsLevel = rmsLevel,
                        onSelectPrompt = { prompt ->
                            onSendMessage(prompt)
                        }
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("chat_history_list")
                    ) {
                        item(key = "compact_orb_header") {
                            CompactOrbStatusStrip(
                                mode = effectiveOrbMode,
                                rmsLevel = rmsLevel,
                                detectedLanguage = uiState.lastDetectedLanguage
                            )
                        }

                        items(
                            items = uiState.messages,
                            key = { it.id }
                        ) { message ->
                            ChatMessageBubble(
                                message = message,
                                isSpeakingThis = uiState.ttsState.isSpeaking &&
                                    uiState.ttsState.speakingMessageId == message.id,
                                onToggleSpeak = { onToggleSpeakMessage(message) },
                                onCopyText = { text ->
                                    clipboard.setText(AnnotatedString(text))
                                    onCopiedToast()
                                },
                                onExecuteAction = { onExecuteSuggestedAction(message) }
                            )
                        }

                        when (val replyState = uiState.aiReplyState) {
                            is AiReplyUiState.Thinking -> {
                                item(key = "thinking_bubble") {
                                    StreamingReplyBubble(
                                        text = "",
                                        language = uiState.lastDetectedLanguage,
                                        isThinkingOnly = true
                                    )
                                }
                            }
                            is AiReplyUiState.Streaming -> {
                                item(key = "streaming_bubble") {
                                    StreamingReplyBubble(
                                        text = replyState.text,
                                        language = replyState.detectedLanguage,
                                        isThinkingOnly = false
                                    )
                                }
                            }
                            is AiReplyUiState.Error -> {
                                item(key = "error_bubble") {
                                    ErrorAlertBanner(
                                        message = replyState.message,
                                        onDismiss = onDismissAiError
                                    )
                                }
                            }
                            AiReplyUiState.Idle -> Unit
                        }
                    }
                }
            }

            // Voice Error Banner
            AnimatedVisibility(visible = uiState.voiceState is VoiceListeningState.Error) {
                val err = (uiState.voiceState as? VoiceListeningState.Error)?.message.orEmpty()
                ErrorAlertBanner(
                    message = err,
                    onDismiss = onDismissVoiceError,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Live Listening HUD
            AnimatedVisibility(
                visible = uiState.voiceState is VoiceListeningState.Listening,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val listening = uiState.voiceState as? VoiceListeningState.Listening
                if (listening != null) {
                    LiveListeningHud(
                        partialText = listening.partialText,
                        rmsLevel = listening.rmsLevel,
                        preferredLanguage = uiState.preferences.preferredLanguage,
                        onStop = onStopListening,
                        onCancel = onCancelListening
                    )
                }
            }

            // New Live SpeechRecognizer Composable (Hindi & English)
            AnimatedVisibility(
                visible = showLiveSpeechPanel,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                LiveSpeechRecognizerPanel(
                    initialAssistantLanguage = uiState.preferences.preferredLanguage,
                    autoStartOnOpen = true,
                    onTranscriptReady = { transcript, locale ->
                        showLiveSpeechPanel = false
                        liveComposableListening = false
                        liveComposableRms = 0f
                        onVoiceTranscriptReady(transcript, locale.assistantLanguage)
                    },
                    onListeningStateChanged = { listening, rms ->
                        liveComposableListening = listening
                        liveComposableRms = rms
                    },
                    onClose = {
                        showLiveSpeechPanel = false
                        liveComposableListening = false
                        liveComposableRms = 0f
                    }
                )
            }

            // Bottom Composer (Text Input + Microphone Button)
            BottomAssistantComposer(
                inputText = inputText,
                onInputChange = { inputText = it },
                isListening = isAnyListening,
                isThinking = uiState.aiReplyState is AiReplyUiState.Thinking ||
                    uiState.aiReplyState is AiReplyUiState.Streaming,
                isOffline = uiState.isEffectiveOffline,
                onSend = {
                    val toSend = inputText.trim()
                    if (toSend.isNotEmpty()) {
                        inputText = ""
                        onSendMessage(toSend)
                    }
                },
                onMicTap = {
                    onStopSpeaking()
                    showLiveSpeechPanel = !showLiveSpeechPanel
                    if (!showLiveSpeechPanel) {
                        liveComposableListening = false
                        liveComposableRms = 0f
                        onStopListening()
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeHeaderBar(
    uiState: ArjunUiState,
    onToggleOfflinePreview: (Boolean) -> Unit,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CosmicSurfaceHighest,
                    border = BorderStroke(1.dp, CosmicBorder)
                ) {
                    Text(
                        text = "v1.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = AuroraCyan,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (uiState.preferences.preferredLanguage == AssistantLanguage.AUTO) {
                        "Auto · Detected: ${uiState.lastDetectedLanguage.nativeLabel}"
                    } else {
                        "Voice: ${uiState.preferences.preferredLanguage.nativeLabel}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (uiState.isEffectiveOffline) {
                    AuroraAmber.copy(alpha = 0.16f)
                } else {
                    AuroraEmerald.copy(alpha = 0.14f)
                },
                border = BorderStroke(
                    1.dp,
                    if (uiState.isEffectiveOffline) AuroraAmber.copy(alpha = 0.5f) else AuroraEmerald.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onToggleOfflinePreview(!uiState.preferences.forceOfflineMode) }
                    .testTag("network_status_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isEffectiveOffline) Icons.Default.CloudOff else Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = if (uiState.isEffectiveOffline) AuroraAmber else AuroraEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (uiState.isEffectiveOffline) "Offline" else "Online",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (uiState.isEffectiveOffline) AuroraAmber else AuroraEmerald
                    )
                }
            }

            if (uiState.messages.isNotEmpty()) {
                IconButton(
                    onClick = onClearClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("clear_chat_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear chat history",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineModeBanner(
    currentTimeMillis: Long,
    savedName: String,
    activeNotesCount: Int,
    onOpenPhoneTab: () -> Unit
) {
    val timeText = SimpleDateFormat("hh:mm:ss a · EEE, dd MMM", Locale.getDefault())
        .format(Date(currentTimeMillis))

    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("offline_mode_banner")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = AuroraAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = AuroraAmber
                    )
                }
                TextButton(
                    onClick = onOpenPhoneTab,
                    modifier = Modifier.testTag("offline_open_phone_tab")
                ) {
                    Text("Saved Info & Tools", color = AuroraCyan)
                }
            }
            Text(
                text = stringResource(R.string.offline_banner_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.offline_banner_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (savedName.isNotBlank() || activeNotesCount > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = buildString {
                        if (savedName.isNotBlank()) append("Saved profile: $savedName")
                        if (savedName.isNotBlank() && activeNotesCount > 0) append(" · ")
                        if (activeNotesCount > 0) append("$activeNotesCount active offline reminders/notes")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = AuroraCyan
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyAssistantHero(
    orbMode: OrbVisualMode,
    uiState: ArjunUiState,
    rmsLevel: Float,
    onSelectPrompt: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            ArjunOrb(
                mode = orbMode,
                rmsLevel = rmsLevel,
                size = 168.dp,
                modifier = Modifier.testTag("hero_arjun_orb")
            )
        }

        item {
            val greeting = if (uiState.preferences.userName.isNotBlank()) {
                "Namaste, ${uiState.preferences.userName}!"
            } else {
                "Namaste! Khamma Ghani!"
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "I'm Arjun AI — ask by voice or text in English, हिन्दी, मराठी, or मारवाड़ी. I'll detect your language and reply in the same.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 460.dp)
                )
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                starterPrompts.forEachIndexed { index, item ->
                    AssistChip(
                        onClick = { onSelectPrompt(item.prompt) },
                        label = {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(
                                    text = item.languageLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuroraCyan
                                )
                                Text(
                                    text = item.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = CosmicSurfaceElevated
                        ),
                        border = BorderStroke(1.dp, CosmicBorder),
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .testTag("starter_prompt_$index")
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactOrbStatusStrip(
    mode: OrbVisualMode,
    rmsLevel: Float,
    detectedLanguage: AssistantLanguage
) {
    val statusLabel = when (mode) {
        OrbVisualMode.LISTENING -> "Listening live..."
        OrbVisualMode.THINKING -> "Thinking with Gemini..."
        OrbVisualMode.SPEAKING -> "Speaking in ${detectedLanguage.nativeLabel}..."
        OrbVisualMode.OFFLINE -> "Offline Mode · Local tools active"
        OrbVisualMode.IDLE -> "Arjun AI · Ready"
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CosmicSurfaceElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, CosmicBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            ArjunOrb(mode = mode, rmsLevel = rmsLevel, size = 44.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "English · हिन्दी · मराठी · मारवाड़ी",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LiveListeningHud(
    partialText: String,
    rmsLevel: Float,
    preferredLanguage: AssistantLanguage,
    onStop: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHighest),
        border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("live_listening_hud")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        tint = AuroraEmerald
                    )
                    Text(
                        text = "Listening (${preferredLanguage.nativeLabel})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraEmerald
                    )
                }
                Row {
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop listening",
                            tint = AuroraCyan
                        )
                    }
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel voice input",
                            tint = AuroraRose
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { (0.15f + rmsLevel * 0.85f).coerceIn(0f, 1f) },
                color = AuroraEmerald,
                trackColor = CosmicVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            if (partialText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"$partialText\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ErrorAlertBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AuroraRose.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, AuroraRose.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = AuroraRose,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss error",
                    tint = AuroraRose
                )
            }
        }
    }
}

@Composable
private fun BottomAssistantComposer(
    inputText: String,
    onInputChange: (String) -> Unit,
    isListening: Boolean,
    isThinking: Boolean,
    isOffline: Boolean,
    onSend: () -> Unit,
    onMicTap: () -> Unit
) {
    Surface(
        color = CosmicSurface,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = if (isOffline) {
                            "Offline: ask time, saved info, or shortcuts..."
                        } else {
                            "Ask Arjun AI anything..."
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = false,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CosmicSurfaceElevated,
                    unfocusedContainerColor = CosmicSurfaceElevated,
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = CosmicBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_text_input")
            )

            if (inputText.isNotBlank()) {
                Surface(
                    shape = CircleShape,
                    color = AuroraCyan,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isThinking, onClick = onSend)
                        .testTag("send_message_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = DeepOnAccent
                        )
                    }
                }
            }

            // Prominent Voice Microphone Button
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(
                    1.5.dp,
                    if (isListening) AuroraEmerald else AuroraCyan.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isListening) {
                                listOf(AuroraEmerald, AuroraCyan)
                            } else {
                                listOf(AuroraSapphire, AuroraCyan)
                            }
                        )
                    )
                    .clickable(onClick = onMicTap)
                    .testTag("voice_mic_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Start voice conversation",
                        tint = DeepOnAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
