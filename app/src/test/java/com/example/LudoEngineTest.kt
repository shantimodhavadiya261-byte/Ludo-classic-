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

    @Test
    fun oneKillWin_firstCaptureEndsMatchImmediately() {
        val redPlayer = Player(
            color = PlayerColor.RED,
            name = "Red",
            tokens = listOf(
                Token(0, PlayerColor.RED, progress = 2),
                Token(1, PlayerColor.RED, progress = -1),
                Token(2, PlayerColor.RED, progress = -1),
                Token(3, PlayerColor.RED, progress = -1),
            ),
        )
        val greenPlayer = Player(
            color = PlayerColor.GREEN,
            name = "Green",
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 44), // (13 + 44) % 52 = global 5
                Token(1, PlayerColor.GREEN, progress = -1),
                Token(2, PlayerColor.GREEN, progress = -1),
                Token(3, PlayerColor.GREEN, progress = -1),
            ),
        )
        val state = com.example.game.GameState(
            players = listOf(redPlayer, greenPlayer),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            category = com.example.game.GameCategory.ONE_KILL_WIN,
        )
        val outcome = LudoEngine.resolveMove(state, tokenId = 0)
        assertEquals(listOf(PlayerColor.GREEN), outcome.capturedColors)
        assertEquals(TurnPhase.GAME_OVER, outcome.updatedState.turnPhase)
        assertEquals(PlayerColor.RED, outcome.updatedState.winner?.color)
    }

    @Test
    fun quickMode_startsOnePawnOutAndWinsWithOnePawnHome() {
        val created = LudoEngine.createNewGame(
            listOf(PlayerColor.RED to "Red", PlayerColor.GREEN to "Green"),
            category = com.example.game.GameCategory.QUICK,
        )
        assertEquals(0, created.players[0].tokens[0].progress)
        assertEquals(Token.YARD_PROGRESS, created.players[0].tokens[1].progress)

        val almostHome = created.copy(
            players = listOf(
                created.players[0].copy(
                    tokens = listOf(
                        Token(0, PlayerColor.RED, progress = 54),
                        Token(1, PlayerColor.RED, progress = -1),
                        Token(2, PlayerColor.RED, progress = -1),
                        Token(3, PlayerColor.RED, progress = -1),
                    )
                ),
                created.players[1],
            ),
            diceValue = 2,
            turnPhase = TurnPhase.SELECTING_TOKEN,
        )
        val outcome = LudoEngine.resolveMove(almostHome, tokenId = 0)
        assertEquals(TurnPhase.GAME_OVER, outcome.updatedState.turnPhase)
        assertEquals(PlayerColor.RED, outcome.updatedState.winner?.color)
    }

    @Test
    fun popularMode_allowsYardExitOnOneOrSix() {
        val state = LudoEngine.createNewGame(
            listOf(PlayerColor.RED to "Red", PlayerColor.GREEN to "Green"),
            category = com.example.game.GameCategory.POPULAR,
        )
        assertEquals(listOf(0, 1, 2, 3), LudoEngine.legalTokenIds(state.players[0], 1, state.category))
        assertEquals(listOf(0, 1, 2, 3), LudoEngine.legalTokenIds(state.players[0], 6, state.category))
        assertEquals(emptyList<Int>(), LudoEngine.legalTokenIds(state.players[0], 3, state.category))
    }

    @Test
    fun maskMode_absorbsFirstCaptureThenCracksMask() {
        val redPlayer = Player(
            color = PlayerColor.RED,
            name = "Red",
            tokens = listOf(
                Token(0, PlayerColor.RED, progress = 2, hasMask = true),
                Token(1, PlayerColor.RED, progress = -1, hasMask = true),
                Token(2, PlayerColor.RED, progress = -1, hasMask = true),
                Token(3, PlayerColor.RED, progress = -1, hasMask = true),
            ),
        )
        val greenPlayer = Player(
            color = PlayerColor.GREEN,
            name = "Green",
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 44, hasMask = true), // (13+44)%52 = global 5
                Token(1, PlayerColor.GREEN, progress = -1, hasMask = true),
                Token(2, PlayerColor.GREEN, progress = -1, hasMask = true),
                Token(3, PlayerColor.GREEN, progress = -1, hasMask = true),
            ),
        )
        val state = com.example.game.GameState(
            players = listOf(redPlayer, greenPlayer),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            category = com.example.game.GameCategory.MASK,
        )

        val firstHit = LudoEngine.resolveMove(state, tokenId = 0)
        assertTrue(firstHit.capturedColors.isEmpty())
        assertEquals(listOf(PlayerColor.GREEN), firstHit.maskCrackedColors)
        val greenTokenAfter = firstHit.updatedState.players[1].tokens[0]
        assertEquals(44, greenTokenAfter.progress)
        assertFalse(greenTokenAfter.hasMask)
    }

    @Test
    fun oneKillWin_supportsZeroOneAndTwoStartingPawnsOut() {
        val zeroOut = LudoEngine.createNewGame(
            listOf(PlayerColor.RED to "Red", PlayerColor.GREEN to "Green"),
            category = com.example.game.GameCategory.ONE_KILL_WIN,
            oneKillStartPawnsOut = 0,
        )
        assertEquals(0, zeroOut.players[0].tokens.count { it.progress == 0 })

        val oneOut = LudoEngine.createNewGame(
            listOf(PlayerColor.RED to "Red", PlayerColor.GREEN to "Green"),
            category = com.example.game.GameCategory.ONE_KILL_WIN,
            oneKillStartPawnsOut = 1,
        )
        assertEquals(1, oneOut.players[0].tokens.count { it.progress == 0 })
        assertEquals(3, oneOut.players[0].tokens.count { it.isInYard })

        val twoOut = LudoEngine.createNewGame(
            listOf(PlayerColor.RED to "Red", PlayerColor.GREEN to "Green"),
            category = com.example.game.GameCategory.ONE_KILL_WIN,
            oneKillStartPawnsOut = 2,
        )
        assertEquals(2, twoOut.players[0].tokens.count { it.progress == 0 })
        assertEquals(2, twoOut.players[0].tokens.count { it.isInYard })
    }

    @Test
    fun createNewGame_marksComputerPlayersAndDifficulty() {
        val game = LudoEngine.createNewGame(
            selectedPlayers = listOf(
                PlayerColor.BLUE to "You",
                PlayerColor.RED to "CPU Red",
                PlayerColor.GREEN to "CPU Green",
                PlayerColor.YELLOW to "CPU Yellow",
            ),
            computerColors = setOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW),
            aiDifficulty = com.example.game.AiDifficulty.HARD,
        )
        assertEquals(com.example.game.AiDifficulty.HARD, game.aiDifficulty)
        assertTrue(game.hasComputerPlayers)
        assertFalse(game.players[0].isComputer)
        assertTrue(game.players[1].isComputer)
        assertTrue(game.players[2].isComputer)
        assertTrue(game.players[3].isComputer)
    }

    @Test
    fun ludoAi_alwaysSelectsLegalMoveAndPrioritizesCaptureOrHomeOnHard() {
        // Blue AI has token 0 ready to capture Green at global 5 (blue progress 2 + 3 = 5),
        // and token 1 sitting on safe square global 8 (progress 8 + 3 = 11 unsafe).
        val blueAi = Player(
            color = PlayerColor.BLUE,
            name = "Computer",
            isComputer = true,
            tokens = listOf(
                Token(0, PlayerColor.BLUE, progress = 2),
                Token(1, PlayerColor.BLUE, progress = 8),
                Token(2, PlayerColor.BLUE, progress = -1),
                Token(3, PlayerColor.BLUE, progress = -1),
            ),
        )
        val greenHuman = Player(
            color = PlayerColor.GREEN,
            name = "You",
            isComputer = false,
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 31), // (26 + 31) % 52 = global 5
                Token(1, PlayerColor.GREEN, progress = -1),
                Token(2, PlayerColor.GREEN, progress = -1),
                Token(3, PlayerColor.GREEN, progress = -1),
            ),
        )
        val state = com.example.game.GameState(
            players = listOf(blueAi, greenHuman),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            aiDifficulty = com.example.game.AiDifficulty.HARD,
        )

        val chosen = com.example.game.LudoAi.chooseTokenId(
            state = state,
            difficulty = com.example.game.AiDifficulty.HARD,
            random = kotlin.random.Random(123),
        )
        assertEquals(0, chosen)
        assertTrue(chosen in LudoEngine.legalTokenIds(state))

        // Verify all difficulties always pick legal moves
        for (diff in com.example.game.AiDifficulty.entries) {
            val pick = com.example.game.LudoAi.chooseTokenId(
                state = state,
                difficulty = diff,
                random = kotlin.random.Random(99),
            )
            assertTrue(pick in LudoEngine.legalTokenIds(state))
        }
    }

    @Test
    fun teamUp_protectsTeammatesAndRequiresBothToWin() {
        // Blue (Team 1) lands on Green (Team 1) at global index 5 -> NO capture!
        val blue = Player(
            color = PlayerColor.BLUE,
            name = "You",
            tokens = listOf(
                Token(0, PlayerColor.BLUE, progress = 2),
                Token(1, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
                Token(2, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
                Token(3, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
            ),
        )
        val green = Player(
            color = PlayerColor.GREEN,
            name = "Ally",
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 31), // (26 + 31) % 52 = global 5
                Token(1, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
                Token(2, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
                Token(3, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
            ),
        )
        val red = Player(PlayerColor.RED, "Red")
        val yellow = Player(PlayerColor.YELLOW, "Yellow")

        val safeTeammateState = com.example.game.GameState(
            players = listOf(blue, red, green, yellow),
            currentPlayerIndex = 0,
            diceValue = 3,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            isTeamUp = true,
        )
        val friendlyPass = LudoEngine.resolveMove(safeTeammateState, tokenId = 0)
        assertTrue(friendlyPass.capturedColors.isEmpty())
        assertEquals(31, friendlyPass.updatedState.players[2].tokens[0].progress)

        // When Blue finishes all 4 pawns while Green still has 1 pawn at progress 54 -> game continues!
        val blueFinishing = blue.copy(
            tokens = listOf(
                Token(0, PlayerColor.BLUE, progress = 54),
                Token(1, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
                Token(2, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
                Token(3, PlayerColor.BLUE, progress = Token.HOME_PROGRESS),
            )
        )
        val midTeamState = com.example.game.GameState(
            players = listOf(blueFinishing, red, green, yellow),
            currentPlayerIndex = 0,
            diceValue = 2,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            isTeamUp = true,
        )
        val blueDoneOutcome = LudoEngine.resolveMove(midTeamState, tokenId = 0)
        assertEquals(TurnPhase.WAITING_FOR_ROLL, blueDoneOutcome.updatedState.turnPhase)

        // Now Green finishes their last pawn -> Team 1 wins!
        val greenFinishing = green.copy(
            tokens = listOf(
                Token(0, PlayerColor.GREEN, progress = 54),
                Token(1, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
                Token(2, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
                Token(3, PlayerColor.GREEN, progress = Token.HOME_PROGRESS),
            )
        )
        val finalTeamState = com.example.game.GameState(
            players = listOf(blue.copy(tokens = List(4) { Token(it, PlayerColor.BLUE, Token.HOME_PROGRESS) }), red, greenFinishing, yellow),
            currentPlayerIndex = 2,
            diceValue = 2,
            turnPhase = TurnPhase.SELECTING_TOKEN,
            isTeamUp = true,
        )
        val winOutcome = LudoEngine.resolveMove(finalTeamState, tokenId = 0)
        assertEquals(TurnPhase.GAME_OVER, winOutcome.updatedState.turnPhase)
        assertEquals(1, winOutcome.updatedState.winningTeamNumber())
    }
}
