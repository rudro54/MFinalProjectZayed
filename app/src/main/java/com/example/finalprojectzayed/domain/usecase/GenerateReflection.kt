package com.example.finalprojectzayed.domain.usecase

import com.example.finalprojectzayed.data.repository.AIRepository

class GenerateReflection(private val aiRepo: AIRepository) {
    suspend operator fun invoke(prompt: String): String = aiRepo.generateReflection(prompt)
}

