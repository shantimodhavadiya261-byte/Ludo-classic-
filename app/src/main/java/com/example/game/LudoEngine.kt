package com.example.game

data class MoveOutcome(
    val updatedState: GameState,
    val capturedColors: List<PlayerColor>,
    val reachedHome: Boolean,
    val bonusRollEarned: Boolean,
)

object LudoEngine {

    fun createNewGame(
        selectedPlayers: List<Pair<PlayerColor, String>>,
        autoMoveSingleOption: Boolean = false,
    ): GameState {
        val players = selectedPlayers.map { (color, rawName) ->
            val cleanName = rawName.trim().ifEmpty { color.displayName }
            Player(color = color, name = cleanName)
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
        )
    }

    fun canTokenMove(token: Token, dice: Int): Boolean {
        if (token.isHome) return false
        if (token.isInYard) return dice == 6
        return token.progress + dice <= Token.HOME_PROGRESS
    }

    fun legalTokenIds(player: Player, dice: Int): List<Int> {
        return player.tokens.filter { canTokenMove(it, dice) }.map { it.id }
    }

    fun legalTokenIds(state: GameState): List<Int> {
        if (state.turnPhase != TurnPhase.SELECTING_TOKEN) return emptyList()
        return legalTokenIds(state.currentPlayer, state.diceValue)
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

    fun targetProgressForMove(token: Token, dice: Int): Int {
        require(canTokenMove(token, dice)) { "Illegal move for token ${token.id} with dice $dice" }
        return if (token.isInYard) 0 else token.progress + dice
    }

    /**
     * Applies the completed move of [tokenId] for the current player and computes captures,
     * win status, and next turn state.
     */
    fun resolveMove(state: GameState, tokenId: Int): MoveOutcome {
        val mover = state.currentPlayer
        val movingToken = mover.tokens.first { it.id == tokenId }
        val newProgress = targetProgressForMove(movingToken, state.diceValue)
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
        val movedToken = updatedMoverTokens.first { it.id == tokenId }
        val globalIndex = movedToken.globalOuterIndex
        if (globalIndex != null && globalIndex !in LudoBoardGeometry.SAFE_OUTER_INDICES) {
            playersAfterMove = playersAfterMove.map { player ->
                if (player.color == mover.color) {
                    player
                } else {
                    var knockedAny = false
                    val nextTokens = player.tokens.map { oppToken ->
                        if (oppToken.globalOuterIndex == globalIndex) {
                            knockedAny = true
                            oppToken.copy(progress = Token.YARD_PROGRESS)
                        } else {
                            oppToken
                        }
                    }
                    if (knockedAny) {
                        capturedColors.add(player.color)
                        player.copy(tokens = nextTokens)
                    } else {
                        player
                    }
                }
            }
        }

        val updatedWinnerOrder = if (updatedMover.hasWon && mover.color !in state.winnerOrder) {
            state.winnerOrder + mover.color
        } else {
            state.winnerOrder
        }

        // Game ends when first player finishes all 4 pawns (classic Ludo winner)
        if (updatedMover.hasWon) {
            val finishedState = state.copy(
                players = playersAfterMove,
                turnPhase = TurnPhase.GAME_OVER,
                winnerOrder = updatedWinnerOrder,
                statusBanner = StatusBanner.Winner(updatedMover.name),
                moveCount = state.moveCount + 1,
            )
            return MoveOutcome(
                updatedState = finishedState,
                capturedColors = capturedColors,
                reachedHome = reachedHome,
                bonusRollEarned = false,
            )
        }

        val rolledSix = state.diceValue == 6
        val bonusRoll = rolledSix || capturedColors.isNotEmpty() || reachedHome

        val nextPlayerIndex = if (bonusRoll) {
            state.currentPlayerIndex
        } else {
            nextActivePlayerIndex(playersAfterMove, state.currentPlayerIndex)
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
            reachedHome = reachedHome,
            bonusRollEarned = bonusRoll,
        )
    }

    fun nextActivePlayerIndex(players: List<Player>, currentIndex: Int): Int {
        if (players.isEmpty()) return 0
        for (offset in 1..players.size) {
            val candidate = (currentIndex + offset) % players.size
            if (!players[candidate].hasWon) {
                return candidate
            }
        }
        return currentIndex
    }
}
