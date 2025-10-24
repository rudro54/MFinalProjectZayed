package com.example.finalprojectzayed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.finalprojectzayed.data.local.dao.SessionDao
import com.example.finalprojectzayed.data.local.dao.UserDao
import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, SessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun sessionDao(): SessionDao
}

