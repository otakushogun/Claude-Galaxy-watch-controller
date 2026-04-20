package com.claude.galaxywatch.data.network

import com.claude.galaxywatch.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class ClaudeApiClient(private val settingsDataStore: SettingsDataStore) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val systemPrompt = "You are a helpful assistant running on a Samsung Galaxy Watch. " +
        "Keep all responses under 3 short sentences. Prioritize brevity and actionability."

    suspend fun sendMessage(history: List<ClaudeMessage>): ApiResult<String> {
        val apiKey = settingsDataStore.apiKeyFlow.first()
        val model = settingsDataStore.modelFlow.first()

        if (apiKey.isBlank()) {
            return ApiResult.Error("API key not set. Open Settings to add your Anthropic API key.")
        }

        val requestBody = ClaudeRequest(
            model = model,
            maxTokens = 512,
            messages = history,
            system = systemPrompt
        )

        val body = json.encodeToString(requestBody).toRequestBody(JSON_MEDIA_TYPE)

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(body)
            .build()

        // Bridge OkHttp callback into coroutine; cancel OkHttp call when scope is cancelled
        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resume(ApiResult.Error(e.message ?: "Network error"))
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseBody = response.body?.string()
                    if (!response.isSuccessful) {
                        val errorMsg = try {
                            json.decodeFromString<ClaudeErrorResponse>(responseBody ?: "").error.message
                        } catch (_: Exception) {
                            "HTTP ${response.code}"
                        }
                        continuation.resume(ApiResult.Error(errorMsg, response.code))
                        return
                    }
                    if (responseBody == null) {
                        continuation.resume(ApiResult.Error("Empty response"))
                        return
                    }
                    try {
                        val parsed = json.decodeFromString<ClaudeResponse>(responseBody)
                        val text = parsed.content.firstOrNull { it.type == "text" }?.text ?: ""
                        continuation.resume(ApiResult.Success(text))
                    } catch (e: Exception) {
                        continuation.resume(ApiResult.Error("Parse error: ${e.message}"))
                    }
                }
            })
        }
    }
}
