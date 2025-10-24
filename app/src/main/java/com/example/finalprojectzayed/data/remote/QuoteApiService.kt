package com.example.finalprojectzayed.data.remote

import retrofit2.http.GET

interface QuoteApiService {
    // zenquotes returns an array of quotes for /random
    @GET("random")
    suspend fun getRandom(): List<QuoteDto>
}

