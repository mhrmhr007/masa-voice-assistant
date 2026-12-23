package com.masido.masaassistant

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.masido.masaassistant.core.AssistantAction
import com.masido.masaassistant.core.AssistantLanguage
import com.masido.masaassistant.core.AssistantLanguageDetector
import com.masido.masaassistant.core.LocalAssistantEngine
import com.masido.masaassistant.core.VoiceSessionEvent
import com.masido.masaassistant.core.VoiceSessionReducer
import com.masido.masaassistant.core.VoiceSessionState
import com.masido.masaassistant.platform.speech.AndroidSpeechInput
import com.masido.masaassistant.platform.speech.AndroidSpeechOutput

private data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    private lateinit var speechInput: AndroidSpeechInput
    private lateinit var speechOutput: AndroidSpeechOutput
    private val speechOutputReady = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speechInput = AndroidSpeechInput(this)
        speechOutput = AndroidSpeechOutput(this) { ready ->
            speechOutputReady.value = ready
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                MasaAssistantScreen(
                    speechOutputReady = speechOutputReady.value,
                    onOpenSettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(this, "تعذر فتح إعدادات الجهاز", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onStartVoice = { languageTag, onResult, onFailure ->
                        speechInput.start(languageTag, onResult, onFailure)
                    },
                    onCancelVoice = { speechInput.cancel() },
                    onSpeak = { text, languageTag, onComplete, onError ->
                        speechOutput.speak(text, languageTag, onComplete, onError)
                    },
                    onStopSpeech = { speechOutput.stop() }
                )
            }
        }
    }

    override fun onDestroy() {
        if (::speechInput.isInitialized) speechInput.release()
        if (::speechOutput.isInitialized) speechOutput.release()
        super.onDestroy()
    }
}

@Composable
private fun MasaAssistantScreen(
    speechOutputReady: Boolean,
    onOpenSettings: () -> Unit,
    onStartVoice: (String, (String) -> Unit, (Int) -> Unit) -> Unit,
    onCancelVoice: () -> Unit,
    onSpeak: (String, String, () -> Unit, () -> Unit) -> Boolean,
    onStopSpeech: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val assistantEngine = remember { LocalAssistantEngine() }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("مرحباً، أنا MASA. / Hello, I'm MASA. يمكنك الكتابة أو استخدام زر الصوت بعد منح الإذن. / Type or tap Voice to begin.", false)
        )
    }
    var input by remember { mutableStateOf("") }
    var languageTag by remember { mutableStateOf("ar-EG") }
    val isArabic = languageTag == "ar-EG"
    fun localized(arabic: String, english: String): String = if (isArabic) arabic else english
    var voiceState by remember { mutableStateOf(VoiceSessionState.IDLE) }
    var voiceReplyRequested by remember { mutableStateOf(false) }
    var showMicRationale by remember { mutableStateOf(false) }
    var voiceStatus by remember {
        mutableStateOf("يعمل الميكروفون بعد ضغط زر الصوت ومنح الإذن فقط. قد تعالج خدمة التعرف التابعة للنظام الصوت وفق إعدادات الجهاز؛ يفضّل MASA التعرف دون اتصال عند توفره.")
    }

    val latestVoiceState = rememberUpdatedState(voiceState)
    val latestCancelVoice = rememberUpdatedState(onCancelVoice)
    val latestStopSpeech = rememberUpdatedState(onStopSpeech)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP &&
                (latestVoiceState.value == VoiceSessionState.LISTENING ||
                    latestVoiceState.value == VoiceSessionState.SPEAKING)
            ) {
                latestCancelVoice.value()
                latestStopSpeech.value()
                voiceState = VoiceSessionReducer.reduce(
                    latestVoiceState.value,
                    VoiceSessionEvent.CANCELLED_BY_USER
                )
                voiceReplyRequested = false
                voiceStatus = localized("تم إيقاف جلسة الصوت عند مغادرة التطبيق.", "The voice session stopped when the app left the foreground.")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            latestCancelVoice.value()
            latestStopSpeech.value()
        }
    }

    val startRecognition: () -> Unit = {
        voiceState = VoiceSessionReducer.reduce(
            voiceState,
            VoiceSessionEvent.PERMISSION_GRANTED
        )
        voiceStatus = localized("جارٍ الاستماع... تحدث الآن.", "Listening... speak now.")
        onStartVoice(
            languageTag,
            { recognizedText ->
                input = recognizedText
                voiceState = VoiceSessionReducer.reduce(
                    voiceState,
                    VoiceSessionEvent.RESULT_RECEIVED
                )
                voiceReplyRequested = true
                voiceStatus = localized("تم التعرف على الكلام. راجع النص ثم اضغط إرسال.", "Speech recognized. Review the text, then tap Send.")
            },
            { errorCode ->
                voiceState = VoiceSessionReducer.reduce(
                    voiceState,
                    VoiceSessionEvent.RECOGNITION_FAILED
                )
                voiceReplyRequested = false
                voiceStatus = speechErrorMessage(errorCode, isArabic)
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecognition()
        } else {
            voiceState = VoiceSessionReducer.reduce(
                voiceState,
                VoiceSessionEvent.PERMISSION_DENIED
            )
            voiceStatus = localized("لم يتم منح إذن الميكروفون. يمكنك الاستمرار في استخدام الكتابة.", "Microphone permission was denied. You can continue typing.")
        }
    }

    fun beginVoiceSession() {
        if (voiceState == VoiceSessionState.LISTENING) {
            onCancelVoice()
            voiceState = VoiceSessionReducer.reduce(
                voiceState,
                VoiceSessionEvent.CANCELLED_BY_USER
            )
            voiceReplyRequested = false
            voiceStatus = localized("تم إيقاف الاستماع.", "Listening stopped.")
            return
        }

        if (voiceState == VoiceSessionState.ERROR || voiceState == VoiceSessionState.CANCELLED) {
            voiceState = VoiceSessionReducer.reduce(voiceState, VoiceSessionEvent.RESET)
        } else if (voiceState != VoiceSessionState.IDLE) {
            onCancelVoice()
            onStopSpeech()
            voiceState = VoiceSessionReducer.reduce(
                voiceState,
                VoiceSessionEvent.CANCELLED_BY_USER
            )
            voiceState = VoiceSessionReducer.reduce(voiceState, VoiceSessionEvent.RESET)
        }

        voiceReplyRequested = false
        voiceState = VoiceSessionReducer.reduce(
            voiceState,
            VoiceSessionEvent.START_REQUESTED
        )
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startRecognition()
        } else {
            voiceStatus = localized("قبل تشغيل الصوت، يطلب MASA إذن الميكروفون لاستخدام التعرف على الكلام أثناء وجود التطبيق في الواجهة فقط.", "Before voice input starts, MASA requests microphone access for speech recognition while the app is in the foreground.")
            showMicRationale = true
        }
    }

    fun sendMessage() {
        val commandText = input.trim()
        if (commandText.isEmpty()) return

        messages.add(ChatMessage(commandText, true))
        val response = assistantEngine.respond(commandText)
        val reply = response.text
        val replyLanguageTag = if (AssistantLanguageDetector.detect(commandText) == AssistantLanguage.ARABIC) "ar-EG" else "en-US"
        messages.add(ChatMessage(reply, false))
        input = ""

        if (voiceReplyRequested) {
            if (speechOutputReady && response.action == null) {
                voiceState = VoiceSessionReducer.reduce(
                    voiceState,
                    VoiceSessionEvent.RESPONSE_READY
                )
                voiceStatus = localized("جارٍ نطق الرد...", "Speaking response...")
                val started = onSpeak(
                    reply,
                    replyLanguageTag,
                    {
                        voiceState = VoiceSessionReducer.reduce(
                            voiceState,
                            VoiceSessionEvent.SPEECH_FINISHED
                        )
                        voiceReplyRequested = false
                        voiceStatus = localized("انتهى الرد الصوتي.", "Spoken response finished.")
                    },
                    {
                        voiceState = VoiceSessionReducer.reduce(
                            voiceState,
                            VoiceSessionEvent.SPEECH_FAILED
                        )
                        voiceReplyRequested = false
                        voiceStatus = localized("تعذر تشغيل الصوت. الرد النصي متاح.", "Speech output failed. The text reply is available.")
                    }
                )
                if (!started) {
                    voiceState = VoiceSessionReducer.reduce(
                        voiceState,
                        VoiceSessionEvent.SPEECH_FAILED
                    )
                    voiceReplyRequested = false
                    voiceStatus = localized("خدمة النطق غير متاحة حالياً. الرد النصي متاح.", "Speech output is unavailable. The text reply is available.")
                }
            } else {
                voiceState = VoiceSessionReducer.reduce(
                    voiceState,
                    VoiceSessionEvent.RESPONSE_DISPLAYED
                )
                voiceReplyRequested = false
                voiceStatus = if (speechOutputReady) {
                    localized("تم عرض الرد نصياً.", "Reply displayed as text.")
                } else {
                    localized("تم عرض الرد نصياً؛ خدمة النطق لم تجهز بعد.", "Reply displayed as text; speech output is not ready yet.")
                }
            }
        }

        if (response.action == AssistantAction.OPEN_SETTINGS) {
            onOpenSettings()
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (languageTag == "ar-EG") {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080D18)) {
            Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("MASA", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(localized("مساعدك الشخصي — الوضع التجريبي", "Your personal assistant — preview"), color = Color(0xFF9FB2D5))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    languageTag = "ar-EG"
                    voiceStatus = "تم اختيار العربية المصرية للتعرف الصوتي."
                }, enabled = languageTag != "ar-EG") {
                    Text("العربية")
                }
                Button(onClick = {
                    languageTag = "en-US"
                    voiceStatus = "English selected for speech recognition."
                }, enabled = languageTag != "en-US") {
                    Text("English")
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (message.fromUser) Color(0xFF243B65) else Color(0xFF172235),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(message.text, modifier = Modifier.padding(14.dp), color = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(localized("اكتب أمراً...", "Type a command...")) },
                    singleLine = true
                )
                Button(onClick = { beginVoiceSession() }) {
                    Text(if (voiceState == VoiceSessionState.LISTENING) localized("إيقاف", "Stop") else localized("صوت", "Voice"))
                }
                Button(onClick = { sendMessage() }, enabled = input.isNotBlank()) {
                    Text(localized("إرسال", "Send"))
                }
            }

            Text(
                voiceStatus,
                style = MaterialTheme.typography.bodySmall,
                color = if (voiceState == VoiceSessionState.ERROR) Color(0xFFFF9B9B) else Color(0xFF9FB2D5)
            )
            Text(
                localized("لا يوجد استماع خفي أو تسجيل مستمر. قد تعتمد خدمة التعرف على الكلام على مزود النظام وإعداداته.", "No hidden listening or continuous recording. Speech recognition may depend on your system provider and its settings."),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8191B2)
            )
            if (showMicRationale) {
                AlertDialog(
                    onDismissRequest = {
                        showMicRationale = false
                        voiceState = VoiceSessionReducer.reduce(
                            voiceState,
                            VoiceSessionEvent.CANCELLED_BY_USER
                        )
                        voiceStatus = localized("تم إلغاء طلب تشغيل الصوت. يمكنك الكتابة بدلاً من ذلك.", "Voice activation was cancelled. You can type instead.")
                    },
                    title = {
                        Text(localized("إذن الميكروفون", "Microphone permission"))
                    },
                    text = {
                        Text(
                            localized(
                                "يستخدم MASA الميكروفون فقط بعد ضغطك على زر الصوت. لا يبدأ الاستماع في الخلفية، ويمكنك رفض الإذن والاستمرار في الكتابة.",
                                "MASA uses the microphone only after you press Voice. It does not listen in the background, and you can deny permission and continue typing."
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showMicRationale = false
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }) {
                            Text(localized("متابعة", "Continue"))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showMicRationale = false
                            voiceState = VoiceSessionReducer.reduce(
                                voiceState,
                                VoiceSessionEvent.CANCELLED_BY_USER
                            )
                            voiceStatus = localized("تم إلغاء طلب تشغيل الصوت. يمكنك الكتابة بدلاً من ذلك.", "Voice activation was cancelled. You can type instead.")
                        }) {
                            Text(localized("ليس الآن", "Not now"))
                        }
                    }
                )
            }
            }
        }
    }
}

private fun speechErrorMessage(errorCode: Int, isArabic: Boolean): String = when (errorCode) {
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
        if (isArabic) "إذن الميكروفون غير متاح. يمكنك الاستمرار في استخدام الكتابة." else "Microphone permission is unavailable. You can continue typing."
    SpeechRecognizer.ERROR_NO_MATCH,
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
        if (isArabic) "لم أتعرف على الكلام. حاول مرة أخرى." else "I could not recognize speech. Please try again."
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
    SpeechRecognizer.ERROR_SERVER ->
        if (isArabic) "خدمة التعرف على الصوت غير متاحة حالياً." else "Speech recognition is currently unavailable."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
        if (isArabic) "خدمة التعرف على الصوت مشغولة. حاول بعد قليل." else "Speech recognition is busy. Try again shortly."
    else -> if (isArabic) "تعذر تشغيل التعرف على الصوت. يمكنك الاستمرار في استخدام الكتابة." else "Speech recognition failed. You can continue typing."
}
