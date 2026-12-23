package com.masido.masaassistant.core

enum class VoiceSessionState {
    IDLE,
    REQUESTING_PERMISSION,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR,
    CANCELLED
}

enum class VoiceSessionEvent {
    START_REQUESTED,
    PERMISSION_GRANTED,
    PERMISSION_DENIED,
    RESULT_RECEIVED,
    RECOGNITION_FAILED,
    RESPONSE_READY,
    RESPONSE_DISPLAYED,
    SPEECH_FINISHED,
    SPEECH_FAILED,
    CANCELLED_BY_USER,
    RESET
}

/**
 * Pure state reducer for a user-initiated voice session.
 * Invalid events leave the current state unchanged.
 */
object VoiceSessionReducer {
    fun reduce(
        state: VoiceSessionState,
        event: VoiceSessionEvent
    ): VoiceSessionState = when (state) {
        VoiceSessionState.IDLE -> when (event) {
            VoiceSessionEvent.START_REQUESTED -> VoiceSessionState.REQUESTING_PERMISSION
            else -> state
        }

        VoiceSessionState.REQUESTING_PERMISSION -> when (event) {
            VoiceSessionEvent.PERMISSION_GRANTED -> VoiceSessionState.LISTENING
            VoiceSessionEvent.PERMISSION_DENIED -> VoiceSessionState.ERROR
            VoiceSessionEvent.CANCELLED_BY_USER -> VoiceSessionState.CANCELLED
            else -> state
        }

        VoiceSessionState.LISTENING -> when (event) {
            VoiceSessionEvent.RESULT_RECEIVED -> VoiceSessionState.PROCESSING
            VoiceSessionEvent.RECOGNITION_FAILED -> VoiceSessionState.ERROR
            VoiceSessionEvent.CANCELLED_BY_USER -> VoiceSessionState.CANCELLED
            else -> state
        }

        VoiceSessionState.PROCESSING -> when (event) {
            VoiceSessionEvent.RESPONSE_READY -> VoiceSessionState.SPEAKING
            VoiceSessionEvent.RESPONSE_DISPLAYED -> VoiceSessionState.IDLE
            VoiceSessionEvent.CANCELLED_BY_USER -> VoiceSessionState.CANCELLED
            VoiceSessionEvent.RECOGNITION_FAILED,
            VoiceSessionEvent.SPEECH_FAILED -> VoiceSessionState.ERROR
            else -> state
        }

        VoiceSessionState.SPEAKING -> when (event) {
            VoiceSessionEvent.SPEECH_FINISHED -> VoiceSessionState.IDLE
            VoiceSessionEvent.SPEECH_FAILED -> VoiceSessionState.ERROR
            VoiceSessionEvent.CANCELLED_BY_USER -> VoiceSessionState.CANCELLED
            else -> state
        }

        VoiceSessionState.ERROR,
        VoiceSessionState.CANCELLED -> when (event) {
            VoiceSessionEvent.RESET -> VoiceSessionState.IDLE
            else -> state
        }
    }
}
