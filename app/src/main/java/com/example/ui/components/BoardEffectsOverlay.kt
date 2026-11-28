package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import com.example.game.PlayerColor
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val initialXFraction: Float,
    val initialYFraction: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val swayAmplitude: Float,
    val swayFreq: Float,
    val sizeDp: Float,
    val color: Color,
    val initialAngle: Float,
    val angularVelocity: Float,
    val isCircle: Boolean,
)

private data class FireworkSpark(
    val angleRad: Double,
    val speedFrac: Float,
    val isInnerRing: Boolean,
    val twinklePhase: Float,
)

private data class FireworkShell(
    val launchXFrac: Float,
    val burstXFrac: Float,
    val burstYFrac: Float,
    val startDelaySec: Float,
    val cycleSec: Float,
    val primaryColor: Color,
    val secondaryColor: Color,
    val sparks: List<FireworkSpark>,
)

/**
 * Full-screen celebratory fireworks bursts and tumbling confetti fountain rendered smoothly at display refresh rate.
 */
@Composable
fun VictoryConfettiOverlay(
    winnerColor: PlayerColor,
    modifier: Modifier = Modifier,
) {
    val palette = remember(winnerColor) {
        listOf(
            winnerColor.primaryColor,
            ArenaGoldBright,
            LudoBlue,
            LudoRed,
            LudoGreen,
            LudoYellow,
            Color.White,
        )
    }

    val particles = remember(winnerColor) {
        val rng = Random(System.nanoTime())
        List(90) { idx ->
            val angle = -PI / 2.0 + rng.nextDouble(-1.12, 1.12)
            val speed = rng.nextFloat() * 0.80f + 0.35f
            val isFountain = idx < 56
            ConfettiParticle(
                initialXFraction = if (isFountain) 0.5f + rng.nextFloat() * 0.28f - 0.14f else rng.nextFloat(),
                initialYFraction = if (isFountain) 0.56f else -0.05f - rng.nextFloat() * 0.45f,
                vx = if (isFountain) (cos(angle) * speed).toFloat() * 0.62f else (rng.nextFloat() - 0.5f) * 0.14f,
                vy = if (isFountain) (sin(angle) * speed).toFloat() * 1.18f else rng.nextFloat() * 0.25f + 0.18f,
                gravity = 0.52f + rng.nextFloat() * 0.36f,
                swayAmplitude = 0.012f + rng.nextFloat() * 0.020f,
                swayFreq = 3.5f + rng.nextFloat() * 4.5f,
                sizeDp = 7f + rng.nextFloat() * 7f,
                color = palette[idx % palette.size],
                initialAngle = rng.nextFloat() * 360f,
                angularVelocity = (rng.nextFloat() - 0.5f) * 440f,
                isCircle = idx % 4 == 0,
            )
        }
    }

    val shells = remember(winnerColor) {
        val rng = Random(System.nanoTime() xor 0x5A5A5A5AL)
        val targets = listOf(
            0.22f to 0.24f,
            0.78f to 0.26f,
            0.50f to 0.18f,
            0.28f to 0.44f,
            0.72f to 0.42f,
            0.50f to 0.34f,
        )
        targets.mapIndexed { idx, (bx, by) ->
            val primary = if (idx % 3 == 0) winnerColor.primaryColor else palette[idx % palette.size]
            val secondary = if (idx % 2 == 0) ArenaGoldBright else Color.White
            val sparks = List(28) { sIdx ->
                val ringOffset = if (sIdx >= 18) 0.18 else 0.0
                val countInRing = if (sIdx >= 18) 10 else 18
                val ringIdx = if (sIdx >= 18) sIdx - 18 else sIdx
                FireworkSpark(
                    angleRad = (2.0 * PI * ringIdx) / countInRing + ringOffset + rng.nextDouble(-0.08, 0.08),
                    speedFrac = if (sIdx >= 18) 0.16f + rng.nextFloat() * 0.06f else 0.28f + rng.nextFloat() * 0.10f,
                    isInnerRing = sIdx >= 18,
                    twinklePhase = rng.nextFloat() * 6.28f,
                )
            }
            FireworkShell(
                launchXFrac = bx + (rng.nextFloat() - 0.5f) * 0.08f,
                burstXFrac = bx,
                burstYFrac = by,
                startDelaySec = idx * 0.38f,
                cycleSec = 2.5f,
                primaryColor = primary,
                secondaryColor = secondary,
                sparks = sparks,
            )
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(winnerColor) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameNanos ->
                timeSec = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("victory_fireworks_overlay")
    ) {
        val w = size.width
        val h = size.height
        val minSide = size.minDimension
        val densityScale = density

        // 1. Aerial Firework Shells (launch streak -> flash & shockwave -> trailing spark burst)
        shells.forEach { shell ->
            val shifted = timeSec - shell.startDelaySec
            if (shifted >= 0f) {
                val tNorm = (shifted % shell.cycleSec) / shell.cycleSec
                val launchEnd = 0.24f

                if (tNorm < launchEnd) {
                    val u = (tNorm / launchEnd).coerceIn(0f, 1f)
                    val easeU = 1f - (1f - u) * (1f - u)
                    val curX = (shell.launchXFrac + (shell.burstXFrac - shell.launchXFrac) * easeU) * w
                    val curY = (0.94f + (shell.burstYFrac - 0.94f) * easeU) * h
                    val prevU = (u - 0.12f).coerceAtLeast(0f)
                    val prevEase = 1f - (1f - prevU) * (1f - prevU)
                    val tailX = (shell.launchXFrac + (shell.burstXFrac - shell.launchXFrac) * prevEase) * w
                    val tailY = (0.94f + (shell.burstYFrac - 0.94f) * prevEase) * h

                    drawLine(
                        color = shell.secondaryColor.copy(alpha = 0.85f),
                        start = Offset(tailX, tailY),
                        end = Offset(curX, curY),
                        strokeWidth = 3.5f * densityScale,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.5f * densityScale,
                        center = Offset(curX, curY),
                    )
                } else {
                    val b = ((tNorm - launchEnd) / (1f - launchEnd)).coerceIn(0f, 1f)
                    val fade = (1f - b * b).coerceIn(0f, 1f)
                    val origin = Offset(shell.burstXFrac * w, shell.burstYFrac * h)

                    // Initial bright flash & expanding shockwave ring
                    if (b < 0.28f) {
                        val flashAlpha = ((0.28f - b) / 0.28f).coerceIn(0f, 1f)
                        drawCircle(
                            color = Color.White.copy(alpha = flashAlpha * 0.72f),
                            radius = minSide * (0.04f + b * 0.36f),
                            center = origin,
                        )
                    }
                    drawCircle(
                        color = shell.primaryColor.copy(alpha = fade * 0.45f),
                        radius = minSide * (0.04f + b * 0.26f),
                        center = origin,
                        style = Stroke(width = 2.5f * densityScale * fade),
                    )

                    // 28 radial spark streaks with gravity droop and glowing tail
                    val travel = b - 0.30f * b * b
                    val tailLag = (b - 0.11f).coerceAtLeast(0f)
                    val tailTravel = tailLag - 0.30f * tailLag * tailLag

                    shell.sparks.forEach { sp ->
                        val cosA = cos(sp.angleRad).toFloat()
                        val sinA = sin(sp.angleRad).toFloat()
                        val distNow = minSide * sp.speedFrac * travel * 1.45f
                        val distPrev = minSide * sp.speedFrac * tailTravel * 1.45f
                        val gravityDropNow = minSide * 0.14f * b * b
                        val gravityDropPrev = minSide * 0.14f * tailLag * tailLag

                        val tip = Offset(
                            x = origin.x + cosA * distNow,
                            y = origin.y + sinA * distNow + gravityDropNow,
                        )
                        val tail = Offset(
                            x = origin.x + cosA * distPrev,
                            y = origin.y + sinA * distPrev + gravityDropPrev,
                        )
                        val twinkle = if (b > 0.55f) {
                            0.60f + 0.40f * sin(b * 28f + sp.twinklePhase)
                        } else {
                            1f
                        }
                        val sparkAlpha = (fade * twinkle).coerceIn(0f, 1f)
                        val sparkColor = if (sp.isInnerRing) shell.secondaryColor else shell.primaryColor

                        drawLine(
                            color = sparkColor.copy(alpha = sparkAlpha * 0.90f),
                            start = tail,
                            end = tip,
                            strokeWidth = (if (sp.isInnerRing) 2.2f else 3.0f) * densityScale * fade.coerceAtLeast(0.2f),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = sparkAlpha),
                            radius = (if (sp.isInnerRing) 1.6f else 2.2f) * densityScale,
                            center = tip,
                        )
                    }
                }
            }
        }

        // 2. Tumbling Confetti Fountain & Fluttering Ribbons
        particles.forEach { p ->
            val cycleT = (timeSec % 4.2f)
            val swayX = sin(cycleT * p.swayFreq + p.initialAngle) * p.swayAmplitude
            val xFrac = p.initialXFraction + p.vx * cycleT + swayX
            val yFrac = p.initialYFraction + p.vy * cycleT + 0.5f * p.gravity * cycleT * cycleT
            if (yFrac in -0.15f..1.15f) {
                val px = xFrac * w
                val py = yFrac * h
                val s = p.sizeDp * densityScale
                val rot = p.initialAngle + p.angularVelocity * cycleT
                val flipScale = (0.35f + 0.65f * kotlin.math.abs(cos(rot * PI / 180.0))).toFloat()
                val alpha = when {
                    cycleT > 3.6f -> ((4.2f - cycleT) / 0.6f).coerceIn(0f, 1f)
                    else -> 0.95f
                }

                withTransform({
                    translate(left = px, top = py)
                    rotate(degrees = rot, pivot = Offset.Zero)
                    scale(scaleX = 1f, scaleY = flipScale, pivot = Offset.Zero)
                }) {
                    if (p.isCircle) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = s * 0.42f,
                            center = Offset.Zero,
                        )
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(-s * 0.55f, -s * 0.28f),
                            size = Size(s * 1.1f, s * 0.56f),
                        )
                    }
                }
            }
        }
    }
}
