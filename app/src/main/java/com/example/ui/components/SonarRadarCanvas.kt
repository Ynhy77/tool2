package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SonarRadarCanvas(
    modifier: Modifier = Modifier,
    isScanning: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sonar_transition")
    
    // Rotating sweep angle index
    val sweepAngle = if (isScanning) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_sweep"
        ).value
    } else {
        0f
    }

    // Ping radius scale multiplier
    val pingRadiusCoeff = infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_ping"
    ).value

    // Simulated static telemetry coordinate blips
    val blips = remember {
        listOf(
            Offset(0.35f, 0.42f) to "Blip 1",
            Offset(0.72f, 0.35f) to "Blip 2",
            Offset(0.22f, 0.68f) to "Blip 3"
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.width.coerceAtMost(size.height) / 2 * 0.95f

        // Draw background grid circles
        for (i in 1..4) {
            val r = maxRadius * (i / 4f)
            drawCircle(
                color = CyberPrimary.copy(alpha = 0.15f),
                radius = r,
                center = center,
                style = Stroke(width = if (i == 4) 2.5f else 1f)
            )
        }

        // Horizontal and vertical grid crosses
        drawLine(
            color = CyberPrimary.copy(alpha = 0.2f),
            start = Offset(center.x - maxRadius, center.y),
            end = Offset(center.x + maxRadius, center.y),
            strokeWidth = 1f
        )
        drawLine(
            color = CyberPrimary.copy(alpha = 0.2f),
            start = Offset(center.x, center.y - maxRadius),
            end = Offset(center.x, center.y + maxRadius),
            strokeWidth = 1f
        )

        // Pulsing warning/ping ripples
        if (isScanning) {
            drawCircle(
                color = CyberSecondary.copy(alpha = 0.15f * (1.0f - pingRadiusCoeff)),
                radius = maxRadius * pingRadiusCoeff,
                center = center,
                style = Stroke(width = 4f)
            )
        }

        // Telemetry target blips
        blips.forEach { (coord, name) ->
            val blipX = center.x + (coord.x - 0.5f) * 2 * maxRadius
            val blipY = center.y + (coord.y - 0.5f) * 2 * maxRadius
            val distFromCenter = Offset(blipX, blipY).minus(center).getDistance()

            if (distFromCenter <= maxRadius) {
                // Pulse size
                val blipAlpha = if (isScanning) (0.5f + 0.5f * sin(sweepAngle * Math.PI / 180f)).toFloat() else 0.8f
                drawCircle(
                    color = CyberSecondary.copy(alpha = blipAlpha),
                    radius = 8f,
                    center = Offset(blipX, blipY)
                )
                // Outer glow
                drawCircle(
                    color = CyberSecondary.copy(alpha = blipAlpha * 0.3f),
                    radius = 16f,
                    center = Offset(blipX, blipY)
                )
            }
        }

        // Scanning rotate brush line
        if (isScanning) {
            val radAngle = Math.toRadians(sweepAngle.toDouble())
            val endX = center.x + maxRadius * cos(radAngle).toFloat()
            val endY = center.y + maxRadius * sin(radAngle).toFloat()

            // Soft sweep tail using gradient brush
            val sweepBrush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    CyberPrimary.copy(alpha = 0.01f),
                    CyberPrimary.copy(alpha = 0.35f),
                    CyberPrimary
                ),
                center = center
            )

            // Draw full rotation sweep sector
            drawArc(
                brush = sweepBrush,
                startAngle = sweepAngle - 45f,
                sweepAngle = 45f,
                useCenter = true,
                size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2),
                topLeft = Offset(center.x - maxRadius, center.y - maxRadius)
            )

            // Dynamic sharp target indicator line
            drawLine(
                color = CyberPrimary,
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 3f
            )
        }
    }
}
