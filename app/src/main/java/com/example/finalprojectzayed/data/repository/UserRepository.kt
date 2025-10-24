package com.example.finalprojectzayed.data.repository

import com.example.finalprojectzayed.data.local.entity.UserEntity

interface UserRepository {
    suspend fun signUp(user: UserEntity): Long
    suspend fun getByEmail(email: String): UserEntity?
    suspend fun getById(id: Long): UserEntity?
}

