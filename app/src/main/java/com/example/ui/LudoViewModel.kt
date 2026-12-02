package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.GamePersistence
import com.example.data.PlayerProfileState
import com.example.game.AiDifficulty
import com.example.game.BoardEffectEvent
import com.example.game.GameCategory
import com.example.game.GameState
import com.example.game.LudoAi
import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.game.MatchMode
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

enum class LobbyStep {
    HOME,
    SELECT_GAME,
    MATCH_SETUP,
    PLAYER_SEATS,
}

data class LobbySetupState(
    val step: LobbyStep = LobbyStep.HOME,
    val selectedCategory: GameCategory = GameCategory.CLASSIC,
    val oneKillStartPawnsOut: Int = 0,
    val matchMode: MatchMode = MatchMode.COMPUTER,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val vsComputerHumanCount: Int = 1,
    val vsComputerBotCount: Int = 1,
    val playerCount: Int = 2,
    val activeColors: Set<PlayerColor> = setOf(PlayerColor.BLUE, PlayerColor.GREEN),
    val computerColors: Set<PlayerColor> = setOf(PlayerColor.GREEN),
    val playerNames: Map<PlayerColor, String> = mapOf(
        PlayerColor.BLUE to "You",
        PlayerColor.RED to "Red",
        PlayerColor.GREEN to "Computer",
        PlayerColor.YELLOW to "Yellow",
    ),
)

data class LudoUiState(
    val destination: ScreenDestination = ScreenDestination.LOBBY,
    val lobby: LobbySetupState = LobbySetupState(),
    val profile: PlayerProfileState = PlayerProfileState(),
    val activeGame: GameState? = null,
    val savedGame: GameState? = null,
    val autoMoveSingleOption: Boolean = false,
    val soundEnabled: Boolean = true,
    val showRulesSheet: Boolean = false,
    val lastCapturedNotification: String? = null,
    val boardEffect: BoardEffectEvent? = null,
) {
    val isDailyBonusAvailable: Boolean
        get() = currentEpochDay() > profile.lastDailyBonusEpochDay
}

private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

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
            val profile = persistence.profileFlow.first()
            soundManager.setEnabled(soundEnabled)
            _uiState.update {
                it.copy(
                    profile = profile,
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

    fun selectCategory(category: GameCategory) {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(selectedCategory = category))
        }
    }

    fun selectOneKillStartPawnsOut(count: Int) {
        soundManager.playClick()
        val clamped = count.coerceIn(0, 2)
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(oneKillStartPawnsOut = clamped))
        }
    }

    fun goToMatchSetup() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.MATCH_SETUP))
        }
    }

    fun openModeFromHome(mode: MatchMode) {
        selectMatchMode(mode)
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.SELECT_GAME))
        }
    }

    fun openSelectGameFromHome() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.SELECT_GAME))
        }
    }

    fun backToHome() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.HOME))
        }
    }

    fun updateProfileName(newName: String) {
        val cleaned = newName.trim().take(14).ifEmpty { "Player123" }
        soundManager.playClick()
        val updated = _uiState.value.profile.copy(playerName = cleaned)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { persistence.saveProfile(updated) }
    }

    fun claimDailyBonus() {
        val state = _uiState.value
        val today = currentEpochDay()
        if (today <= state.profile.lastDailyBonusEpochDay) return
        soundManager.playHomeChime()
        val updated = state.profile.copy(
            coins = state.profile.coins + 500,
            stars = state.profile.stars + 50,
            lastDailyBonusEpochDay = today,
        )
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { persistence.saveProfile(updated) }
    }

    fun purchaseOrEquipStoreItem(itemId: String, title: String, cost: Int) {
        val current = _uiState.value.profile
        val updated = if (itemId in current.unlockedItems) {
            soundManager.playClick()
            current.copy(equippedTitle = title)
        } else if (current.coins >= cost) {
            soundManager.playHomeChime()
            current.copy(
                coins = current.coins - cost,
                unlockedItems = current.unlockedItems + itemId,
                equippedTitle = title,
            )
        } else {
            return
        }
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { persistence.saveProfile(updated) }
    }

    fun backToSelectGame() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.SELECT_GAME))
        }
    }

    fun goToPlayerSeats() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.PLAYER_SEATS))
        }
    }

    fun backToMatchSetup() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(step = LobbyStep.MATCH_SETUP))
        }
    }

    fun selectMatchMode(mode: MatchMode) {
        soundManager.playClick()
        _uiState.update { state ->
            val currentLobby = state.lobby
            val updatedLobby = when (mode) {
                MatchMode.FRIENDS -> {
                    val count = currentLobby.playerCount.coerceIn(2, 4)
                    val colors = PlayerColor.defaultForCount(count).toSet()
                    currentLobby.copy(
                        matchMode = mode,
                        playerCount = count,
                        activeColors = colors,
                        computerColors = emptySet(),
                        playerNames = defaultNamesForMode(mode, colors, emptySet()),
                    )
                }
                MatchMode.TEAM_UP -> {
                    val colors = PlayerColor.entries.toSet()
                    val computers = setOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
                    currentLobby.copy(
                        matchMode = mode,
                        playerCount = 4,
                        activeColors = colors,
                        computerColors = computers,
                        playerNames = defaultNamesForMode(mode, colors, computers),
                    )
                }
                MatchMode.COMPUTER -> {
                    val humans = currentLobby.vsComputerHumanCount.coerceIn(1, 3)
                    val bots = currentLobby.vsComputerBotCount.coerceIn(1, 4 - humans)
                    buildComputerSetup(currentLobby, humans, bots)
                }
                MatchMode.PASS_AND_PLAY -> {
                    val count = currentLobby.playerCount.coerceIn(2, 4)
                    val colors = PlayerColor.defaultForCount(count).toSet()
                    currentLobby.copy(
                        matchMode = mode,
                        playerCount = count,
                        activeColors = colors,
                        computerColors = emptySet(),
                        playerNames = defaultNamesForMode(mode, colors, emptySet()),
                    )
                }
            }
            state.copy(lobby = updatedLobby)
        }
    }

    fun selectVsComputerHumans(humans: Int) {
        soundManager.playClick()
        val clampedHumans = humans.coerceIn(1, 3)
        _uiState.update { state ->
            val currentLobby = state.lobby
            val adjustedBots = currentLobby.vsComputerBotCount.coerceIn(1, 4 - clampedHumans)
            state.copy(
                lobby = buildComputerSetup(currentLobby, clampedHumans, adjustedBots)
            )
        }
    }

    fun selectVsComputerBots(bots: Int) {
        soundManager.playClick()
        val clampedBots = bots.coerceIn(1, 3)
        _uiState.update { state ->
            val currentLobby = state.lobby
            val adjustedHumans = currentLobby.vsComputerHumanCount.coerceIn(1, 4 - clampedBots)
            state.copy(
                lobby = buildComputerSetup(currentLobby, adjustedHumans, clampedBots)
            )
        }
    }

    private fun buildComputerSetup(
        lobby: LobbySetupState,
        humans: Int,
        bots: Int,
    ): LobbySetupState {
        val total = (humans + bots).coerceIn(2, 4)
        val orderedActive = PlayerColor.defaultForCount(total)
        val activeSet = orderedActive.toSet()
        val computerSet = orderedActive.drop(humans).take(bots).toSet()
        return lobby.copy(
            matchMode = MatchMode.COMPUTER,
            vsComputerHumanCount = humans,
            vsComputerBotCount = bots,
            playerCount = total,
            activeColors = activeSet,
            computerColors = computerSet,
            playerNames = defaultNamesForMode(MatchMode.COMPUTER, activeSet, computerSet),
        )
    }

    fun selectAiDifficulty(difficulty: AiDifficulty) {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(lobby = state.lobby.copy(aiDifficulty = difficulty))
        }
    }

    fun toggleSeatComputer(color: PlayerColor) {
        soundManager.playClick()
        _uiState.update { state ->
            val active = state.lobby.activeColors
            if (color !in active) return@update state
            val nextComputers = state.lobby.computerColors.toMutableSet()
            if (color in nextComputers) {
                if (state.lobby.matchMode == MatchMode.COMPUTER && nextComputers.size <= 1) {
                    return@update state
                }
                nextComputers.remove(color)
            } else {
                // Keep at least 1 human player in active seats
                val remainingHumans = active.count { it !in nextComputers && it != color }
                if (remainingHumans >= 1) {
                    nextComputers.add(color)
                }
            }
            val humanCount = active.count { it !in nextComputers }.coerceIn(1, 3)
            val botCount = nextComputers.size.coerceIn(1, 3)
            state.copy(
                lobby = state.lobby.copy(
                    computerColors = nextComputers,
                    vsComputerHumanCount = if (state.lobby.matchMode == MatchMode.COMPUTER) humanCount else state.lobby.vsComputerHumanCount,
                    vsComputerBotCount = if (state.lobby.matchMode == MatchMode.COMPUTER) botCount else state.lobby.vsComputerBotCount,
                    playerNames = defaultNamesForMode(state.lobby.matchMode, active, nextComputers),
                )
            )
        }
    }

    private fun defaultNamesForMode(
        mode: MatchMode,
        active: Set<PlayerColor>,
        computers: Set<PlayerColor>,
    ): Map<PlayerColor, String> {
        val humans = PlayerColor.entries.filter { it in active && it !in computers }
        val cpus = PlayerColor.entries.filter { it in active && it in computers }
        return PlayerColor.entries.associateWith { color ->
            when {
                color in cpus -> when {
                    mode == MatchMode.TEAM_UP && color == PlayerColor.GREEN -> "Ally CPU"
                    cpus.size == 1 -> "Computer"
                    else -> "CPU ${color.displayName}"
                }
                color in humans -> when {
                    mode == MatchMode.FRIENDS -> "Friend ${humans.indexOf(color) + 1}"
                    mode == MatchMode.TEAM_UP -> if (humans.size == 1) "You" else "Player ${humans.indexOf(color) + 1}"
                    computers.isEmpty() -> color.displayName
                    humans.size == 1 -> "You"
                    else -> "Human ${humans.indexOf(color) + 1}"
                }
                else -> color.displayName
            }
        }
    }

    fun selectPlayerCount(count: Int) {
        soundManager.playClick()
        val clamped = count.coerceIn(2, 4)
        val defaults = PlayerColor.defaultForCount(clamped).toSet()
        _uiState.update { state ->
            val currentMode = if (state.lobby.matchMode == MatchMode.FRIENDS) MatchMode.FRIENDS else MatchMode.PASS_AND_PLAY
            val nextComputers = state.lobby.computerColors.intersect(defaults)
            state.copy(
                lobby = state.lobby.copy(
                    matchMode = currentMode,
                    playerCount = clamped,
                    activeColors = defaults,
                    computerColors = nextComputers,
                    playerNames = defaultNamesForMode(currentMode, defaults, nextComputers),
                )
            )
        }
    }

    fun toggleColorSeat(color: PlayerColor) {
        soundManager.playClick()
        _uiState.update { state ->
            if (state.lobby.matchMode == MatchMode.TEAM_UP) return@update state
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
                    val toRemove = PlayerColor.entries.lastOrNull { it in current && it != color }
                    if (toRemove != null) {
                        current.remove(toRemove)
                        current.add(color)
                    }
                }
            }
            val nextComputers = state.lobby.computerColors.intersect(current).toMutableSet()
            if (current.none { it !in nextComputers } && nextComputers.isNotEmpty()) {
                nextComputers.remove(current.first())
            }
            state.copy(
                lobby = state.lobby.copy(
                    playerCount = current.size.coerceIn(2, 4),
                    activeColors = current,
                    computerColors = nextComputers,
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
        val activeComputers = state.lobby.computerColors.intersect(state.lobby.activeColors)
        val newGame = LudoEngine.createNewGame(
            selectedPlayers = selectedPlayers,
            autoMoveSingleOption = state.autoMoveSingleOption,
            category = state.lobby.selectedCategory,
            oneKillStartPawnsOut = state.lobby.oneKillStartPawnsOut,
            computerColors = activeComputers,
            aiDifficulty = state.lobby.aiDifficulty,
            isTeamUp = state.lobby.matchMode.isTeamUp,
        )
        val updatedProfile = state.profile.copy(matchesPlayed = state.profile.matchesPlayed + 1)
        _uiState.update {
            it.copy(
                destination = ScreenDestination.GAME,
                lobby = it.lobby.copy(step = LobbyStep.HOME),
                profile = updatedProfile,
                activeGame = newGame,
                savedGame = newGame,
                lastCapturedNotification = null,
            )
        }
        viewModelScope.launch {
            persistence.saveGame(newGame)
            persistence.saveProfile(updatedProfile)
        }
        maybeScheduleComputerTurn()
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
        maybeScheduleComputerTurn()
    }

    fun restartCurrentGame() {
        soundManager.playClick()
        turnActionJob?.cancel()
        val current = _uiState.value.activeGame ?: return
        val selectedPlayers = current.players.map { it.color to it.name }
        val activeComputers = current.players.filter { it.isComputer }.map { it.color }.toSet()
        val freshGame = LudoEngine.createNewGame(
            selectedPlayers = selectedPlayers,
            autoMoveSingleOption = _uiState.value.autoMoveSingleOption,
            category = current.category,
            oneKillStartPawnsOut = current.oneKillStartPawnsOut,
            computerColors = activeComputers,
            aiDifficulty = current.aiDifficulty,
            isTeamUp = current.isTeamUp,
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
        maybeScheduleComputerTurn()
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
                lobby = it.lobby.copy(step = LobbyStep.HOME),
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
        if (currentGame.currentPlayer.isComputer) return

        turnActionJob?.cancel()
        turnActionJob = viewModelScope.launch {
            runRollSequenceAndContinueComputerTurns()
        }
    }

    private fun maybeScheduleComputerTurn() {
        val game = _uiState.value.activeGame ?: return
        if (game.turnPhase == TurnPhase.GAME_OVER) return
        if (!game.currentPlayer.isComputer) return

        turnActionJob?.cancel()
        turnActionJob = viewModelScope.launch {
            if (game.turnPhase == TurnPhase.SELECTING_TOKEN) {
                delay(aiThinkDelayMs(game.aiDifficulty))
                val latest = _uiState.value.activeGame ?: return@launch
                if (latest.turnPhase == TurnPhase.SELECTING_TOKEN && latest.currentPlayer.isComputer) {
                    val chosen = LudoAi.chooseTokenId(latest, latest.aiDifficulty)
                    animateAndResolveMove(chosen)
                }
            }
            continueComputerTurnsLoop()
        }
    }

    private suspend fun continueComputerTurnsLoop() {
        while (true) {
            val game = _uiState.value.activeGame ?: break
            if (game.turnPhase != TurnPhase.WAITING_FOR_ROLL) break
            if (!game.currentPlayer.isComputer) break
            delay(560L)
            runSingleRollAndResolveIfAi()
        }
    }

    private suspend fun runRollSequenceAndContinueComputerTurns() {
        runSingleRollAndResolveIfAi()
        continueComputerTurnsLoop()
    }

    private suspend fun runSingleRollAndResolveIfAi() {
        val currentGame = _uiState.value.activeGame ?: return
        if (currentGame.turnPhase != TurnPhase.WAITING_FOR_ROLL) return

        soundManager.playDiceRoll()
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
        val afterRollBase = _uiState.value.activeGame ?: return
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
            val latest = _uiState.value.activeGame ?: return
            val nextIdx = LudoEngine.nextActivePlayerIndex(latest.players, latest.currentPlayerIndex, latest.category)
            val passed = latest.copy(
                currentPlayerIndex = nextIdx,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                consecutiveSixes = 0,
                statusBanner = StatusBanner.TapToRoll,
            )
            updateAndPersist(passed)
            return
        }

        val legalIds = LudoEngine.legalTokenIds(afterRollBase.currentPlayer, finalRoll, afterRollBase.category)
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
            val latest = _uiState.value.activeGame ?: return
            val nextIdx = LudoEngine.nextActivePlayerIndex(latest.players, latest.currentPlayerIndex, latest.category)
            val passed = latest.copy(
                currentPlayerIndex = nextIdx,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                consecutiveSixes = 0,
                statusBanner = StatusBanner.TapToRoll,
            )
            updateAndPersist(passed)
            return
        }

        val selectingState = afterRollBase.copy(
            diceValue = finalRoll,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            consecutiveSixes = newSixStreak,
            statusBanner = StatusBanner.SelectPawn(legalIds.size),
        )
        updateAndPersist(selectingState)

        if (selectingState.currentPlayer.isComputer) {
            delay(aiThinkDelayMs(selectingState.aiDifficulty))
            val latest = _uiState.value.activeGame ?: return
            if (latest.turnPhase == TurnPhase.SELECTING_TOKEN && latest.currentPlayer.isComputer) {
                val chosenTokenId = LudoAi.chooseTokenId(latest, latest.aiDifficulty)
                animateAndResolveMove(chosenTokenId)
            }
        } else if (selectingState.autoMoveSingleOption && LudoEngine.hasSingleEffectiveChoice(selectingState)) {
            delay(260L)
            animateAndResolveMove(legalIds.first())
        }
    }

    private fun aiThinkDelayMs(difficulty: AiDifficulty): Long = when (difficulty) {
        AiDifficulty.EASY -> 480L
        AiDifficulty.MEDIUM -> 580L
        AiDifficulty.HARD -> 680L
    }

    fun onTokenTapped(tokenId: Int) {
        val currentGame = _uiState.value.activeGame ?: return
        if (currentGame.turnPhase != TurnPhase.SELECTING_TOKEN) return
        if (currentGame.currentPlayer.isComputer) return
        val legalIds = LudoEngine.legalTokenIds(currentGame)
        if (tokenId !in legalIds) return

        soundManager.playClick()
        turnActionJob?.cancel()
        turnActionJob = viewModelScope.launch {
            animateAndResolveMove(tokenId)
            continueComputerTurnsLoop()
        }
    }

    private suspend fun animateAndResolveMove(tokenId: Int) {
        val startState = _uiState.value.activeGame ?: return
        val mover = startState.currentPlayer
        val token = mover.tokens.firstOrNull { it.id == tokenId } ?: return
        if (!LudoEngine.canTokenMove(token, startState.diceValue, startState.category)) return

        _uiState.update { state ->
            state.copy(activeGame = startState.copy(turnPhase = TurnPhase.ANIMATING_MOVE))
        }

        val targetProgress = LudoEngine.targetProgressForMove(token, startState.diceValue, startState.category)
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
            outcome.maskCrackedColors.isNotEmpty() -> {
                soundManager.playCapture()
                BoardEffectEvent.CaptureBurst(
                    id = System.nanoTime(),
                    gridRow = landingRow,
                    gridCol = landingCol,
                    attackerColor = mover.color,
                    victimColors = outcome.maskCrackedColors,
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

        val captureNote = when {
            outcome.capturedColors.isNotEmpty() -> {
                val names = outcome.capturedColors.joinToString(", ") { it.displayName }
                "Knocked $names back to yard!"
            }
            outcome.maskCrackedColors.isNotEmpty() -> {
                val names = outcome.maskCrackedColors.joinToString(", ") { it.displayName }
                "Cracked $names\u2019s protective mask!"
            }
            else -> null
        }
        val currentProfile = _uiState.value.profile
        val humanCaptureCount = if (!mover.isComputer) outcome.capturedColors.size else 0
        val humanWon = outcome.updatedState.turnPhase == TurnPhase.GAME_OVER &&
            outcome.updatedState.winner?.isComputer == false
        val updatedProfile = currentProfile.copy(
            capturesMade = currentProfile.capturesMade + humanCaptureCount,
            matchesWon = currentProfile.matchesWon + if (humanWon) 1 else 0,
            coins = currentProfile.coins + (humanCaptureCount * 25) + (if (humanWon) 250 else 0),
            stars = currentProfile.stars + (humanCaptureCount * 10) + (if (humanWon) 50 else 0),
        )
        _uiState.update { state ->
            state.copy(
                profile = updatedProfile,
                activeGame = outcome.updatedState,
                savedGame = if (outcome.updatedState.turnPhase == TurnPhase.GAME_OVER) null else outcome.updatedState,
                lastCapturedNotification = captureNote,
                boardEffect = effect,
            )
        }
        if (updatedProfile != currentProfile) {
            viewModelScope.launch { persistence.saveProfile(updatedProfile) }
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
