package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantLanguageDetectorTest {
    @Test fun detectsArabicAndEnglishText() {
        assertEquals(AssistantLanguage.ARABIC, AssistantLanguageDetector.detect("حالة الجهاز"))
        assertEquals(AssistantLanguage.ENGLISH, AssistantLanguageDetector.detect("device status"))
    }

    @Test fun ArabicTakesPriorityInMixedTextButPunctuationDoesNot() {
        assertEquals(AssistantLanguage.ARABIC, AssistantLanguageDetector.detect("status حالة"))
        assertEquals(AssistantLanguage.ENGLISH, AssistantLanguageDetector.detect("123 ، ؟"))
    }
}
