package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
import com.example.ui.components.metallicGoldBevelBorder
import com.example.ui.theme.ArenaBlueMid
import com.example.ui.theme.ArenaBlueTile
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaNavyDeep

@Composable
fun LobbyScreen(
    uiState: LudoUiState,
    onOpenModeFromHome: (MatchMode) -> Unit,
    onOpenSelectGameFromHome: () -> Unit,
    onBackToHome: () -> Unit,
    onUpdateProfileName: (String) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onPurchaseOrEquipStoreItem: (String, String, Int) -> Unit,
    onSelectCategory: (GameCategory) -> Unit,
    onSelectOneKillStartPawnsOut: (Int) -> Unit,
    onNextToMatchSetup: () -> Unit,
    onBackToSelectGame: () -> Unit,
    onNextToPlayerSeats: () -> Unit,
    onBackToMatchSetup: () -> Unit,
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

    BackHandler(enabled = uiState.lobby.step != LobbyStep.HOME) {
        focusManager.clearFocus()
        when (uiState.lobby.step) {
            LobbyStep.HOME -> Unit
            LobbyStep.SELECT_GAME -> onBackToHome()
            LobbyStep.MATCH_SETUP -> onBackToSelectGame()
            LobbyStep.PLAYER_SEATS -> onBackToMatchSetup()
        }
    }

    val selectedCategory = uiState.lobby.selectedCategory
    val badgeColor = when (selectedCategory) {
        GameCategory.CLASSIC -> Color(0xFF1565E8)
        GameCategory.ONE_KILL_WIN -> Color(0xFFC61A1E)
        GameCategory.QUICK -> Color(0xFF188C2F)
        GameCategory.POPULAR -> Color(0xFF7B1FA2)
        GameCategory.MASK -> Color(0xFF0E93A1)
    }

    AnimatedContent(
        targetState = uiState.lobby.step,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            if (forward) {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 3 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "lobby_step_transition",
    ) { step ->
        if (step == LobbyStep.HOME) {
            HomeScreen(
                uiState = uiState,
                onSelectMode = onOpenModeFromHome,
                onOpenSelectGame = onOpenSelectGameFromHome,
                onResumeGame = onResumeGame,
                onOpenRules = onOpenRules,
                onUpdateProfileName = onUpdateProfileName,
                onClaimDailyBonus = onClaimDailyBonus,
                onPurchaseOrEquipStoreItem = onPurchaseOrEquipStoreItem,
                onToggleAutoMove = onToggleAutoMove,
                onToggleSound = onToggleSound,
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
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
                        when (step) {
                            LobbyStep.HOME -> Unit
                            LobbyStep.SELECT_GAME -> {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    LobbyStepTopBar(
                                        backLabel = stringResource(R.string.back_to_home),
                                        categoryTitle = uiState.lobby.matchMode.title,
                                        badgeColor = Color(0xFF1565E8),
                                        backTestTag = "select_game_back_home_button",
                                        onBack = {
                                            focusManager.clearFocus()
                                            onBackToHome()
                                        },
                                    )

                                    // Main SELECT GAME card + overlapping bottom "Next" pill button
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        SelectGameCategoryCard(
                                            selectedCategory = uiState.lobby.selectedCategory,
                                            oneKillStartPawnsOut = uiState.lobby.oneKillStartPawnsOut,
                                            onSelectCategory = onSelectCategory,
                                            onSelectOneKillStartPawnsOut = onSelectOneKillStartPawnsOut,
                                            onOpenRules = onOpenRules,
                                            modifier = Modifier.padding(bottom = 26.dp),
                                        )

                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .width(216.dp)
                                                .aspectRatio(612f / 148f)
                                                .clip(RoundedCornerShape(50))
                                                .clickable(onClick = onNextToMatchSetup)
                                                .testTag("select_game_next_button"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.select_next_btn),
                                                contentDescription = stringResource(R.string.next_button),
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = uiState.savedGame != null) {
                                        uiState.savedGame?.let { saved ->
                                            ResumeMatchCard(
                                                savedGame = saved,
                                                onResume = onResumeGame,
                                                modifier = Modifier.padding(top = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }

                        LobbyStep.MATCH_SETUP -> {
                            val hasActiveComputer = uiState.lobby.matchMode.includesComputer ||
                                uiState.lobby.computerColors.intersect(uiState.lobby.activeColors).isNotEmpty()

                            Column(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Top bar flanked by 3D Dice + Gold Ribbons from uploaded artwork
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.match_top_dice_left),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .offset(x = (-10).dp, y = 4.dp)
                                            .size(56.dp),
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.match_top_dice_right),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .offset(x = 10.dp, y = 4.dp)
                                            .size(56.dp),
                                    )
                                    LobbyStepTopBar(
                                        backLabel = stringResource(R.string.back_to_select_game),
                                        categoryTitle = selectedCategory.title,
                                        badgeColor = badgeColor,
                                        backTestTag = "match_setup_back_button",
                                        onBack = {
                                            focusManager.clearFocus()
                                            onBackToSelectGame()
                                        },
                                        modifier = Modifier.padding(horizontal = 24.dp),
                                    )
                                }

                                // Main "New Match Setup" card
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .metallicGoldBevelBorder(cornerRadius = 22.dp, borderWidth = 3.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFF0E3994),
                                                        Color(0xFF061B52),
                                                        Color(0xFF031036),
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        val activeModeIconRes = when (uiState.lobby.matchMode) {
                                            MatchMode.FRIENDS -> R.drawable.match_icon_friends
                                            MatchMode.TEAM_UP -> R.drawable.match_icon_shield
                                            MatchMode.COMPUTER -> R.drawable.match_icon_robot
                                            MatchMode.PASS_AND_PLAY -> R.drawable.match_icon_dice3d
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.match_title_crown),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.size(width = 34.dp, height = 28.dp),
                                                )
                                                Text(
                                                    text = stringResource(R.string.new_match_title),
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontSize = 22.sp,
                                                        shadow = Shadow(
                                                            color = Color(0xAA01071A),
                                                            offset = Offset(0f, 2f),
                                                            blurRadius = 4f,
                                                        ),
                                                    ),
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            GoldSectionCapsule(
                                                title = uiState.lobby.matchMode.title,
                                                iconRes = activeModeIconRes,
                                            )
                                        }

                                        // Human Players & Computer Players when Computer mode is selected
                                        AnimatedVisibility(visible = uiState.lobby.matchMode == MatchMode.COMPUTER) {
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    LabeledDividerHeader(
                                                        title = stringResource(R.string.vs_computer_humans_label),
                                                        iconRes = R.drawable.match_icon_humans,
                                                    )
                                                    YellowOptionPillRow(
                                                        items = listOf(1, 2, 3),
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

                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    LabeledDividerHeader(
                                                        title = stringResource(R.string.vs_computer_bots_label),
                                                        iconRes = R.drawable.match_icon_monitor,
                                                    )
                                                    YellowOptionPillRow(
                                                        items = listOf(1, 2, 3),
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
                                            }
                                        }

                                        // Player count options when Friends or Pass & Play is selected
                                        AnimatedVisibility(
                                            visible = uiState.lobby.matchMode == MatchMode.FRIENDS ||
                                                uiState.lobby.matchMode == MatchMode.PASS_AND_PLAY
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                LabeledDividerHeader(
                                                    title = stringResource(R.string.player_count_label),
                                                    iconRes = R.drawable.match_icon_humans,
                                                )
                                                YellowOptionPillRow(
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

                                        // Team Up summary card
                                        AnimatedVisibility(visible = uiState.lobby.matchMode == MatchMode.TEAM_UP) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color(0xFF0A2464),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .metallicGoldBevelBorder(cornerRadius = 14.dp, borderWidth = 1.75.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.team_up_summary),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.94f),
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                )
                                            }
                                        }

                                        // Starting Pawns Out for 1 KILL WIN
                                        AnimatedVisibility(visible = selectedCategory == GameCategory.ONE_KILL_WIN) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                LabeledDividerHeader(
                                                    title = stringResource(R.string.one_kill_pawns_out_label),
                                                )
                                                YellowOptionPillRow(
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
                                    }
                                }

                                // Summary Pill between main card and Computer Difficulty card
                                AnimatedVisibility(visible = uiState.lobby.matchMode == MatchMode.COMPUTER) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .metallicGoldBevelBorder(cornerRadius = 22.dp, borderWidth = 2.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFF0A2568),
                                                        Color(0xFF04133A),
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.match_icon_info),
                                                contentDescription = null,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Text(
                                                text = stringResource(
                                                    R.string.vs_computer_summary,
                                                    uiState.lobby.vsComputerHumanCount,
                                                    uiState.lobby.vsComputerBotCount,
                                                    uiState.lobby.activeColors.size,
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ArenaGoldBright,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }

                                // Separate Computer Difficulty Card matching uploaded screenshot
                                AnimatedVisibility(visible = hasActiveComputer) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .metallicGoldBevelBorder(cornerRadius = 20.dp, borderWidth = 2.75.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color(0xFF0D3487),
                                                            Color(0xFF051847),
                                                        )
                                                    )
                                                )
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(9.dp),
                                        ) {
                                            LabeledDividerHeader(
                                                title = stringResource(R.string.ai_difficulty_label),
                                                iconRes = R.drawable.match_icon_chart,
                                            )
                                            YellowOptionPillRow(
                                                items = AiDifficulty.entries,
                                                selectedItem = uiState.lobby.aiDifficulty,
                                                labelProvider = { difficulty -> difficulty.displayName },
                                                tagProvider = { difficulty -> "ai_difficulty_${difficulty.name.lowercase()}" },
                                                onSelect = onSelectAiDifficulty,
                                            )
                                            Text(
                                                text = uiState.lobby.aiDifficulty.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFFD5E6FF),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }

                                // Bottom perspective Ludo board + Red & Green flanking pawns + exact Next > button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.match_bottom_board_strip),
                                        contentDescription = null,
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp)),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .fillMaxWidth(0.54f)
                                            .aspectRatio(520f / 156f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable(onClick = onNextToPlayerSeats)
                                            .testTag("match_setup_next_button"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.match_next_btn),
                                            contentDescription = stringResource(R.string.next_button),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                            }
                        }

                        LobbyStep.PLAYER_SEATS -> {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                LobbyStepTopBar(
                                    backLabel = stringResource(R.string.back_to_match_setup),
                                    categoryTitle = selectedCategory.title,
                                    badgeColor = badgeColor,
                                    backTestTag = "player_seats_back_button",
                                    onBack = {
                                        focusManager.clearFocus()
                                        onBackToMatchSetup()
                                    },
                                )

                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .metallicGoldBevelBorder(cornerRadius = 22.dp, borderWidth = 3.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFF0E3994),
                                                        Color(0xFF061B52),
                                                        Color(0xFF031036),
                                                    )
                                                )
                                            )
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            MultiPawnClusterIcon(modifier = Modifier.size(width = 34.dp, height = 26.dp))
                                            Text(
                                                text = stringResource(R.string.customize_players_label),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                            )
                                        }

                                        SelectionBoardBox {
                                            PlayerColor.entries.forEachIndexed { idx, color ->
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
                                                if (idx < PlayerColor.entries.lastIndex) {
                                                    HorizontalDivider(
                                                        thickness = 1.dp,
                                                        color = Color(0xFF39A7FF).copy(alpha = 0.42f),
                                                    )
                                                }
                                            }
                                        }

                                        SettingsTogglePillRow(
                                            icon = Icons.Rounded.Casino,
                                            label = stringResource(R.string.auto_move_label),
                                            checked = uiState.autoMoveSingleOption,
                                            onCheckedChange = onToggleAutoMove,
                                            switchTestTag = "lobby_auto_move_switch",
                                        )

                                        SettingsTogglePillRow(
                                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                            label = stringResource(R.string.sound_toggle_label),
                                            checked = uiState.soundEnabled,
                                            onCheckedChange = onToggleSound,
                                            switchTestTag = "lobby_sound_switch",
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .height(52.dp)
                                                    .metallicGoldBevelBorder(cornerRadius = 26.dp, borderWidth = 2.5.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color(0xFF2882FF),
                                                                Color(0xFF09348C),
                                                            )
                                                        )
                                                    )
                                                    .clickable(onClick = onOpenRules)
                                                    .padding(horizontal = 14.dp)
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
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.how_to_play_button),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .height(52.dp)
                                                    .metallicGoldBevelBorder(cornerRadius = 26.dp, borderWidth = 2.5.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color(0xFF39D24D),
                                                                Color(0xFF0A6E1C),
                                                            )
                                                        )
                                                    )
                                                    .clickable(onClick = onStartNewGame)
                                                    .padding(horizontal = 16.dp)
                                                    .testTag("start_match_button"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(24.dp),
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.start_game_button),
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            shadow = Shadow(
                                                                color = Color(0x88000000),
                                                                offset = Offset(0f, 1.5f),
                                                                blurRadius = 3f,
                                                            )
                                                        ),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun LobbyStepTopBar(
    backLabel: String,
    categoryTitle: String,
    badgeColor: Color,
    backTestTag: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .metallicGoldBevelBorder(cornerRadius = 26.dp, borderWidth = 2.5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF071A4A),
                            Color(0xFF0E3280),
                            Color(0xFF071A4A),
                        )
                    )
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.testTag(backTestTag),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = backLabel,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = backLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .metallicGoldBevelBorder(cornerRadius = 20.dp, borderWidth = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                lerp(badgeColor, Color.White, 0.20f),
                                badgeColor,
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun GoldSectionCapsule(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
) {
    Box(
        modifier = modifier
            .metallicGoldBevelBorder(cornerRadius = 50.dp, borderWidth = 1.75.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1442A4),
                        Color(0xFF08215E),
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ArenaGoldBright,
            )
        }
    }
}

@Composable
private fun LabeledDividerHeader(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GoldSectionCapsule(
            title = title,
            iconRes = iconRes,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ArenaGold, ArenaGoldBright, ArenaGold)
                    )
                )
        )
    }
}

@Composable
private fun <T> YellowOptionPillRow(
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
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 46.dp)
                        .metallicGoldBevelBorder(
                            cornerRadius = 13.dp,
                            borderWidth = if (selected) 2.25.dp else 1.75.dp,
                        )
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            if (selected) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFF378),
                                        Color(0xFFFFCA08),
                                        Color(0xFFE69900),
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0B2A70),
                                        Color(0xFF04143E),
                                    )
                                )
                            }
                        )
                        .clickable { onSelect(item) }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag(tagProvider(item)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelProvider(item),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (selected) Color(0xFF1F1500) else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }

                if (selected) {
                    Image(
                        painter = painterResource(id = R.drawable.match_check_badge),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-3).dp)
                            .size(18.dp)
                            .zIndex(1f),
                    )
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
            .metallicGoldBevelBorder(cornerRadius = cornerRadius, borderWidth = 2.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArenaBlueMid.copy(alpha = 0.36f),
                        ArenaNavyDeep.copy(alpha = 0.88f),
                    )
                )
            )
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        content = content,
    )
}

@Composable
private fun SettingsTogglePillRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .metallicGoldBevelBorder(cornerRadius = 26.dp, borderWidth = 2.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C2D79),
                        Color(0xFF05153F),
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PillToggleSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTestTag),
        )
    }
}

@Composable
private fun PillToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 25.dp else 3.dp,
        animationSpec = tween(durationMillis = 180),
        label = "pill_switch_offset",
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 30.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (checked) {
                        Brush.horizontalGradient(
                            colors = listOf(ArenaGold, ArenaGoldBright)
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF39455B), Color(0xFF283244))
                        )
                    }
                )
                .border(
                    width = 1.25.dp,
                    color = if (checked) Color(0xFFFFF59D) else Color(0xFF5D6C87),
                    shape = RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.75.dp, Color(0x33000000), CircleShape),
            )
        }
    }
}

@Composable
private fun ResumeMatchCard(
    savedGame: GameState,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePlayer = savedGame.currentPlayer
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ArenaCardSurface,
        modifier = modifier
            .fillMaxWidth()
            .metallicGoldBevelBorder(cornerRadius = 20.dp, borderWidth = 2.dp)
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
                        text = "${activePlayer.name}\u2019s turn \u2022 ${savedGame.moveCount} moves",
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
            shape = RoundedCornerShape(11.dp),
            color = if (isActive) color.primaryColor else Color(0xFF071E54),
            border = if (isActive) {
                BorderStroke(2.dp, ArenaGoldBright)
            } else {
                BorderStroke(1.5.dp, ArenaGold.copy(alpha = 0.55f))
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(42.dp)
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
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Glossy3dPawnCanvas(
            color = color,
            modifier = Modifier
                .size(width = 30.dp, height = 38.dp)
                .alpha(if (isActive) 1f else 0.72f),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D338C),
                            Color(0xFF06194A),
                        )
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF42C5FF).copy(alpha = if (isActive) 0.78f else 0.35f),
                            ArenaBlueTile.copy(alpha = if (isActive) 0.45f else 0.25f),
                            Color(0xFF42C5FF).copy(alpha = if (isActive) 0.78f else 0.35f),
                        )
                    ),
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = color.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = if (isActive) 0.78f else 0.55f),
                )
                BasicTextField(
                    value = playerName,
                    onValueChange = onNameChange,
                    enabled = isActive,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.65f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    cursorBrush = SolidColor(ArenaGoldBright),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onDone() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_name_input_${color.name.lowercase()}"),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isComputer && isActive) 2.dp else 1.25.dp,
                color = if (isComputer && isActive) {
                    ArenaGoldBright
                } else {
                    ArenaGold.copy(alpha = if (isActive) 0.78f else 0.40f)
                },
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .widthIn(min = 86.dp)
                .height(44.dp)
                .alpha(if (isActive) 1f else 0.55f)
                .clip(RoundedCornerShape(50))
                .background(
                    if (isComputer && isActive) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF9344FF),
                                Color(0xFF531CA3),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A2463),
                                Color(0xFF04133B),
                            )
                        )
                    }
                )
                .clickable(enabled = isActive, onClick = onToggleComputer)
                .testTag("seat_cpu_toggle_${color.name.lowercase()}"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (isComputer && isActive) Icons.Rounded.Memory else Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(if (isComputer && isActive) R.string.cpu_label else R.string.human_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun Glossy3dPawnCanvas(
    color: PlayerColor,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawSingle3dPawn(
            cx = size.width * 0.5f,
            h = size.height,
            w = size.width,
            baseColor = color.primaryColor,
            darkColor = color.borderColor,
        )
    }
}

@Composable
private fun MultiPawnClusterIcon(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawSingle3dPawn(w * 0.24f, h * 0.92f, w * 0.46f, PlayerColor.BLUE.primaryColor, PlayerColor.BLUE.borderColor)
        drawSingle3dPawn(w * 0.76f, h * 0.92f, w * 0.46f, PlayerColor.YELLOW.primaryColor, PlayerColor.YELLOW.borderColor)
        drawSingle3dPawn(w * 0.50f, h, w * 0.54f, PlayerColor.RED.primaryColor, PlayerColor.RED.borderColor)
    }
}

private fun DrawScope.drawSingle3dPawn(
    cx: Float,
    h: Float,
    w: Float,
    baseColor: Color,
    darkColor: Color,
) {
    val lightColor = lerp(baseColor, Color.White, 0.38f)
    drawOval(
        brush = Brush.verticalGradient(listOf(baseColor, darkColor)),
        topLeft = Offset(cx - w * 0.39f, h * 0.74f),
        size = Size(w * 0.78f, h * 0.22f),
    )
    val body = Path().apply {
        moveTo(cx - w * 0.30f, h * 0.80f)
        quadraticTo(cx - w * 0.20f, h * 0.56f, cx - w * 0.13f, h * 0.38f)
        lineTo(cx + w * 0.13f, h * 0.38f)
        quadraticTo(cx + w * 0.20f, h * 0.56f, cx + w * 0.30f, h * 0.80f)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.horizontalGradient(listOf(darkColor, lightColor, baseColor, darkColor)),
    )
    drawOval(
        color = lightColor,
        topLeft = Offset(cx - w * 0.17f, h * 0.37f),
        size = Size(w * 0.34f, h * 0.06f),
    )
    val headR = w * 0.27f
    val headCenter = Offset(cx, h * 0.26f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, lightColor, baseColor, darkColor),
            center = Offset(headCenter.x - headR * 0.32f, headCenter.y - headR * 0.32f),
            radius = headR * 1.4f,
        ),
        radius = headR,
        center = headCenter,
    )
}
