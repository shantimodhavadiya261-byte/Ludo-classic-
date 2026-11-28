package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BoardEffectEvent
import com.example.game.GameState
import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.game.PlayerColor
import com.example.game.Token
import com.example.game.TurnPhase
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.BoardTileLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private data class PositionedToken(
    val token: Token,
    val gridRow: Float,
    val gridCol: Float,
    val scale: Float,
    val isLegal: Boolean,
    val isCurrentPlayer: Boolean,
)

private class AnimatedTokenState(
    initialRow: Float,
    initialCol: Float,
    initialScale: Float,
    var lastProgress: Int,
) {
    val row: Animatable<Float, AnimationVector1D> = Animatable(initialRow)
    val col: Animatable<Float, AnimationVector1D> = Animatable(initialCol)
    val scale: Animatable<Float, AnimationVector1D> = Animatable(initialScale)
    val hopLift: Animatable<Float, AnimationVector1D> = Animatable(0f)
    val spinDegrees: Animatable<Float, AnimationVector1D> = Animatable(0f)
    val trailAlpha: Animatable<Float, AnimationVector1D> = Animatable(0f)
    var trailRow: Float = initialRow
    var trailCol: Float = initialCol
}

@Composable
fun LudoBoard(
    gameState: GameState,
    onTokenTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    boardEffect: BoardEffectEvent? = null,
) {
    val haptic = LocalHapticFeedback.current
    val legalIds = remember(gameState) { LudoEngine.legalTokenIds(gameState).toSet() }
    val currentColor = gameState.currentPlayer.color

    val infiniteTransition = rememberInfiniteTransition(label = "pawn_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_progress",
    )

    val positionedTokens = remember(gameState, legalIds) {
        computePositionedTokens(
            gameState = gameState,
            legalIds = legalIds,
            currentColor = currentColor,
        )
    }

    // Board capture micro-shake & shockwave/home-burst effect progress
    val boardShakeX = remember { Animatable(0f) }
    val effectProgress = remember { Animatable(0f) }
    var activeEffect by remember { mutableStateOf<BoardEffectEvent?>(null) }

    LaunchedEffect(boardEffect?.id) {
        if (boardEffect != null) {
            activeEffect = boardEffect
            coroutineScope {
                if (boardEffect is BoardEffectEvent.CaptureBurst) {
                    launch {
                        val offsets = listOf(10f, -9f, 7f, -5f, 3f, 0f)
                        offsets.forEach { px ->
                            boardShakeX.animateTo(px, tween(durationMillis = 36, easing = LinearEasing))
                        }
                    }
                }
                launch {
                    effectProgress.snapTo(0f)
                    val dur = if (boardEffect is BoardEffectEvent.CaptureBurst) 560 else 680
                    effectProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = dur, easing = FastOutSlowInEasing),
                    )
                    activeEffect = null
                }
            }
        }
    }

    val animStates = remember { mutableMapOf<Pair<PlayerColor, Int>, AnimatedTokenState>() }
    positionedTokens.forEach { item ->
        val tokenKey = item.token.color to item.token.id
        key(tokenKey) {
            val holder = animStates.getOrPut(tokenKey) {
                AnimatedTokenState(
                    initialRow = item.gridRow,
                    initialCol = item.gridCol,
                    initialScale = item.scale,
                    lastProgress = item.token.progress,
                )
            }
            LaunchedEffect(item.gridRow, item.gridCol) {
                val dr = item.gridRow - holder.row.value
                val dc = item.gridCol - holder.col.value
                val dist = hypot(dr, dc)
                val wasKnockedToYard = holder.lastProgress >= 0 && item.token.isInYard
                holder.lastProgress = item.token.progress

                if (dist > 0.005f) {
                    val prevRow = holder.row.value
                    val prevCol = holder.col.value
                    val isLongJump = dist > 1.8f
                    val durationMs = when {
                        wasKnockedToYard -> 460
                        isLongJump -> 330
                        else -> 135
                    }
                    val easing = if (isLongJump) FastOutSlowInEasing else LinearOutSlowInEasing
                    val peakLift = if (isLongJump) 1.1f else 0.68f

                    holder.trailRow = prevRow
                    holder.trailCol = prevCol

                    coroutineScope {
                        launch {
                            holder.trailAlpha.snapTo(if (wasKnockedToYard) 0.0f else 0.85f)
                            holder.trailAlpha.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                            )
                        }
                        launch {
                            holder.row.animateTo(
                                targetValue = item.gridRow,
                                animationSpec = tween(durationMillis = durationMs, easing = easing),
                            )
                        }
                        launch {
                            holder.col.animateTo(
                                targetValue = item.gridCol,
                                animationSpec = tween(durationMillis = durationMs, easing = easing),
                            )
                        }
                        launch {
                            holder.hopLift.snapTo(0f)
                            holder.hopLift.animateTo(
                                targetValue = peakLift,
                                animationSpec = tween(
                                    durationMillis = durationMs / 2,
                                    easing = FastOutSlowInEasing,
                                ),
                            )
                            holder.hopLift.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(
                                    durationMillis = durationMs / 2,
                                    easing = FastOutSlowInEasing,
                                ),
                            )
                        }
                        if (wasKnockedToYard) {
                            launch {
                                holder.spinDegrees.snapTo(0f)
                                holder.spinDegrees.animateTo(
                                    targetValue = 720f,
                                    animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
                                )
                                holder.spinDegrees.snapTo(0f)
                            }
                        }
                    }
                }
            }
            LaunchedEffect(item.scale) {
                holder.scale.animateTo(
                    targetValue = item.scale,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                translationX = boardShakeX.value
            }
    ) {
        val boardPx = with(LocalDensity.current) { maxWidth.toPx() }
        val cellPx = boardPx / LudoBoardGeometry.GRID_SIZE.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.minDimension / LudoBoardGeometry.GRID_SIZE.toFloat()
            val boardSide = cell * LudoBoardGeometry.GRID_SIZE

            // Crisp white board base
            drawRect(
                color = BoardTileLight,
                topLeft = Offset.Zero,
                size = Size(boardSide, boardSide),
            )

            val gridLineColor = Color(0xFF424854)

            // Draw 52 outer track cells (white cells first, then colored start cells)
            LudoBoardGeometry.OUTER_TRACK.forEachIndexed { index, (r, c) ->
                val startColor = LudoBoardGeometry.START_CELL_COLORS[index]
                if (startColor == null) {
                    val arrowColor = LudoBoardGeometry.ENTRY_ARROW_CELLS[index]
                    val isStar = index in LudoBoardGeometry.STAR_CELL_INDICES
                    val topLeft = Offset(c * cell, r * cell)

                    drawRect(
                        color = BoardTileLight,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                    )
                    drawRect(
                        color = gridLineColor,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        style = Stroke(width = cell * 0.018f),
                    )

                    if (arrowColor != null) {
                        drawEntryArrow(
                            center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell),
                            cell = cell,
                            color = arrowColor,
                        )
                    } else if (isStar) {
                        drawStarEmblem(
                            center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell),
                            radius = cell * 0.36f,
                            color = Color(0xFF555B66),
                        )
                    }
                }
            }

            // Draw colored start cells on top with crisp dark grid lines
            LudoBoardGeometry.OUTER_TRACK.forEachIndexed { index, (r, c) ->
                val startColor = LudoBoardGeometry.START_CELL_COLORS[index]
                if (startColor != null) {
                    val topLeft = Offset(c * cell, r * cell)
                    drawRect(
                        color = startColor.primaryColor,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                    )
                    drawRect(
                        color = gridLineColor,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        style = Stroke(width = cell * 0.020f, join = StrokeJoin.Miter),
                    )
                }
            }

            // Draw 4 colored 5-cell home lanes with crisp dark grid lines
            LudoBoardGeometry.HOME_LANE_CELLS.forEach { (color, cells) ->
                cells.forEach { (r, c) ->
                    val topLeft = Offset(c * cell, r * cell)
                    drawRect(
                        color = color.primaryColor,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                    )
                    drawRect(
                        color = gridLineColor,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        style = Stroke(width = cell * 0.020f, join = StrokeJoin.Miter),
                    )
                }
            }

            // Draw 4 corner 6x6 yards matching screenshot layout (Red TL, Green TR, Yellow BR, Blue BL)
            drawYard(0f, 0f, cell, PlayerColor.RED)
            drawYard(9f, 0f, cell, PlayerColor.GREEN)
            drawYard(9f, 9f, cell, PlayerColor.YELLOW)
            drawYard(0f, 9f, cell, PlayerColor.BLUE)

            // Draw center 3x3 Finish Pinwheel triangles
            drawCenterHomeTriangles(cell)

            // Crisp black outer edge border around the board
            drawRect(
                color = Color.Black,
                topLeft = Offset.Zero,
                size = Size(boardSide, boardSide),
                style = Stroke(width = cell * 0.028f),
            )

            // Draw fading step trail ripples beneath moving pawns
            positionedTokens.forEach { item ->
                val anim = animStates[item.token.color to item.token.id]
                val tAlpha = anim?.trailAlpha?.value ?: 0f
                if (tAlpha > 0.02f && anim != null) {
                    val tCenter = Offset(anim.trailCol * cell, anim.trailRow * cell)
                    drawCircle(
                        color = item.token.color.primaryColor.copy(alpha = tAlpha * 0.42f),
                        radius = cell * (0.24f + (1f - tAlpha) * 0.22f),
                        center = tCenter,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = tAlpha * 0.55f),
                        radius = cell * (0.18f + (1f - tAlpha) * 0.25f),
                        center = tCenter,
                        style = Stroke(width = cell * 0.045f),
                    )
                }
            }

            // Draw all pawns sorted top-to-bottom by row, then moving/current/legal on top
            val sortedForDraw = positionedTokens.sortedWith(
                compareBy<PositionedToken> {
                    (animStates[it.token.color to it.token.id]?.hopLift?.value ?: 0f) > 0.02f
                }.thenBy {
                    animStates[it.token.color to it.token.id]?.row?.value ?: it.gridRow
                }.thenBy { it.isCurrentPlayer }.thenBy { it.isLegal }
            )
            sortedForDraw.forEach { item ->
                val anim = animStates[item.token.color to item.token.id]
                val drawRow = anim?.row?.value ?: item.gridRow
                val drawCol = anim?.col?.value ?: item.gridCol
                val drawScale = anim?.scale?.value ?: item.scale
                val hopLift = anim?.hopLift?.value ?: 0f
                val spin = anim?.spinDegrees?.value ?: 0f
                val center = Offset(drawCol * cell, drawRow * cell)

                if (spin > 0.5f) {
                    withTransform({
                        rotate(degrees = spin, pivot = center)
                    }) {
                        drawMapPinPawn(
                            center = center,
                            cell = cell,
                            token = item.token,
                            scale = drawScale,
                            isLegal = item.isLegal,
                            pulse = pulseProgress,
                            hopLift = hopLift,
                        )
                    }
                } else {
                    drawMapPinPawn(
                        center = center,
                        cell = cell,
                        token = item.token,
                        scale = drawScale,
                        isLegal = item.isLegal,
                        pulse = pulseProgress,
                        hopLift = hopLift,
                    )
                }
            }

            // Draw kill/capture shockwave & radial sparks OR home-goal star burst on top!
            activeEffect?.let { effect ->
                val p = effectProgress.value
                val effectCenter = Offset(effect.gridCol * cell, effect.gridRow * cell)
                when (effect) {
                    is BoardEffectEvent.CaptureBurst -> {
                        drawCaptureShockwave(
                            center = effectCenter,
                            cell = cell,
                            progress = p,
                            attackerColor = effect.attackerColor,
                            victimColor = effect.victimColors.firstOrNull() ?: effect.attackerColor,
                        )
                    }
                    is BoardEffectEvent.HomeScoreBurst -> {
                        drawHomeScoreBurst(
                            center = effectCenter,
                            cell = cell,
                            progress = p,
                            color = effect.color,
                        )
                    }
                }
            }
        }

        // Accessible 48.dp minimum touch targets over legal pawns (human turns only)
        if (gameState.turnPhase == TurnPhase.SELECTING_TOKEN && !gameState.currentPlayer.isComputer) {
            val touchSizeDp = 48.dp
            val touchSizePx = with(LocalDensity.current) { touchSizeDp.toPx() }
            positionedTokens.filter { it.isLegal }.forEach { item ->
                val centerX = item.gridCol * cellPx
                val centerY = item.gridRow * cellPx
                val tokenLabel = stringResource(
                    R.string.token_content_desc,
                    item.token.color.displayName,
                    item.token.id + 1,
                )
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (centerX - touchSizePx / 2f).roundToInt(),
                                y = (centerY - touchSizePx / 2f).roundToInt(),
                            )
                        }
                        .size(touchSizeDp)
                        .clip(CircleShape)
                        .testTag("token_${item.token.color.name.lowercase()}_${item.token.id}")
                        .semantics {
                            contentDescription = tokenLabel
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp),
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTokenTap(item.token.id)
                            },
                        )
                )
            }
        }
    }
}

private fun DrawScope.drawCaptureShockwave(
    center: Offset,
    cell: Float,
    progress: Float,
    attackerColor: PlayerColor,
    victimColor: PlayerColor,
) {
    val fade = (1f - progress).coerceIn(0f, 1f)
    // Outer golden shockwave ring
    drawCircle(
        color = ArenaGoldBright.copy(alpha = fade * 0.9f),
        radius = cell * (0.35f + progress * 1.45f),
        center = center,
        style = Stroke(width = cell * (0.14f * fade + 0.02f)),
    )
    // Inner attacker-colored pulse ring
    drawCircle(
        color = attackerColor.primaryColor.copy(alpha = fade * 0.75f),
        radius = cell * (0.25f + progress * 0.95f),
        center = center,
        style = Stroke(width = cell * 0.08f * fade),
    )
    // 12 radial impact sparks flying outward
    val sparkCount = 12
    for (i in 0 until sparkCount) {
        val angle = (2.0 * PI * i) / sparkCount
        val dist = cell * (0.25f + progress * 1.35f)
        val sx = center.x + (dist * cos(angle)).toFloat()
        val sy = center.y + (dist * sin(angle)).toFloat()
        val sparkColor = if (i % 2 == 0) victimColor.primaryColor else ArenaGoldBright
        drawCircle(
            color = sparkColor.copy(alpha = fade),
            radius = cell * (0.11f * fade + 0.03f),
            center = Offset(sx, sy),
        )
    }
}

private fun DrawScope.drawHomeScoreBurst(
    center: Offset,
    cell: Float,
    progress: Float,
    color: PlayerColor,
) {
    val fade = (1f - progress).coerceIn(0f, 1f)
    drawCircle(
        color = ArenaGoldBright.copy(alpha = fade * 0.85f),
        radius = cell * (0.3f + progress * 1.15f),
        center = center,
        style = Stroke(width = cell * 0.10f * fade),
    )
    for (i in 0 until 8) {
        val angle = -PI / 2.0 + (2.0 * PI * i) / 8.0 + progress * 0.4
        val dist = cell * (0.2f + progress * 1.05f)
        val sx = center.x + (dist * cos(angle)).toFloat()
        val sy = center.y + (dist * sin(angle)).toFloat()
        drawStarEmblem(
            center = Offset(sx, sy),
            radius = cell * (0.22f * fade + 0.05f),
            color = if (i % 2 == 0) ArenaGoldBright.copy(alpha = fade) else color.primaryColor.copy(alpha = fade),
        )
    }
}

private fun computePositionedTokens(
    gameState: GameState,
    legalIds: Set<Int>,
    currentColor: PlayerColor,
): List<PositionedToken> {
    val allTokens = gameState.players.flatMap { it.tokens }
    val grouped = allTokens.groupBy { token ->
        val (r, c) = LudoBoardGeometry.tokenCenter(token)
        (r * 100f).roundToInt() to (c * 100f).roundToInt()
    }

    val result = ArrayList<PositionedToken>(allTokens.size)
    grouped.values.forEach { cluster ->
        if (cluster.size == 1) {
            val t = cluster.first()
            val (r, c) = LudoBoardGeometry.tokenCenter(t)
            result.add(
                PositionedToken(
                    token = t,
                    gridRow = r,
                    gridCol = c,
                    scale = 1f,
                    isLegal = t.color == currentColor && t.id in legalIds,
                    isCurrentPlayer = t.color == currentColor,
                )
            )
        } else {
            val offsets = clusterOffsets(cluster.size)
            val subScale = if (cluster.size == 2) 0.72f else 0.62f
            cluster.forEachIndexed { idx, t ->
                val (baseR, baseC) = LudoBoardGeometry.tokenCenter(t)
                val (dr, dc) = offsets[idx % offsets.size]
                result.add(
                    PositionedToken(
                        token = t,
                        gridRow = baseR + dr,
                        gridCol = baseC + dc,
                        scale = subScale,
                        isLegal = t.color == currentColor && t.id in legalIds,
                        isCurrentPlayer = t.color == currentColor,
                    )
                )
            }
        }
    }
    return result
}

private fun clusterOffsets(count: Int): List<Pair<Float, Float>> = when (count) {
    2 -> listOf(-0.14f to -0.14f, 0.14f to 0.14f)
    3 -> listOf(-0.16f to 0f, 0.14f to -0.15f, 0.14f to 0.15f)
    else -> listOf(
        -0.16f to -0.16f,
        -0.16f to 0.16f,
        0.16f to -0.16f,
        0.16f to 0.16f,
    )
}

private fun DrawScope.drawYard(
    startCol: Float,
    startRow: Float,
    cell: Float,
    color: PlayerColor,
) {
    val yardSize = cell * 6f
    val topLeft = Offset(startCol * cell, startRow * cell)
    val yardColor = color.primaryColor
    val lineColor = Color(0xFF424854)

    drawRect(
        color = yardColor,
        topLeft = topLeft,
        size = Size(yardSize, yardSize),
    )
    drawRect(
        color = lineColor,
        topLeft = topLeft,
        size = Size(yardSize, yardSize),
        style = Stroke(width = cell * 0.018f, join = StrokeJoin.Miter),
    )

    val innerPad = cell * 1.0f
    val innerSize = yardSize - innerPad * 2f
    val innerTopLeft = Offset(topLeft.x + innerPad, topLeft.y + innerPad)
    drawRect(
        color = BoardTileLight,
        topLeft = innerTopLeft,
        size = Size(innerSize, innerSize),
    )

    LudoBoardGeometry.YARD_DOCK_CENTERS.getValue(color).forEach { (r, c) ->
        val center = Offset(c * cell, r * cell)
        drawCircle(
            color = yardColor,
            radius = cell * 0.48f,
            center = center,
        )
        drawCircle(
            color = lineColor,
            radius = cell * 0.48f,
            center = center,
            style = Stroke(width = cell * 0.018f),
        )
    }
}

private fun DrawScope.drawCenterHomeTriangles(cell: Float) {
    val left = 6f * cell
    val top = 6f * cell
    val right = 9f * cell
    val bottom = 9f * cell
    val cx = 7.5f * cell
    val cy = 7.5f * cell

    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(cx, cy)
            lineTo(left, bottom)
            close()
        },
        color = PlayerColor.RED.primaryColor,
    )
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(cx, cy)
            close()
        },
        color = PlayerColor.GREEN.primaryColor,
    )
    drawPath(
        path = Path().apply {
            moveTo(right, top)
            lineTo(right, bottom)
            lineTo(cx, cy)
            close()
        },
        color = PlayerColor.YELLOW.primaryColor,
    )
    drawPath(
        path = Path().apply {
            moveTo(left, bottom)
            lineTo(cx, cy)
            lineTo(right, bottom)
            close()
        },
        color = PlayerColor.BLUE.primaryColor,
    )

    val lineStroke = cell * 0.022f
    val lineColor = Color(0xFF424854)
    drawLine(lineColor, Offset(left, top), Offset(right, bottom), strokeWidth = lineStroke, cap = StrokeCap.Round)
    drawLine(lineColor, Offset(right, top), Offset(left, bottom), strokeWidth = lineStroke, cap = StrokeCap.Round)
    drawRect(
        color = lineColor,
        topLeft = Offset(left, top),
        size = Size(cell * 3f, cell * 3f),
        style = Stroke(width = lineStroke, join = StrokeJoin.Miter),
    )
}

private fun DrawScope.drawEntryArrow(
    center: Offset,
    cell: Float,
    color: PlayerColor,
) {
    val angleRad = when (color) {
        PlayerColor.RED -> 0.0
        PlayerColor.GREEN -> PI / 2.0
        PlayerColor.YELLOW -> PI
        PlayerColor.BLUE -> -PI / 2.0
    }
    val strokeW = cell * 0.048f
    val cosA = cos(angleRad).toFloat()
    val sinA = sin(angleRad).toFloat()
    val tail = Offset(center.x - cell * 0.22f * cosA, center.y - cell * 0.22f * sinA)
    val tip = Offset(center.x + cell * 0.22f * cosA, center.y + cell * 0.22f * sinA)

    val wingLen = cell * 0.14f
    val wingLeft = Offset(
        x = tip.x + (wingLen * cos(angleRad + 2.35)).toFloat(),
        y = tip.y + (wingLen * sin(angleRad + 2.35)).toFloat(),
    )
    val wingRight = Offset(
        x = tip.x + (wingLen * cos(angleRad - 2.35)).toFloat(),
        y = tip.y + (wingLen * sin(angleRad - 2.35)).toFloat(),
    )

    drawLine(color.primaryColor, tail, tip, strokeWidth = strokeW, cap = StrokeCap.Round)
    drawLine(color.primaryColor, tip, wingLeft, strokeWidth = strokeW, cap = StrokeCap.Round)
    drawLine(color.primaryColor, tip, wingRight, strokeWidth = strokeW, cap = StrokeCap.Round)
}

private fun DrawScope.drawStarEmblem(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path()
    val innerRadius = radius * 0.42f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        color = Color.White,
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = radius * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawMapPinPawn(
    center: Offset,
    cell: Float,
    token: Token,
    scale: Float,
    isLegal: Boolean,
    pulse: Float,
    hopLift: Float = 0f,
) {
    val liftScale = 1f + hopLift * 0.25f
    val effectiveScale = scale * liftScale * (if (isLegal) 1.08f + pulse * 0.08f else 1f)
    val basePadCenter = center
    val baseRadius = cell * 0.48f * scale
    val ringDepth = baseRadius * 0.09f

    // Pulsing selection halo circle around base when movable (keeps center transparent)
    if (isLegal) {
        drawCircle(
            color = ArenaGoldBright.copy(alpha = 0.58f - pulse * 0.18f),
            radius = baseRadius * (1.16f + pulse * 0.14f),
            center = basePadCenter,
            style = Stroke(width = cell * 0.10f),
        )
        drawCircle(
            color = Color.White,
            radius = baseRadius * 1.10f,
            center = basePadCenter,
            style = Stroke(width = cell * 0.032f),
        )
    }

    // 3D transparent double-rimmed circular ring base aligned 1:1 with the colored dock circle
    val ringStroke = cell * 0.020f
    val bottomCircleCenter = Offset(basePadCenter.x, basePadCenter.y + ringDepth)

    // Soft drop shadow beneath the circular ring
    drawCircle(
        color = Color.Black.copy(alpha = 0.22f - hopLift * 0.08f),
        radius = baseRadius,
        center = Offset(basePadCenter.x, basePadCenter.y + ringDepth + cell * 0.014f),
        style = Stroke(width = cell * 0.065f),
    )
    // Lower front 3D rim arc + side walls
    drawArc(
        color = Color(0xFF1A1D24),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(bottomCircleCenter.x - baseRadius, bottomCircleCenter.y - baseRadius),
        size = Size(baseRadius * 2f, baseRadius * 2f),
        style = Stroke(width = ringStroke, cap = StrokeCap.Round),
    )
    drawLine(
        color = Color(0xFF1A1D24),
        start = Offset(basePadCenter.x - baseRadius, basePadCenter.y),
        end = Offset(basePadCenter.x - baseRadius, basePadCenter.y + ringDepth),
        strokeWidth = ringStroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color(0xFF1A1D24),
        start = Offset(basePadCenter.x + baseRadius, basePadCenter.y),
        end = Offset(basePadCenter.x + baseRadius, basePadCenter.y + ringDepth),
        strokeWidth = ringStroke,
        cap = StrokeCap.Round,
    )
    // Main top rim circle aligned 1:1 with the yard dock circle and cell center
    drawCircle(
        color = Color(0xFF1A1D24),
        radius = baseRadius,
        center = basePadCenter,
        style = Stroke(width = ringStroke),
    )

    // 3D Pearl-White Map-Point Pin resting at the exact center of the circular base
    val legalBobOffsetY = if (isLegal) pulse * cell * 0.10f else 0f
    val liftedOffsetY = hopLift * cell * 0.34f + legalBobOffsetY
    val headR = cell * 0.49f * effectiveScale
    val tipY = basePadCenter.y - liftedOffsetY
    val headCenter = Offset(center.x, tipY - headR * 1.72f)

    // Smooth tangent teardrop pin silhouette matching the uploaded image
    val tangX = headR * 0.875f   // cos(29°)
    val tangY = headR * 0.485f   // sin(29°)
    val pinPath = Path().apply {
        moveTo(headCenter.x - headR * 0.04f, tipY - headR * 0.03f)
        cubicTo(
            headCenter.x - headR * 0.32f, tipY - headR * 0.48f,
            headCenter.x - headR * 0.72f, headCenter.y + headR * 0.80f,
            headCenter.x - tangX, headCenter.y + tangY,
        )
        arcTo(
            rect = Rect(
                left = headCenter.x - headR,
                top = headCenter.y - headR,
                right = headCenter.x + headR,
                bottom = headCenter.y + headR,
            ),
            startAngleDegrees = 151f,
            sweepAngleDegrees = 238f,
            forceMoveTo = false,
        )
        cubicTo(
            headCenter.x + headR * 0.72f, headCenter.y + headR * 0.80f,
            headCenter.x + headR * 0.32f, tipY - headR * 0.48f,
            headCenter.x + headR * 0.04f, tipY - headR * 0.03f,
        )
        quadraticTo(
            headCenter.x, tipY + headR * 0.03f,
            headCenter.x - headR * 0.04f, tipY - headR * 0.03f,
        )
        close()
    }

    // Soft layered drop shadow beneath the 3D white pin
    withTransform({
        translate(left = cell * 0.015f, top = cell * 0.035f)
    }) {
        drawPath(
            path = pinPath,
            color = Color.Black.copy(alpha = 0.22f),
        )
    }

    // Glossy 3D sculpted white/silver pin body
    drawPath(
        path = pinPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFEDF0F6),
                Color(0xFFD2D7E1),
            ),
            startY = headCenter.y - headR,
            endY = tipY,
        ),
    )
    drawPath(
        path = pinPath,
        color = Color(0xFF7B8290),
        style = Stroke(width = cell * 0.016f * effectiveScale, join = StrokeJoin.Round),
    )

    // Subtle recessed bezel groove around the colored dome
    val jewelR = headR * 0.67f
    drawCircle(
        color = Color(0xFFAEB5C2),
        radius = jewelR * 1.07f,
        center = headCenter,
        style = Stroke(width = cell * 0.014f * effectiveScale),
    )

    // Deep recessed outer edge + glossy 3D colored dome
    val darkEdgeColor = lerp(token.color.borderColor, Color.Black, 0.48f)
    val brightCoreColor = lerp(token.color.primaryColor, Color.White, 0.16f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to brightCoreColor,
                0.55f to token.color.primaryColor,
                0.86f to token.color.borderColor,
                1.0f to darkEdgeColor,
            ),
            center = Offset(headCenter.x, headCenter.y + jewelR * 0.08f),
            radius = jewelR,
        ),
        radius = jewelR,
        center = headCenter,
    )
    drawCircle(
        color = darkEdgeColor,
        radius = jewelR,
        center = headCenter,
        style = Stroke(width = cell * 0.014f * effectiveScale),
    )

    // Curved glassy specular reflection across upper half of the dome
    val shineW = jewelR * 1.24f
    val shineH = jewelR * 0.64f
    val shineTop = headCenter.y - jewelR * 0.84f
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.56f),
                Color.White.copy(alpha = 0.04f),
            ),
            startY = shineTop,
            endY = shineTop + shineH,
        ),
        topLeft = Offset(headCenter.x - shineW / 2f, shineTop),
        size = Size(shineW, shineH),
    )

    // Protective mask overlay when token is shielded in MASK mode
    if (token.hasMask) {
        val maskTop = headCenter.y + jewelR * 0.04f
        val maskBottom = headCenter.y + jewelR * 0.88f
        val maskHalfW = jewelR * 0.78f
        val strapStroke = cell * 0.018f * effectiveScale
        drawLine(
            color = Color.White,
            start = Offset(headCenter.x - jewelR * 0.96f, maskTop + (maskBottom - maskTop) * 0.2f),
            end = Offset(headCenter.x - maskHalfW, maskTop + (maskBottom - maskTop) * 0.3f),
            strokeWidth = strapStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White,
            start = Offset(headCenter.x + jewelR * 0.96f, maskTop + (maskBottom - maskTop) * 0.2f),
            end = Offset(headCenter.x + maskHalfW, maskTop + (maskBottom - maskTop) * 0.3f),
            strokeWidth = strapStroke,
            cap = StrokeCap.Round,
        )
        val maskPath = Path().apply {
            moveTo(headCenter.x - maskHalfW, maskTop + jewelR * 0.06f)
            quadraticTo(headCenter.x, maskTop - jewelR * 0.10f, headCenter.x + maskHalfW, maskTop + jewelR * 0.06f)
            lineTo(headCenter.x + maskHalfW * 0.76f, maskBottom - jewelR * 0.08f)
            quadraticTo(headCenter.x, maskBottom + jewelR * 0.10f, headCenter.x - maskHalfW * 0.76f, maskBottom - jewelR * 0.08f)
            close()
        }
        drawPath(
            path = maskPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7BE7F5), Color(0xFF1EBBD7)),
                startY = maskTop,
                endY = maskBottom,
            ),
        )
        drawPath(
            path = maskPath,
            color = Color.White,
            style = Stroke(width = cell * 0.016f * effectiveScale, join = StrokeJoin.Round),
        )
    }
}
