package com.masido.masaassistant.platform.speech

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Foreground, user-initiated speech input. The caller owns runtime permission
 * prompting and must call release() when its lifecycle owner is destroyed.
 * All public methods must be called on the main thread.
 */
class AndroidSpeechInput(context: Context) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null
    private var sessionGeneration = 0

    fun start(
        languageTag: String,
        onResult: (String) -> Unit,
        onFailure: (Int) -> Unit
    ) {
        if (!isMainThread()) {
            onFailure(SpeechRecognizer.ERROR_CLIENT)
            return
        }
        release()
        if (appContext.checkSelfPermission(Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            onFailure(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onFailure(SpeechRecognizer.ERROR_CLIENT)
            return
        }

        val activeGeneration = ++sessionGeneration
        val activeRecognizer = try {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        } catch (_: RuntimeException) {
            onFailure(SpeechRecognizer.ERROR_CLIENT)
            return
        }
        recognizer = activeRecognizer
        activeRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                if (activeGeneration != sessionGeneration) return
                val phrase = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                release()
                if (phrase.isNullOrEmpty()) {
                    onFailure(SpeechRecognizer.ERROR_NO_MATCH)
                } else {
                    onResult(phrase)
                }
            }

            override fun onError(error: Int) {
                if (activeGeneration != sessionGeneration) return
                release()
                onFailure(error)
            }
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        try {
            activeRecognizer.startListening(request)
        } catch (_: SecurityException) {
            release()
            onFailure(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
        } catch (_: RuntimeException) {
            release()
            onFailure(SpeechRecognizer.ERROR_CLIENT)
        }
    }

    fun cancel() {
        if (!isMainThread()) return
        sessionGeneration++
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    fun release() {
        if (!isMainThread()) return
        sessionGeneration++
        recognizer?.destroy()
        recognizer = null
    }

    private fun isMainThread(): Boolean = Looper.myLooper() == Looper.getMainLooper()
}
