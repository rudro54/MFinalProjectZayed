package com.example.finalprojectzayed.domain

import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.domain.usecase.AddSession
import com.example.finalprojectzayed.domain.usecase.GenerateReflection
import com.example.finalprojectzayed.util.PrefsStore

class TimerLogic(
    private val addSession: AddSession,
    private val generateReflection: GenerateReflection,
    private val prefs: PrefsStore
) {
    suspend fun completeSession(type: String, durationMinutes: Int): String {
        val userId = prefs.getUserIdOnce() ?: throw IllegalStateException("No user logged in")
        val prompt = "Generate a 1-sentence daily TM reflection that promotes calmness, self-awareness, and inner peace."
        val reflection = try {
            generateReflection(prompt)
        } catch (e: Exception) {
            "Peace flows when the mind settles."
        }
        val session = SessionEntity(userId = userId, type = type, durationMinutes = durationMinutes, completed = true, reflection = reflection)
        addSession(session)
        return reflection
    }
}

