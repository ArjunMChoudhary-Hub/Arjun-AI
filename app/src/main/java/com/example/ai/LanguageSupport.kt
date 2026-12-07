package com.example.ai

import java.util.Locale

enum class AssistantLanguage(
    val code: String,
    val englishName: String,
    val nativeLabel: String,
    val speechLocaleTag: String
) {
    AUTO("auto", "Auto-Detect", "Auto (EN/HI/MR/MWR)", "hi-IN"),
    ENGLISH("en", "English", "English", "en-IN"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN"),
    MARATHI("mr", "Marathi", "मराठी", "mr-IN"),
    MARWARI("mwr", "Marwari", "मारवाड़ी", "hi-IN");

    fun toTtsLocale(): Locale = when (this) {
        ENGLISH -> Locale("en", "IN")
        HINDI -> Locale("hi", "IN")
        MARATHI -> Locale("mr", "IN")
        MARWARI -> Locale("hi", "IN") // Hindi Devanagari TTS voices pronounce Marwari accurately
        AUTO -> Locale("en", "IN")
    }

    companion object {
        fun fromCode(code: String?): AssistantLanguage {
            return entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: ENGLISH
        }

        fun fromPreferenceCode(code: String?): AssistantLanguage {
            return entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: AUTO
        }
    }
}

data class ParsedModelReply(
    val detectedLanguage: AssistantLanguage,
    val cleanText: String
)

object LanguageDetector {

    private val tagRegex = Regex("^\\s*\\[lang:([a-zA-Z]{2,4})\\]\\s*", RegexOption.IGNORE_CASE)
    private val partialTagPrefixRegex = Regex("^\\s*\\[l?a?n?g?:?[a-zA-Z]{0,4}$")

    private val marwariKeywords = listOf(
        "खम्मा", "घणी", "म्हारो", "म्हारी", "म्हारे", "थारो", "थारी", "थारे",
        "कोनी", "काईं", "काइ", "पधारो", "घणो", "बढ़िया सा", "रयो", "गयो", "आयो",
        "khammaghani", "khamma", "ghani", "mharo", "mhari", "tharo", "thari",
        "koni", "kai", "padharo", "ghano", "marwari", "marwadi"
    )

    private val marathiKeywords = listOf(
        "आहे", "आहेत", "नाही", "तुम्ही", "काय", "माझं", "माझा", "माझी",
        "मला", "कसं", "कसे", "बरं", "हवं", "येथे", "सांगा", "करा", "होते",
        "tumhi", "kay", "ahe", "nahi", "maza", "majha", "mala", "kasa", "kase",
        "bara", "sanga", "marathi"
    )

    private val hindiRomanKeywords = listOf(
        "namaste", "kaise", "kya", "hai", "hain", "batao", "samjhao", "madad",
        "shukriya", "dhanyawad", "aap", "mera", "meri", "karo", "padhai",
        "homework", "samajh", "hindi", "kripya", "bataiye"
    )

    fun extractModelTag(raw: String, fallbackLanguage: AssistantLanguage): ParsedModelReply {
        val match = tagRegex.find(raw)
        if (match != null) {
            val code = match.groupValues[1].lowercase(Locale.ROOT)
            val lang = AssistantLanguage.fromCode(code)
            val cleaned = raw.removeRange(match.range).trimStart()
            return ParsedModelReply(lang, cleaned)
        }
        // Hide incomplete "[lang:..." prefix while first chunk streams
        if (partialTagPrefixRegex.matches(raw)) {
            return ParsedModelReply(fallbackLanguage, "")
        }
        val detected = detectFromText(raw, fallbackLanguage)
        return ParsedModelReply(detected, raw)
    }

    fun detectFromText(
        text: String,
        fallback: AssistantLanguage = AssistantLanguage.ENGLISH
    ): AssistantLanguage {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return fallback

        val lower = trimmed.lowercase(Locale.ROOT)

        // Check Marathi-specific Devanagari character 'ळ' or strong keywords first
        if (trimmed.contains('ळ') || marathiKeywords.any { containsWordOrScript(lower, trimmed, it) }) {
            return AssistantLanguage.MARATHI
        }

        // Check Marwari distinctive vocabulary
        if (marwariKeywords.any { containsWordOrScript(lower, trimmed, it) }) {
            return AssistantLanguage.MARWARI
        }

        // Check if text contains Devanagari characters -> default Hindi
        val hasDevanagari = trimmed.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) {
            return AssistantLanguage.HINDI
        }

        // Check Romanized Hindi keywords
        if (hindiRomanKeywords.any { containsWholeWord(lower, it) }) {
            return AssistantLanguage.HINDI
        }

        return if (fallback == AssistantLanguage.AUTO) AssistantLanguage.ENGLISH else fallback
    }

    private fun containsWordOrScript(lower: String, original: String, token: String): Boolean {
        return if (token.any { it in '\u0900'..'\u097F' }) {
            original.contains(token)
        } else {
            containsWholeWord(lower, token)
        }
    }

    private fun containsWholeWord(text: String, word: String): Boolean {
        val regex = Regex("(^|\\b)${Regex.escape(word)}(\\b|$)")
        return regex.containsMatchIn(text)
    }
}
