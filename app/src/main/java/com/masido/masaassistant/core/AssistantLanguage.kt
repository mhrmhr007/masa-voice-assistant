package com.masido.masaassistant.core

import java.lang.Character

enum class AssistantLanguage {
    ARABIC,
    ENGLISH
}

/** Lightweight script detection for selecting the local response language. */
object AssistantLanguageDetector {
    fun detect(input: String): AssistantLanguage =
        if (input.any { character ->
                character.isLetter() &&
                    Character.UnicodeScript.of(character.code) == Character.UnicodeScript.ARABIC
            }
        ) {
            AssistantLanguage.ARABIC
        } else {
            AssistantLanguage.ENGLISH
        }
}
