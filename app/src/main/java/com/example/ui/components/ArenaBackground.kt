package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArenaBlueBase
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaBlueTile
import com.example.ui.theme.ArenaNavyDeep
import kotlin.math.ceil

/**
 * Crisp 3D metallic gold bevel border matching the uploaded UI frames without outer blur glow.
 */
fun Modifier.metallicGoldBevelBorder(
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.5.dp,
    outerHighlight: Color = Color(0xFFFFEA70),
    midGold: Color = Color(0xFFF5B700),
    deepGold: Color = Color(0xFFB57800),
): Modifier = this
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = listOf(outerHighlight, midGold, deepGold, midGold)
        ),
        shape = RoundedCornerShape(cornerRadius),
    )

/**
 * Draws the royal-blue vertical gradient + subtle 45-degree diamond quilt texture inside cards.
 */
fun Modifier.royalBlueDiamondCardBackground(
    topColor: Color = Color(0xFF0B358D),
    midColor: Color = Color(0xFF061E5C),
    bottomColor: Color = Color(0xFF031036),
): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )
    val cell = 26.dp.toPx()
    val cols = ceil(size.width / cell).toInt() + 2
    val rows = ceil(size.height / (cell * 0.5f)).toInt() + 2
    for (r in -1 until rows) {
        for (c in -1 until cols) {
            val cx = c * cell + (if (r and 1 != 0) cell * 0.5f else 0f)
            val cy = r * cell * 0.5f
            if ((r + c) and 1 == 0) {
                val p = Path().apply {
                    moveTo(cx, cy - cell * 0.5f)
                    lineTo(cx + cell * 0.5f, cy)
                    lineTo(cx, cy + cell * 0.5f)
                    lineTo(cx - cell * 0.5f, cy)
                    close()
                }
                drawPath(path = p, color = Color(0xFF3E8CFF).copy(alpha = 0.065f))
            }
        }
    }
}

/**
 * Renders the royal-blue geometric square tabletop mosaic seen behind the cards in the reference UI.
 */
@Composable
fun ArenaMosaicBackground(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    ArenaNavyDeep,
                    ArenaBlueBase,
                    ArenaNavyDeep,
                )
            )
        )

        val tileSize = size.minDimension / 7.5f
        val cols = ceil(size.width / tileSize).toInt() + 2
        val rows = ceil(size.height / tileSize).toInt() + 2

        for (r in -1 until rows) {
            for (c in -1 until cols) {
                val x = c * tileSize
                val y = r * tileSize
                val checker = (r + c) and 1 == 0
                drawRect(
                    color = if (checker) {
                        ArenaBlueMid.copy(alpha = 0.42f)
                    } else {
                        ArenaBlueTile.copy(alpha = 0.22f)
                    },
                    topLeft = Offset(x, y),
                    size = Size(tileSize, tileSize),
                )

                // Subtle diagonal facet triangle inside alternating tiles
                if ((r * 3 + c) % 3 == 0) {
                    val facet = Path().apply {
                        moveTo(x, y)
                        lineTo(x + tileSize, y)
                        lineTo(x, y + tileSize)
                        close()
                    }
                    drawPath(
                        path = facet,
                        color = Color.White.copy(alpha = 0.035f),
                    )
                }
            }
        }

        // Gentle radial spotlight centered on the arena
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    ArenaBlueTile.copy(alpha = 0.30f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.48f),
                radius = size.maxDimension * 0.65f,
            )
        )
    }
}
