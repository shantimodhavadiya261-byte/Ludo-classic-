package com.example.ui.components

import android.graphics.BlurMaskFilter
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
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArenaBlueBase
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaBlueTile
import com.example.ui.theme.ArenaNavyDeep
import com.example.ui.theme.GlowGoldBorder
import com.example.ui.theme.GlowGoldShadow
import kotlin.math.ceil

/**
 * Matches CSS:
 * border: 3px solid #EDBA25;
 * box-shadow: 0 0 12px #FFC107, 0 0 22px rgba(255,193,7,0.65);
 */
fun Modifier.glowingGoldCssBorder(
    cornerRadius: Dp = 12.dp,
    borderWidth: Dp = 3.dp,
    borderColor: Color = GlowGoldBorder,
    shadowColor: Color = GlowGoldShadow,
): Modifier = this
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        drawIntoCanvas { canvas ->
            val outerPaint = Paint().asFrameworkPaint().apply {
                isAntiAlias = true
                color = shadowColor.copy(alpha = 0.65f).toArgb()
                maskFilter = BlurMaskFilter(22.dp.toPx(), BlurMaskFilter.Blur.OUTER)
            }
            canvas.nativeCanvas.drawRoundRect(
                0f,
                0f,
                size.width,
                size.height,
                radiusPx,
                radiusPx,
                outerPaint,
            )

            val innerPaint = Paint().asFrameworkPaint().apply {
                isAntiAlias = true
                color = shadowColor.toArgb()
                maskFilter = BlurMaskFilter(12.dp.toPx(), BlurMaskFilter.Blur.OUTER)
            }
            canvas.nativeCanvas.drawRoundRect(
                0f,
                0f,
                size.width,
                size.height,
                radiusPx,
                radiusPx,
                innerPaint,
            )
        }
    }
    .border(
        width = borderWidth,
        color = borderColor,
        shape = RoundedCornerShape(cornerRadius),
    )

/**
 * Renders the royal-blue geometric tabletop mosaic seen behind the board in the reference UI.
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
                    ArenaBlueTile.copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.48f),
                radius = size.maxDimension * 0.65f,
            )
        )
    }
}
