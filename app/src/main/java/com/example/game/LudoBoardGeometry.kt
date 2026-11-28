package com.example.game

/**
 * Exact 15x15 grid geometry matching the reference screenshot:
 * Top-Left: RED (startOffset 0)
 * Top-Right: GREEN (startOffset 13)
 * Bottom-Right: YELLOW (startOffset 26)
 * Bottom-Left: BLUE (startOffset 39)
 */
object LudoBoardGeometry {

    const val GRID_SIZE = 15

    /**
     * 52 clockwise outer track cells starting at Top-Left Red's start square (row=6, col=1).
     */
    val OUTER_TRACK: List<Pair<Int, Int>> = listOf(
        // Left arm top row moving right (0..4), 0 = Blue start
        6 to 1, 6 to 2, 6 to 3, 6 to 4, 6 to 5,
        // Top arm left column moving up (5..10), 8 = Star safe cell
        5 to 6, 4 to 6, 3 to 6, 2 to 6, 1 to 6, 0 to 6,
        // Top edge (11..12), 11 = Red entry arrow cell
        0 to 7, 0 to 8,
        // Top arm right column moving down (13..17), 13 = Red start
        1 to 8, 2 to 8, 3 to 8, 4 to 8, 5 to 8,
        // Right arm top row moving right (18..23), 21 = Star safe cell
        6 to 9, 6 to 10, 6 to 11, 6 to 12, 6 to 13, 6 to 14,
        // Right edge (24..25), 24 = Green entry arrow cell
        7 to 14, 8 to 14,
        // Right arm bottom row moving left (26..30), 26 = Green start
        8 to 13, 8 to 12, 8 to 11, 8 to 10, 8 to 9,
        // Bottom arm right column moving down (31..36), 34 = Star safe cell
        9 to 8, 10 to 8, 11 to 8, 12 to 8, 13 to 8, 14 to 8,
        // Bottom edge (37..38), 37 = Yellow entry arrow cell
        14 to 7, 14 to 6,
        // Bottom arm left column moving up (39..43), 39 = Yellow start
        13 to 6, 12 to 6, 11 to 6, 10 to 6, 9 to 6,
        // Left arm bottom row moving left (44..49), 47 = Star safe cell
        8 to 5, 8 to 4, 8 to 3, 8 to 2, 8 to 1, 8 to 0,
        // Left edge (50..51), 50 = Blue entry arrow cell
        7 to 0, 6 to 0,
    )

    val START_CELL_COLORS: Map<Int, PlayerColor> = mapOf(
        0 to PlayerColor.RED,
        13 to PlayerColor.GREEN,
        26 to PlayerColor.YELLOW,
        39 to PlayerColor.BLUE,
    )

    val ENTRY_ARROW_CELLS: Map<Int, PlayerColor> = mapOf(
        50 to PlayerColor.RED,
        11 to PlayerColor.GREEN,
        24 to PlayerColor.YELLOW,
        37 to PlayerColor.BLUE,
    )

    val STAR_CELL_INDICES: Set<Int> = setOf(8, 21, 34, 47)

    val SAFE_OUTER_INDICES: Set<Int> = START_CELL_COLORS.keys + STAR_CELL_INDICES

    val HOME_LANE_CELLS: Map<PlayerColor, List<Pair<Int, Int>>> = mapOf(
        PlayerColor.RED to listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5),
        PlayerColor.GREEN to listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7),
        PlayerColor.YELLOW to listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9),
        PlayerColor.BLUE to listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7),
    )

    /**
     * Exact centers (row, col) in 0f..15f coordinates for the 4 circular pads inside each 6x6 yard.
     */
    val YARD_DOCK_CENTERS: Map<PlayerColor, List<Pair<Float, Float>>> = mapOf(
        PlayerColor.RED to listOf(2f to 2f, 2f to 4f, 4f to 2f, 4f to 4f),
        PlayerColor.GREEN to listOf(2f to 11f, 2f to 13f, 4f to 11f, 4f to 13f),
        PlayerColor.YELLOW to listOf(11f to 11f, 11f to 13f, 13f to 11f, 13f to 13f),
        PlayerColor.BLUE to listOf(11f to 2f, 11f to 4f, 13f to 2f, 13f to 4f),
    )

    /**
     * Center coordinates inside each player's colored finish triangle in the 3x3 center goal (6..9, 6..9).
     */
    val HOME_GOAL_CENTERS: Map<PlayerColor, Pair<Float, Float>> = mapOf(
        PlayerColor.RED to (7.5f to 6.62f),
        PlayerColor.GREEN to (6.62f to 7.5f),
        PlayerColor.YELLOW to (7.5f to 8.38f),
        PlayerColor.BLUE to (8.38f to 7.5f),
    )

    fun tokenCenter(token: Token): Pair<Float, Float> {
        return when {
            token.isInYard -> YARD_DOCK_CENTERS.getValue(token.color)[token.id]
            token.isHome -> HOME_GOAL_CENTERS.getValue(token.color)
            token.progress in 0..Token.OUTER_MAX_PROGRESS -> {
                val globalIdx = (token.color.startOffset + token.progress) % OUTER_TRACK.size
                val (r, c) = OUTER_TRACK[globalIdx]
                (r + 0.5f) to (c + 0.5f)
            }
            else -> {
                val laneIdx = (token.progress - 51).coerceIn(0, 4)
                val (r, c) = HOME_LANE_CELLS.getValue(token.color)[laneIdx]
                (r + 0.5f) to (c + 0.5f)
            }
        }
    }
}
