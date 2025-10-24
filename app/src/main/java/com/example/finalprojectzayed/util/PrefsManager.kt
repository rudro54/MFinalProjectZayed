package com.example.finalprojectzayed.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("easy_tm_prefs")

interface PrefsStore {
    suspend fun saveUserId(id: Long)
    suspend fun clearUserId()
    fun getUserIdFlow(): Flow<Long?>
    suspend fun getUserIdOnce(): Long?
}

class PrefsManager(private val context: Context) : PrefsStore {

    private val KEY_USER_ID = longPreferencesKey("logged_in_user_id")

    override suspend fun saveUserId(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = id
        }
    }

    override suspend fun clearUserId() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
        }
    }

    override fun getUserIdFlow(): Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_ID]
    }

    override suspend fun getUserIdOnce(): Long? = context.dataStore.data.firstOrNull()?.get(KEY_USER_ID)
}
