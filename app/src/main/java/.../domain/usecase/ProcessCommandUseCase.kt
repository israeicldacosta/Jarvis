package com.seuusuario.jarvis.domain.usecase

import com.seuusuario.jarvis.data.ai.GeminiClient
import com.seuusuario.jarvis.data.local.ContactDao
import com.seuusuario.jarvis.domain.model.CommandResult
import com.seuusuario.jarvis.domain.model.CommandAction
import com.seuusuario.jarvis.domain.repository.SystemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProcessCommandUseCase @Inject constructor(
    private val gemini: GeminiClient,
    private val contactDao: ContactDao,
    private val sysRepo: SystemRepository
) {

    operator fun execute(voiceText: String): Result<CommandResult> = runCatching {
        val intent = parseIntentWithAI(voiceText) // Chama LLM para classificar
        when (intent.type) {
            "OPEN_APP" -> handleOpenApp(intent.entity)
            "OPEN_WHATSAPP_CONTACT" -> handleWhatsAppContact(intent.entity)
            "CRYPTO_NEWS" -> handleCryptoNews()
            "SYSTEM_STATS" -> handleSystemStats()
            else -> CommandResult("Não entendi, senhor. Repita por favor.", CommandAction.None)
        }
    }

    // 1. CLASSIFICAÇÃO VIA LLM (Gemini Flash 1.5 - Rápido/Barato)
    private suspend fun parseIntentWithAI(text: String): AiIntent {
        val prompt = """
            Classifique o comando do usuário em JSON:
            { "type": "OPEN_APP|OPEN_WHATSAPP_CONTACT|CRYPTO_NEWS|SYSTEM_STATS|UNKNOWN", "entity": "string|null" }
            Comandos: "abra whatsapp", "ligue para mãe no whatsapp", "notícias bitcoin", "status do sistema".
            Usuário: "$text"
        """.trimIndent()
        return gemini.generateJson(prompt) // Retorna AiIntent parseado
    }

    // 2. AÇÕES CONCRETAS
    private fun handleOpenApp(appName: String): CommandResult {
        val intent = packageManager.getLaunchIntentForPackage(mapAppNameToPackage(appName))
            ?: return CommandResult("App $appName não encontrado.", CommandAction.None)
        return CommandResult("Abrindo $appName, senhor.", CommandAction.OpenApp(intent))
    }

    private suspend fun handleWhatsAppContact(contactName: String): CommandResult {
        val phone = contactDao.findPhoneByName(contactName) // Busca no Room/ContactsProvider
            ?: return CommandResult("Contato '$contactName' não encontrado na agenda.", CommandAction.None)
        
        val uri = android.net.Uri.parse("https://wa.me/$phone")
        val intent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.whatsapp")
        return CommandResult("Abrindo conversa com $contactName.", CommandAction.OpenWhatsAppContact(intent))
    }

    private suspend fun handleCryptoNews(): CommandResult {
        val news = sysRepo.getCryptoNews() // Suspend function do Repository
        return CommandResult("Aqui estão as principais notícias de cripto, senhor.", CommandAction.ShowNews(news))
    }

    private suspend fun handleSystemStats(): CommandResult {
        val stats = sysRepo.getSystemStats() // Notificações offscreen, bateria, RAM, Uptime
        return CommandResult(stats.summary, CommandAction.ShowStats(stats))
    }
    
    // Data Classes para Actions
    sealed interface CommandAction
    data class OpenApp(val intent: Intent) : CommandAction
    data class OpenWhatsAppContact(val intent: Intent) : CommandAction
    data class ShowNews(val list: List<CryptoNews>) : CommandAction
    data class ShowStats(val stats: SystemStats) : CommandAction
    object None : CommandAction
}
