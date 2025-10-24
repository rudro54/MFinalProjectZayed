package com.example.finalprojectzayed.data.repository.impl

import com.example.finalprojectzayed.data.remote.QuoteApiService
import com.example.finalprojectzayed.data.repository.QuoteRepository

class QuoteRepositoryImpl(private val api: QuoteApiService) : QuoteRepository {
    override suspend fun getRandomQuote(): String? {
        return try {
            val list = api.getRandom()
            if (list.isNotEmpty()) {
                val dto = list[0]
                // zenquotes returns q (quote) and a (author)
                val q = dto.q ?: ""
                val a = dto.a ?: ""
                if (a.isNotBlank()) "$q — $a" else q
            } else null
        } catch (e: Exception) {
            null
        }
    }
}

