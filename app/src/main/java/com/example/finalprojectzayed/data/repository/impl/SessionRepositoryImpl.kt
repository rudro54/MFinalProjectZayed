package com.example.finalprojectzayed.data.repository.impl

import com.example.finalprojectzayed.data.local.dao.SessionDao
import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.repository.SessionRepository

class SessionRepositoryImpl(private val dao: SessionDao) : SessionRepository {
    override suspend fun addSession(session: SessionEntity): Long {
        return dao.insert(session)
    }

    override suspend fun getAllSessionsForUser(userId: Long): List<SessionEntity> {
        return dao.getByUser(userId)
    }

    // Now takes a userId to return per-user completed counts
    override suspend fun getCompletedCount(type: String, userId: Long): Int {
        return dao.getCompletedCountByTypeForUser(type, userId)
    }
}
