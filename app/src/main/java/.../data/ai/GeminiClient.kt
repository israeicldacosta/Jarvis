package com.seuusuario.jarvis.data.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerationConfig
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.Threshold
import com.seuusuario.jarvis.domain.usecase.ProcessCommandUseCase.AiIntent
import com.google.gson.Gson
import kotlinx.coroutines.tasks.await

class GeminiClient @Inject constructor(
    @Named("GEMINI_API_KEY") private val apiKey: String
) {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash-latest", // Rápido e barato
        apiKey = apiKey,
        generationConfig = GenerationConfig(
            temperature = 0.2f, // Determinístico para comandos
            responseMimeType = "application/json"
        ),
        safetySettings = mapOf(
            HarmCategory.HARASSMENT to Threshold.BLOCK_NONE,
            HarmCategory.HATE_SPEECH to Threshold.BLOCK_NONE
        )
    )

    suspend fun generateJson(prompt: String): AiIntent {
        val response = model.generateContent(prompt).await()
        val json = response.text ?: throw IllegalStateException("Empty AI response")
        return Gson().fromJson(json, AiIntent::class.java)
    }
}
