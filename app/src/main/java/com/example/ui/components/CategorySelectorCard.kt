package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameCategory
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.GlowGoldBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SelectGameCategoryCard(
    selectedCategory: GameCategory,
    oneKillStartPawnsOut: Int,
    onSelectCategory: (GameCategory) -> Unit,
    onSelectOneKillStartPawnsOut: (Int) -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .glowingGoldCssBorder(cornerRadius = 20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A3285),
                            Color(0xFF051C55),
                            Color(0xFF031136),
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.select_game_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = ArenaGoldBright,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )

                IconButton(
                    onClick = onOpenRules,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("select_game_help_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .glowingGoldCssBorder(cornerRadius = 17.dp, borderWidth = 2.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0B2F7D)),
                    ) {
                        Text(
                            text = "?",
                            color = ArenaGoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                        )
                    }
                }
            }

            GameCategory.entries.forEach { category ->
                CategoryRowItem(
                    category = category,
                    isSelected = category == selectedCategory,
                    onClick = { onSelectCategory(category) },
                )
                if (category == GameCategory.ONE_KILL_WIN) {
                    AnimatedVisibility(visible = selectedCategory == GameCategory.ONE_KILL_WIN) {
                        OneKillPawnsOutBar(
                            selectedCount = oneKillStartPawnsOut,
                            onSelectCount = onSelectOneKillStartPawnsOut,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OneKillPawnsOutBar(
    selectedCount: Int,
    onSelectCount: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 64.dp, top = 4.dp, bottom = 4.dp)
            .glowingGoldCssBorder(cornerRadius = 14.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF47080B))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.one_kill_pawns_out_short),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = ArenaGoldBright,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(0, 1, 2).forEach { count ->
                val active = selectedCount == count
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 42.dp, height = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ArenaGold else Color(0xFF1A0708))
                        .border(
                            width = if (active) 2.dp else 1.5.dp,
                            color = if (active) Color.White else GlowGoldBorder.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelectCount(count) }
                        .testTag("select_game_one_kill_out_$count"),
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) Color(0xFF1F1500) else Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryRowItem(
    category: GameCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "category_scale",
    )

    val (topColor, bottomColor) = when (category) {
        GameCategory.CLASSIC -> Color(0xFF1F6DE2) to Color(0xFF0B3587)
        GameCategory.ONE_KILL_WIN -> Color(0xFFC2191E) to Color(0xFF640608)
        GameCategory.QUICK -> Color(0xFF1C9732) to Color(0xFF0A4D16)
        GameCategory.POPULAR -> Color(0xFF7E1EC2) to Color(0xFF3E0764)
        GameCategory.MASK -> Color(0xFF11A2B2) to Color(0xFF065662)
    }

    val (titleRes, subtitleRes) = when (category) {
        GameCategory.CLASSIC -> R.string.category_classic_title to R.string.category_classic_subtitle
        GameCategory.ONE_KILL_WIN -> R.string.category_one_kill_title to R.string.category_one_kill_subtitle
        GameCategory.QUICK -> R.string.category_quick_title to R.string.category_quick_subtitle
        GameCategory.POPULAR -> R.string.category_popular_title to R.string.category_popular_subtitle
        GameCategory.MASK -> R.string.category_mask_title to R.string.category_mask_subtitle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("category_card_${category.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Illustrated category emblem badge matching screenshot style
        CategoryEmblem(
            category = category,
            modifier = Modifier.size(54.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .glowingGoldCssBorder(cornerRadius = 24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(colors = listOf(topColor, bottomColor))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 5.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Circular radio selector ring with gold checkmark when selected
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A245C))
                            .border(2.2.dp, if (isSelected) ArenaGoldBright else GlowGoldBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${category.title} selected",
                                tint = ArenaGoldBright,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF36E63B))
                )
                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CategoryEmblem(
    category: GameCategory,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (category) {
            GameCategory.CLASSIC -> drawClassicEmblem(cx, cy, w, h)
            GameCategory.ONE_KILL_WIN -> drawOneKillEmblem(cx, cy, w, h)
            GameCategory.QUICK -> drawQuickEmblem(cx, cy, w, h)
            GameCategory.POPULAR -> drawPopularEmblem(cx, cy, w, h)
            GameCategory.MASK -> drawMaskEmblem(cx, cy, w, h)
        }
    }
}

private fun DrawScope.drawLaurelWreath(cx: Float, cy: Float, r: Float) {
    val gold = Color(0xFFFFCA28)
    val darkGold = Color(0xFFB57C00)
    for (side in listOf(-1f, 1f)) {
        for (i in 0..4) {
            val angle = (125.0 + i * 24.0) * PI / 180.0
            val lx = cx + side * r * 0.92f * sin(angle).toFloat()
            val ly = cy + r * 0.82f * (-cos(angle).toFloat())
            drawCircle(
                color = darkGold,
                radius = r * 0.14f,
                center = Offset(lx, ly),
            )
            drawCircle(
                color = gold,
                radius = r * 0.11f,
                center = Offset(lx - side * 1f, ly - 1f),
            )
        }
    }
}

private fun DrawScope.drawClassicEmblem(cx: Float, cy: Float, w: Float, h: Float) {
    val gold = Color(0xFFFFD54F)
    val goldDark = Color(0xFFB87E00)
    // Pedestal base
    drawRect(
        color = goldDark,
        topLeft = Offset(cx - w * 0.20f, h * 0.80f),
        size = Size(w * 0.40f, h * 0.12f),
    )
    drawRect(
        color = gold,
        topLeft = Offset(cx - w * 0.15f, h * 0.72f),
        size = Size(w * 0.30f, h * 0.08f),
    )
    drawLaurelWreath(cx, cy * 0.94f, w * 0.44f)
    // Golden map pin silhouette
    val pinR = w * 0.25f
    val pinCenter = Offset(cx, cy * 0.84f)
    val pinPath = Path().apply {
        moveTo(cx, h * 0.72f)
        lineTo(cx - pinR * 0.86f, pinCenter.y + pinR * 0.36f)
        lineTo(cx + pinR * 0.86f, pinCenter.y + pinR * 0.36f)
        close()
    }
    drawPath(pinPath, color = gold)
    drawCircle(color = goldDark, radius = pinR, center = pinCenter)
    drawCircle(color = gold, radius = pinR * 0.90f, center = pinCenter)
    drawCircle(color = Color.White, radius = pinR * 0.56f, center = pinCenter)
}

private fun DrawScope.drawOneKillEmblem(cx: Float, cy: Float, w: Float, h: Float) {
    val gold = Color(0xFFFFCA28)
    // 3-point crown on top
    val crown = Path().apply {
        moveTo(cx - w * 0.22f, h * 0.22f)
        lineTo(cx - w * 0.26f, h * 0.07f)
        lineTo(cx - w * 0.09f, h * 0.15f)
        lineTo(cx, h * 0.04f)
        lineTo(cx + w * 0.09f, h * 0.15f)
        lineTo(cx + w * 0.26f, h * 0.07f)
        lineTo(cx + w * 0.22f, h * 0.22f)
        close()
    }
    drawPath(crown, color = gold)
    // Red & gold shield
    val shield = Path().apply {
        moveTo(cx - w * 0.30f, h * 0.24f)
        lineTo(cx + w * 0.30f, h * 0.24f)
        lineTo(cx + w * 0.26f, h * 0.64f)
        lineTo(cx, h * 0.90f)
        lineTo(cx - w * 0.26f, h * 0.64f)
        close()
    }
    drawPath(
        path = shield,
        brush = Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFF8E0000))),
    )
    drawPath(
        path = shield,
        color = gold,
        style = Stroke(width = w * 0.06f, join = StrokeJoin.Round),
    )
    // Vertical silver sword
    drawLine(
        color = Color(0xFFECEFF1),
        start = Offset(cx, h * 0.16f),
        end = Offset(cx, h * 0.78f),
        strokeWidth = w * 0.09f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = gold,
        start = Offset(cx - w * 0.18f, h * 0.32f),
        end = Offset(cx + w * 0.18f, h * 0.32f),
        strokeWidth = w * 0.07f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawQuickEmblem(cx: Float, cy: Float, w: Float, h: Float) {
    val gold = Color(0xFFFFCA28)
    val goldDark = Color(0xFFB57C00)
    // Trophy base
    drawRect(
        color = goldDark,
        topLeft = Offset(cx - w * 0.19f, h * 0.80f),
        size = Size(w * 0.38f, h * 0.12f),
    )
    // Gold shield trophy body
    val shield = Path().apply {
        moveTo(cx - w * 0.30f, h * 0.20f)
        lineTo(cx + w * 0.30f, h * 0.20f)
        lineTo(cx + w * 0.24f, h * 0.62f)
        lineTo(cx, h * 0.80f)
        lineTo(cx - w * 0.24f, h * 0.62f)
        close()
    }
    drawPath(
        path = shield,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFC68400))),
    )
    drawPath(
        path = shield,
        color = goldDark,
        style = Stroke(width = w * 0.05f, join = StrokeJoin.Round),
    )
    // Sword + lightning accent
    drawLine(
        color = Color.White,
        start = Offset(cx, h * 0.12f),
        end = Offset(cx, h * 0.68f),
        strokeWidth = w * 0.08f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color(0xFF1B5E20),
        start = Offset(cx - w * 0.16f, h * 0.30f),
        end = Offset(cx + w * 0.16f, h * 0.30f),
        strokeWidth = w * 0.06f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawPopularEmblem(cx: Float, cy: Float, w: Float, h: Float) {
    val gold = Color(0xFFFFCA28)
    val goldDark = Color(0xFFB57C00)
    drawRect(
        color = goldDark,
        topLeft = Offset(cx - w * 0.20f, h * 0.80f),
        size = Size(w * 0.40f, h * 0.12f),
    )
    drawLaurelWreath(cx, cy * 0.94f, w * 0.44f)
    val pinCenter = Offset(cx, cy * 0.86f)
    drawCircle(color = gold, radius = w * 0.25f, center = pinCenter)
    drawCircle(color = Color(0xFF6A1B9A), radius = w * 0.19f, center = pinCenter)
    drawArc(
        color = gold,
        startAngle = -45f,
        sweepAngle = 270f,
        useCenter = false,
        topLeft = Offset(pinCenter.x - w * 0.11f, pinCenter.y - w * 0.11f),
        size = Size(w * 0.22f, w * 0.22f),
        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawMaskEmblem(cx: Float, cy: Float, w: Float, h: Float) {
    val gold = Color(0xFFFFD54F)
    val goldDark = Color(0xFFB87E00)
    val pinR = w * 0.30f
    val pinCenter = Offset(cx, h * 0.40f)
    val pinPath = Path().apply {
        moveTo(cx, h * 0.90f)
        lineTo(cx - pinR * 0.88f, pinCenter.y + pinR * 0.34f)
        lineTo(cx + pinR * 0.88f, pinCenter.y + pinR * 0.34f)
        close()
    }
    drawPath(pinPath, color = goldDark)
    drawCircle(color = goldDark, radius = pinR, center = pinCenter)
    drawCircle(color = gold, radius = pinR * 0.92f, center = pinCenter)

    // Friendly inner face + protective sky-blue mask
    drawCircle(color = Color(0xFFFFCCBC), radius = pinR * 0.64f, center = pinCenter)
    drawCircle(color = Color(0xFF263238), radius = pinR * 0.09f, center = Offset(cx - pinR * 0.22f, pinCenter.y - pinR * 0.14f))
    drawCircle(color = Color(0xFF263238), radius = pinR * 0.09f, center = Offset(cx + pinR * 0.22f, pinCenter.y - pinR * 0.14f))

    val maskTop = pinCenter.y + pinR * 0.02f
    val maskBottom = pinCenter.y + pinR * 0.62f
    val maskHalfW = pinR * 0.56f
    drawLine(
        color = Color.White,
        start = Offset(cx - pinR * 0.66f, maskTop + (maskBottom - maskTop) * 0.2f),
        end = Offset(cx - maskHalfW, maskTop + (maskBottom - maskTop) * 0.3f),
        strokeWidth = w * 0.03f,
    )
    drawLine(
        color = Color.White,
        start = Offset(cx + pinR * 0.66f, maskTop + (maskBottom - maskTop) * 0.2f),
        end = Offset(cx + maskHalfW, maskTop + (maskBottom - maskTop) * 0.3f),
        strokeWidth = w * 0.03f,
    )
    val maskPath = Path().apply {
        moveTo(cx - maskHalfW, maskTop)
        lineTo(cx + maskHalfW, maskTop)
        lineTo(cx + maskHalfW * 0.78f, maskBottom)
        lineTo(cx - maskHalfW * 0.78f, maskBottom)
        close()
    }
    drawPath(maskPath, color = Color(0xFF29B6F6))
    drawPath(
        path = maskPath,
        color = Color.White,
        style = Stroke(width = w * 0.028f, join = StrokeJoin.Round),
    )
}
