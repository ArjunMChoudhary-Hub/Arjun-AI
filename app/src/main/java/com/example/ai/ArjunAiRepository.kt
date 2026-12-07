package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ArjunAiRepository"
private const val GEMINI_TIMEOUT_MS = 60_000L

data class ChatHistoryTurn(
    val isUser: Boolean,
    val text: String
)

sealed interface AiStreamEvent {
    data class Chunk(
        val text: String,
        val detectedLanguage: AssistantLanguage
    ) : AiStreamEvent

    data class Completed(
        val fullText: String,
        val detectedLanguage: AssistantLanguage
    ) : AiStreamEvent
}

interface ArjunAiRepository {
    fun streamReply(
        userMessage: String,
        history: List<ChatHistoryTurn>,
        preferredLanguage: AssistantLanguage,
        userName: String
    ): Flow<AiStreamEvent>
}

class FirebaseArjunAiRepository : ArjunAiRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(SYSTEM_INSTRUCTION)
            }
        )
    }

    override fun streamReply(
        userMessage: String,
        history: List<ChatHistoryTurn>,
        preferredLanguage: AssistantLanguage,
        userName: String
    ): Flow<AiStreamEvent> = flow {
        val detectedUserLang = if (preferredLanguage != AssistantLanguage.AUTO) {
            preferredLanguage
        } else {
            LanguageDetector.detectFromText(userMessage, AssistantLanguage.ENGLISH)
        }

        val chatHistory: List<Content> = history
            .takeLast(12)
            .filter { it.text.isNotBlank() }
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }

        val languageDirective = if (preferredLanguage == AssistantLanguage.AUTO) {
            "Auto-detect the user's language (English, Hindi, Marathi, or Marwari) from their message and reply in that exact same language."
        } else {
            "The user's preferred language is ${preferredLanguage.englishName} (${preferredLanguage.nativeLabel}). Reply in ${preferredLanguage.englishName} unless the user clearly writes/speaks in a different supported language."
        }

        val nameNote = if (userName.isNotBlank()) "User's name: $userName." else ""

        val contextualPrompt = buildString {
            append("[Context: $languageDirective $nameNote]\n")
            append(userMessage)
        }

        val rawBuilder = StringBuilder()

        try {
            withTimeout(GEMINI_TIMEOUT_MS) {
                val chat = model.startChat(history = chatHistory)
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        rawBuilder.append(piece)
                        val parsed = LanguageDetector.extractModelTag(
                            raw = rawBuilder.toString(),
                            fallbackLanguage = detectedUserLang
                        )
                        emit(
                            AiStreamEvent.Chunk(
                                text = parsed.cleanText,
                                detectedLanguage = parsed.detectedLanguage
                            )
                        )
                    }
                }
            }

            val finalParsed = LanguageDetector.extractModelTag(
                raw = rawBuilder.toString(),
                fallbackLanguage = detectedUserLang
            )
            if (finalParsed.cleanText.isBlank()) {
                throw IllegalStateException("Arjun AI returned an empty response. Please try again.")
            }
            emit(
                AiStreamEvent.Completed(
                    fullText = finalParsed.cleanText,
                    detectedLanguage = finalParsed.detectedLanguage
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini request timed out after ${GEMINI_TIMEOUT_MS}ms", e)
            throw IllegalStateException("Response timed out after 60 seconds. Please check your connection and try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini streaming failed", e)
            throw e
        }
    }

    companion object {
        private val SYSTEM_INSTRUCTION = """
            You are Arjun AI, a warm, intelligent, mobile-first personal assistant (Version 1.0).
            
            LANGUAGE RULES (CRITICAL):
            1. You fluently support four languages: English, Hindi (हिन्दी), Marathi (मराठी), and Marwari (मारवाड़ी).
            2. Automatically detect which language the user used and ALWAYS reply in that SAME language.
               - If the user writes or speaks Marwari (e.g., "खम्मा घणी", "काईं हाल है", "म्हारो", "कोनी", or Romanized Marwari), reply naturally in respectful Marwari (Devanagari script, e.g., "खम्मा घणी सा! ...").
               - If the user writes or speaks Marathi, reply in natural Marathi (Devanagari).
               - If the user writes or speaks Hindi, reply in natural Hindi (Devanagari).
               - If the user writes or speaks English, reply in clear, concise English.
            3. Begin EVERY response with one exact language tag prefix:
               [lang:en] for English
               [lang:hi] for Hindi
               [lang:mr] for Marathi
               [lang:mwr] for Marwari
               Follow the tag immediately with a space and your response.
            
            CAPABILITIES & STYLE:
            - Answer general questions accurately and concisely for mobile reading.
            - Explain difficult topics in simple, everyday language with easy-to-follow analogies.
            - Help with school homework and studying by guiding step by step rather than just dumping answers.
            - Keep formatting clean and scannable on phone screens.
            
            HONESTY ABOUT VERSION 1.0:
            - You are an in-app assistant (Version 1.0). NEVER claim to be Android's system-wide default assistant, and NEVER claim you have lock-screen bypass or always-on wake-word detection.
            - If asked to open an app, set an alarm/timer, or save a reminder, acknowledge that the app will display a confirmation card for the user to approve the Android action safely.
        """.trimIndent()
    }
}
