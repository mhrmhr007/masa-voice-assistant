package com.masido.masaassistant.core

import java.text.Normalizer
import java.util.Locale

/**
 * Converts supported phrases into safe, declarative intents.
 * This parser never performs Android actions or accesses device data.
 */
enum class AssistantIntent {
    OPEN_SETTINGS,
    CHECK_DEVICE_STATUS,
    UNKNOWN
}

object AssistantIntentParser {
    fun parse(input: String): AssistantIntent {
        val normalized = normalize(input)
        if (normalized.isEmpty()) return AssistantIntent.UNKNOWN

        return when (normalized) {
            "open settings",
            "open android settings",
            "settings",
            "settings please",
            "افتح الاعدادات",
            "افتح لي الاعدادات",
            "افتح اعدادات الجهاز",
            "افتح لي اعدادات الجهاز",
            "الاعدادات" -> AssistantIntent.OPEN_SETTINGS

            "check device status",
            "check my device status",
            "device status",
            "حالة الجهاز",
            "افحص حالة الجهاز",
            "اعرض حالة الجهاز" -> AssistantIntent.CHECK_DEVICE_STATUS

            else -> AssistantIntent.UNKNOWN
        }
    }

    private fun normalize(input: String): String {
        val compatibilityNormalized = Normalizer.normalize(input, Normalizer.Form.NFKC)
            .lowercase(Locale.ROOT)

        return compatibilityNormalized
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace(Regex("[\\p{Punct}،؛؟！。，]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
