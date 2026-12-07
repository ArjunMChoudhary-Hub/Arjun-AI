package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AssistantLanguage
import com.example.data.local.ChatMessageEntity
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraSapphire
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicSurfaceHighest
import com.example.ui.theme.DeepOnAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessageBubble(
    message: ChatMessageEntity,
    isSpeakingThis: Boolean,
    onToggleSpeak: () -> Unit,
    onCopyText: (String) -> Unit,
    onExecuteAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = AssistantLanguage.fromCode(message.languageCode)
    val timeLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp))

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 6.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 20.dp
                ),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.35f)),
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .testTag("user_message_bubble")
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageBadge(language = language)
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .testTag("assistant_message_bubble")
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 6.dp,
                        topEnd = 22.dp,
                        bottomStart = 22.dp,
                        bottomEnd = 22.dp
                    ),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (message.isOfflineReply) {
                            AuroraAmber.copy(alpha = 0.45f)
                        } else {
                            CosmicBorder
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = if (message.isOfflineReply) {
                                                listOf(AuroraAmber, AuroraIndigo)
                                            } else {
                                                listOf(AuroraCyan, AuroraSapphire)
                                            }
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (message.isOfflineReply) {
                                        Icons.Default.CloudOff
                                    } else {
                                        Icons.Default.AutoAwesome
                                    },
                                    contentDescription = "Arjun AI",
                                    tint = DeepOnAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = if (message.isOfflineReply) "Arjun AI · Offline" else "Arjun AI",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LanguageBadge(language = language)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onToggleSpeak,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("tts_button_${message.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = if (isSpeakingThis) "Stop speaking" else "Speak reply",
                                        tint = if (isSpeakingThis) AuroraCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onCopyText(message.text) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("copy_button_${message.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy reply",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = message.suggestedActionType != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (message.suggestedActionType != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SuggestedActionCard(
                            title = message.suggestedActionTitle ?: "Phone Action",
                            description = message.suggestedActionDesc ?: "Requires your confirmation to launch.",
                            onConfirm = onExecuteAction
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StreamingReplyBubble(
    text: String,
    language: AssistantLanguage,
    isThinkingOnly: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(
            topStart = 6.dp,
            topEnd = 22.dp,
            bottomStart = 22.dp,
            bottomEnd = 22.dp
        ),
        color = CosmicSurfaceElevated,
        border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.4f)),
        modifier = modifier
            .widthIn(max = 340.dp)
            .testTag("streaming_reply_bubble")
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AuroraCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isThinkingOnly) "Arjun AI is thinking..." else "Arjun AI",
                    style = MaterialTheme.typography.labelLarge,
                    color = AuroraCyan
                )
                if (!isThinkingOnly) {
                    LanguageBadge(language = language)
                }
            }
            if (!isThinkingOnly && text.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$text ▍",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun SuggestedActionCard(
    title: String,
    description: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHighest),
        border = BorderStroke(1.dp, AuroraIndigo.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = AuroraIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = DeepOnAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_phone_action_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm & Open")
            }
        }
    }
}

@Composable
fun LanguageBadge(
    language: AssistantLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = AuroraCyan.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, AuroraCyan.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = language.nativeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = AuroraCyan,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}
