package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.GamePersistence
import com.example.game.BoardEffectEvent
import com.example.game.GameState
import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.game.MersenneTwister
import com.example.game.PlayerColor
import com.example.game.StatusBanner
import com.example.game.Token
import com.example.game.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScreenDestination {
    LOBBY,
    GAME,
}

data class LobbySetupState(
    val playerCount: Int = 4,
    val activeColors: Set<PlayerColor> = PlayerColor.defaultForCount(4).toSet(),
    val playerNames: Map<PlayerColor, String> = mapOf(
        PlayerColor.RED to "Red",
        PlayerColor.GREEN to "Green",
        PlayerColor.YELLOW to "Yellow",
        PlayerColor.BLUE to "Blue",
    ),
)

data class LudoUiState(
    val destination: ScreenDestination = ScreenDestination.LOBBY,
    val lobby: LobbySetupState = LobbySetupState(),
    val activeGame: GameState? = null,
    val savedGame: GameState? = null,
    val autoMoveSingleOption: Boolean = false,
    val soundEnabled: Boolean = true,
    val showRulesSheet: Boolean = false,
    val lastCapturedNotification: String? = null,
    val boardEffect: BoardEffectEvent? = null,
)

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val persistence = GamePersistence(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)
    private val prng = MersenneTwister()

    private val _uiState = MutableStateFlow(LudoUiState())
    val uiState: StateFlow<LudoUiState> = _uiState.asStateFlow()

    private var turnActionJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = persistence.savedGameFlow.first()
            val autoMove = persistence.autoMoveFlow.first()
            val soundEnabled = persistence.soundEnabledFlow.first()
            soundManager.setEnabled(soundEnabled)
            _uiState.update {
                it.copy(
                    savedGame = saved,
                    autoMoveSingleOption = autoMove,
                    soundEnabled = soundEnabled,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }

    fun selectPlayerCount(count: Int) {
        soundManager.playClick()
        val clamped = count.coerceIn(2, 4)
        val defaults = PlayerColor.defaultForCount(clamped).toSet()
        _uiState.update { state ->
            state.copy(
                lobby = state.lobby.copy(
                    playerCount = clamped,
                    activeColors = defaults,
                )
            )
        }
    }

    fun toggleColorSeat(color: PlayerColor) {
        soundManager.playClick()
        _uiState.update { state ->
            val current = state.lobby.activeColors.toMutableSet()
            val targetCount = state.lobby.playerCount
            if (color in current) {
                if (current.size > 2) {
                    current.remove(color)
                }
            } else {
                if (current.size < targetCount) {
                    current.add(color)
                } else {
                    // Swap out the last color that isn't the newly selected one to keep count exact
                    val toRemove = PlayerColor.entries.lastOrNull { it in current && it != color }
                    if (toRemove != null) {
                        current.remove(toRemove)
                        current.add(color)
                    }
                }
            }
            state.copy(
                lobby = state.lobby.copy(
                    playerCount = current.size.coerceIn(2, 4),
                    activeColors = current,
                )
            )
        }
    }

    fun updatePlayerName(color: PlayerColor, name: String) {
        val sanitized = name.take(16)
        _uiState.update { state ->
            val updatedNames = state.lobby.playerNames.toMutableMap()
            updatedNames[color] = sanitized
            state.copy(lobby = state.lobby.copy(playerNames = updatedNames))
        }
    }

    fun startNewGame() {
        soundManager.playClick()
        turnActionJob?.cancel()
        val state = _uiState.value
        val orderedColors = PlayerColor.entries.filter { it in state.lobby.activeColors }
        val selectedPlayers = orderedColors.map { color ->
            color to (state.lobby.playerNames[color]?.trim().orEmpty().ifEmpty { color.displayName })
        }
        val newGame = LudoEngine.createNewGame(
            selectedPlayers = selectedPlayers,
            autoMoveSingleOption = state.autoMoveSingleOption,
        )
        _uiState.update {
            it.copy(
                destination = ScreenDestination.GAME,
                activeGame = newGame,
                savedGame = newGame,
                lastCapturedNotification = null,
            )
        }
        viewModelScope.launch {
            persistence.saveGame(newGame)
        }
    }

    fun resumeSavedGame() {
        soundManager.playClick()
        turnActionJob?.cancel()
        val saved = _uiState.value.savedGame ?: return
        _uiState.update {
            it.copy(
                destination = ScreenDestination.GAME,
                activeGame = saved.copy(autoMoveSingleOption = it.autoMoveSingleOption),
                lastCapturedNotification = null,
            )
        }
    }

    fun restartCurrentGame() {
        soundManager.playClick()
        turnActionJob?.cancel()
        val current = _uiState.value.activeGame ?: return
        val selectedPlayers = current.players.map { it.color to it.name }
        val freshGame = LudoEngine.createNewGame(
            selectedPlayers = selectedPlayers,
            autoMoveSingleOption = _uiState.value.autoMoveSingleOption,
        )
        _uiState.update {
            it.copy(
                activeGame = freshGame,
                savedGame = freshGame,
                lastCapturedNotification = null,
            )
        }
        viewModelScope.launch {
            persistence.saveGame(freshGame)
        }
    }

    fun returnToLobby() {
        soundManager.playClick()
        turnActionJob?.cancel()
        val current = _uiState.value.activeGame
        val stableGame = current?.let { game ->
            val stablePhase = when (game.turnPhase) {
                TurnPhase.ROLLING, TurnPhase.ANIMATING_MOVE -> TurnPhase.WAITING_FOR_ROLL
                else -> game.turnPhase
            }
            game.copy(turnPhase = stablePhase)
        }
        _uiState.update {
            it.copy(
                destination = ScreenDestination.LOBBY,
                savedGame = if (stableGame?.turnPhase == TurnPhase.GAME_OVER) null else stableGame,
            )
        }
        viewModelScope.launch {
            if (stableGame != null && stableGame.turnPhase != TurnPhase.GAME_OVER) {
                persistence.saveGame(stableGame)
            } else {
                persistence.clearSavedGame()
            }
        }
    }

    fun toggleAutoMove(enabled: Boolean) {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(
                autoMoveSingleOption = enabled,
                activeGame = state.activeGame?.copy(autoMoveSingleOption = enabled),
            )
        }
        viewModelScope.launch {
            persistence.setAutoMove(enabled)
            _uiState.value.activeGame?.let { persistence.saveGame(it) }
        }
    }

    fun toggleSound(enabled: Boolean) {
        soundManager.setEnabled(enabled)
        if (enabled) {
            soundManager.playClick()
        }
        _uiState.update { it.copy(soundEnabled = enabled) }
        viewModelScope.launch {
            persistence.setSoundEnabled(enabled)
        }
    }

    fun setShowRules(show: Boolean) {
        soundManager.playClick()
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun rollDice() {
        val currentGame = _uiState.value.activeGame ?: return
        if (currentGame.turnPhase != TurnPhase.WAITING_FOR_ROLL) return

        soundManager.playDiceRoll()
        turnActionJob?.cancel()
        turnActionJob = viewModelScope.launch {
            // Brief rolling animation cycles intermediate faces
            _uiState.update { state ->
                state.copy(
                    activeGame = currentGame.copy(
                        turnPhase = TurnPhase.ROLLING,
                        statusBanner = StatusBanner.Rolling,
                    ),
                    lastCapturedNotification = null,
                )
            }

            repeat(5) {
                delay(65L)
                val previewFace = prng.rollDice()
                _uiState.update { state ->
                    val g = state.activeGame ?: return@update state
                    state.copy(activeGame = g.copy(diceValue = previewFace))
                }
            }

            val finalRoll = prng.rollDice()
            val afterRollBase = _uiState.value.activeGame ?: return@launch
            val newSixStreak = if (finalRoll == 6) afterRollBase.consecutiveSixes + 1 else 0

            // Standard rule: 3 consecutive 6s forfeits the turn
            if (newSixStreak >= 3) {
                _uiState.update { state ->
                    state.copy(
                        activeGame = afterRollBase.copy(
                            diceValue = finalRoll,
                            consecutiveSixes = 0,
                            statusBanner = StatusBanner.ThreeSixesPenalty,
                        )
                    )
                }
                delay(900L)
                val latest = _uiState.value.activeGame ?: return@launch
                val nextIdx = LudoEngine.nextActivePlayerIndex(latest.players, latest.currentPlayerIndex)
                val passed = latest.copy(
                    currentPlayerIndex = nextIdx,
                    turnPhase = TurnPhase.WAITING_FOR_ROLL,
                    consecutiveSixes = 0,
                    statusBanner = StatusBanner.TapToRoll,
                )
                updateAndPersist(passed)
                return@launch
            }

            val legalIds = LudoEngine.legalTokenIds(afterRollBase.currentPlayer, finalRoll)
            if (legalIds.isEmpty()) {
                _uiState.update { state ->
                    state.copy(
                        activeGame = afterRollBase.copy(
                            diceValue = finalRoll,
                            consecutiveSixes = newSixStreak,
                            statusBanner = StatusBanner.NoMovesPassing,
                        )
                    )
                }
                delay(750L)
                val latest = _uiState.value.activeGame ?: return@launch
                val nextIdx = LudoEngine.nextActivePlayerIndex(latest.players, latest.currentPlayerIndex)
                val passed = latest.copy(
                    currentPlayerIndex = nextIdx,
                    turnPhase = TurnPhase.WAITING_FOR_ROLL,
                    consecutiveSixes = 0,
                    statusBanner = StatusBanner.TapToRoll,
                )
                updateAndPersist(passed)
                return@launch
            }

            val selectingState = afterRollBase.copy(
                diceValue = finalRoll,
                turnPhase = TurnPhase.SELECTING_TOKEN,
                consecutiveSixes = newSixStreak,
                statusBanner = StatusBanner.SelectPawn(legalIds.size),
            )
            updateAndPersist(selectingState)

            if (selectingState.autoMoveSingleOption && LudoEngine.hasSingleEffectiveChoice(selectingState)) {
                delay(260L)
                animateAndResolveMove(legalIds.first())
            }
        }
    }

    fun onTokenTapped(tokenId: Int) {
        val currentGame = _uiState.value.activeGame ?: return
        if (currentGame.turnPhase != TurnPhase.SELECTING_TOKEN) return
        val legalIds = LudoEngine.legalTokenIds(currentGame)
        if (tokenId !in legalIds) return

        soundManager.playClick()
        turnActionJob?.cancel()
        turnActionJob = viewModelScope.launch {
            animateAndResolveMove(tokenId)
        }
    }

    private suspend fun animateAndResolveMove(tokenId: Int) {
        val startState = _uiState.value.activeGame ?: return
        val mover = startState.currentPlayer
        val token = mover.tokens.firstOrNull { it.id == tokenId } ?: return
        if (!LudoEngine.canTokenMove(token, startState.diceValue)) return

        _uiState.update { state ->
            state.copy(activeGame = startState.copy(turnPhase = TurnPhase.ANIMATING_MOVE))
        }

        val targetProgress = LudoEngine.targetProgressForMove(token, startState.diceValue)
        if (token.isInYard) {
            soundManager.playPawnHop(0)
            // Update progress to start cell (0) immediately so LudoBoard glides the pawn out of the yard
            _uiState.update { state ->
                val g = state.activeGame ?: return@update state
                val updatedPlayers = g.players.mapIndexed { idx, p ->
                    if (idx == g.currentPlayerIndex) {
                        p.copy(tokens = p.tokens.map { t ->
                            if (t.id == tokenId) t.copy(progress = 0) else t
                        })
                    } else p
                }
                state.copy(activeGame = g.copy(players = updatedPlayers))
            }
            delay(360L)
        } else {
            // Hop step-by-step along every square up to and including targetProgress
            var hopIndex = 0
            for (step in (token.progress + 1)..targetProgress) {
                soundManager.playPawnHop(hopIndex++)
                _uiState.update { state ->
                    val g = state.activeGame ?: return@update state
                    val updatedPlayers = g.players.mapIndexed { idx, p ->
                        if (idx == g.currentPlayerIndex) {
                            p.copy(tokens = p.tokens.map { t ->
                                if (t.id == tokenId) t.copy(progress = step) else t
                            })
                        } else p
                    }
                    state.copy(activeGame = g.copy(players = updatedPlayers))
                }
                delay(155L)
            }
        }

        // Resolve final state from original startState so LudoEngine handles captures & bonus turns cleanly
        val outcome = LudoEngine.resolveMove(startState, tokenId)
        val movedToken = outcome.updatedState.players[startState.currentPlayerIndex].tokens.first { it.id == tokenId }
        val (landingRow, landingCol) = LudoBoardGeometry.tokenCenter(movedToken)

        val effect: BoardEffectEvent? = when {
            outcome.capturedColors.isNotEmpty() -> {
                soundManager.playCapture()
                BoardEffectEvent.CaptureBurst(
                    id = System.nanoTime(),
                    gridRow = landingRow,
                    gridCol = landingCol,
                    attackerColor = mover.color,
                    victimColors = outcome.capturedColors,
                )
            }
            outcome.reachedHome -> {
                soundManager.playHomeChime()
                BoardEffectEvent.HomeScoreBurst(
                    id = System.nanoTime(),
                    gridRow = landingRow,
                    gridCol = landingCol,
                    color = mover.color,
                )
            }
            else -> null
        }

        val captureNote = if (outcome.capturedColors.isNotEmpty()) {
            val names = outcome.capturedColors.joinToString(", ") { it.displayName }
            "Knocked $names back to yard!"
        } else {
            null
        }
        _uiState.update { state ->
            state.copy(
                activeGame = outcome.updatedState,
                savedGame = if (outcome.updatedState.turnPhase == TurnPhase.GAME_OVER) null else outcome.updatedState,
                lastCapturedNotification = captureNote,
                boardEffect = effect,
            )
        }
        if (outcome.updatedState.turnPhase == TurnPhase.GAME_OVER) {
            persistence.clearSavedGame()
            delay(170L)
            soundManager.playHomeChime()
            delay(190L)
            soundManager.playHomeChime()
        } else {
            persistence.saveGame(outcome.updatedState)
        }
    }

    private suspend fun updateAndPersist(newState: GameState) {
        _uiState.update {
            it.copy(
                activeGame = newState,
                savedGame = newState,
            )
        }
        persistence.saveGame(newState)
    }
}
