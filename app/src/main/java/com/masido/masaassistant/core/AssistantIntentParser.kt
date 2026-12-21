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
    SHOW_HELP,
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
            "go to settings",
            "open device settings",
            "افتح الاعدادات",
            "افتح لي الاعدادات",
            "افتح اعدادات الجهاز",
            "افتح لي اعدادات الجهاز",
            "افتح الضبط",
            "روح للاعدادات",
            "اذهب الى الاعدادات",
            "افتح اعدادات الموبايل",
            "الاعدادات" -> AssistantIntent.OPEN_SETTINGS

            "check device status",
            "check my device status",
            "device status",
            "حالة الجهاز",
            "افحص حالة الجهاز",
            "اعرض حالة الجهاز" -> AssistantIntent.CHECK_DEVICE_STATUS

            "help",
            "show help",
            "what can you do",
            "مساعدة",
            "ساعدني",
            "ماذا تستطيع",
            "ماذا يمكنك ان تفعل",
            "اعرض المساعدة" -> AssistantIntent.SHOW_HELP

            else -> AssistantIntent.UNKNOWN
        }
    }

    private fun normalize(input: String): String {
        val compatibilityNormalized = Normalizer.normalize(input, Normalizer.Form.NFKC)
            .lowercase(Locale.ROOT)

        return compatibilityNormalized
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace(Regex("[\\p{P}\\p{S}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
