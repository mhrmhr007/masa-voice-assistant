package com.masido.masaassistant.core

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
        val normalized = input.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return AssistantIntent.UNKNOWN
        return when (normalized) {
            "open settings", "settings", "افتح الاعدادات", "افتح الإعدادات", "الإعدادات" ->
                AssistantIntent.OPEN_SETTINGS
            "check device status", "device status", "حالة الجهاز", "افحص حالة الجهاز" ->
                AssistantIntent.CHECK_DEVICE_STATUS
            else -> AssistantIntent.UNKNOWN
        }
    }
}
