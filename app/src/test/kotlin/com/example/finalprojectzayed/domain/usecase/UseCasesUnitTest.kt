package com.example.finalprojectzayed.domain.usecase

import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.repository.SessionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesUnitTest {

    private class FakeSessionRepo : SessionRepository {
        private val store = mutableListOf<SessionEntity>()

        override suspend fun addSession(session: SessionEntity): Long {
            // simulate DB auto-increment id by assigning an id if 0
            val toStore = if (session.id == 0L) session.copy(id = (store.size + 1).toLong()) else session
            store.add(toStore)
            return toStore.id
        }

        override suspend fun getAllSessionsForUser(userId: Long): List<SessionEntity> {
            return store.filter { it.userId == userId }
        }

        // Now count completed sessions for a specific user
        override suspend fun getCompletedCount(type: String, userId: Long): Int {
            return store.count { it.type == type && it.userId == userId && it.completed }
        }
    }

    @Test
    fun `AddSession should delegate to repository and return id`() = runBlocking {
        val repo = FakeSessionRepo()
        val usecase = AddSession(repo)

        val session = SessionEntity(id = 0L, userId = 1L, type = "MORNING", durationMinutes = 12, dateMillis = 0L)
        val result = usecase(session)

        assertEquals(1L, result)
    }

    @Test
    fun `GetCompletedCount returns correct count`() = runBlocking {
        val repo = FakeSessionRepo()
        val usecaseAdd = AddSession(repo)
        val usecaseCount = GetCompletedCount(repo)

        usecaseAdd(SessionEntity(id = 0L, userId = 1L, type = "MORNING", durationMinutes = 10, dateMillis = 0L))
        usecaseAdd(SessionEntity(id = 0L, userId = 1L, type = "EVENING", durationMinutes = 5, dateMillis = 0L))
        usecaseAdd(SessionEntity(id = 0L, userId = 1L, type = "MORNING", durationMinutes = 8, dateMillis = 0L))

        val morningCount = usecaseCount("MORNING", 1L)
        val eveningCount = usecaseCount("EVENING", 1L)

        assertEquals(2, morningCount)
        assertEquals(1, eveningCount)
    }

    @Test
    fun `GetSessions returns list for user id`() = runBlocking {
        val repo = FakeSessionRepo()
        val usecaseAdd = AddSession(repo)
        val usecaseGet = GetSessions(repo)

        // create sessions for userId 1 and userId 2
        usecaseAdd(SessionEntity(id = 0L, userId = 1L, type = "MORNING", durationMinutes = 10, dateMillis = 0L))
        usecaseAdd(SessionEntity(id = 0L, userId = 2L, type = "EVENING", durationMinutes = 10, dateMillis = 0L))
        usecaseAdd(SessionEntity(id = 0L, userId = 1L, type = "MORNING", durationMinutes = 10, dateMillis = 0L))

        val results = usecaseGet(1L)
        assertTrue(results.isNotEmpty())
        assertEquals(2, results.size)
    }
}
