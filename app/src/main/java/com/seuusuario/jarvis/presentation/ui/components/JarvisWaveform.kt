package com.seuusuario.jarvis.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SweepGradient
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun JarvisWaveform(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    isListening: Boolean = true,
    amplitude: Float = 1.0f
) {
    val phase by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0f) }
    val animatedPhase by animateFloatAsState(
        targetValue = phase + 0.02f,
        animationSpec = infiniteRepeatable(animation = tween(100, easing = androidx.compose.animation.core.LinearEasing)),
        label = "wavePhase"
    )

    Canvas(modifier.size(300.dp, 150.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height / 2
        val numWaves = 3
        val baseAmp = (height / 4) * amplitude

        val shader = ShaderBrush(SweepGradient(
            center = androidx.compose.ui.geometry.Offset(width / 2, centerY),
            colors = listOf(Color(0xFFFF3D00), Color(0xFFFFD600), Color(0xFFFF3D00))
        ))

        for (i in 0 until numWaves) {
            val path = Path().apply {
                moveTo(0f, centerY)
                val offset = (i * 20f) + (animatedPhase * 100)
                val freq = 0.02f + (i * 0.005f)
                for (x in 0..width.toInt() step 5) {
                    val y = centerY + sin((x + offset) * freq) * baseAmp * (1f - i * 0.2f)
                    lineTo(x.toFloat(), y)
                }
                lineTo(width, height); lineTo(0f, height); close()
            }
            drawPath(path, brush = shader, alpha = (0.6f - i * 0.15f) * amplitude, style = androidx.compose.ui.graphics.Paint.Style.Fill)
        }

        if (isListening) {
            drawText(
                text = "OLÁ SENHOR\nO QUE DESEJA?",
                fontSize = 28.sp,
                color = Color.White.copy(alpha = 0.9f),
                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                topLeft = androidx.compose.ui.geometry.Offset(width / 2 - 180.dp.toPx(), centerY - 50.dp.toPx())
            )
        }
    }
}
