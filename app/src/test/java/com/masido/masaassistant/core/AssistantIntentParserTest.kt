package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantIntentParserTest {
    @Test fun recognizesEnglishSettingsCommands() {
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("open settings"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("  SETTINGS  "))
    }

    @Test fun recognizesArabicSettingsCommands() {
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح الإعدادات"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح الاعدادات"))
    }

    @Test fun recognizesDeviceStatusWithoutExecutingIt() {
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("device status"))
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("حالة الجهاز"))
    }

    @Test fun rejectsUnknownAndEmptyCommands() {
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse(""))
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse("send a message"))
    }
}
