package com.example.finalprojectzayed.presentation.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.domain.usecase.AddSession
import com.example.finalprojectzayed.domain.usecase.GenerateReflection
import com.example.finalprojectzayed.util.PrefsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    application: Application,
    private val addSession: AddSession,
    private val generateReflection: GenerateReflection,
    private val prefs: PrefsStore
) : AndroidViewModel(application) {

    private val _reflection = MutableStateFlow<String?>(null)
    val reflection: StateFlow<String?> = _reflection

    private val _completed = MutableStateFlow(false)
    val completed: StateFlow<Boolean> = _completed

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(application.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    // Called when session ends
    fun completeSession(type: String, durationMinutes: Int) {
        viewModelScope.launch {
            val userId = prefs.getUserIdOnce() ?: return@launch
            // AI prompt example (for professor):
            val prompt = "Generate a 1-sentence daily TM reflection that promotes calmness, self-awareness, and inner peace."
            val r = try {
                generateReflection(prompt)
            } catch (e: Exception) {
                "Peace flows when the mind settles."
            }

            // Save session with reflection included
            val session = SessionEntity(userId = userId, type = type, durationMinutes = durationMinutes, completed = true, reflection = r)
            addSession(session)
            _reflection.value = r
            _completed.value = true
        }
    }

    fun ttsSpeak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "easy_tm_utterance")
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }
}
