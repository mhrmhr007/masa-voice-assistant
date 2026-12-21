package com.masido.masaassistant.platform.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lifecycle-owned Android TextToSpeech adapter.
 * The caller must invoke release() when its lifecycle owner is destroyed.
 */
class AndroidSpeechOutput(
    context: Context,
    private val onInitialized: (Boolean) -> Unit
) {
    private val utteranceCounter = AtomicInteger()
    private var engine: TextToSpeech? = null
    private var initialized = false
    private var released = false
    private var activeUtteranceId: String? = null
    private var completion: (() -> Unit)? = null
    private var failure: (() -> Unit)? = null

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            if (released) {
                engine?.shutdown()
                engine = null
            } else {
                initialized = status == TextToSpeech.SUCCESS
                if (initialized) {
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != activeUtteranceId) return
                            activeUtteranceId = null
                            val callback = completion
                            completion = null
                            failure = null
                            callback?.invoke()
                        }

                        override fun onError(utteranceId: String?) {
                            if (utteranceId != activeUtteranceId) return
                            activeUtteranceId = null
                            val callback = failure
                            completion = null
                            failure = null
                            callback?.invoke()
                        }
                    })
                }
                onInitialized(initialized)
            }
        }
    }

    fun speak(
        text: String,
        languageTag: String,
        onComplete: () -> Unit = {},
        onError: () -> Unit = {}
    ): Boolean {
        val activeEngine = engine ?: return false
        if (!initialized || text.isBlank()) return false

        val requestedLocale = Locale.forLanguageTag(languageTag)
        val fallbackLocale = Locale(requestedLocale.language)
        val selectedLocale = listOf(requestedLocale, fallbackLocale)
            .distinct()
            .firstOrNull { activeEngine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        if (selectedLocale == null ||
            activeEngine.setLanguage(selectedLocale) < TextToSpeech.LANG_AVAILABLE
        ) {
            onError()
            return false
        }

        completion = onComplete
        failure = onError
        val utteranceId = "masa-${utteranceCounter.incrementAndGet()}"
        activeUtteranceId = utteranceId
        val result = activeEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            activeUtteranceId = null
            completion = null
            failure = null
            onError()
            return false
        }
        return true
    }

    fun stop() {
        engine?.stop()
        activeUtteranceId = null
        completion = null
        failure = null
    }

    fun release() {
        released = true
        stop()
        engine?.shutdown()
        engine = null
        initialized = false
    }
}
