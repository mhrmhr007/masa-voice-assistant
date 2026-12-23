package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalAssistantEngineTest {
    private val engine = LocalAssistantEngine()

    @Test fun returnsArabicAndEnglishHelp() {
        assertEquals(
            "أستطيع حالياً فتح إعدادات Android وعرض المساعدة. فحص الجهاز والذكاء الاصطناعي والذاكرة والتذكيرات قيد التطوير.",
            engine.respond("مساعدة").text
        )
        assertEquals(
            "I can currently open Android Settings and show help. Device diagnostics, AI, memory, and reminders are still in development.",
            engine.respond("help").text
        )
    }

    @Test fun onlyExplicitAllowListedIntentProducesPlatformAction() {
        assertEquals(AssistantAction.OPEN_SETTINGS, engine.respond("open settings").action)
        assertNull(engine.respond("open camera").action)
        assertNull(engine.respond("send a message").action)
        assertNull(engine.respond("حالة الجهاز").action)
    }

    @Test fun reportsUnsupportedDeviceStatusWithoutClaimingToReadData() {
        val reply = engine.respond("device status")
        assertNull(reply.action)
        assertEquals(
            "Device status checks are not available yet. I have not read any device data.",
            reply.text
        )
    }
}
