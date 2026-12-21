package com.masido.masaassistant

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.masido.masaassistant.core.AssistantCommand
import com.masido.masaassistant.core.AssistantCommandRouter

private data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                MasaAssistantScreen(
                    onOpenSettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(this, "تعذر فتح إعدادات الجهاز", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MasaAssistantScreen(onOpenSettings: () -> Unit) {
    val messages = remember {
        mutableStateListOf(ChatMessage("مرحباً، أنا MASA. يمكنك تجربة الأوامر النصية المتاحة حالياً.", false))
    }
    var input by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080D18)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("MASA", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text("مساعدك الشخصي — الوضع التجريبي", color = Color(0xFF9FB2D5))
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
                    placeholder = { Text("اكتب أمراً...") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        val commandText = input.trim()
                        if (commandText.isNotEmpty()) {
                            messages.add(ChatMessage(commandText, true))
                            when (AssistantCommandRouter.route(commandText)) {
                                AssistantCommand.OPEN_SETTINGS -> {
                                    messages.add(ChatMessage("سأفتح إعدادات Android.", false))
                                    onOpenSettings()
                                }
                                AssistantCommand.DEVICE_STATUS_NOT_AVAILABLE ->
                                    messages.add(ChatMessage("فحص حالة الجهاز غير متاح بعد. لم أقرأ أي بيانات من جهازك.", false))
                                AssistantCommand.UNKNOWN ->
                                    messages.add(ChatMessage("لم أتعرف على الأمر. جرّب: افتح الإعدادات أو حالة الجهاز.", false))
                            }
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank()
                ) { Text("إرسال") }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "الأوامر محلية ومحدودة؛ الصوت والذكاء السحابي والفقاعة العائمة لم تُفعّل بعد.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8191B2)
            )
        }
    }
}
