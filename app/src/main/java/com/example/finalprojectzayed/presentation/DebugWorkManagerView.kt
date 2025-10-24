package com.example.finalprojectzayed.presentation

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.finalprojectzayed.work.ReminderScheduler
import com.example.finalprojectzayed.work.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebugWorkManagerPanel(onClose: () -> Unit) {
    val ctx = LocalContext.current
    DebugWorkManagerContent(ctx, onClose)
}

@Composable
private fun DebugWorkManagerContent(context: Context, onClose: () -> Unit) {
    val infos = remember { mutableStateListOf<WorkInfo>() }
    val loading = remember { mutableStateOf(false) }

    // TextToSpeech state
    val ttsState = remember { mutableStateOf<TextToSpeech?>(null) }
    val ttsReady = remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        // initialize TTS
        ttsState.value = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val tts = ttsState.value
                try {
                    tts?.language = Locale.getDefault()
                } catch (e: Exception) {
                    Log.w("DebugWM", "Failed to set TTS language", e)
                }
                // Set slow speech rate to 0.3x
                tts?.setSpeechRate(0.3f)
                ttsReady.value = true
                Log.i("DebugWM", "TTS initialized (speechRate=0.3)")
            } else {
                Log.w("DebugWM", "TTS initialization failed: $status")
            }
        }

        onDispose {
            try {
                ttsState.value?.stop()
                ttsState.value?.shutdown()
                ttsState.value = null
            } catch (t: Throwable) {
                Log.w("DebugWM", "Error shutting down TTS", t)
            }
        }
    }

    // Refresh function
    fun refresh() {
        loading.value = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val list = WorkManager.getInstance(context)
                    .getWorkInfosForUniqueWork("tm_reminder").get()
                infos.clear()
                infos.addAll(list)
                Log.i("DebugWM", "Refreshed work infos: ${list.size}")
            } catch (t: Throwable) {
                Log.e("DebugWM", "Failed to fetch work infos", t)
            } finally {
                loading.value = false
            }
        }
    }

    // Trigger one-time job
    fun triggerOnce() {
        CoroutineScope(Dispatchers.IO).launch {
            val req = OneTimeWorkRequestBuilder<ReminderWorker>().build()
            WorkManager.getInstance(context).enqueue(req)
            Log.i("DebugWM", "Enqueued one-time ReminderWorker: ${req.id}")
            // give a moment before refresh
            try { Thread.sleep(500) } catch (_: Exception) {}
            refresh()
        }
    }

    // Speak sample text at 0.3x
    fun speakSample() {
        val tts = ttsState.value ?: return
        if (!ttsReady.value) {
            Log.i("DebugWM", "TTS not ready yet")
            return
        }
        val text = "This is a demonstration of the reminder voice at point three speed"
        try {
            // Use utteranceId so we can track completion if needed
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "demo_utterance")
            Log.i("DebugWM", "Spoken sample (0.3x)")
        } catch (t: Throwable) {
            Log.e("DebugWM", "Failed to speak", t)
        }
    }

    // Schedule morning/evening helpers
    fun scheduleMorning() {
        // 08:00
        ReminderScheduler.scheduleReminderAt(context, 8, 0, "reminder_morning")
    }

    fun cancelMorning() {
        ReminderScheduler.cancelReminder(context, "reminder_morning")
    }

    fun scheduleEvening() {
        // 20:00
        ReminderScheduler.scheduleReminderAt(context, 20, 0, "reminder_evening")
    }

    fun cancelEvening() {
        ReminderScheduler.cancelReminder(context, "reminder_evening")
    }

    // Panel UI
    Box(modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp), contentAlignment = Alignment.TopCenter) {
        Card(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("WorkManager Debug Panel", style = MaterialTheme.typography.titleMedium)
                Text("Unique name: tm_reminder", style = MaterialTheme.typography.bodySmall)

                Button(onClick = { triggerOnce() }) {
                    Text("Trigger one-time Reminder")
                }

                Button(onClick = { refresh() }) {
                    Text(if (loading.value) "Refreshing..." else "Refresh status")
                }

                Button(onClick = { speakSample() }) {
                    Text("Speak sample (0.3x)")
                }

                // New schedule/cancel buttons
                Button(onClick = { scheduleMorning(); refresh() }) {
                    Text("Schedule Morning (08:00)")
                }
                Button(onClick = { cancelMorning(); refresh() }) {
                    Text("Cancel Morning")
                }

                Button(onClick = { scheduleEvening(); refresh() }) {
                    Text("Schedule Evening (20:00)")
                }
                Button(onClick = { cancelEvening(); refresh() }) {
                    Text("Cancel Evening")
                }

                if (infos.isEmpty()) {
                    Text("No WorkInfo found (has the periodic work been scheduled?)", style = MaterialTheme.typography.bodySmall)
                } else {
                    infos.forEach { info ->
                        val t = info.runAttemptCount
                        val state = info.state.name
                        val id = info.id
                        val lastUpdated = simpleNow()
                        Text("id=$id state=$state attempts=$t lastChecked=$lastUpdated", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Button(onClick = onClose) {
                    Text("Close")
                }
            }
        }
    }
}

private fun simpleNow(): String {
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return fmt.format(Date())
}
