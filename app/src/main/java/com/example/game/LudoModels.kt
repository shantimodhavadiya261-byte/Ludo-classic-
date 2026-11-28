package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoBlueDark
import com.example.ui.theme.LudoBlueTint
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoGreenDark
import com.example.ui.theme.LudoGreenTint
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark
import com.example.ui.theme.LudoRedTint
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.LudoYellowDark
import com.example.ui.theme.LudoYellowTint

/**
 * Clockwise corner layout matching the reference screenshot:
 * Top-Left: RED (0) -> Top-Right: GREEN (13) -> Bottom-Right: YELLOW (26) -> Bottom-Left: BLUE (39)
 */
enum class PlayerColor(
    val displayName: String,
    val startOffset: Int,
    val primaryColor: Color,
    val borderColor: Color,
    val tintColor: Color,
) {
    BLUE("Blue", 39, LudoBlue, LudoBlueDark, LudoBlueTint),
    RED("Red", 0, LudoRed, LudoRedDark, LudoRedTint),
    GREEN("Green", 13, LudoGreen, LudoGreenDark, LudoGreenTint),
    YELLOW("Yellow", 26, LudoYellow, LudoYellowDark, LudoYellowTint);

    companion object {
        fun defaultForCount(count: Int): List<PlayerColor> = when (count) {
            2 -> listOf(BLUE, GREEN)
            3 -> listOf(BLUE, RED, GREEN)
            else -> listOf(BLUE, RED, GREEN, YELLOW)
        }
    }
}

data class Token(
    val id: Int,
    val color: PlayerColor,
    /**
     * -1 = In starting yard
     * 0..50 = On shared 52-cell outer track (relative to player's startOffset)
     * 51..55 = On player's private 5-cell home lane
     * 56 = Finished in center Home triangle
     */
    val progress: Int = -1,
) {
    val isInYard: Boolean get() = progress == -1
    val isHome: Boolean get() = progress == HOME_PROGRESS
    val isOnOuterTrack: Boolean get() = progress in 0..OUTER_MAX_PROGRESS

    val globalOuterIndex: Int?
        get() = if (isOnOuterTrack) (color.startOffset + progress) % OUTER_TRACK_SIZE else null

    companion object {
        const val YARD_PROGRESS = -1
        const val OUTER_MAX_PROGRESS = 50
        const val HOME_LANE_MAX_PROGRESS = 55
        const val HOME_PROGRESS = 56
        const val OUTER_TRACK_SIZE = 52
    }
}

data class Player(
    val color: PlayerColor,
    val name: String,
    val tokens: List<Token> = List(4) { idx -> Token(id = idx, color = color, progress = -1) },
) {
    val finishedCount: Int get() = tokens.count { it.isHome }
    val hasWon: Boolean get() = finishedCount == 4
}

enum class TurnPhase {
    WAITING_FOR_ROLL,
    ROLLING,
    SELECTING_TOKEN,
    ANIMATING_MOVE,
    GAME_OVER,
}

sealed interface StatusBanner {
    data object TapToRoll : StatusBanner
    data object Rolling : StatusBanner
    data class SelectPawn(val validCount: Int) : StatusBanner
    data object NoMovesPassing : StatusBanner
    data object BonusRollSix : StatusBanner
    data object BonusRollCapture : StatusBanner
    data object BonusRollHome : StatusBanner
    data object ThreeSixesPenalty : StatusBanner
    data class Winner(val playerName: String) : StatusBanner
}

sealed interface BoardEffectEvent {
    val id: Long
    val gridRow: Float
    val gridCol: Float

    data class CaptureBurst(
        override val id: Long,
        override val gridRow: Float,
        override val gridCol: Float,
        val attackerColor: PlayerColor,
        val victimColors: List<PlayerColor>,
    ) : BoardEffectEvent

    data class HomeScoreBurst(
        override val id: Long,
        override val gridRow: Float,
        override val gridCol: Float,
        val color: PlayerColor,
    ) : BoardEffectEvent
}

data class GameState(
    val players: List<Player>,
    val currentPlayerIndex: Int = 0,
    val diceValue: Int = 1,
    val turnPhase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val consecutiveSixes: Int = 0,
    val winnerOrder: List<PlayerColor> = emptyList(),
    val autoMoveSingleOption: Boolean = false,
    val statusBanner: StatusBanner = StatusBanner.TapToRoll,
    val moveCount: Int = 0,
) {
    val currentPlayer: Player get() = players[currentPlayerIndex]
    val winner: Player? get() = winnerOrder.firstOrNull()?.let { c -> players.firstOrNull { it.color == c } }
}
