package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantCommandRouterTest {
    @Test fun routesOnlyExplicitlySupportedActions() {
        assertEquals(AssistantCommand.OPEN_SETTINGS, AssistantCommandRouter.route("افتح الإعدادات"))
        assertEquals(
            AssistantCommand.DEVICE_STATUS_NOT_AVAILABLE,
            AssistantCommandRouter.route("حالة الجهاز")
        )
    }

    @Test fun unknownCommandsRemainNonExecutable() {
        assertEquals(AssistantCommand.UNKNOWN, AssistantCommandRouter.route("send a message"))
        assertEquals(AssistantCommand.UNKNOWN, AssistantCommandRouter.route("افتح الكاميرا"))
        assertEquals(AssistantCommand.SHOW_HELP, AssistantCommandRouter.route("ماذا تستطيع؟"))
    }
}
