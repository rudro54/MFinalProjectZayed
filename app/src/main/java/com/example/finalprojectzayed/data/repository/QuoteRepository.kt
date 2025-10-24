package com.example.finalprojectzayed.data.repository

interface QuoteRepository {
    suspend fun getRandomQuote(): String?
}

