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
    private var completion: (() -> Unit)? = null
    private var failure: (() -> Unit)? = null

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            initialized = status == TextToSpeech.SUCCESS
            if (initialized) {
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        completion?.invoke()
                        completion = null
                        failure = null
                    }

                    override fun onError(utteranceId: String?) {
                        failure?.invoke()
                        completion = null
                        failure = null
                    }
                })
            }
            onInitialized(initialized)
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

        val locale = Locale.forLanguageTag(languageTag)
        if (activeEngine.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE) {
            onError()
            return false
        }
        if (activeEngine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
            onError()
            return false
        }

        completion = onComplete
        failure = onError
        val utteranceId = "masa-${utteranceCounter.incrementAndGet()}"
        val result = activeEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            completion = null
            failure = null
            onError()
            return false
        }
        return true
    }

    fun stop() {
        engine?.stop()
        completion = null
        failure = null
    }

    fun release() {
        stop()
        engine?.shutdown()
        engine = null
        initialized = false
    }
}
