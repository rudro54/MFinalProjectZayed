package com.example.finalprojectzayed.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String, // "MORNING" or "EVENING"
    val durationMinutes: Int,
    val dateMillis: Long = Date().time,
    val completed: Boolean = true,
    val reflection: String? = null
)

