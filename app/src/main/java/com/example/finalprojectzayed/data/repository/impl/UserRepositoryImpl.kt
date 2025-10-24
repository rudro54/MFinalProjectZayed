package com.example.finalprojectzayed.data.repository.impl

import android.util.Log
import com.example.finalprojectzayed.data.local.DatabaseManager
import com.example.finalprojectzayed.data.local.dao.UserDao
import com.example.finalprojectzayed.data.local.entity.UserEntity
import com.example.finalprojectzayed.data.repository.UserRepository

class UserRepositoryImpl(private val manager: DatabaseManager) : UserRepository {
    private val TAG = "UserRepositoryImpl"

    private fun dao(): UserDao = manager.getDatabase().userDao()

    override suspend fun signUp(user: UserEntity): Long {
        return try {
            dao().insert(user)
        } catch (ise: IllegalStateException) {
            // Database closed or in invalid state -> log and return failure sentinel
            Log.e(TAG, "signUp failed: database closed or unavailable", ise)
            // Attempt to recreate database for subsequent calls
            try { manager.recreateDatabase() } catch (_: Exception) {}
            -1L
        } catch (e: Exception) {
            Log.e(TAG, "signUp failed", e)
            -1L
        }
    }

    override suspend fun getByEmail(email: String): UserEntity? {
        return try {
            dao().getByEmail(email)
        } catch (ise: IllegalStateException) {
            Log.e(TAG, "getByEmail failed: database closed or unavailable", ise)
            try { manager.recreateDatabase() } catch (_: Exception) {}
            null
        } catch (e: Exception) {
            Log.e(TAG, "getByEmail failed", e)
            null
        }
    }

    override suspend fun getById(id: Long): UserEntity? {
        return try {
            dao().getById(id)
        } catch (ise: IllegalStateException) {
            Log.e(TAG, "getById failed: database closed or unavailable", ise)
            try { manager.recreateDatabase() } catch (_: Exception) {}
            null
        } catch (e: Exception) {
            Log.e(TAG, "getById failed", e)
            null
        }
    }
}
