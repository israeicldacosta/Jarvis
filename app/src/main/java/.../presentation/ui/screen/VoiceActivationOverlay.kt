package com.seuusuario.jarvis.presentation.ui.screen

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.seuusuario.jarvis.presentation.ui.components.JarvisWaveform
import com.seuusuario.jarvis.presentation.ui.theme.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class VoiceOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var composeView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        setupOverlay()
    }

    private fun setupOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ComposeView.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                Theme {
                    MaterialTheme {
                        Surface {
                            JarvisOverlayContent(onDismiss = { stopSelf() })
                        }
                    }
                }
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) 
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
            else 
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        windowManager?.addView(composeView!!, params)
        
        // Auto dismiss após 10s se não houver interação
        CoroutineScope(Dispatchers.IO).launch {
            delay(10000)
            stopSelf()
        }
    }

    @Composable
    fun JarvisOverlayContent(onDismiss: () -> Unit) {
        // Sua Animação + Texto "Olá Senhor"
        JarvisWaveform(
            modifier = Modifier.fillMaxSize(),
            isListening = true,
            amplitude = 1.0f // Conecte ao RMS do microfone real
        )
    }

    override fun onDestroy() {
        composeView?.let { windowManager?.removeView(it) }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
