package com.example

import com.example.ai.AssistantLanguage
import com.example.ai.LanguageDetector
import org.junit.Assert.assertEquals
import org.junit.Test

class ArjunLogicUnitTest {

    @Test
    fun `detects English, Hindi, Marathi, and Marwari accurately`() {
        assertEquals(
            AssistantLanguage.ENGLISH,
            LanguageDetector.detectFromText("Explain gravity in simple words")
        )
        assertEquals(
            AssistantLanguage.HINDI,
            LanguageDetector.detectFromText("न्यूटन के नियम समझाओ")
        )
        assertEquals(
            AssistantLanguage.MARATHI,
            LanguageDetector.detectFromText("मला गणिताचा अभ्यास करायचा आहे")
        )
        assertEquals(
            AssistantLanguage.MARWARI,
            LanguageDetector.detectFromText("खम्मा घणी सा! म्हारो नाम अर्जुन है")
        )
    }

    @Test
    fun `extractModelTag strips tag and detects language`() {
        val parsed = LanguageDetector.extractModelTag(
            raw = "[lang:mwr] खम्मा घणी सा! बताओ काईं मदद करूँ?",
            fallbackLanguage = AssistantLanguage.ENGLISH
        )
        assertEquals(AssistantLanguage.MARWARI, parsed.detectedLanguage)
        assertEquals("खम्मा घणी सा! बताओ काईं मदद करूँ?", parsed.cleanText)
    }

    @Test
    fun `extractModelTag hides partial streaming tag prefix`() {
        val partial = LanguageDetector.extractModelTag(
            raw = "[lan",
            fallbackLanguage = AssistantLanguage.HINDI
        )
        assertEquals("", partial.cleanText)
    }
}
