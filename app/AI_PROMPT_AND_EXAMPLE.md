AI prompt and example API call

Purpose
- This file contains the short prompt used to generate daily TM reflections and an example API call (OpenAI Chat Completions) for professor evaluation.

Prompt (used in code):
"Generate a 1-sentence daily TM reflection that promotes calmness, self-awareness, and inner peace."

Example OpenAI Chat Completions request (curl):

```bash
curl https://api.openai.com/v1/chat/completions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $OPENAI_API_KEY" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "system", "content": "You are a calm meditation coach."},
      {"role": "user", "content": "Generate a 1-sentence daily TM reflection that promotes calmness, self-awareness, and inner peace."}
    ],
    "max_tokens": 60,
    "temperature": 0.7
  }'
```

Minimal Kotlin (OkHttp) example (illustrative - similar code is in `AIRepositoryImpl.kt` comments):

```kotlin
val jsonPayload = JSONObject().apply {
  put("model", "gpt-3.5-turbo")
  put("messages", JSONArray().apply {
    put(JSONObject().put("role", "system").put("content", "You are a calm meditation coach."))
    put(JSONObject().put("role", "user").put("content", prompt))
  })
  put("max_tokens", 60)
  put("temperature", 0.7)
}.toString()

val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
val request = Request.Builder()
  .url("https://api.openai.com/v1/chat/completions")
  .addHeader("Authorization", "Bearer $OPENAI_API_KEY")
  .post(body)
  .build()
val resp = client.newCall(request).execute()
// parse resp -> choices[0].message.content
```

Notes for graders
- The app includes `AIRepositoryImpl.kt` with an example prompt and the API call flow commented and implemented (it uses `OkHttpClient` injected by Hilt). If `OPENAI_API_KEY` is not provided, the app returns a safe fallback message: "Peace flows when the mind settles.".
- To enable real OpenAI calls, set `OPENAI_API_KEY` in your Gradle properties (see README instructions) and rebuild the app.

