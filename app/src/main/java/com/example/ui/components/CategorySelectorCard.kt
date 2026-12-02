package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.game.GameCategory
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright

@Composable
fun SelectGameCategoryCard(
    selectedCategory: GameCategory,
    oneKillStartPawnsOut: Int,
    onSelectCategory: (GameCategory) -> Unit,
    onSelectOneKillStartPawnsOut: (Int) -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Decorative flanking 3D dice + Royal Crown artwork from uploaded image
        Image(
            painter = painterResource(id = R.drawable.select_top_crown_dice),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(width = 216.dp, height = 60.dp)
                .offset(y = (-6).dp)
                .zIndex(0f),
        )

        // Main Royal-Blue Card with crisp metallic gold bevel frame
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp)
                .metallicGoldBevelBorder(cornerRadius = 24.dp, borderWidth = 3.5.dp)
                .zIndex(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0E3994),
                                Color(0xFF061B52),
                                Color(0xFF031036),
                            )
                        )
                    )
                    .padding(start = 13.dp, end = 13.dp, top = 36.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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

        // Overlapping exact uploaded "SELECT GAME ?" header banner with clickable "?" button
        val rulesContentDesc = stringResource(R.string.how_to_play_button)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, start = 10.dp, end = 10.dp)
                .zIndex(2f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.select_header_banner),
                contentDescription = stringResource(R.string.select_game_title),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(817f / 117f),
            )

            IconButton(
                onClick = onOpenRules,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = rulesContentDesc }
                    .testTag("select_game_help_button"),
            ) {}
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
            .padding(start = 58.dp, top = 2.dp, bottom = 2.dp)
            .metallicGoldBevelBorder(cornerRadius = 14.dp, borderWidth = 2.dp)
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
                        .background(if (active) ArenaGoldBright else Color(0xFF1A0708))
                        .border(
                            width = if (active) 2.dp else 1.5.dp,
                            color = if (active) Color.White else ArenaGold,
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
        targetValue = if (isSelected) 1.015f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "category_scale",
    )

    val (topColor, bottomColor) = when (category) {
        GameCategory.CLASSIC -> Color(0xFF1C7BFF) to Color(0xFF0A43AD)
        GameCategory.ONE_KILL_WIN -> Color(0xFFEA1B1D) to Color(0xFF940507)
        GameCategory.QUICK -> Color(0xFF1DB12E) to Color(0xFF095D14)
        GameCategory.POPULAR -> Color(0xFF971EE0) to Color(0xFF530887)
        GameCategory.MASK -> Color(0xFF1DC4D6) to Color(0xFF086D7A)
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
        CategoryEmblem(
            category = category,
            modifier = Modifier.size(48.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .metallicGoldBevelBorder(cornerRadius = 23.dp, borderWidth = 2.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(colors = listOf(topColor, bottomColor))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Glossy top capsule highlight matching uploaded image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(17.dp)
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.26f),
                                    Color.Transparent,
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isSelected) {
                        Image(
                            painter = painterResource(id = R.drawable.select_radio_checked),
                            contentDescription = "${category.title} selected",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(35.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF071A4A))
                                .border(
                                    width = 1.8.dp,
                                    color = ArenaGold,
                                    shape = CircleShape,
                                ),
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            shadow = Shadow(
                                color = Color(0x88000000),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 3f,
                            ),
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.7.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF8CFF93), Color(0xFF28D638))
                            )
                        )
                )
                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.94f),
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
    val iconRes = when (category) {
        GameCategory.CLASSIC -> R.drawable.cat_icon_classic
        GameCategory.ONE_KILL_WIN -> R.drawable.cat_icon_one_kill
        GameCategory.QUICK -> R.drawable.cat_icon_quick
        GameCategory.POPULAR -> R.drawable.cat_icon_popular
        GameCategory.MASK -> R.drawable.cat_icon_mask
    }
    Image(
        painter = painterResource(id = iconRes),
        contentDescription = category.title,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
