package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantIntentParserTest {
    @Test fun recognizesEnglishSettingsCommands() {
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("open settings"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("  SETTINGS  "))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("Open Android Settings!"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("settings, please"))
    }

    @Test fun recognizesArabicSettingsCommands() {
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح الإعدادات"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح الاعدادات"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح لي إعدادات الجهاز"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("الإِعْدَادَات؟"))
    }

    @Test fun recognizesDeviceStatusWithoutExecutingIt() {
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("device status"))
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("check my device status"))
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("حالة الجهاز"))
        assertEquals(AssistantIntent.CHECK_DEVICE_STATUS, AssistantIntentParser.parse("اِفْحَصْ حَالَةَ الْجِهَاز"))
    }

    @Test fun recognizesHelpInArabicAndEnglish() {
        assertEquals(AssistantIntent.SHOW_HELP, AssistantIntentParser.parse("help"))
        assertEquals(AssistantIntent.SHOW_HELP, AssistantIntentParser.parse("What can you do?"))
        assertEquals(AssistantIntent.SHOW_HELP, AssistantIntentParser.parse("ماذا تستطيع؟"))
        assertEquals(AssistantIntent.SHOW_HELP, AssistantIntentParser.parse("ماذا يمكنك أن تفعل"))
    }

    @Test fun normalizesUnicodePunctuationAndEgyptianSettingsPhrases() {
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("روح للإعدادات…"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("افتح الضبط"))
        assertEquals(AssistantIntent.OPEN_SETTINGS, AssistantIntentParser.parse("GO TO SETTINGS"))
    }

    @Test fun rejectsUnknownAndEmptyCommands() {
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse(""))
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse("   "))
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse("send a message"))
        assertEquals(AssistantIntent.UNKNOWN, AssistantIntentParser.parse("افتح الكاميرا"))
    }
}
