package com.example.game

import kotlin.random.Random

/**
 * Strategic AI decision maker for computer-controlled Ludo players.
 * Never alters or predicts dice rolls; strictly evaluates legal moves given the current GameState.
 */
object LudoAi {

    fun chooseTokenId(
        state: GameState,
        difficulty: AiDifficulty = state.aiDifficulty,
        random: Random = Random.Default,
    ): Int {
        val legalIds = LudoEngine.legalTokenIds(state)
        require(legalIds.isNotEmpty()) { "LudoAi.chooseTokenId called with no legal moves" }
        if (legalIds.size == 1) return legalIds.first()

        // If all legal pawns are in yard, any of them produces the exact same board state.
        if (LudoEngine.hasSingleEffectiveChoice(state)) {
            return legalIds.first()
        }

        val scored = legalIds.map { tokenId ->
            val score = scoreMove(state, tokenId, difficulty, random)
            tokenId to score
        }
        return scored.maxBy { it.second }.first
    }

    internal fun scoreMove(
        state: GameState,
        tokenId: Int,
        difficulty: AiDifficulty,
        random: Random = Random.Default,
    ): Double {
        val mover = state.currentPlayer
        val token = mover.tokens.first { it.id == tokenId }
        val outcome = LudoEngine.resolveMove(state, tokenId)
        val afterMover = outcome.updatedState.players[state.currentPlayerIndex]
        val movedToken = afterMover.tokens.first { it.id == tokenId }

        var score = 0.0

        // 1. Immediate match victory (4th pawn home, 1st pawn home in QUICK, or 1st kill in ONE_KILL_WIN)
        if (outcome.updatedState.turnPhase == TurnPhase.GAME_OVER) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 2200.0
                AiDifficulty.MEDIUM -> 8000.0
                AiDifficulty.HARD -> 15000.0
            }
        }

        // 2. Capturing an opponent pawn
        if (outcome.capturedColors.isNotEmpty()) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 140.0 * outcome.capturedColors.size
                AiDifficulty.MEDIUM -> 580.0 * outcome.capturedColors.size
                AiDifficulty.HARD -> 1150.0 * outcome.capturedColors.size
            }
        }

        // 3. Cracking a protective mask in MASK mode
        if (outcome.maskCrackedColors.isNotEmpty()) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 70.0
                AiDifficulty.MEDIUM -> 220.0
                AiDifficulty.HARD -> 380.0
            }
        }

        // 4. Bringing a pawn safely into the center Home triangle
        if (outcome.reachedHome) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 180.0
                AiDifficulty.MEDIUM -> 520.0
                AiDifficulty.HARD -> 820.0
            }
        }

        // 5. Entering the private 5-cell safe home lane
        val enteredHomeLane = token.progress <= Token.OUTER_MAX_PROGRESS &&
            movedToken.progress in (Token.OUTER_MAX_PROGRESS + 1)..Token.HOME_LANE_MAX_PROGRESS
        if (enteredHomeLane) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 90.0
                AiDifficulty.MEDIUM -> 240.0
                AiDifficulty.HARD -> 400.0
            }
        }

        // 6. Deploying a pawn out of the yard onto the colored Start square
        if (token.isInYard) {
            val activeOnBoard = mover.tokens.count { !it.isInYard && !it.isHome }
            val yardExitBase = when (difficulty) {
                AiDifficulty.EASY -> 110.0
                AiDifficulty.MEDIUM -> 210.0
                AiDifficulty.HARD -> 270.0
            }
            score += yardExitBase + if (activeOnBoard == 0) 140.0 else 0.0
        }

        // 7. Outer track safety, threat escape, and capture-threat awareness
        val oldGlobal = token.globalOuterIndex
        val newGlobal = movedToken.globalOuterIndex
        val wasSafe = token.isInYard || (oldGlobal != null && oldGlobal in LudoBoardGeometry.SAFE_OUTER_INDICES)
        val willBeSafe = movedToken.isHome ||
            movedToken.progress > Token.OUTER_MAX_PROGRESS ||
            (newGlobal != null && newGlobal in LudoBoardGeometry.SAFE_OUTER_INDICES)

        if (newGlobal != null && newGlobal in LudoBoardGeometry.SAFE_OUTER_INDICES) {
            score += when (difficulty) {
                AiDifficulty.EASY -> 40.0
                AiDifficulty.MEDIUM -> 160.0
                AiDifficulty.HARD -> 260.0
            }
        }

        if (difficulty != AiDifficulty.EASY) {
            val threatBefore = if (oldGlobal != null && !wasSafe) {
                countOpponentsBehindWithin6(state, mover.color, oldGlobal)
            } else 0

            val threatAfter = if (newGlobal != null && !willBeSafe) {
                countOpponentsBehindWithin6(state, mover.color, newGlobal)
            } else 0

            // Escaping danger onto a safe spot or out of reach
            if (threatBefore > 0 && threatAfter == 0) {
                score += if (difficulty == AiDifficulty.HARD) 310.0 else 140.0
            }
            // Leaving a safe square into an opponent's attack window
            if (wasSafe && threatAfter > 0 && outcome.capturedColors.isEmpty()) {
                val penaltyPerThreat = if (difficulty == AiDifficulty.HARD) 260.0 else 110.0
                score -= penaltyPerThreat * threatAfter
                // Extra penalty in 1 KILL WIN since getting captured loses immediately!
                if (state.category == GameCategory.ONE_KILL_WIN) {
                    score -= 420.0 * threatAfter
                }
            }
            // Moving deeper into danger when already unsafe
            if (!wasSafe && threatAfter > threatBefore) {
                score -= if (difficulty == AiDifficulty.HARD) 160.0 else 70.0
            }

            // Hard AI also values setting up future hunting positions (1..6 behind an unsafe opponent)
            if (difficulty == AiDifficulty.HARD && newGlobal != null) {
                val preyAhead = countPreyAheadWithin6(state, mover.color, newGlobal)
                score += preyAhead * 75.0
            }
        }

        // 8. Prefer advancing pawns closer to Home when other factors are equal
        val progressWeight = when (difficulty) {
            AiDifficulty.EASY -> 0.5
            AiDifficulty.MEDIUM -> 1.4
            AiDifficulty.HARD -> 2.4
        }
        score += movedToken.progress.coerceAtLeast(0) * progressWeight

        // 9. Avoid stacking two own pawns needlessly on an unsafe square (for Hard)
        if (difficulty == AiDifficulty.HARD && newGlobal != null && !willBeSafe) {
            val ownCountAtDest = mover.tokens.count { it.id != tokenId && it.globalOuterIndex == newGlobal }
            if (ownCountAtDest > 0) {
                score -= 35.0
            }
        }

        // 10. Difficulty-scaled variance
        val noise = when (difficulty) {
            AiDifficulty.EASY -> random.nextDouble(-280.0, 280.0)
            AiDifficulty.MEDIUM -> random.nextDouble(-45.0, 45.0)
            AiDifficulty.HARD -> random.nextDouble(-2.0, 2.0)
        }
        return score + noise
    }

    private fun countOpponentsBehindWithin6(
        state: GameState,
        moverColor: PlayerColor,
        targetGlobalIndex: Int,
    ): Int {
        var threats = 0
        for (player in state.players) {
            if (player.color == moverColor || state.areTeammates(player.color, moverColor)) continue
            for (opp in player.tokens) {
                val oppGlobal = opp.globalOuterIndex ?: continue
                val dist = (targetGlobalIndex - oppGlobal + Token.OUTER_TRACK_SIZE) % Token.OUTER_TRACK_SIZE
                if (dist in 1..6) {
                    // Check opponent won't detour into their home lane before reaching targetGlobalIndex
                    if (opp.progress + dist <= Token.OUTER_MAX_PROGRESS) {
                        threats++
                    }
                }
            }
        }
        return threats
    }

    private fun countPreyAheadWithin6(
        state: GameState,
        moverColor: PlayerColor,
        attackerGlobalIndex: Int,
    ): Int {
        var prey = 0
        for (player in state.players) {
            if (player.color == moverColor || state.areTeammates(player.color, moverColor)) continue
            for (opp in player.tokens) {
                val oppGlobal = opp.globalOuterIndex ?: continue
                if (oppGlobal in LudoBoardGeometry.SAFE_OUTER_INDICES) continue
                val dist = (oppGlobal - attackerGlobalIndex + Token.OUTER_TRACK_SIZE) % Token.OUTER_TRACK_SIZE
                if (dist in 1..6) {
                    prey++
                }
            }
        }
        return prey
    }
}
