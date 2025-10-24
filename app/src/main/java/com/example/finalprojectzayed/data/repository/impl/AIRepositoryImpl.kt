package com.example.finalprojectzayed.data.repository.impl

import android.util.Log
import com.example.finalprojectzayed.data.repository.AIRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * AIRepository implementation that calls the OpenAI Chat Completions API when an API key
 * is provided. If the key is missing/empty, this returns a safe fallback reflection.
 *
 * Example prompt (for professor evaluation):
 * "Generate a 1-sentence daily TM reflection that promotes calmness, self-awareness, and inner peace."
 *
 * Example OpenAI request (illustrative):
 * {
 *   "model": "gpt-3.5-turbo",
 *   "messages": [
 *     {"role": "system", "content": "You are a calm meditation coach."},
 *     {"role": "user", "content": "<PROMPT_HERE>"}
 *   ],
 *   "max_tokens": 60,
 *   "temperature": 0.7
 * }
 *
 * Example OkHttp pseudocode (for README/professor):
 * // val client = OkHttpClient()
 * // val mediaType = "application/json; charset=utf-8".toMediaType()
 * // val body = jsonPayload.toRequestBody(mediaType)
 * // val request = Request.Builder()
 * //     .url("https://api.openai.com/v1/chat/completions")
 * //     .addHeader("Authorization", "Bearer $OPENAI_KEY")
 * //     .post(body)
 * //     .build()
 * // val resp = client.newCall(request).execute()
 * // parse resp body -> choices[0].message.content
 */
class AIRepositoryImpl(
    private val client: OkHttpClient,
    private val apiKey: String
) : AIRepository {
    private val TAG = "AIRepositoryImpl"
    private val fallback = "Peace flows when the mind settles."

    override suspend fun generateReflection(prompt: String): String {
        val key = apiKey
        if (key.isBlank()) {
            Log.d(TAG, "OPENAI_API_KEY not set; returning fallback reflection")
            return fallback
        }

        return withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject()
                payload.put("model", "gpt-3.5-turbo")
                val messages = org.json.JSONArray()
                messages.put(JSONObject().put("role", "system").put("content", "You are a calm meditation coach."))
                messages.put(JSONObject().put("role", "user").put("content", prompt))
                payload.put("messages", messages)
                payload.put("max_tokens", 60)
                payload.put("temperature", 0.7)

                val jsonPayload = payload.toString()
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = jsonPayload.toRequestBody(mediaType)

                val request = Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build()

                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        Log.e(TAG, "OpenAI call failed: ${resp.code} ${resp.message}")
                        return@withContext fallback
                    }
                    val respBody = resp.body?.string()
                    if (respBody.isNullOrBlank()) {
                        Log.e(TAG, "OpenAI response empty")
                        return@withContext fallback
                    }

                    try {
                        val root = JSONObject(respBody)
                        val choices = root.optJSONArray("choices")
                        if (choices == null || choices.length() == 0) return@withContext fallback
                        val first = choices.getJSONObject(0)
                        val message = first.optJSONObject("message")
                        val content = message?.optString("content") ?: first.optString("text", fallback)
                        return@withContext content.trim()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to parse OpenAI response: ${e.message}", e)
                        return@withContext fallback
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "OpenAI request failed: ${e.message}", e)
                return@withContext fallback
            }
        }
    }
}
