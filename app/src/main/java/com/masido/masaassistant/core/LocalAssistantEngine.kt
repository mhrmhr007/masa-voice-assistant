package com.masido.masaassistant.core

/**
 * Deterministic, local-only response engine for the MVP.
 * Platform actions are represented as typed values and are never inferred
 * from arbitrary model/provider output.
 */
enum class AssistantAction {
    OPEN_SETTINGS
}

data class AssistantResponse(
    val text: String,
    val action: AssistantAction? = null
)

class LocalAssistantEngine {
    fun respond(input: String): AssistantResponse {
        val isArabic = AssistantLanguageDetector.detect(input) == AssistantLanguage.ARABIC
        return when (AssistantCommandRouter.route(input)) {
            AssistantCommand.OPEN_SETTINGS -> AssistantResponse(
                if (isArabic) "سأفتح إعدادات Android." else "Opening Android Settings.",
                AssistantAction.OPEN_SETTINGS
            )
            AssistantCommand.DEVICE_STATUS_NOT_AVAILABLE -> AssistantResponse(
                if (isArabic) {
                    "فحص حالة الجهاز غير متاح بعد. لم أقرأ أي بيانات من جهازك."
                } else {
                    "Device status checks are not available yet. I have not read any device data."
                }
            )
            AssistantCommand.SHOW_HELP -> AssistantResponse(
                if (isArabic) {
                    "أستطيع حالياً فتح إعدادات Android وعرض المساعدة. فحص الجهاز والذكاء الاصطناعي والذاكرة والتذكيرات قيد التطوير."
                } else {
                    "I can currently open Android Settings and show help. Device diagnostics, AI, memory, and reminders are still in development."
                }
            )
            AssistantCommand.UNKNOWN -> AssistantResponse(
                if (isArabic) {
                    "لم أتعرف على الأمر. جرّب: افتح الإعدادات، حالة الجهاز، أو قل: مساعدة."
                } else {
                    "I did not recognize that request. Try: open settings, device status, or help."
                }
            )
        }
    }
}
