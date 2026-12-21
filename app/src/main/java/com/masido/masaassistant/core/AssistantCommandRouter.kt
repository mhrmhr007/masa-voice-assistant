package com.masido.masaassistant.core

/** Maps parsed user intent to an explicitly supported application command. */
enum class AssistantCommand {
    OPEN_SETTINGS,
    DEVICE_STATUS_NOT_AVAILABLE,
    UNKNOWN
}

object AssistantCommandRouter {
    fun route(input: String): AssistantCommand =
        when (AssistantIntentParser.parse(input)) {
            AssistantIntent.OPEN_SETTINGS -> AssistantCommand.OPEN_SETTINGS
            AssistantIntent.CHECK_DEVICE_STATUS -> AssistantCommand.DEVICE_STATUS_NOT_AVAILABLE
            AssistantIntent.UNKNOWN -> AssistantCommand.UNKNOWN
        }
}
