package com.example.finalprojectzayed.data.repository

interface AIRepository {
    suspend fun generateReflection(prompt: String): String
}

