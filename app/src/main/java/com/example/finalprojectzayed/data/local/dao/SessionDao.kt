package com.example.finalprojectzayed.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.finalprojectzayed.data.local.entity.SessionEntity

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM sessions ORDER BY dateMillis DESC")
    suspend fun getAll(): List<SessionEntity>

    @Query("SELECT COUNT(*) FROM sessions WHERE type = :type AND completed = 1")
    suspend fun getCompletedCountByType(type: String): Int

    @Query("SELECT COUNT(*) FROM sessions WHERE type = :type AND completed = 1 AND userId = :userId")
    suspend fun getCompletedCountByTypeForUser(type: String, userId: Long): Int

    @Query("SELECT * FROM sessions WHERE userId = :userId ORDER BY dateMillis DESC")
    suspend fun getByUser(userId: Long): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SessionEntity?
}
