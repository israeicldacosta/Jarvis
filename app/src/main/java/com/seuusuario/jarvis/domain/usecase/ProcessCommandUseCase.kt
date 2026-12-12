package com.seuusuario.jarvis.domain.usecase

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.seuusuario.jarvis.data.ai.AiIntent
import com.seuusuario.jarvis.data.ai.GeminiClient
import com.seuusuario.jarvis.data.local.ContactDao
import com.seuusuario.jarvis.domain.model.CommandAction
import com.seuusuario.jarvis.domain.model.CommandResult
import com.seuusuario.jarvis.domain.model.CryptoNews
import com.seuusuario.jarvis.domain.repository.SystemRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ProcessCommandUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gemini: GeminiClient,
    private val contactDao: ContactDao,
    private val systemRepository: SystemRepository
) {
    suspend fun execute(voiceText: String): Result<CommandResult> = runCatching {
        val intent = gemini.classifyCommand(voiceText)
        when (intent.type) {
            "OPEN_APP" -> openApp(intent.entity)
            "OPEN_WHATSAPP_CONTACT" -> openWhatsAppContact(intent.entity)
            "CRYPTO_NEWS" -> cryptoNews()
            "SYSTEM_STATS" -> systemStats()
            else -> CommandResult("Nao entendi, senhor.", CommandAction.None)
        }
    }

    private fun openApp(appName: String?): CommandResult {
        val packageName = when (appName?.lowercase()) {
            "whatsapp" -> "com.whatsapp"
            "camera" -> "com.android.camera"
            else -> appName
        }
        val launchIntent = packageName?.let {
            context.packageManager.getLaunchIntentForPackage(it)
        }
        return if (launchIntent != null) {
            CommandResult("Abrindo $appName, senhor.", CommandAction.OpenApp(launchIntent))
        } else {
            CommandResult("App nao encontrado.", CommandAction.None)
        }
    }

    private fun openWhatsAppContact(contactName: String?): CommandResult {
        val phone = contactName?.let { contactDao.findPhoneByName(it) }
            ?: return CommandResult("Contato nao encontrado.", CommandAction.None)
        val uri = Uri.parse("https://wa.me/$phone")
        val intent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.whatsapp")
        return CommandResult("Abrindo conversa com $contactName.", CommandAction.OpenWhatsAppContact(intent))
    }

    private suspend fun cryptoNews(): CommandResult {
        val news = systemRepository.getCryptoNews()
        return CommandResult("Aqui estao as principais noticias de cripto.", CommandAction.ShowNews(news))
    }

    private suspend fun systemStats(): CommandResult {
        val stats = systemRepository.getSystemStats()
        return CommandResult(stats.summary, CommandAction.ShowStats(stats))
    }
}
