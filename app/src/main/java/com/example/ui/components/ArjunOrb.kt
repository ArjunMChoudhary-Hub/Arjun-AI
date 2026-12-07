package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.OrbVisualMode
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraSapphire
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.CosmicVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArjunOrb(
    mode: OrbVisualMode,
    rmsLevel: Float = 0f,
    size: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "arjun_orb")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mode) {
                    OrbVisualMode.THINKING -> 2600
                    OrbVisualMode.LISTENING -> 4200
                    OrbVisualMode.SPEAKING -> 3400
                    OrbVisualMode.OFFLINE -> 12000
                    OrbVisualMode.IDLE -> 8000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mode) {
                    OrbVisualMode.LISTENING -> 1200
                    OrbVisualMode.SPEAKING -> 900
                    OrbVisualMode.THINKING -> 1400
                    else -> 2800
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_breath"
    )

    val animatedRms by animateFloatAsState(
        targetValue = if (mode == OrbVisualMode.LISTENING) rmsLevel else 0f,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.65f),
        label = "orb_rms"
    )

    val primaryColor: Color
    val secondaryColor: Color
    val tertiaryColor: Color

    when (mode) {
        OrbVisualMode.IDLE -> {
            primaryColor = AuroraCyan
            secondaryColor = AuroraSapphire
            tertiaryColor = AuroraViolet
        }
        OrbVisualMode.LISTENING -> {
            primaryColor = AuroraEmerald
            secondaryColor = AuroraCyan
            tertiaryColor = AuroraIndigo
        }
        OrbVisualMode.THINKING -> {
            primaryColor = AuroraIndigo
            secondaryColor = AuroraViolet
            tertiaryColor = AuroraCyan
        }
        OrbVisualMode.SPEAKING -> {
            primaryColor = AuroraCyan
            secondaryColor = AuroraAmber
            tertiaryColor = AuroraViolet
        }
        OrbVisualMode.OFFLINE -> {
            primaryColor = AuroraAmber
            secondaryColor = AuroraIndigo
            tertiaryColor = AuroraCyan
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val minDim = this.size.minDimension
            val pulseWave = sin(breathPhase)
            val voiceBoost = if (mode == OrbVisualMode.LISTENING) animatedRms * 0.18f else 0f
            val baseRadius = minDim * (0.29f + 0.025f * pulseWave + voiceBoost)

            // Outer ambient nebula glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = if (mode == OrbVisualMode.OFFLINE) 0.22f else 0.34f),
                        secondaryColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * (0.49f + voiceBoost * 0.5f)
                ),
                radius = minDim * (0.49f + voiceBoost * 0.5f),
                center = center
            )

            // Harmonic wave ring when listening or speaking
            if (mode == OrbVisualMode.LISTENING || mode == OrbVisualMode.SPEAKING || mode == OrbVisualMode.THINKING) {
                val ringRadius = baseRadius * 1.28f
                val amplitude = when (mode) {
                    OrbVisualMode.LISTENING -> minDim * (0.025f + animatedRms * 0.055f)
                    OrbVisualMode.SPEAKING -> minDim * (0.02f + 0.02f * kotlin.math.abs(pulseWave))
                    else -> minDim * 0.015f
                }
                val wavePath = Path()
                val steps = 72
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * (2f * PI.toFloat())
                    val harmonic = sin(theta * 5f + breathPhase * 2f) * amplitude
                    val r = ringRadius + harmonic
                    val x = center.x + r * cos(theta)
                    val y = center.y + r * sin(theta)
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                wavePath.close()
                drawPath(
                    path = wavePath,
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, secondaryColor, tertiaryColor, primaryColor),
                        center = center
                    ),
                    style = Stroke(width = minDim * 0.018f, cap = StrokeCap.Round),
                    alpha = 0.85f
                )
            }

            // Rotating iridescent core sphere
            rotate(degrees = rotationAngle, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            primaryColor,
                            secondaryColor,
                            tertiaryColor,
                            primaryColor
                        ),
                        center = center
                    ),
                    radius = baseRadius,
                    center = center,
                    alpha = 0.92f
                )

                // Inner specular highlight crescent
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            primaryColor.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = Offset(
                            center.x - baseRadius * 0.28f,
                            center.y - baseRadius * 0.28f
                        ),
                        radius = baseRadius * 0.9f
                    ),
                    radius = baseRadius,
                    center = center
                )
            }

            // Crisp dark inner glass ring & four-point AI spark emblem
            drawCircle(
                color = CosmicVoid.copy(alpha = 0.35f),
                radius = baseRadius * 0.68f,
                center = center
            )

            val sparkRadius = baseRadius * (0.46f + 0.04f * pulseWave)
            val sparkInner = sparkRadius * 0.24f
            val sparkPath = Path().apply {
                moveTo(center.x, center.y - sparkRadius)
                quadraticTo(center.x, center.y - sparkInner, center.x + sparkInner, center.y - sparkInner)
                quadraticTo(center.x + sparkInner, center.y, center.x + sparkRadius, center.y)
                quadraticTo(center.x + sparkInner, center.y, center.x + sparkInner, center.y + sparkInner)
                quadraticTo(center.x, center.y + sparkInner, center.x, center.y + sparkRadius)
                quadraticTo(center.x, center.y + sparkInner, center.x - sparkInner, center.y + sparkInner)
                quadraticTo(center.x - sparkInner, center.y, center.x - sparkRadius, center.y)
                quadraticTo(center.x - sparkInner, center.y, center.x - sparkInner, center.y - sparkInner)
                quadraticTo(center.x, center.y - sparkInner, center.x, center.y - sparkRadius)
                close()
            }
            drawPath(
                path = sparkPath,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}
