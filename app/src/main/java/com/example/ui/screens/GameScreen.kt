package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.BoardEffectEvent
import com.example.game.GameCategory
import com.example.game.GameState
import com.example.game.Player
import com.example.game.PlayerColor
import com.example.game.StatusBanner
import com.example.game.TurnPhase
import com.example.ui.components.ArenaMosaicBackground
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.LudoBoard
import com.example.ui.components.TactileDiceButton
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.components.WinnerDialog
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaBlueTile
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaNavyDeep
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    gameState: GameState,
    captureMessage: String?,
    boardEffect: BoardEffectEvent?,
    soundEnabled: Boolean,
    onRollDice: () -> Unit,
    onTokenTap: (Int) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onRestartMatch: () -> Unit,
    onReturnToLobby: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var showRestartConfirm by remember { mutableStateOf(false) }
    var showWinnerDialog by remember { mutableStateOf(false) }

    val isGameOver = gameState.turnPhase == TurnPhase.GAME_OVER
    LaunchedEffect(isGameOver) {
        if (isGameOver) {
            showWinnerDialog = false
            delay(1100L)
            showWinnerDialog = true
        } else {
            showWinnerDialog = false
        }
    }

    BackHandler(enabled = !isGameOver) {
        showExitConfirm = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        ArenaMosaicBackground()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                val isWideLayout = maxWidth >= 680.dp && maxWidth > maxHeight

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val boardSide = minOf(maxWidth, maxHeight)
                            BoardFrame(
                                modifier = Modifier.size(boardSide),
                            ) {
                                LudoBoard(
                                    gameState = gameState,
                                    onTokenTap = onTokenTap,
                                    boardEffect = boardEffect,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .width(320.dp)
                                .fillMaxHeight()
                                .navigationBarsPadding(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            GameTopBar(
                                category = gameState.category,
                                aiDifficulty = if (gameState.hasComputerPlayers) gameState.aiDifficulty else null,
                                isTeamUp = gameState.isTeamUp,
                                autoMoveEnabled = gameState.autoMoveSingleOption,
                                soundEnabled = soundEnabled,
                                onBack = {
                                    if (gameState.turnPhase == TurnPhase.GAME_OVER) onReturnToLobby()
                                    else showExitConfirm = true
                                },
                                onToggleAutoMove = { onToggleAutoMove(!gameState.autoMoveSingleOption) },
                                onToggleSound = { onToggleSound(!soundEnabled) },
                                onRestart = { showRestartConfirm = true },
                                onOpenRules = onOpenRules,
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                gameState.players.forEach { player ->
                                    ArcadePlayerPod(
                                        player = player,
                                        isCurrentTurn = player.color == gameState.currentPlayer.color &&
                                            gameState.turnPhase != TurnPhase.GAME_OVER,
                                        isTeamUp = gameState.isTeamUp,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            DiceControlDock(
                                gameState = gameState,
                                captureMessage = captureMessage,
                                onRollDice = onRollDice,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GameTopBar(
                            category = gameState.category,
                            aiDifficulty = if (gameState.hasComputerPlayers) gameState.aiDifficulty else null,
                            isTeamUp = gameState.isTeamUp,
                            autoMoveEnabled = gameState.autoMoveSingleOption,
                            soundEnabled = soundEnabled,
                            onBack = {
                                if (gameState.turnPhase == TurnPhase.GAME_OVER) onReturnToLobby()
                                else showExitConfirm = true
                            },
                            onToggleAutoMove = { onToggleAutoMove(!gameState.autoMoveSingleOption) },
                            onToggleSound = { onToggleSound(!soundEnabled) },
                            onRestart = { showRestartConfirm = true },
                            onOpenRules = onOpenRules,
                            modifier = Modifier.widthIn(max = 600.dp),
                        )

                        // Top corner pods aligned directly above board corners (Red = TL, Green = TR)
                        CornerPlayersRow(
                            leftPlayer = gameState.players.firstOrNull { it.color == PlayerColor.RED },
                            rightPlayer = gameState.players.firstOrNull { it.color == PlayerColor.GREEN },
                            currentColor = gameState.currentPlayer.color,
                            isGameOver = gameState.turnPhase == TurnPhase.GAME_OVER,
                            isTeamUp = gameState.isTeamUp,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                        )

                        // Center 15x15 Square Board
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val boardSide = minOf(maxWidth, maxHeight)
                            BoardFrame(
                                modifier = Modifier.size(boardSide),
                            ) {
                                LudoBoard(
                                    gameState = gameState,
                                    onTokenTap = onTokenTap,
                                    boardEffect = boardEffect,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        // Bottom corner pods aligned directly below board corners (Blue = BL, Yellow = BR)
                        CornerPlayersRow(
                            leftPlayer = gameState.players.firstOrNull { it.color == PlayerColor.BLUE },
                            rightPlayer = gameState.players.firstOrNull { it.color == PlayerColor.YELLOW },
                            currentColor = gameState.currentPlayer.color,
                            isGameOver = gameState.turnPhase == TurnPhase.GAME_OVER,
                            isTeamUp = gameState.isTeamUp,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                        )

                        DiceControlDock(
                            gameState = gameState,
                            captureMessage = captureMessage,
                            onRollDice = onRollDice,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
        if (isGameOver) {
            gameState.winner?.let { winner ->
                VictoryConfettiOverlay(winnerColor = winner.color)
            }
        }
    }

    if (isGameOver && showWinnerDialog) {
        gameState.winner?.let { winner ->
            WinnerDialog(
                winner = winner,
                players = gameState.players,
                category = gameState.category,
                isTeamUp = gameState.isTeamUp,
                onPlayAgain = onRestartMatch,
                onChangePlayers = onReturnToLobby,
            )
        }
    }

    if (showExitConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.confirm_exit_title),
            body = stringResource(R.string.confirm_exit_body),
            confirmLabel = stringResource(R.string.confirm_exit_leave),
            cancelLabel = stringResource(R.string.confirm_exit_stay),
            onConfirm = {
                showExitConfirm = false
                onReturnToLobby()
            },
            onDismiss = { showExitConfirm = false },
        )
    }

    if (showRestartConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.confirm_restart_title),
            body = stringResource(R.string.confirm_restart_body),
            confirmLabel = stringResource(R.string.confirm_restart_action),
            cancelLabel = stringResource(R.string.cancel_action),
            onConfirm = {
                showRestartConfirm = false
                onRestartMatch()
            },
            onDismiss = { showRestartConfirm = false },
        )
    }
}

@Composable
private fun GameTopBar(
    category: GameCategory,
    aiDifficulty: AiDifficulty?,
    isTeamUp: Boolean,
    autoMoveEnabled: Boolean,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleAutoMove: () -> Unit,
    onToggleSound: () -> Unit,
    onRestart: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = when (category) {
        GameCategory.CLASSIC -> Color(0xFF1958B8)
        GameCategory.ONE_KILL_WIN -> Color(0xFFB71C1C)
        GameCategory.QUICK -> Color(0xFF147D2C)
        GameCategory.POPULAR -> Color(0xFF6A1B9A)
        GameCategory.MASK -> Color(0xFF0E8F9C)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ArenaNavyDeep.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, ArenaBlueTile.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("game_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back_to_lobby),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.back_to_lobby),
                        color = Color.White,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor,
                    border = BorderStroke(1.dp, ArenaGoldBright.copy(alpha = 0.9f)),
                    modifier = Modifier.testTag("active_game_category_badge"),
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                if (isTeamUp) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0F766E),
                        border = BorderStroke(1.dp, ArenaGoldBright.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("active_game_team_up_badge"),
                    ) {
                        Text(
                            text = stringResource(R.string.team_up_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                } else if (aiDifficulty != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF1E3A8A),
                        border = BorderStroke(1.dp, ArenaGoldBright.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("active_game_ai_difficulty_badge"),
                    ) {
                        Text(
                            text = aiDifficulty.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ArenaGoldBright,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onToggleAutoMove,
                    modifier = Modifier.testTag("game_auto_move_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = stringResource(R.string.auto_move_label),
                        tint = if (autoMoveEnabled) ArenaGoldBright else Color.White.copy(alpha = 0.6f),
                    )
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("game_sound_button"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (soundEnabled) R.string.sound_mute_desc else R.string.sound_unmute_desc
                        ),
                        tint = if (soundEnabled) Color.White else Color.White.copy(alpha = 0.55f),
                    )
                }

                IconButton(
                    onClick = onRestart,
                    modifier = Modifier.testTag("game_restart_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.restart_match),
                        tint = Color.White,
                    )
                }

                IconButton(
                    onClick = onOpenRules,
                    modifier = Modifier.testTag("game_rules_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = stringResource(R.string.how_to_play_button),
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerPlayersRow(
    leftPlayer: Player?,
    rightPlayer: Player?,
    currentColor: PlayerColor,
    isGameOver: Boolean,
    isTeamUp: Boolean,
    modifier: Modifier = Modifier,
) {
    if (leftPlayer == null && rightPlayer == null) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leftPlayer != null) {
            ArcadePlayerPod(
                player = leftPlayer,
                isCurrentTurn = !isGameOver && leftPlayer.color == currentColor,
                isTeamUp = isTeamUp,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (rightPlayer != null) {
            ArcadePlayerPod(
                player = rightPlayer,
                isCurrentTurn = !isGameOver && rightPlayer.color == currentColor,
                isTeamUp = isTeamUp,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Gold-and-blue double-framed arcade player pod matching the screenshot's side player widgets.
 */
@Composable
private fun ArcadePlayerPod(
    player: Player,
    isCurrentTurn: Boolean,
    isTeamUp: Boolean,
    modifier: Modifier = Modifier,
) {
    val podScale by animateFloatAsState(
        targetValue = if (isCurrentTurn) 1.03f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "pod_scale",
    )
    val outerBorder by animateColorAsState(
        targetValue = if (isCurrentTurn) ArenaGoldBright else ArenaGold.copy(alpha = 0.55f),
        animationSpec = tween(durationMillis = 250),
        label = "pod_border",
    )
    val innerGradient = if (isCurrentTurn) {
        Brush.verticalGradient(
            colors = listOf(
                player.color.primaryColor.copy(alpha = 0.42f),
                ArenaCardSurface,
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                ArenaBlueMid.copy(alpha = 0.72f),
                ArenaNavyDeep.copy(alpha = 0.90f),
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = podScale
                scaleY = podScale
            }
            .shadow(
                elevation = if (isCurrentTurn) 8.dp else 3.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .border(
                width = if (isCurrentTurn) 2.25.dp else 1.dp,
                color = outerBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clip(RoundedCornerShape(14.dp))
            .background(innerGradient)
            .padding(horizontal = 9.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                // Mini glossy circular avatar emblem with crisp thin black + gold double rim
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(27.dp)
                        .clip(CircleShape)
                        .border(1.dp, ArenaGoldBright, CircleShape)
                        .padding(1.dp)
                        .clip(CircleShape)
                        .background(player.color.primaryColor)
                        .border(0.75.dp, Color.Black, CircleShape),
                ) {
                    if (player.hasWon) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .border(0.5.dp, Color.Black, CircleShape)
                        )
                    }
                }

                Text(
                    text = player.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isCurrentTurn) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                if (isTeamUp) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (player.color.teamNumber() == 1) Color(0xFF0F766E) else Color(0xFF7C2D12),
                        border = BorderStroke(0.75.dp, ArenaGoldBright.copy(alpha = 0.75f)),
                    ) {
                        Text(
                            text = stringResource(R.string.team_short_label, player.color.teamNumber()),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }

                if (player.isComputer) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF1E3A8A),
                        border = BorderStroke(0.75.dp, ArenaGoldBright.copy(alpha = 0.75f)),
                    ) {
                        Text(
                            text = stringResource(R.string.cpu_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArenaGoldBright,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            // 4 pawn home-status dots along the right edge with thin black line borders
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                player.tokens.forEach { token ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (token.isHome) player.color.primaryColor
                                else Color.White.copy(alpha = 0.22f)
                            )
                            .border(
                                width = 0.6.dp,
                                color = if (token.isHome) Color.Black else Color.Black.copy(alpha = 0.55f),
                                shape = CircleShape,
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DiceControlDock(
    gameState: GameState,
    captureMessage: String?,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePlayer = gameState.currentPlayer
    val statusText = when (val banner = gameState.statusBanner) {
        StatusBanner.TapToRoll -> stringResource(
            if (activePlayer.isComputer) R.string.computer_waiting_prompt else R.string.roll_dice_prompt
        )
        StatusBanner.Rolling -> stringResource(
            if (activePlayer.isComputer) R.string.computer_rolling_prompt else R.string.rolling_dice_prompt
        )
        is StatusBanner.SelectPawn -> {
            if (activePlayer.isComputer) {
                stringResource(R.string.computer_thinking_prompt)
            } else {
                stringResource(R.string.select_token_prompt, banner.validCount)
            }
        }
        StatusBanner.NoMovesPassing -> stringResource(R.string.no_moves_prompt)
        StatusBanner.BonusRollSix -> stringResource(R.string.bonus_roll_six)
        StatusBanner.BonusRollCapture -> stringResource(R.string.bonus_roll_capture)
        StatusBanner.BonusRollHome -> stringResource(R.string.bonus_roll_home)
        StatusBanner.ThreeSixesPenalty -> stringResource(R.string.three_sixes_penalty)
        is StatusBanner.Winner -> stringResource(R.string.winner_title, banner.playerName)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .border(
                width = 1.5.dp,
                color = ArenaGold.copy(alpha = 0.78f),
                shape = RoundedCornerShape(20.dp),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ArenaNavyDeep.copy(alpha = 0.94f),
                        ArenaCardSurface.copy(alpha = 0.94f),
                    )
                )
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                AnimatedContent(
                    targetState = activePlayer.name to statusText,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                    label = "status_banner_anim",
                ) { (playerName, message) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(activePlayer.color.primaryColor)
                                    .border(0.75.dp, Color.Black, CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.turn_indicator, playerName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaGoldBright,
                            modifier = Modifier.testTag("game_status_text"),
                        )
                    }
                }

                AnimatedVisibility(
                    visible = captureMessage != null,
                    enter = scaleIn(
                        initialScale = 0.75f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    ) + fadeIn(),
                    exit = fadeOut(),
                ) {
                    if (captureMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = activePlayer.color.primaryColor.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, ArenaGoldBright.copy(alpha = 0.6f)),
                        ) {
                            Text(
                                text = captureMessage,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            TactileDiceButton(
                diceValue = gameState.diceValue,
                playerColor = activePlayer.color,
                canRoll = gameState.turnPhase == TurnPhase.WAITING_FOR_ROLL && !activePlayer.isComputer,
                isRolling = gameState.turnPhase == TurnPhase.ROLLING,
                onRoll = onRollDice,
            )
        }
    }
}

@Composable
private fun BoardFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(8.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .border(
                width = 3.dp,
                color = Color.Black,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(3.dp)
            .clip(RoundedCornerShape(5.dp)),
    ) {
        content()
    }
}
