package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.ArenaBlueBase
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaBlueTile
import com.example.ui.theme.ArenaNavyDeep
import kotlin.math.ceil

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
