package com.example.game

data class MoveOutcome(
    val updatedState: GameState,
    val capturedColors: List<PlayerColor>,
    val maskCrackedColors: List<PlayerColor> = emptyList(),
    val reachedHome: Boolean,
    val bonusRollEarned: Boolean,
)

object LudoEngine {

    fun createNewGame(
        selectedPlayers: List<Pair<PlayerColor, String>>,
        autoMoveSingleOption: Boolean = false,
        category: GameCategory = GameCategory.CLASSIC,
        oneKillStartPawnsOut: Int = 0,
        computerColors: Set<PlayerColor> = emptySet(),
        aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
        isTeamUp: Boolean = false,
    ): GameState {
        val sanitizedOneKillOut = oneKillStartPawnsOut.coerceIn(0, 2)
        val startOutCount = when (category) {
            GameCategory.QUICK -> 1
            GameCategory.ONE_KILL_WIN -> sanitizedOneKillOut
            else -> 0
        }
        val players = selectedPlayers.map { (color, rawName) ->
            val cleanName = rawName.trim().ifEmpty { color.displayName }
            val tokens = List(4) { idx ->
                val startProgress = if (idx < startOutCount) 0 else Token.YARD_PROGRESS
                val masked = category == GameCategory.MASK
                Token(id = idx, color = color, progress = startProgress, hasMask = masked)
            }
            Player(
                color = color,
                name = cleanName,
                tokens = tokens,
                isComputer = color in computerColors,
            )
        }
        return GameState(
            players = players,
            currentPlayerIndex = 0,
            diceValue = 1,
            turnPhase = TurnPhase.WAITING_FOR_ROLL,
            consecutiveSixes = 0,
            winnerOrder = emptyList(),
            autoMoveSingleOption = autoMoveSingleOption,
            statusBanner = StatusBanner.TapToRoll,
            moveCount = 0,
            category = category,
            oneKillStartPawnsOut = sanitizedOneKillOut,
            aiDifficulty = aiDifficulty,
            isTeamUp = isTeamUp,
        )
    }

    fun canTokenMove(
        token: Token,
        dice: Int,
        category: GameCategory = GameCategory.CLASSIC,
    ): Boolean {
        if (token.isHome) return false
        if (token.isInYard) {
            return when (category) {
                GameCategory.POPULAR -> dice == 6 || dice == 1
                else -> dice == 6
            }
        }
        return token.progress + dice <= Token.HOME_PROGRESS
    }

    fun legalTokenIds(
        player: Player,
        dice: Int,
        category: GameCategory = GameCategory.CLASSIC,
    ): List<Int> {
        return player.tokens.filter { canTokenMove(it, dice, category) }.map { it.id }
    }

    fun legalTokenIds(state: GameState): List<Int> {
        if (state.turnPhase != TurnPhase.SELECTING_TOKEN) return emptyList()
        return legalTokenIds(state.currentPlayer, state.diceValue, state.category)
    }

    /**
     * Checks whether all legal moves are functionally equivalent (e.g., all legal tokens are in yard).
     */
    fun hasSingleEffectiveChoice(state: GameState): Boolean {
        val legalIds = legalTokenIds(state)
        if (legalIds.size <= 1) return legalIds.size == 1
        val legalTokens = state.currentPlayer.tokens.filter { it.id in legalIds }
        return legalTokens.all { it.isInYard }
    }

    fun targetProgressForMove(
        token: Token,
        dice: Int,
        category: GameCategory = GameCategory.CLASSIC,
    ): Int {
        require(canTokenMove(token, dice, category)) { "Illegal move for token ${token.id} with dice $dice" }
        return if (token.isInYard) 0 else token.progress + dice
    }

    fun hasPlayerFinished(player: Player, category: GameCategory): Boolean {
        return when (category) {
            GameCategory.QUICK -> player.finishedCount >= 1
            else -> player.hasWon
        }
    }

    /**
     * Applies the completed move of [tokenId] for the current player and computes captures,
     * category-specific win conditions, and next turn state.
     */
    fun resolveMove(state: GameState, tokenId: Int): MoveOutcome {
        val mover = state.currentPlayer
        val movingToken = mover.tokens.first { it.id == tokenId }
        val newProgress = targetProgressForMove(movingToken, state.diceValue, state.category)
        val reachedHome = newProgress == Token.HOME_PROGRESS

        val updatedMoverTokens = mover.tokens.map { token ->
            if (token.id == tokenId) token.copy(progress = newProgress) else token
        }
        val updatedMover = mover.copy(tokens = updatedMoverTokens)

        var playersAfterMove = state.players.mapIndexed { idx, player ->
            if (idx == state.currentPlayerIndex) updatedMover else player
        }

        // Check captures on outer track non-safe squares
        val capturedColors = mutableListOf<PlayerColor>()
        val maskCrackedColors = mutableListOf<PlayerColor>()
        val movedToken = updatedMoverTokens.first { it.id == tokenId }
        val globalIndex = movedToken.globalOuterIndex
        if (globalIndex != null && globalIndex !in LudoBoardGeometry.SAFE_OUTER_INDICES) {
            playersAfterMove = playersAfterMove.map { player ->
                if (player.color == mover.color || state.areTeammates(player.color, mover.color)) {
                    player
                } else {
                    var knockedAny = false
                    var crackedMask = false
                    val nextTokens = player.tokens.map { oppToken ->
                        if (oppToken.globalOuterIndex == globalIndex) {
                            if (state.category == GameCategory.MASK && oppToken.hasMask) {
                                crackedMask = true
                                oppToken.copy(hasMask = false)
                            } else {
                                knockedAny = true
                                oppToken.copy(progress = Token.YARD_PROGRESS)
                            }
                        } else {
                            oppToken
                        }
                    }
                    if (crackedMask) {
                        maskCrackedColors.add(player.color)
                    }
                    if (knockedAny) {
                        capturedColors.add(player.color)
                    }
                    if (knockedAny || crackedMask) {
                        player.copy(tokens = nextTokens)
                    } else {
                        player
                    }
                }
            }
        }

        val moverFinished = hasPlayerFinished(updatedMover, state.category)
        val teammate = if (state.isTeamUp) {
            playersAfterMove.firstOrNull { state.areTeammates(it.color, mover.color) }
        } else null
        val moverWonMatch = if (state.isTeamUp) {
            when (state.category) {
                GameCategory.ONE_KILL_WIN -> {
                    capturedColors.isNotEmpty() || (moverFinished && (teammate == null || hasPlayerFinished(teammate, state.category)))
                }
                else -> moverFinished && (teammate == null || hasPlayerFinished(teammate, state.category))
            }
        } else {
            when (state.category) {
                GameCategory.CLASSIC, GameCategory.POPULAR, GameCategory.MASK -> updatedMover.hasWon
                GameCategory.QUICK -> updatedMover.finishedCount >= 1
                GameCategory.ONE_KILL_WIN -> capturedColors.isNotEmpty() || updatedMover.hasWon
            }
        }

        val updatedWinnerOrder = if (moverWonMatch && mover.color !in state.winnerOrder) {
            state.winnerOrder + mover.color
        } else {
            state.winnerOrder
        }

        if (moverWonMatch) {
            val winnerDisplayName = if (state.isTeamUp) {
                "Team ${mover.color.teamNumber()}"
            } else {
                updatedMover.name
            }
            val finishedState = state.copy(
                players = playersAfterMove,
                turnPhase = TurnPhase.GAME_OVER,
                winnerOrder = updatedWinnerOrder,
                statusBanner = StatusBanner.Winner(winnerDisplayName),
                moveCount = state.moveCount + 1,
            )
            return MoveOutcome(
                updatedState = finishedState,
                capturedColors = capturedColors,
                maskCrackedColors = maskCrackedColors,
                reachedHome = reachedHome,
                bonusRollEarned = false,
            )
        }

        val rolledSix = state.diceValue == 6
        val bonusRoll = rolledSix || capturedColors.isNotEmpty() || reachedHome

        val nextPlayerIndex = if (bonusRoll) {
            state.currentPlayerIndex
        } else {
            nextActivePlayerIndex(playersAfterMove, state.currentPlayerIndex, state.category)
        }

        val nextConsecutiveSixes = if (rolledSix && bonusRoll) state.consecutiveSixes else 0
        val nextBanner = when {
            capturedColors.isNotEmpty() -> StatusBanner.BonusRollCapture
            reachedHome -> StatusBanner.BonusRollHome
            rolledSix -> StatusBanner.BonusRollSix
            else -> StatusBanner.TapToRoll
        }

        val nextState = state.copy(
            players = playersAfterMove,
            currentPlayerIndex = nextPlayerIndex,
            turnPhase = TurnPhase.WAITING_FOR_ROLL,
            consecutiveSixes = nextConsecutiveSixes,
            winnerOrder = updatedWinnerOrder,
            statusBanner = nextBanner,
            moveCount = state.moveCount + 1,
        )

        return MoveOutcome(
            updatedState = nextState,
            capturedColors = capturedColors,
            maskCrackedColors = maskCrackedColors,
            reachedHome = reachedHome,
            bonusRollEarned = bonusRoll,
        )
    }

    fun nextActivePlayerIndex(
        players: List<Player>,
        currentIndex: Int,
        category: GameCategory = GameCategory.CLASSIC,
    ): Int {
        if (players.isEmpty()) return 0
        for (offset in 1..players.size) {
            val candidate = (currentIndex + offset) % players.size
            if (!hasPlayerFinished(players[candidate], category)) {
                return candidate
            }
        }
        return currentIndex
    }
}
