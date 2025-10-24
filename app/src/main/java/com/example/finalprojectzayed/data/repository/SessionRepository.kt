package com.example.finalprojectzayed.data.repository

import com.example.finalprojectzayed.data.local.entity.SessionEntity

interface SessionRepository {
    suspend fun addSession(session: SessionEntity): Long
    suspend fun getAllSessionsForUser(userId: Long): List<SessionEntity>
    // Now scopes completed-count to a specific user
    suspend fun getCompletedCount(type: String, userId: Long): Int
}
