package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.GameCategory
import com.example.game.Player
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaNavyDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            RuleRow(
                icon = Icons.Rounded.Casino,
                title = stringResource(R.string.rule_1_title),
                description = stringResource(R.string.rule_1_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Bolt,
                title = stringResource(R.string.rule_2_title),
                description = stringResource(R.string.rule_2_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Shield,
                title = stringResource(R.string.rule_3_title),
                description = stringResource(R.string.rule_3_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Flag,
                title = stringResource(R.string.rule_4_title),
                description = stringResource(R.string.rule_4_desc),
            )
            RuleRow(
                icon = Icons.Rounded.EmojiEvents,
                title = stringResource(R.string.rule_5_title),
                description = stringResource(R.string.rule_5_desc),
            )

            Text(
                text = stringResource(R.string.rules_categories_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp),
            )
            RuleRow(
                icon = Icons.Rounded.EmojiEvents,
                title = stringResource(R.string.category_classic_title),
                description = stringResource(R.string.rule_cat_classic_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Bolt,
                title = stringResource(R.string.category_one_kill_title),
                description = stringResource(R.string.rule_cat_one_kill_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Flag,
                title = stringResource(R.string.category_quick_title),
                description = stringResource(R.string.rule_cat_quick_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Casino,
                title = stringResource(R.string.category_popular_title),
                description = stringResource(R.string.rule_cat_popular_desc),
            )
            RuleRow(
                icon = Icons.Rounded.Shield,
                title = stringResource(R.string.category_mask_title),
                description = stringResource(R.string.rule_cat_mask_desc),
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaGold,
                    contentColor = Color(0xFF1F1500),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rules_close_button"),
            ) {
                Text(
                    text = stringResource(R.string.rules_close),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    title: String,
    description: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun WinnerDialog(
    winner: Player,
    players: List<Player>,
    category: GameCategory = GameCategory.CLASSIC,
    isTeamUp: Boolean = false,
    onPlayAgain: () -> Unit,
    onChangePlayers: () -> Unit,
) {
    val sortedStandings = remember(players) {
        players.sortedByDescending { player ->
            player.tokens.sumOf { t -> if (t.progress < 0) 0 else t.progress + 1 }
        }
    }

    val cardScale = remember { Animatable(0.55f) }
    val cardAlpha = remember { Animatable(0f) }
    LaunchedEffect(winner.color) {
        cardAlpha.animateTo(1f, tween(durationMillis = 220))
    }
    LaunchedEffect(winner.color) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "victory_glow")
    val sunburstAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sunburst_angle",
    )
    val trophyBounce by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "trophy_bounce",
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Full-screen animated confetti fountain
            VictoryConfettiOverlay(winnerColor = winner.color)

            // Spring-animated Victory Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ArenaNavyDeep.copy(alpha = 0.96f),
                border = BorderStroke(2.5.dp, ArenaGoldBright),
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        alpha = cardAlpha.value
                    }
                    .shadow(16.dp, RoundedCornerShape(28.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    winner.color.primaryColor.copy(alpha = 0.28f),
                                    ArenaCardSurface,
                                    ArenaNavyDeep,
                                )
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Rotating sunburst rays + bouncing Trophy badge
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(92.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val rayCount = 12
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.minDimension * 0.48f
                            for (i in 0 until rayCount) {
                                val angleRad = (sunburstAngle + i * (360f / rayCount)) * (PI / 180.0)
                                val end = Offset(
                                    x = center.x + (maxR * cos(angleRad)).toFloat(),
                                    y = center.y + (maxR * sin(angleRad)).toFloat(),
                                )
                                drawLine(
                                    color = ArenaGoldBright.copy(alpha = 0.45f),
                                    start = center,
                                    end = end,
                                    strokeWidth = 5f,
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .graphicsLayer {
                                    scaleX = trophyBounce
                                    scaleY = trophyBounce
                                }
                                .clip(CircleShape)
                                .border(1.dp, ArenaGoldBright, CircleShape)
                                .padding(1.dp)
                                .clip(CircleShape)
                                .background(winner.color.primaryColor)
                                .border(0.75.dp, Color.Black, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = ArenaGoldBright,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    val winnerHeading = if (isTeamUp) {
                        stringResource(R.string.winner_title, "Team ${winner.color.teamNumber()}")
                    } else {
                        stringResource(R.string.winner_title, winner.name)
                    }
                    Text(
                        text = winnerHeading,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    val subtitleRes = when {
                        isTeamUp && category == GameCategory.ONE_KILL_WIN -> R.string.winner_subtitle_team_one_kill
                        isTeamUp -> R.string.winner_subtitle_team_up
                        category == GameCategory.ONE_KILL_WIN -> R.string.winner_subtitle_one_kill
                        category == GameCategory.QUICK -> R.string.winner_subtitle_quick
                        else -> R.string.winner_subtitle
                    }
                    Text(
                        text = stringResource(subtitleRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArenaGoldBright,
                        textAlign = TextAlign.Center,
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.standings_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        sortedStandings.forEachIndexed { idx, p ->
                            val isWinningRow = if (isTeamUp) p.color.teamNumber() == winner.color.teamNumber() else idx == 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isWinningRow) p.color.primaryColor.copy(alpha = 0.25f)
                                        else ArenaBlueMid.copy(alpha = 0.45f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isWinningRow) ArenaGoldBright else Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isWinningRow) ArenaGoldBright else Color.White,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(p.color.primaryColor)
                                            .border(0.75.dp, Color.Black, CircleShape)
                                    )
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White,
                                    )
                                    if (isTeamUp) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (p.color.teamNumber() == 1) Color(0xFF0F766E) else Color(0xFF7C2D12),
                                            border = BorderStroke(0.75.dp, ArenaGoldBright.copy(alpha = 0.7f)),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.team_short_label, p.color.teamNumber()),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    if (p.isComputer) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF1E3A8A),
                                            border = BorderStroke(0.75.dp, ArenaGoldBright.copy(alpha = 0.7f)),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.cpu_label),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ArenaGoldBright,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.pawns_home_progress, p.finishedCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.82f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onChangePlayers,
                            border = BorderStroke(1.5.dp, ArenaGoldBright),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("winner_change_players_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.new_setup),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Button(
                            onClick = onPlayAgain,
                            border = BorderStroke(0.75.dp, Color.Black),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaGold,
                                contentColor = Color(0xFF1F1500),
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("winner_play_again_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.play_again),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("dialog_confirm_button"),
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button"),
            ) {
                Text(text = cancelLabel)
            }
        },
    )
}
