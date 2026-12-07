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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AssistantLanguage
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: ArjunUiState,
    hasMicPermission: Boolean,
    onSelectLanguage: (AssistantLanguage) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onToggleForceOffline: (Boolean) -> Unit,
    onRequestMicPermission: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }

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
                    )
                ) {
                    Text("Clear All")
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
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .testTag("settings_list")
        ) {
            item {
                Text(
                    text = "Settings & Assistant Guide",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Language, voice synthesis, privacy controls, and Version 1.0 roadmap.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Language Preferences
            item {
                SettingsSectionCard(
                    icon = Icons.Default.Language,
                    title = "Language Preferences",
                    subtitle = "Arjun AI supports English, Hindi, Marathi, and Marwari with automatic detection."
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistantLanguage.entries.forEach { lang ->
                            val selected = uiState.preferences.preferredLanguage == lang
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.nativeLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = AuroraCyan
                                ),
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }

            // Voice & Speech Preferences
            item {
                SettingsSectionCard(
                    icon = Icons.Default.RecordVoiceOver,
                    title = "Voice & Text-to-Speech",
                    subtitle = "Configure spoken answers using Android TextToSpeech."
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Speak AI Answers",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Automatically speak replies in the detected language",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.preferences.autoSpeakReplies,
                            onCheckedChange = onToggleAutoSpeak,
                            modifier = Modifier.testTag("auto_speak_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Voice Speed: ${String.format("%.2fx", uiState.preferences.speechRate)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AuroraCyan
                    )
                    Slider(
                        value = uiState.preferences.speechRate,
                        onValueChange = onChangeSpeechRate,
                        valueRange = 0.75f..1.35f,
                        colors = SliderDefaults.colors(
                            thumbColor = AuroraCyan,
                            activeTrackColor = AuroraCyan
                        ),
                        modifier = Modifier.testTag("speech_rate_slider")
                    )
                }
            }

            // Offline Mode Control
            item {
                SettingsSectionCard(
                    icon = Icons.Default.CloudOff,
                    title = "Offline Mode",
                    subtitle = if (uiState.isDeviceOnline) {
                        "Device network: Connected. Toggle below to preview Offline Mode anytime."
                    } else {
                        "Device network: Disconnected. Offline Mode is active automatically."
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Force Offline Mode",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Use only local clock, saved info, notes, and offline shortcuts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.preferences.forceOfflineMode,
                            onCheckedChange = onToggleForceOffline,
                            modifier = Modifier.testTag("force_offline_switch")
                        )
                    }
                }
            }

            // Privacy & Security
            item {
                SettingsSectionCard(
                    icon = Icons.Default.Shield,
                    title = "Privacy & Security",
                    subtitle = "No secret recording. No frontend API keys."
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Microphone Access",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasMicPermission) {
                                    "Granted · Activated only when you tap the mic button"
                                } else {
                                    "Not granted yet · Asked explicitly before listening"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasMicPermission) AuroraEmerald else AuroraAmber
                            )
                        }
                        if (!hasMicPermission) {
                            OutlinedButton(
                                onClick = onRequestMicPermission,
                                modifier = Modifier.testTag("settings_grant_mic_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Grant")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "• Gemini API Security: Powered by Firebase AI Logic + App Check attestation. Zero API keys are hardcoded or packaged in frontend code.\n• Local Data Control: Chat messages and offline notes stay in your private on-device Room database.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        border = BorderStroke(1.dp, AuroraRose.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = null,
                            tint = AuroraRose
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Chat History", color = AuroraRose)
                    }
                }
            }

            // Version 1.0 Transparency & Native Assistant Roadmap
            item {
                SettingsSectionCard(
                    icon = Icons.Default.Lock,
                    title = "Arjun AI v1.0 · System Integration Limits",
                    subtitle = "This is Version 1.0 — an in-app assistant, NOT an Android OS system assistant."
                ) {
                    Text(
                        text = "Additional native Android development required for future OS-level capabilities:",
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraAmber
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RoadmapBullet(
                        title = "1. Default Assistant Integration",
                        detail = "Requires implementing VoiceInteractionService & VoiceInteractionSessionService, registering android.intent.action.ASSIST metadata in AndroidManifest.xml, and requesting RoleManager.ROLE_ASSISTANT."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RoadmapBullet(
                        title = "2. Lock-Screen Support",
                        detail = "Requires VoiceInteractionSession.SHOW_WITH_ASSIST, KeyguardManager integration, showWhenLocked/turnScreenOn flags, and secure unlock prompts before sensitive actions."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RoadmapBullet(
                        title = "3. Wake-Word Detection (\"Hey Arjun\")",
                        detail = "Requires a low-power always-on audio DSP via AlwaysOnHotwordDetector / SoundTrigger (privileged system APIs) or an on-device TFLite Micro / Porcupine engine inside a foregroundServiceType=\"microphone\" service."
                    )
                }
            }

            // Setup & Export Source Code Guide
            item {
                SettingsSectionCard(
                    icon = Icons.Default.Code,
                    title = "Setup & Export Source Code",
                    subtitle = "How to run locally and export the complete Kotlin project."
                ) {
                    RoadmapBullet(
                        title = "Setup Instructions",
                        detail = "1. Open the exported Android project in Android Studio.\n2. Ensure google-services.json (provisioned for Firebase AI Logic & App Check) is in app/.\n3. Add your release reCAPTCHA Enterprise site key to strings.xml (recaptcha_site_key) before Play Store release builds.\n4. Run on Android 7.0+ (API 24+) with microphone and Google Speech Services enabled."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    RoadmapBullet(
                        title = "How to Export Source Code",
                        detail = "In Google AI Studio Build, open the project settings/export menu to Download as ZIP, Push directly to a GitHub repository, or generate a debug/release APK or AAB."
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.dp, CosmicBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AuroraCyan,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun RoadmapBullet(
    title: String,
    detail: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CosmicSurfaceHighest, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = AuroraIndigo,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
