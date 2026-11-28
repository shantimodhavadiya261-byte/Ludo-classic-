package com.example

import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.game.MersenneTwister
import com.example.game.Player
import com.example.game.PlayerColor
import com.example.game.Token
import com.example.game.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

    @Test
    fun mersenneTwister_producesValidDiceFacesDeterministically() {
        val mt1 = MersenneTwister(seed = 42)
        val mt2 = MersenneTwister(seed = 42)
        val rolls1 = List(200) { mt1.rollDice() }
        val rolls2 = List(200) { mt2.rollDice() }
        assertEquals(rolls1, rolls2)
        assertTrue(rolls1.all { it in 1..6 })
        assertEquals(setOf(1, 2, 3, 4, 5, 6), rolls1.toSet())
    }

    @Test
    fun boardGeometry_has52UniqueOuterCellsAnd8SafeSquares() {
        assertEquals(52, LudoBoardGeometry.OUTER_TRACK.size)
        assertEquals(52, LudoBoardGeometry.OUTER_TRACK.toSet().size)
        assertEquals(8, LudoBoardGeometry.SAFE_OUTER_INDICES.size)
    }

    @Test
    fun tokenInYard_canOnlyExitOnSix() {
        val state = LudoEngine.createNewGame(
            listOf(PlayerColor.BLUE to "Alice", PlayerColor.GREEN to "Bob")
        )
        assertEquals(emptyList<Int>(), LudoEngine.legalTokenIds(state.currentPlayer, 5))
        assertEquals(listOf(0, 1, 2, 3), LudoEngine.legalTokenIds(state.currentPlayer, 6))

        val outcome = LudoEngine.resolveMove(
            state.copy(diceValue = 6, turnPhase = TurnPhase.SELECTING_TOKEN),
            tokenId = 0,
        )
        assertEquals(0, outcome.updatedState.players[0].tokens[0].progress)
        assertTrue(outcome.bonusRollEarned)
        assertEquals(0, outcome.updatedState.currentPlayerIndex)
    }

    @Test
    fun landingOnOpponentOnUnsafeSquare_capturesAndGrantsBonusRoll() {
        // Blue startOffset = 0, progress 2 -> +3 = global 5 (unsafe).
        val bluePlayer = Player(
            color = PlayerColor.BLUE,
            name = "Blue",
            tokens = listOf(
                Token(0, PlayerColor.BLUE, progress = 2),
                Token(1, PlayerColor.BLUE, progress = -1),
                Token(2, PlayerColor.BLUE, progress = -1),
                Token(3, PlayerColor.BLUE, progress = -1),
            ),
        )
        // Green startOffset = 26, progress 31 -> (26 + 31) % 52 = global 5.
        val greenPlayer = Player(
            color = PlayerColor.GREEN,
            name = "Green",
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 31),
                Token(1, PlayerColor.GREEN, progress = -1),
                Token(2, PlayerColor.GREEN, progress = -1),
                Token(3, PlayerColor.GREEN, progress = -1),
            ),
        )
        val state = com.example.game.GameState(
            players = listOf(bluePlayer, greenPlayer),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
        )

        val outcome = LudoEngine.resolveMove(state, tokenId = 0)
        assertEquals(listOf(PlayerColor.GREEN), outcome.capturedColors)
        assertEquals(Token.YARD_PROGRESS, outcome.updatedState.players[1].tokens[0].progress)
        assertTrue(outcome.bonusRollEarned)
        assertEquals(0, outcome.updatedState.currentPlayerIndex)
    }

    @Test
    fun landingOnSafeStarSquare_doesNotCaptureOpponent() {
        // Global index 8 is a star square. Blue progress 8 -> global 8. Green progress 34 -> (26+34)%52 = 8.
        val bluePlayer = Player(
            color = PlayerColor.BLUE,
            name = "Blue",
            tokens = listOf(
                Token(0, PlayerColor.BLUE, progress = 5),
                Token(1, PlayerColor.BLUE, progress = -1),
                Token(2, PlayerColor.BLUE, progress = -1),
                Token(3, PlayerColor.BLUE, progress = -1),
            ),
        )
        val greenPlayer = Player(
            color = PlayerColor.GREEN,
            name = "Green",
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 34),
                Token(1, PlayerColor.GREEN, progress = -1),
                Token(2, PlayerColor.GREEN, progress = -1),
                Token(3, PlayerColor.GREEN, progress = -1),
            ),
        )
        val state = com.example.game.GameState(
            players = listOf(bluePlayer, greenPlayer),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
        )

        val outcome = LudoEngine.resolveMove(state, tokenId = 0)
        assertTrue(outcome.capturedColors.isEmpty())
        assertEquals(34, outcome.updatedState.players[1].tokens[0].progress)
        assertFalse(outcome.bonusRollEarned)
        assertEquals(1, outcome.updatedState.currentPlayerIndex)
    }

    @Test
    fun exactRollRequiredToReachHome_andFourthPawnWinsMatch() {
        val redPlayer = Player(
            color = PlayerColor.RED,
            name = "Red",
            tokens = listOf(
                Token(0, PlayerColor.RED, progress = Token.HOME_PROGRESS),
                Token(1, PlayerColor.RED, progress = Token.HOME_PROGRESS),
                Token(2, PlayerColor.RED, progress = Token.HOME_PROGRESS),
                Token(3, PlayerColor.RED, progress = 54),
            ),
        )
        val greenPlayer = Player(PlayerColor.GREEN, "Green")

        assertEquals(emptyList<Int>(), LudoEngine.legalTokenIds(redPlayer, 3))
        assertEquals(listOf(3), LudoEngine.legalTokenIds(redPlayer, 2))

        val state = com.example.game.GameState(
            players = listOf(redPlayer, greenPlayer),
            currentPlayerIndex = 0,
            diceValue = 2,
            turnPhase = TurnPhase.SELECTING_TOKEN,
        )
        val outcome = LudoEngine.resolveMove(state, tokenId = 3)
        assertTrue(outcome.reachedHome)
        assertEquals(TurnPhase.GAME_OVER, outcome.updatedState.turnPhase)
        assertEquals(PlayerColor.RED, outcome.updatedState.winner?.color)
    }
}
