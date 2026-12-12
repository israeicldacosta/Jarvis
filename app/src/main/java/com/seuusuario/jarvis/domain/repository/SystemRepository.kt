package com.seuusuario.jarvis.domain.repository

import com.seuusuario.jarvis.domain.model.CryptoNews
import com.seuusuario.jarvis.domain.model.SystemStats
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemRepository @Inject constructor() {
    suspend fun getCryptoNews(): List<CryptoNews> = emptyList()
    suspend fun getSystemStats(): SystemStats = SystemStats("Sistema operacional")
}
