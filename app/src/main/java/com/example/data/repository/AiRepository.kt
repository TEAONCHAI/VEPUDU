package com.example.data.repository

import com.example.data.remote.GeminiApiService
import com.example.domain.model.Content
import com.example.domain.model.GenerateContentRequest
import com.example.domain.model.Part
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiRepository(
    private val geminiApiService: GeminiApiService,
    private val apiKey: String
) {
    suspend fun generateContent(prompt: String): String = withContext(Dispatchers.IO) {
        val request = GenerateContentRequest(
            contents = listOf(Content(
                parts = listOf(Part(text = prompt))
            ))
        )
        try {
            val response = geminiApiService.generateContent(apiKey, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response text"
        } catch (e: Exception) {
            if (e.message?.contains("resource_exhausted") == true || e.message?.contains("429") == true) {
                "Our AI features are currently very popular and have reached their capacity limits. Please try again later or configure your own API key in Settings."
            } else {
                "Error: ${e.message}"
            }
        }
    }
}
