package com.example.finalprojectzayed.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    // Do NOT store plaintext passwords in the database. Use
    // EncryptedSharedPreferences or Android Keystore + secure token storage.
    // This entity intentionally does not contain a `password` field.
    val lastSyncedAt: Long? = null
)
