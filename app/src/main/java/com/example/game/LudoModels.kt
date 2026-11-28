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

    /**
     * Opposite diagonal corners pair up in 2v2 Team Up mode:
     * Team 1 = Blue (BL) & Green (TR), Team 2 = Red (TL) & Yellow (BR).
     */
    fun teamNumber(): Int = if (this == BLUE || this == GREEN) 1 else 2

    companion object {
        fun defaultForCount(count: Int): List<PlayerColor> = when (count) {
            2 -> listOf(BLUE, GREEN)
            3 -> listOf(BLUE, RED, GREEN)
            else -> listOf(BLUE, RED, GREEN, YELLOW)
        }
    }
}

enum class GameCategory(
    val title: String,
    val subtitle: String,
) {
    CLASSIC("CLASSIC", "Classic rules • 4 pawns Home"),
    ONE_KILL_WIN("1 KILL WIN", "First capture wins instantly"),
    QUICK("QUICK", "1 pawn starts out • 1 Home wins"),
    POPULAR("POPULAR", "Roll 1 or 6 to exit • 4 Home"),
    MASK("MASK", "Mask blocks 1st capture hit");
}

enum class MatchMode(
    val title: String,
    val subtitle: String,
) {
    FRIENDS("Friends", "Custom 2–4 player match"),
    TEAM_UP("Team Up", "2v2 opposite-corner teams"),
    COMPUTER("Computer", "1–3 Humans vs 1–3 CPUs"),
    PASS_AND_PLAY("Pass & Play", "Local 2–4 players");

    val includesComputer: Boolean get() = this == COMPUTER
    val isTeamUp: Boolean get() = this == TEAM_UP
}

enum class AiDifficulty(
    val displayName: String,
    val description: String,
) {
    EASY("Easy", "Casual moves with light strategy"),
    MEDIUM("Medium", "Balanced captures, safe spots, and home pushes"),
    HARD("Hard", "Aggressive captures, threat evasion, and optimal finishes");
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
    val hasMask: Boolean = false,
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
    val isComputer: Boolean = false,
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
    val category: GameCategory = GameCategory.CLASSIC,
    val oneKillStartPawnsOut: Int = 0,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val isTeamUp: Boolean = false,
) {
    val currentPlayer: Player get() = players[currentPlayerIndex]
    val winner: Player? get() = winnerOrder.firstOrNull()?.let { c -> players.firstOrNull { it.color == c } }
    val hasComputerPlayers: Boolean get() = players.any { it.isComputer }

    fun areTeammates(a: PlayerColor, b: PlayerColor): Boolean =
        isTeamUp && a != b && a.teamNumber() == b.teamNumber()

    fun winningTeamNumber(): Int? = if (isTeamUp) winner?.color?.teamNumber() else null
}
