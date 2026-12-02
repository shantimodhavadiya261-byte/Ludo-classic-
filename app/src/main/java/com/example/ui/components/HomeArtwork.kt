package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun HomeArenaBackdrop(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF061B52),
                        Color(0xFF0E44AE),
                        Color(0xFF1563D8),
                        Color(0xFF072364),
                    )
                )
            )

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x6649B8FF),
                        Color(0x221D6AE5),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.24f),
                    radius = w * 0.90f,
                )
            )

            val rayOrigin = Offset(w * 0.5f, h * 0.25f)
            for (i in 0 until 12) {
                val a1 = Math.toRadians(i * 30.0)
                val a2 = Math.toRadians(i * 30.0 + 11.0)
                val len = h * 0.72f
                val p = Path().apply {
                    moveTo(rayOrigin.x, rayOrigin.y)
                    lineTo(
                        rayOrigin.x + (len * kotlin.math.cos(a1)).toFloat(),
                        rayOrigin.y + (len * kotlin.math.sin(a1)).toFloat(),
                    )
                    lineTo(
                        rayOrigin.x + (len * kotlin.math.cos(a2)).toFloat(),
                        rayOrigin.y + (len * kotlin.math.sin(a2)).toFloat(),
                    )
                    close()
                }
                drawPath(p, color = Color.White.copy(alpha = 0.04f))
            }
        }

        // Exact castle silhouettes from uploaded artwork
        Image(
            painter = painterResource(id = R.drawable.home_castle_left),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            alpha = 0.85f,
            modifier = Modifier
                .width(72.dp)
                .aspectRatio(150f / 270f)
                .align(Alignment.CenterStart),
        )
        Image(
            painter = painterResource(id = R.drawable.home_castle_right),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            alpha = 0.85f,
            modifier = Modifier
                .width(72.dp)
                .aspectRatio(150f / 270f)
                .align(Alignment.CenterEnd),
        )
    }
}

@Composable
fun HomeHeroLudoXBanner(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.home_hero_ludox),
        contentDescription = "LudoX",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(710f / 454f),
    )
}

@Composable
fun PerspectiveLudoBoardShowcase(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.home_bottom_board),
        contentDescription = null,
        contentScale = ContentScale.FillWidth,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1024f / 290f),
    )
}
