package com.seuusuario.jarvis.presentation.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
fun JarvisWaveform(
    modifier: Modifier = Modifier,
    isListening: Boolean = true,
    amplitude: Float = 1.0f
) {
    val transition = rememberInfiniteTransition(label = "jarvis-wave")
    val animatedPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing)
        ),
        label = "wave-phase"
    )

    Canvas(modifier.size(300.dp, 150.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height / 2
        val baseAmp = (height / 4) * amplitude
        if (isListening) {
            val path = Path().apply {
                moveTo(0f, centerY)
                for (x in 0..width.toInt() step 4) {
                    val y = centerY + sin((x * 0.025f + animatedPhase).toDouble()).toFloat() * baseAmp
                    lineTo(x.toFloat(), y)
                }
            }
            drawPath(path, color = Color(0xFFFF3D00), style = Stroke(width = 4.dp.toPx()))
        }
    }
}
