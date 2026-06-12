package com.example.api

import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(
        prompt: String,
        systemInstruction: String? = null,
        history: List<Pair<String, String>> = emptyList()
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is empty or placeholder!")
            return "Error: Gemini API Key is missing. Please configure it in the Secrets panel in AI Studio."
        }

        val url = "$BASE_URL?key=$apiKey"

        try {
            val jsonBody = JSONObject()

            // Construct contents array (history + current prompt)
            val contentsArray = JSONArray()

            // 1. Add historical turns
            for (turn in history) {
                // User turn
                contentsArray.put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", turn.first)
                        })
                    })
                })
                // Model turn
                contentsArray.put(JSONObject().apply {
                    put("role", "model")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", turn.second)
                        })
                    })
                })
            }

            // 2. Add current user prompt
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", prompt)
                    })
                })
            })

            jsonBody.put("contents", contentsArray)

            // 3. Add system Instruction if present
            if (systemInstruction != null) {
                jsonBody.put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })
            }

            // Add safe generationConfig
            jsonBody.put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
            })

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errStr = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed: code=${response.code}, body=$errStr")
                    return "Error: Gemini API call failed with code ${response.code}. Ensure your api key is valid."
                }

                val bodyStr = response.body?.string() ?: return "Error: Empty response body from Gemini API"
                val responseJson = JSONObject(bodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")

                return text ?: "Error: Failed to parse generated content."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during API call", e)
            return "Network Error: ${e.message}"
        }
    }
}
