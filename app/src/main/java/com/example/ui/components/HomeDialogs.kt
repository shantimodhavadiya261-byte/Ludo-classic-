package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.PlayerProfileState
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaNavyDeep

enum class HomeDialogType {
    NONE,
    PROFILE,
    DAILY_BONUS,
    LEADERBOARD,
    STORE,
    ACHIEVEMENTS,
    SETTINGS,
    ONLINE_NOTICE,
}

private data class StoreCatalogItem(
    val id: String,
    val title: String,
    val description: String,
    val cost: Int,
)

private val RoyalStoreCatalog = listOf(
    StoreCatalogItem("royal_rookie", "Royal Rookie", "Starting arena title", 0),
    StoreCatalogItem("dice_knight", "Dice Knight", "Golden strategist badge", 400),
    StoreCatalogItem("crown_captain", "Crown Captain", "2v2 team commander title", 900),
    StoreCatalogItem("grand_champion", "Grand Champion", "Top royal hall title", 2000),
)

@Composable
fun HomeFeatureDialogs(
    dialogType: HomeDialogType,
    profile: PlayerProfileState,
    isDailyBonusAvailable: Boolean,
    autoMoveSingleOption: Boolean,
    soundEnabled: Boolean,
    onDismiss: () -> Unit,
    onSaveProfileName: (String) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onPurchaseOrEquipStoreItem: (itemId: String, title: String, cost: Int) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onOpenRules: () -> Unit,
    onPlayTeamUpFromOnline: () -> Unit,
    onChooseOfflineMode: () -> Unit,
) {
    if (dialogType == HomeDialogType.NONE) return

    when (dialogType) {
        HomeDialogType.PROFILE -> {
            var nameDraft by remember(profile.playerName) { mutableStateOf(profile.playerName) }
            RoyalHomeModal(
                title = stringResource(R.string.profile_title),
                icon = Icons.Rounded.Star,
                onDismiss = onDismiss,
            ) {
                Text(
                    text = "Title: ${profile.equippedTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ArenaGoldBright,
                )
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it.take(14) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.player_name_hint)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ArenaGoldBright,
                        unfocusedBorderColor = ArenaGold.copy(alpha = 0.6f),
                        focusedLabelColor = ArenaGoldBright,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_profile_name_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatBadge("Matches", profile.matchesPlayed.toString())
                    StatBadge("Wins", profile.matchesWon.toString())
                    StatBadge("Captures", profile.capturesMade.toString())
                }
                Button(
                    onClick = {
                        onSaveProfileName(nameDraft)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaGoldBright,
                        contentColor = Color(0xFF1F1500),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_profile_save_button"),
                ) {
                    Text(stringResource(R.string.save_button), fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        HomeDialogType.DAILY_BONUS -> {
            RoyalHomeModal(
                title = stringResource(R.string.daily_bonus_title),
                icon = Icons.Rounded.CardGiftcard,
                onDismiss = onDismiss,
            ) {
                Text(
                    text = stringResource(
                        if (isDailyBonusAvailable) R.string.daily_bonus_ready else R.string.daily_bonus_claimed
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onClaimDailyBonus()
                        onDismiss()
                    },
                    enabled = isDailyBonusAvailable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF28C938),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF2B3A63),
                        disabledContentColor = Color.White.copy(alpha = 0.55f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_daily_bonus_claim_button"),
                ) {
                    Text(
                        text = if (isDailyBonusAvailable) {
                            stringResource(R.string.daily_bonus_claim_btn)
                        } else {
                            "Claimed Today"
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        HomeDialogType.LEADERBOARD -> {
            val entries = remember(profile) {
                listOf(
                    Triple(profile.playerName, profile.equippedTitle, profile.stars),
                    Triple("RoyalBot", "Grand Champion", 1180),
                    Triple("DiceMaster", "Crown Captain", 960),
                    Triple("StarRunner", "Dice Knight", 740),
                ).sortedByDescending { it.third }
            }
            RoyalHomeModal(
                title = stringResource(R.string.leaderboard_title),
                icon = Icons.Rounded.EmojiEvents,
                onDismiss = onDismiss,
            ) {
                entries.forEachIndexed { idx, (name, subtitle, stars) ->
                    val isSelf = name == profile.playerName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelf) Color(0xFF1A4AB8) else Color(0xFF0A2464))
                            .border(
                                1.25.dp,
                                if (isSelf) ArenaGoldBright else ArenaGold.copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaGoldBright,
                            )
                            Column {
                                Text(
                                    text = name,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = ArenaGoldBright,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stars.toString(),
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaGoldBright,
                            )
                        }
                    }
                }
            }
        }

        HomeDialogType.STORE -> {
            RoyalHomeModal(
                title = stringResource(R.string.store_title),
                icon = Icons.Rounded.ShoppingCart,
                onDismiss = onDismiss,
            ) {
                Text(
                    text = "Balance: ${profile.coins} Coins",
                    fontWeight = FontWeight.Bold,
                    color = ArenaGoldBright,
                )
                RoyalStoreCatalog.forEach { item ->
                    val unlocked = item.id in profile.unlockedItems
                    val equipped = profile.equippedTitle == item.title
                    val canBuy = unlocked || profile.coins >= item.cost
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A2464))
                            .border(
                                1.25.dp,
                                if (equipped) ArenaGoldBright else ArenaGold.copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                item.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f),
                            )
                        }
                        Button(
                            onClick = { onPurchaseOrEquipStoreItem(item.id, item.title, item.cost) },
                            enabled = !equipped && canBuy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (unlocked) Color(0xFF1A6CE2) else ArenaGoldBright,
                                contentColor = if (unlocked) Color.White else Color(0xFF1F1500),
                            ),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = when {
                                    equipped -> "Equipped"
                                    unlocked -> "Equip"
                                    else -> "${item.cost}"
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        HomeDialogType.ACHIEVEMENTS -> {
            val milestones = remember(profile) {
                listOf(
                    Triple("First Roll", "Play at least 1 match", profile.matchesPlayed >= 1),
                    Triple("First Victory", "Win a Ludo match", profile.matchesWon >= 1),
                    Triple("Sharp Hunter", "Capture 5 opponent pawns", profile.capturesMade >= 5),
                    Triple("Coin Collector", "Reach 13,000 Coins", profile.coins >= 13000),
                )
            }
            RoyalHomeModal(
                title = stringResource(R.string.achievements_title),
                icon = Icons.Rounded.EmojiEvents,
                onDismiss = onDismiss,
            ) {
                milestones.forEach { (title, desc, done) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A2464))
                            .border(
                                1.25.dp,
                                if (done) Color(0xFF39D24D) else ArenaGold.copy(alpha = 0.4f),
                                RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                desc,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (done) Color(0xFF28C938) else Color(0xFF18316D)),
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Unlocked",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        HomeDialogType.SETTINGS -> {
            RoyalHomeModal(
                title = stringResource(R.string.settings_title),
                icon = Icons.Rounded.Settings,
                onDismiss = onDismiss,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.sound_toggle_label),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onToggleSound,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ArenaGoldBright,
                        ),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.auto_move_label),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Switch(
                        checked = autoMoveSingleOption,
                        onCheckedChange = onToggleAutoMove,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ArenaGoldBright,
                        ),
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenRules()
                    },
                    border = BorderStroke(1.5.dp, ArenaGoldBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.how_to_play_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        HomeDialogType.ONLINE_NOTICE -> {
            RoyalHomeModal(
                title = stringResource(R.string.online_notice_title),
                icon = Icons.Rounded.Public,
                onDismiss = onDismiss,
            ) {
                Text(
                    text = stringResource(R.string.online_notice_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = {
                        onDismiss()
                        onPlayTeamUpFromOnline()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF28C938),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.online_play_team_up), fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onChooseOfflineMode()
                    },
                    border = BorderStroke(1.5.dp, ArenaGoldBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.online_choose_mode),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF092058))
            .border(1.dp, ArenaGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, color = ArenaGoldBright)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
private fun RoyalHomeModal(
    title: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .metallicGoldBevelBorder(cornerRadius = 24.dp, borderWidth = 3.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0E3994),
                                ArenaNavyDeep,
                                Color(0xFF031036),
                            )
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = ArenaGoldBright,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_button),
                            tint = Color.White,
                        )
                    }
                }

                content()
            }
        }
    }
}
