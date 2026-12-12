package com.seuusuario.jarvis.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SweepGradient
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.px
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun JarvisWaveform(
    modifier: Modifier = Modifier,
    isListening: Boolean = true,
    amplitude: Float = 1.0f // 0.0 a 1.0 (vindo do áudio RMS)
) {
    val phase by remember { mutableStateOf(0f) }
    val animatedPhase by animateFloatAsState(
        targetValue = phase + 0.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier.size(300.dp, 150.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height / 2
        val numWaves = 3
        val baseAmplitude = (height / 4) * amplitude

        // Gradiente Iron Man (Vermelho/Dourado)
        val shader = ShaderBrush(SweepGradient(
            center = androidx.compose.ui.geometry.Offset(width / 2, centerY),
            colors = listOf(
                Color(0xFFFF3D00), // Vermelho Stark
                Color(0xFFFFD600), // Dourado Arc Reactor
                Color(0xFFFF3D00)
            )
        ))

        for (i in 0 until numWaves) {
            val path = Path().apply {
                moveTo(0f, centerY)
                val waveOffset = (i * 20f) + (animatedPhase * 100)
                val frequency = 0.02f + (i * 0.005f)
                
                for (x in 0..width.toInt() step 5) {
                    val y = centerY + sin((x + waveOffset) * frequency) * baseAmplitude * (1f - i * 0.2f)
                    lineTo(x.toFloat(), y)
                }
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            
            val alpha = (0.6f - i * 0.15f) * amplitude
            drawPath(
                path,
                brush = shader,
                alpha = alpha.coerceIn(0f, 1f),
                style = androidx.compose.ui.graphics.Paint.Style.Fill
            )
        }
        
        // Texto Central "OLÁ SENHOR"
        if (isListening) {
            drawText(
                text = "OLÁ SENHOR\nO QUE DESEJA?",
                fontSize = 28.sp,
                color = Color.White.copy(alpha = 0.9f),
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.TextAlign.Center
                ),
                topLeft = androidx.compose.ui.geometry.Offset(
                    width / 2 - 150.dp.toPx(), 
                    centerY - 40.dp.toPx()
                )
            )
        }
    }
}
