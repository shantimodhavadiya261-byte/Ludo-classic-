package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LudoViewModel
import com.example.ui.ScreenDestination
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.LudoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LudoTheme {
                val viewModel: LudoViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                AnimatedContent(
                    targetState = uiState.destination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition",
                ) { destination ->
                    when (destination) {
                        ScreenDestination.LOBBY -> {
                            LobbyScreen(
                                uiState = uiState,
                                onOpenModeFromHome = viewModel::openModeFromHome,
                                onOpenSelectGameFromHome = viewModel::openSelectGameFromHome,
                                onBackToHome = viewModel::backToHome,
                                onUpdateProfileName = viewModel::updateProfileName,
                                onClaimDailyBonus = viewModel::claimDailyBonus,
                                onPurchaseOrEquipStoreItem = viewModel::purchaseOrEquipStoreItem,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectOneKillStartPawnsOut = viewModel::selectOneKillStartPawnsOut,
                                onNextToMatchSetup = viewModel::goToMatchSetup,
                                onBackToSelectGame = viewModel::backToSelectGame,
                                onNextToPlayerSeats = viewModel::goToPlayerSeats,
                                onBackToMatchSetup = viewModel::backToMatchSetup,
                                onSelectVsComputerHumans = viewModel::selectVsComputerHumans,
                                onSelectVsComputerBots = viewModel::selectVsComputerBots,
                                onSelectAiDifficulty = viewModel::selectAiDifficulty,
                                onToggleSeatComputer = viewModel::toggleSeatComputer,
                                onSelectPlayerCount = viewModel::selectPlayerCount,
                                onToggleColorSeat = viewModel::toggleColorSeat,
                                onUpdatePlayerName = viewModel::updatePlayerName,
                                onToggleAutoMove = viewModel::toggleAutoMove,
                                onToggleSound = viewModel::toggleSound,
                                onResumeGame = viewModel::resumeSavedGame,
                                onStartNewGame = viewModel::startNewGame,
                                onOpenRules = { viewModel.setShowRules(true) },
                            )
                        }
                        ScreenDestination.GAME -> {
                            val activeGame = uiState.activeGame
                            if (activeGame != null) {
                                GameScreen(
                                    gameState = activeGame,
                                    captureMessage = uiState.lastCapturedNotification,
                                    boardEffect = uiState.boardEffect,
                                    soundEnabled = uiState.soundEnabled,
                                    onRollDice = viewModel::rollDice,
                                    onTokenTap = viewModel::onTokenTapped,
                                    onToggleAutoMove = viewModel::toggleAutoMove,
                                    onToggleSound = viewModel::toggleSound,
                                    onRestartMatch = viewModel::restartCurrentGame,
                                    onReturnToLobby = viewModel::returnToLobby,
                                    onOpenRules = { viewModel.setShowRules(true) },
                                )
                            }
                        }
                    }
                }

                if (uiState.showRulesSheet) {
                    RulesBottomSheet(
                        onDismiss = { viewModel.setShowRules(false) }
                    )
                }
            }
        }
    }
}
