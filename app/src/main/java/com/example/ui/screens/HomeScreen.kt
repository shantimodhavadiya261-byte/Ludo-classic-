package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.MatchMode
import com.example.ui.LudoUiState
import com.example.ui.components.HomeArenaBackdrop
import com.example.ui.components.HomeDialogType
import com.example.ui.components.HomeFeatureDialogs
import com.example.ui.components.HomeHeroLudoXBanner
import com.example.ui.components.PerspectiveLudoBoardShowcase
import com.example.ui.components.metallicGoldBevelBorder
import com.example.ui.theme.ArenaGoldBright
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: LudoUiState,
    onSelectMode: (MatchMode) -> Unit,
    onOpenSelectGame: () -> Unit,
    onResumeGame: () -> Unit,
    onOpenRules: () -> Unit,
    onUpdateProfileName: (String) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onPurchaseOrEquipStoreItem: (String, String, Int) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeDialog by remember { mutableStateOf(HomeDialogType.NONE) }
    val formattedCoins = remember(uiState.profile.coins) {
        NumberFormat.getNumberInstance(Locale.US).format(uiState.profile.coins)
    }

    Box(modifier = modifier.fillMaxSize()) {
        HomeArenaBackdrop()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                HomeBottomNavBar(
                    onStoreClick = { activeDialog = HomeDialogType.STORE },
                    onAchievementsClick = { activeDialog = HomeDialogType.ACHIEVEMENTS },
                    onSettingsClick = { activeDialog = HomeDialogType.SETTINGS },
                    onMoreClick = onOpenRules,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HomeTopStatusBar(
                        playerName = uiState.profile.playerName,
                        stars = uiState.profile.stars,
                        formattedCoins = formattedCoins,
                        onProfileClick = { activeDialog = HomeDialogType.PROFILE },
                        onCoinsClick = {
                            activeDialog = if (uiState.isDailyBonusAvailable) {
                                HomeDialogType.DAILY_BONUS
                            } else {
                                HomeDialogType.STORE
                            }
                        },
                        onSettingsClick = { activeDialog = HomeDialogType.SETTINGS },
                    )

                    // Hero LudoX emblem flanked by Leader Board (left) and Daily Bonus (right)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        HomeHeroLudoXBanner(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 42.dp),
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 4.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClick = { activeDialog = HomeDialogType.LEADERBOARD },
                                )
                                .testTag("home_leaderboard_button"),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home_badge_leaderboard),
                                contentDescription = stringResource(R.string.leaderboard_title),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .width(64.dp)
                                    .aspectRatio(166f / 152f),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClick = { activeDialog = HomeDialogType.DAILY_BONUS },
                                )
                                .testTag("home_daily_bonus_button"),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home_badge_daily_bonus),
                                contentDescription = stringResource(R.string.daily_bonus_title),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .width(56.dp)
                                    .aspectRatio(134f / 164f),
                            )
                            if (uiState.isDailyBonusAvailable) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF39E649))
                                        .border(1.5.dp, Color.White, CircleShape),
                                )
                            }
                        }
                    }

                    // 2x2 Mode Selection Cards using exact uploaded card artwork
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home_card_online),
                                contentDescription = stringResource(R.string.home_mode_online),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .weight(513f)
                                    .aspectRatio(513f / 204f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { activeDialog = HomeDialogType.ONLINE_NOTICE },
                                    )
                                    .testTag("home_mode_online"),
                            )

                            Image(
                                painter = painterResource(id = R.drawable.home_card_friends),
                                contentDescription = stringResource(R.string.home_mode_friends),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .weight(445f)
                                    .aspectRatio(445f / 258f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { onSelectMode(MatchMode.FRIENDS) },
                                    )
                                    .testTag("home_mode_friends"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home_card_computer),
                                contentDescription = stringResource(R.string.home_mode_computer),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .weight(513f)
                                    .aspectRatio(513f / 220f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { onSelectMode(MatchMode.COMPUTER) },
                                    )
                                    .testTag("home_mode_computer"),
                            )

                            Image(
                                painter = painterResource(id = R.drawable.home_card_pass_play),
                                contentDescription = stringResource(R.string.home_mode_pass_play),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .weight(445f)
                                    .aspectRatio(445f / 196f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { onSelectMode(MatchMode.PASS_AND_PLAY) },
                                    )
                                    .testTag("home_mode_pass_and_play"),
                            )
                        }
                    }

                    // Resume saved match pill when an active match is saved
                    AnimatedVisibility(visible = uiState.savedGame != null) {
                        uiState.savedGame?.let { saved ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .metallicGoldBevelBorder(cornerRadius = 24.dp, borderWidth = 2.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF0B2C78),
                                                Color(0xFF1547AF),
                                                Color(0xFF0B2C78),
                                            )
                                        )
                                    )
                                    .clickable(onClick = onResumeGame)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("home_resume_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF28C938))
                                            .border(1.5.dp, ArenaGoldBright, CircleShape),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = stringResource(R.string.resume_match_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = "${saved.category.title} • ${saved.currentPlayer.name}'s turn",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaGoldBright,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.resume_match_title),
                                    tint = ArenaGoldBright,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f, fill = false))

                    PerspectiveLudoBoardShowcase()
                }
            }
        }

        HomeFeatureDialogs(
            dialogType = activeDialog,
            profile = uiState.profile,
            isDailyBonusAvailable = uiState.isDailyBonusAvailable,
            autoMoveSingleOption = uiState.autoMoveSingleOption,
            soundEnabled = uiState.soundEnabled,
            onDismiss = { activeDialog = HomeDialogType.NONE },
            onSaveProfileName = onUpdateProfileName,
            onClaimDailyBonus = onClaimDailyBonus,
            onPurchaseOrEquipStoreItem = onPurchaseOrEquipStoreItem,
            onToggleAutoMove = onToggleAutoMove,
            onToggleSound = onToggleSound,
            onOpenRules = onOpenRules,
            onPlayTeamUpFromOnline = { onSelectMode(MatchMode.TEAM_UP) },
            onChooseOfflineMode = onOpenSelectGame,
        )
    }
}

@Composable
private fun HomeTopStatusBar(
    playerName: String,
    stars: Int,
    formattedCoins: String,
    onProfileClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Profile capsule with cropped avatar artwork + live name & stars
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .metallicGoldBevelBorder(cornerRadius = 26.dp, borderWidth = 2.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0A2464), Color(0xFF061642))
                    )
                )
                .clickable(role = Role.Button, onClick = onProfileClick)
                .padding(start = 3.dp, end = 14.dp, top = 2.dp, bottom = 2.dp)
                .testTag("home_profile_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.home_avatar),
                contentDescription = stringResource(R.string.profile_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
            )
            Column {
                Text(
                    text = playerName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ArenaGoldBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stars.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArenaGoldBright,
                    )
                }
            }
        }

        // Coins pill + Settings button using cropped artwork
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .metallicGoldBevelBorder(cornerRadius = 22.dp, borderWidth = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0C2B74), Color(0xFF051644))
                        )
                    )
                    .clickable(role = Role.Button, onClick = onCoinsClick)
                    .padding(horizontal = 4.dp, vertical = 3.dp)
                    .testTag("home_coins_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_coin_icon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                )
                Text(
                    text = formattedCoins,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Image(
                    painter = painterResource(id = R.drawable.home_plus_icon),
                    contentDescription = "Get coins",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                )
            }

            Image(
                painter = painterResource(id = R.drawable.home_settings_btn),
                contentDescription = stringResource(R.string.home_nav_settings),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onSettingsClick)
                    .testTag("home_settings_top_button"),
            )
        }
    }
}

@Composable
private fun HomeBottomNavBar(
    onStoreClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF030E2E))
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .aspectRatio(1024f / 206f),
        ) {
            Image(
                painter = painterResource(id = R.drawable.home_bottom_bar),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize(),
            )

            Row(modifier = Modifier.matchParentSize()) {
                val storeLabel = stringResource(R.string.home_nav_store)
                val achievementsLabel = stringResource(R.string.home_nav_achievements)
                val settingsLabel = stringResource(R.string.home_nav_settings)
                val moreLabel = stringResource(R.string.home_nav_more)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .semantics {
                            role = Role.Button
                            contentDescription = storeLabel
                        }
                        .clickable(onClick = onStoreClick)
                        .testTag("home_nav_store"),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .semantics {
                            role = Role.Button
                            contentDescription = achievementsLabel
                        }
                        .clickable(onClick = onAchievementsClick)
                        .testTag("home_nav_achievements"),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .semantics {
                            role = Role.Button
                            contentDescription = settingsLabel
                        }
                        .clickable(onClick = onSettingsClick)
                        .testTag("home_nav_settings"),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .semantics {
                            role = Role.Button
                            contentDescription = moreLabel
                        }
                        .clickable(onClick = onMoreClick)
                        .testTag("home_nav_more"),
                )
            }
        }
    }
}
