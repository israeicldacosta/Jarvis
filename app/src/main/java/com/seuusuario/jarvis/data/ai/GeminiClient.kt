package com.seuusuario.jarvis.data.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.seuusuario.jarvis.BuildConfig
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiClient @Inject constructor() {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash-latest",
        apiKey = BuildConfig.GEMINI_API_KEY, // VEM DO CI / local.properties
        generationConfig = generationConfig {
            temperature = 0.1f
            responseMimeType = "application/json"
        }
    )

    suspend fun classifyCommand(voiceText: String): AiIntent {
        val prompt = """
            Você é o Jarvis. Classifique o comando em JSON EXATO:
            { "type": "OPEN_APP|OPEN_WHATSAPP_CONTACT|CRYPTO_NEWS|SYSTEM_STATS|UNKNOWN", "entity": "string|null" }
            Regras:
            - "abra whatsapp" -> OPEN_APP, entity: "whatsapp"
            - "ligue para mãe no whatsapp" -> OPEN_WHATSAPP_CONTACT, entity: "mãe"
            - "notícias bitcoin" -> CRYPTO_NEWS, entity: null
            - "status do sistema" -> SYSTEM_STATS, entity: null
            Comando: "$voiceText"
        """.trimIndent()

        val response = model.generateContent(prompt).await()
        val json = response.text ?: throw IllegalStateException("Empty AI response")
        val parsed = JSONObject(json)
        return AiIntent(
            type = parsed.optString("type", "UNKNOWN"),
            entity = parsed.optString("entity").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    suspend fun generateJson(prompt: String): AiIntent {
        val response = model.generateContent(prompt).await()
        val json = response.text ?: throw IllegalStateException("Empty AI response")
        val parsed = JSONObject(json)
        return AiIntent(
            type = parsed.optString("type", "UNKNOWN"),
            entity = parsed.optString("entity").takeIf { it.isNotBlank() && it != "null" }
        )
    }
}

data class AiIntent(
    val type: String,
    val entity: String?
)
