package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.GameCategory
import com.example.game.GameState
import com.example.game.MatchMode
import com.example.game.PlayerColor
import com.example.ui.LobbyStep
import com.example.ui.LudoUiState
import com.example.ui.components.ArenaMosaicBackground
import com.example.ui.components.SelectGameCategoryCard
import com.example.ui.components.glowingGoldCssBorder
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaNavyDeep
import com.example.ui.theme.GlowGoldBorder

@Composable
fun LobbyScreen(
    uiState: LudoUiState,
    onSelectCategory: (GameCategory) -> Unit,
    onSelectOneKillStartPawnsOut: (Int) -> Unit,
    onNextToMatchSetup: () -> Unit,
    onBackToSelectGame: () -> Unit,
    onSelectMatchMode: (MatchMode) -> Unit,
    onSelectVsComputerHumans: (Int) -> Unit,
    onSelectVsComputerBots: (Int) -> Unit,
    onSelectAiDifficulty: (AiDifficulty) -> Unit,
    onToggleSeatComputer: (PlayerColor) -> Unit,
    onSelectPlayerCount: (Int) -> Unit,
    onToggleColorSeat: (PlayerColor) -> Unit,
    onUpdatePlayerName: (PlayerColor, String) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onResumeGame: () -> Unit,
    onStartNewGame: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = uiState.lobby.step == LobbyStep.MATCH_SETUP) {
        focusManager.clearFocus()
        onBackToSelectGame()
    }

    Box(modifier = modifier.fillMaxSize()) {
        ArenaMosaicBackground()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedContent(
                targetState = uiState.lobby.step,
                transitionSpec = {
                    if (targetState == LobbyStep.MATCH_SETUP) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
                label = "lobby_step_transition",
            ) { step ->
                when (step) {
                    LobbyStep.SELECT_GAME -> {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Hero Art Banner with glowing golden border
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glowingGoldCssBorder(cornerRadius = 24.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .aspectRatio(16f / 7.5f),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_ludo_hero),
                                    contentDescription = stringResource(R.string.hero_banner_desc),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color(0xCC141729),
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = stringResource(R.string.home_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.88f),
                                    )
                                }
                            }

                            // Resume Saved Match Banner
                            AnimatedVisibility(visible = uiState.savedGame != null) {
                                uiState.savedGame?.let { saved ->
                                    ResumeMatchCard(
                                        savedGame = saved,
                                        onResume = onResumeGame,
                                    )
                                }
                            }

                            // Select Game Category Card (Classic, 1 Kill Win, Quick, Popular, Mask)
                            SelectGameCategoryCard(
                                selectedCategory = uiState.lobby.selectedCategory,
                                oneKillStartPawnsOut = uiState.lobby.oneKillStartPawnsOut,
                                onSelectCategory = onSelectCategory,
                                onSelectOneKillStartPawnsOut = onSelectOneKillStartPawnsOut,
                                onOpenRules = onOpenRules,
                            )

                            // Prominent "Next" button with glowing golden-yellow border
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .widthIn(min = 180.dp)
                                    .height(52.dp)
                                    .glowingGoldCssBorder(cornerRadius = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF1A60D4),
                                                Color(0xFF0A3082),
                                            )
                                        )
                                    )
                                    .clickable(onClick = onNextToMatchSetup)
                                    .padding(horizontal = 36.dp)
                                    .testTag("select_game_next_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.next_button),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 0.8.sp,
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    LobbyStep.MATCH_SETUP -> {
                        val selectedCategory = uiState.lobby.selectedCategory
                        val badgeColor = when (selectedCategory) {
                            GameCategory.CLASSIC -> Color(0xFF1958B8)
                            GameCategory.ONE_KILL_WIN -> Color(0xFFB71C1C)
                            GameCategory.QUICK -> Color(0xFF147D2C)
                            GameCategory.POPULAR -> Color(0xFF6A1B9A)
                            GameCategory.MASK -> Color(0xFF0E8F9C)
                        }

                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            // Top navigation row back to Select Game + active mode badge
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ArenaNavyDeep.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glowingGoldCssBorder(cornerRadius = 16.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    TextButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            onBackToSelectGame()
                                        },
                                        modifier = Modifier.testTag("match_setup_back_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = stringResource(R.string.back_to_select_game),
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.back_to_select_game),
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = badgeColor,
                                        modifier = Modifier.glowingGoldCssBorder(cornerRadius = 16.dp, borderWidth = 2.dp),
                                    ) {
                                        Text(
                                            text = selectedCategory.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }

                            // New Match Setup Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glowingGoldCssBorder(cornerRadius = 24.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.new_match_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )

                                    // Match Mode Selection Board: Friends, Team Up, Computer, Pass & Play
                                    SelectionBoardBox {
                                        Text(
                                            text = stringResource(R.string.match_mode_label),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ArenaGoldBright,
                                        )
                                        val modeRows = listOf(
                                            listOf(MatchMode.FRIENDS, MatchMode.TEAM_UP),
                                            listOf(MatchMode.COMPUTER, MatchMode.PASS_AND_PLAY),
                                        )
                                        modeRows.forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                pair.forEach { mode ->
                                                    MatchModeTile(
                                                        mode = mode,
                                                        selected = uiState.lobby.matchMode == mode,
                                                        onClick = { onSelectMatchMode(mode) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // vs Computer Selection Boards: Human (1, 2, 3) and Computer (1, 2, 3)
                                    AnimatedVisibility(visible = uiState.lobby.matchMode == MatchMode.COMPUTER) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            SelectionBoardBox {
                                                Text(
                                                    text = stringResource(R.string.vs_computer_humans_label),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ArenaGoldBright,
                                                )
                                                val humanOptions = listOf(1, 2, 3)
                                                GlowingOptionRow(
                                                    items = humanOptions,
                                                    selectedItem = uiState.lobby.vsComputerHumanCount,
                                                    labelProvider = { count ->
                                                        if (count == 1) {
                                                            stringResource(R.string.vs_computer_human_option_one)
                                                        } else {
                                                            stringResource(R.string.vs_computer_human_option_many, count)
                                                        }
                                                    },
                                                    tagProvider = { count -> "vs_computer_humans_$count" },
                                                    onSelect = onSelectVsComputerHumans,
                                                )
                                            }

                                            SelectionBoardBox {
                                                Text(
                                                    text = stringResource(R.string.vs_computer_bots_label),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ArenaGoldBright,
                                                )
                                                val botOptions = listOf(1, 2, 3)
                                                GlowingOptionRow(
                                                    items = botOptions,
                                                    selectedItem = uiState.lobby.vsComputerBotCount,
                                                    labelProvider = { count ->
                                                        if (count == 1) {
                                                            stringResource(R.string.vs_computer_bot_option_one)
                                                        } else {
                                                            stringResource(R.string.vs_computer_bot_option_many, count)
                                                        }
                                                    },
                                                    tagProvider = { count -> "vs_computer_bots_$count" },
                                                    onSelect = onSelectVsComputerBots,
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = ArenaNavyDeep.copy(alpha = 0.80f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .glowingGoldCssBorder(cornerRadius = 12.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.vs_computer_summary,
                                                        uiState.lobby.vsComputerHumanCount,
                                                        uiState.lobby.vsComputerBotCount,
                                                        uiState.lobby.activeColors.size,
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ArenaGoldBright,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                )
                                            }
                                        }
                                    }

                                    // Team Up explanation board
                                    AnimatedVisibility(visible = uiState.lobby.matchMode == MatchMode.TEAM_UP) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF163268),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .glowingGoldCssBorder(cornerRadius = 12.dp),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.team_up_summary),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.94f),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            )
                                        }
                                    }

                                    // Player count selection board shown for Friends & Pass & Play customization
                                    AnimatedVisibility(
                                        visible = uiState.lobby.matchMode == MatchMode.FRIENDS ||
                                            uiState.lobby.matchMode == MatchMode.PASS_AND_PLAY
                                    ) {
                                        SelectionBoardBox {
                                            Text(
                                                text = stringResource(R.string.player_count_label),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ArenaGoldBright,
                                            )
                                            GlowingOptionRow(
                                                items = listOf(2, 3, 4),
                                                selectedItem = uiState.lobby.playerCount,
                                                labelProvider = { count ->
                                                    stringResource(R.string.players_count_option, count)
                                                },
                                                tagProvider = { count -> "player_count_${count}_button" },
                                                onSelect = onSelectPlayerCount,
                                            )
                                        }
                                    }

                                    // Difficulty selection board when any Computer seat is active or Computer mode is selected
                                    val hasActiveComputer = uiState.lobby.matchMode.includesComputer ||
                                        uiState.lobby.computerColors.intersect(uiState.lobby.activeColors).isNotEmpty()
                                    AnimatedVisibility(visible = hasActiveComputer) {
                                        SelectionBoardBox {
                                            Text(
                                                text = stringResource(R.string.ai_difficulty_label),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ArenaGoldBright,
                                            )
                                            GlowingOptionRow(
                                                items = AiDifficulty.entries,
                                                selectedItem = uiState.lobby.aiDifficulty,
                                                labelProvider = { difficulty -> difficulty.displayName },
                                                tagProvider = { difficulty -> "ai_difficulty_${difficulty.name.lowercase()}" },
                                                onSelect = onSelectAiDifficulty,
                                            )
                                            Text(
                                                text = uiState.lobby.aiDifficulty.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    // Starting Pawns Out selection board for 1 KILL WIN
                                    AnimatedVisibility(visible = selectedCategory == GameCategory.ONE_KILL_WIN) {
                                        SelectionBoardBox {
                                            Text(
                                                text = stringResource(R.string.one_kill_pawns_out_label),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ArenaGoldBright,
                                            )
                                            GlowingOptionRow(
                                                items = listOf(0, 1, 2),
                                                selectedItem = uiState.lobby.oneKillStartPawnsOut,
                                                labelProvider = { count ->
                                                    stringResource(R.string.one_kill_pawns_out_option, count)
                                                },
                                                tagProvider = { count -> "match_setup_one_kill_out_$count" },
                                                onSelect = onSelectOneKillStartPawnsOut,
                                            )
                                        }
                                    }

                                    // Customize players & colors selection board
                                    SelectionBoardBox {
                                        Text(
                                            text = stringResource(R.string.customize_players_label),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ArenaGoldBright,
                                        )

                                        PlayerColor.entries.forEach { color ->
                                            val isActive = color in uiState.lobby.activeColors
                                            val isComputer = isActive && color in uiState.lobby.computerColors
                                            val nameValue = uiState.lobby.playerNames[color] ?: color.displayName
                                            PlayerSeatRow(
                                                color = color,
                                                isActive = isActive,
                                                isComputer = isComputer,
                                                teamNumber = if (uiState.lobby.matchMode.isTeamUp) color.teamNumber() else null,
                                                seatLocked = uiState.lobby.matchMode.isTeamUp,
                                                playerName = nameValue,
                                                onToggle = { onToggleColorSeat(color) },
                                                onToggleComputer = { onToggleSeatComputer(color) },
                                                onNameChange = { onUpdatePlayerName(color, it) },
                                                onDone = { focusManager.clearFocus() },
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .glowingGoldCssBorder(cornerRadius = 14.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ArenaNavyDeep.copy(alpha = 0.78f))
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.auto_move_label),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Switch(
                                            checked = uiState.autoMoveSingleOption,
                                            onCheckedChange = onToggleAutoMove,
                                            modifier = Modifier.testTag("lobby_auto_move_switch"),
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .glowingGoldCssBorder(cornerRadius = 14.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ArenaNavyDeep.copy(alpha = 0.78f))
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.sound_toggle_label),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Switch(
                                            checked = uiState.soundEnabled,
                                            onCheckedChange = onToggleSound,
                                            modifier = Modifier.testTag("lobby_sound_switch"),
                                        )
                                    }
                                }
                            }

                            // Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(54.dp)
                                        .glowingGoldCssBorder(cornerRadius = 16.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(ArenaNavyDeep.copy(alpha = 0.85f))
                                        .clickable(onClick = onOpenRules)
                                        .padding(horizontal = 16.dp)
                                        .testTag("how_to_play_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                            contentDescription = null,
                                            tint = ArenaGoldBright,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.how_to_play_button),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }

                                Button(
                                    onClick = onStartNewGame,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArenaGold,
                                        contentColor = Color(0xFF1F1500),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(54.dp)
                                        .glowingGoldCssBorder(cornerRadius = 16.dp)
                                        .testTag("start_match_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(R.string.start_game_button),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SelectionBoardBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glowingGoldCssBorder(cornerRadius = cornerRadius)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArenaBlueMid.copy(alpha = 0.34f),
                        ArenaNavyDeep.copy(alpha = 0.82f),
                    )
                )
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
private fun <T> GlowingOptionRow(
    items: List<T>,
    selectedItem: T,
    labelProvider: @Composable (T) -> String,
    tagProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { item ->
            val selected = item == selectedItem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .then(
                        if (selected) {
                            Modifier.glowingGoldCssBorder(cornerRadius = 12.dp, borderWidth = 2.dp)
                        } else {
                            Modifier.border(
                                width = 1.5.dp,
                                color = GlowGoldBorder.copy(alpha = 0.60f),
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) {
                            ArenaGold
                        } else {
                            ArenaNavyDeep.copy(alpha = 0.85f)
                        }
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(tagProvider(item)),
            ) {
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) Color(0xFF1F1500) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ResumeMatchCard(
    savedGame: GameState,
    onResume: () -> Unit,
) {
    val activePlayer = savedGame.currentPlayer
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ArenaCardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .glowingGoldCssBorder(cornerRadius = 20.dp)
            .testTag("resume_match_card")
            .clickable(onClick = onResume),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.resume_match_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    savedGame.players.forEach { p ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(p.color.primaryColor)
                                .border(0.75.dp, Color.Black, CircleShape)
                        )
                    }
                    Text(
                        text = "${activePlayer.name}\u2019s turn • ${savedGame.moveCount} moves",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.resume_match_title),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchModeTile(
    mode: MatchMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when (mode) {
        MatchMode.FRIENDS -> Icons.Rounded.People
        MatchMode.TEAM_UP -> Icons.Rounded.Shield
        MatchMode.COMPUTER -> Icons.Rounded.SmartToy
        MatchMode.PASS_AND_PLAY -> Icons.Rounded.Casino
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            ArenaGold.copy(alpha = 0.28f)
        } else {
            ArenaNavyDeep.copy(alpha = 0.72f)
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .glowingGoldCssBorder(cornerRadius = 14.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("match_mode_${mode.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (selected) ArenaGold else ArenaNavyDeep.copy(alpha = 0.78f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color(0xFF1F1500) else Color.White,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PlayerSeatRow(
    color: PlayerColor,
    isActive: Boolean,
    isComputer: Boolean,
    teamNumber: Int?,
    seatLocked: Boolean,
    playerName: String,
    onToggle: () -> Unit,
    onToggleComputer: () -> Unit,
    onNameChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isActive) color.primaryColor else MaterialTheme.colorScheme.surfaceVariant,
            border = if (isActive) {
                null
            } else {
                BorderStroke(1.dp, GlowGoldBorder.copy(alpha = 0.50f))
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp)
                .then(
                    if (isActive) {
                        Modifier.glowingGoldCssBorder(cornerRadius = 14.dp, borderWidth = 2.5.dp)
                    } else {
                        Modifier
                    }
                )
                .testTag("seat_toggle_${color.name.lowercase()}")
                .clickable(enabled = !seatLocked, onClick = onToggle),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (teamNumber != null && isActive) {
                    Text(
                        text = stringResource(R.string.team_short_label, teamNumber),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (color == PlayerColor.YELLOW) Color.Black else Color.White,
                    )
                } else if (isActive) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "${color.displayName} active",
                        tint = if (color == PlayerColor.YELLOW) Color.Black else Color.White,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(color.primaryColor.copy(alpha = 0.55f))
                            .border(0.75.dp, Color.Black.copy(alpha = 0.75f), CircleShape)
                    )
                }
            }
        }

        OutlinedTextField(
            value = playerName,
            onValueChange = onNameChange,
            enabled = isActive,
            singleLine = true,
            label = { Text(color.displayName) },
            placeholder = { Text(stringResource(R.string.player_name_hint)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("player_name_input_${color.name.lowercase()}"),
        )

        if (isActive) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isComputer) Color(0xFF1D4ED8) else ArenaNavyDeep.copy(alpha = 0.85f),
                border = if (isComputer) {
                    null
                } else {
                    BorderStroke(1.5.dp, GlowGoldBorder.copy(alpha = 0.65f))
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .then(
                        if (isComputer) {
                            Modifier.glowingGoldCssBorder(cornerRadius = 12.dp, borderWidth = 2.dp)
                        } else {
                            Modifier
                        }
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleComputer)
                    .testTag("seat_cpu_toggle_${color.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isComputer) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(if (isComputer) R.string.cpu_label else R.string.human_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
