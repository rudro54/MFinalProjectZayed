package com.example.finalprojectzayed

import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.repository.AIRepository
import com.example.finalprojectzayed.data.repository.SessionRepository
import com.example.finalprojectzayed.domain.TimerLogic
import com.example.finalprojectzayed.domain.usecase.AddSession
import com.example.finalprojectzayed.domain.usecase.GenerateReflection
import com.example.finalprojectzayed.util.PrefsStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TimerLogicTest {

    class FakeSessionRepo : SessionRepository {
        val saved = mutableListOf<SessionEntity>()
        override suspend fun addSession(session: SessionEntity): Long {
            saved.add(session)
            return saved.size.toLong()
        }

        override suspend fun getAllSessionsForUser(userId: Long): List<SessionEntity> = saved.filter { it.userId == userId }
        override suspend fun getCompletedCount(type: String, userId: Long): Int = saved.count { it.type == type && it.completed && it.userId == userId }
    }

    class FakeAIRepo(private val text: String) : AIRepository {
        override suspend fun generateReflection(prompt: String): String = text
    }

    class FakePrefs(private val id: Long) : PrefsStore {
        override suspend fun saveUserId(id: Long) {}
        override suspend fun clearUserId() {}
        override fun getUserIdFlow() = kotlinx.coroutines.flow.flowOf(id)
        override suspend fun getUserIdOnce(): Long? = id
    }

    @Test
    fun `completeSession saves session and returns reflection`() = runBlocking {
        val fakeRepo = FakeSessionRepo()
        val addSession = AddSession(fakeRepo)
        val ai = FakeAIRepo("Today’s mantra reminds you of the light within.")
        val gen = GenerateReflection(ai)
        val prefs = FakePrefs(123L)

        val logic = TimerLogic(addSession, gen, prefs)
        val reflection = logic.completeSession("MORNING", 22)

        assertEquals("Today’s mantra reminds you of the light within.", reflection)
        val saved = fakeRepo.saved
        assertEquals(1, saved.size)
        assertEquals(123L, saved[0].userId)
        assertEquals("MORNING", saved[0].type)
        assertEquals(22, saved[0].durationMinutes)
        assertEquals(reflection, saved[0].reflection)
    }
}
