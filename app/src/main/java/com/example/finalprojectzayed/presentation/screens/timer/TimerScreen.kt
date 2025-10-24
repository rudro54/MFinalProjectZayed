package com.example.finalprojectzayed.presentation.screens.timer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finalprojectzayed.presentation.viewmodel.TimerViewModel
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(type: String, duration: Int, onDone: () -> Unit, vm: TimerViewModel = hiltViewModel()) {
    var running by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(duration * 60) }
    val totalSeconds = duration * 60

    LaunchedEffect(running) {
        if (running) {
            // initial cue
            vm.ttsSpeak("Warm-up starts, gently close your eyes.")
            var elapsed = 0
            while (secondsLeft > 0 && running) {
                delay(1000L)
                elapsed += 1
                secondsLeft -= 1

                when (elapsed) {
                    30 -> vm.ttsSpeak("Open your eyes.")
                    32 -> vm.ttsSpeak("Close your eyes.")
                    61 -> vm.ttsSpeak("Open your eyes.")
                    63 -> vm.ttsSpeak("Close your eyes.")
                    121 -> vm.ttsSpeak("Start silently saying your mantra; TM starts.")
                }

                if (secondsLeft == 120) {
                    vm.ttsSpeak("Two minutes left, stop saying your mantra.")
                }
            }

            // end
            vm.ttsSpeak("Open your eyes slowly, your TM session has ended.")
            vm.completeSession(type, duration)
            // small delay to allow TTS and DB write
            delay(500)
            onDone()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$type TM — $duration minutes")
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(progress = (totalSeconds - secondsLeft).toFloat() / totalSeconds)
        Spacer(Modifier.height(12.dp))
        Text(text = "${secondsLeft / 60}:${(secondsLeft % 60).toString().padStart(2, '0')}")
        Spacer(Modifier.height(12.dp))
        Row {
            Button(onClick = { running = true }, modifier = Modifier.padding(8.dp)) { Text("Start") }
            Button(onClick = { running = false }, modifier = Modifier.padding(8.dp)) { Text("Pause") }
        }
    }
}

