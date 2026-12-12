package com.seuusuario.jarvis.service

import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import android.os.Bundle
import android.util.Log
import com.seuusuario.jarvis.domain.usecase.ProcessCommandUseCase
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class JarvisVoiceService : VoiceInteractionService() {

    private const val TAG = "JarvisVoiceService"

    @Inject lateinit var processCommand: ProcessCommandUseCase

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "🎤 VoiceInteractionService CREATED - Pronto para 'Hey Jarvis'")
    }

    override fun onNewSession(interactionSession: VoiceInteractionSession?): VoiceInteractionSession {
        return JarvisSession(this, processCommand)
    }

    inner class JarvisSession(
        service: VoiceInteractionService,
        private val processor: ProcessCommandUseCase
    ) : VoiceInteractionSession(service) {

        override fun onCreate() {
            super.onCreate()
            Log.d(TAG, "🟢 SESSÃO INICIADA (Hotword detectado pelo System Server)")
            // AQUI O ANDROID JÁ ACORDOU PELO HOTWORD.
            // 1. Toca som/Animação (via Broadcast para MainActivity/Overlay)
            // 2. Inicia Reconhecimento de Voz (STT) contínuo
            startVoiceRecognition()
        }

        private fun startVoiceRecognition() {
            // Usa a nova API SpeechRecognizer ou Intent RecognizerIntent
            val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                // FLAGS CRÍTICAS PARA BACKGROUND/LOCKSCREEN
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            // startActivityFromService(intent, null, null, 0, Bundle()) // Requer flag especial
            // MELHOR: Usar SpeechRecognizer direto no Service context
        }

        override fun onVoiceCommand(command: String?, extras: Bundle?) {
            super.onVoiceCommand(command, extras)
            command?.let { text ->
                Log.d(TAG, "🧠 Comando recebido do System: '$text'")
                // Processa em background
                processor.execute(text) // Sua UseCase com IA/Regex
                    .onSuccess { result ->
                        speakResult(result.ttsResponse)
                        executeAction(result.action)
                    }
                    .onFailure { e ->
                        speakResult("Desculpe senhor, ocorreu um erro: ${e.message}")
                    }
            }
        }

        private fun speakResult(text: String) {
            // TTS via VoiceInteractionSession TTS API (mais fluido que system TTS)
            tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        }

        private fun executeAction(action: CommandAction) {
            when(action) {
                is CommandAction.OpenApp -> startActivity(action.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                is CommandAction.OpenWhatsAppContact -> startActivity(action.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                is CommandAction.ShowNews -> showOverlayUi(action.newsList)
                is CommandAction.ShowStats -> showOverlayUi(action.stats)
            }
        }

        private fun showOverlayUi(data: Any) {
            // Envia Broadcast para MainActivity/Overlay Service desenhar a UI "Jarvis"
            sendBroadcast(Intent("com.seuusuario.jarvis.ACTION_SHOW_UI").apply {
                putExtra("payload", data as Serializable)
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            })
        }
    }
}
