package com.masido.masaassistant.core

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceSessionReducerTest {
    @Test fun followsUserInitiatedVoiceLifecycle() {
        var state = VoiceSessionState.IDLE
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.START_REQUESTED)
        assertEquals(VoiceSessionState.REQUESTING_PERMISSION, state)
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.PERMISSION_GRANTED)
        assertEquals(VoiceSessionState.LISTENING, state)
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.RESULT_RECEIVED)
        assertEquals(VoiceSessionState.PROCESSING, state)
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.RESPONSE_READY)
        assertEquals(VoiceSessionState.SPEAKING, state)
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.SPEECH_FINISHED)
        assertEquals(VoiceSessionState.IDLE, state)
    }

    @Test fun permissionDenialAndRecognitionFailureAreRecoverable() {
        var state = VoiceSessionReducer.reduce(
            VoiceSessionState.IDLE,
            VoiceSessionEvent.START_REQUESTED
        )
        state = VoiceSessionReducer.reduce(state, VoiceSessionEvent.PERMISSION_DENIED)
        assertEquals(VoiceSessionState.ERROR, state)
        assertEquals(
            VoiceSessionState.IDLE,
            VoiceSessionReducer.reduce(state, VoiceSessionEvent.RESET)
        )
        assertEquals(
            VoiceSessionState.ERROR,
            VoiceSessionReducer.reduce(VoiceSessionState.LISTENING, VoiceSessionEvent.RECOGNITION_FAILED)
        )
    }

    @Test fun cancellationIsExplicitAndInvalidEventsDoNotAdvanceState() {
        assertEquals(
            VoiceSessionState.CANCELLED,
            VoiceSessionReducer.reduce(VoiceSessionState.LISTENING, VoiceSessionEvent.CANCELLED_BY_USER)
        )
        assertEquals(
            VoiceSessionState.LISTENING,
            VoiceSessionReducer.reduce(VoiceSessionState.LISTENING, VoiceSessionEvent.RESPONSE_READY)
        )
        assertEquals(
            VoiceSessionState.IDLE,
            VoiceSessionReducer.reduce(VoiceSessionState.IDLE, VoiceSessionEvent.PERMISSION_GRANTED)
        )
    }
    @Test fun handlesTextFallbackAndSpeechOutputFailure() {
        assertEquals(
            VoiceSessionState.IDLE,
            VoiceSessionReducer.reduce(VoiceSessionState.PROCESSING, VoiceSessionEvent.RESPONSE_DISPLAYED)
        )
        assertEquals(
            VoiceSessionState.ERROR,
            VoiceSessionReducer.reduce(VoiceSessionState.PROCESSING, VoiceSessionEvent.SPEECH_FAILED)
        )
        assertEquals(
            VoiceSessionState.ERROR,
            VoiceSessionReducer.reduce(VoiceSessionState.SPEAKING, VoiceSessionEvent.SPEECH_FAILED)
        )
    }

}
