package com.seuusuario.jarvis.domain.model

import android.content.Intent

data class CommandResult(val ttsResponse: String, val action: CommandAction)

sealed interface CommandAction {
    data object None : CommandAction
    data class OpenApp(val intent: Intent) : CommandAction
    data class OpenWhatsAppContact(val intent: Intent) : CommandAction
    data class ShowNews(val newsList: List<CryptoNews>) : CommandAction
    data class ShowStats(val stats: SystemStats) : CommandAction
}

data class CryptoNews(val title: String)
data class SystemStats(val summary: String)
