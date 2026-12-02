package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.AiDifficulty
import com.example.game.GameCategory
import com.example.game.GameState
import com.example.game.Player
import com.example.game.PlayerColor
import com.example.game.StatusBanner
import com.example.game.Token
import com.example.game.TurnPhase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class PlayerProfileState(
    val playerName: String = "Player123",
    val coins: Int = 12560,
    val stars: Int = 1250,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val capturesMade: Int = 0,
    val lastDailyBonusEpochDay: Long = -1L,
    val unlockedItems: Set<String> = setOf("royal_rookie"),
    val equippedTitle: String = "Royal Rookie",
)

private val Context.ludoDataStore by preferencesDataStore(name = "ludo_game_store")

class GamePersistence(private val context: Context) {

    private val keySavedGameJson = stringPreferencesKey("saved_game_json")
    private val keyAutoMoveSingle = booleanPreferencesKey("auto_move_single")
    private val keySoundEnabled = booleanPreferencesKey("sound_enabled")
    private val keyProfileName = stringPreferencesKey("profile_name")
    private val keyProfileCoins = intPreferencesKey("profile_coins")
    private val keyProfileStars = intPreferencesKey("profile_stars")
    private val keyMatchesPlayed = intPreferencesKey("matches_played")
    private val keyMatchesWon = intPreferencesKey("matches_won")
    private val keyCapturesMade = intPreferencesKey("captures_made")
    private val keyLastBonusDay = longPreferencesKey("last_bonus_epoch_day")
    private val keyUnlockedItems = stringSetPreferencesKey("unlocked_store_items")
    private val keyEquippedTitle = stringPreferencesKey("equipped_title")

    val savedGameFlow: Flow<GameState?> = context.ludoDataStore.data.map { prefs ->
        val raw = prefs[keySavedGameJson] ?: return@map null
        runCatching { decodeGameState(raw) }.getOrNull()
    }

    val autoMoveFlow: Flow<Boolean> = context.ludoDataStore.data.map { prefs ->
        prefs[keyAutoMoveSingle] ?: false
    }

    val soundEnabledFlow: Flow<Boolean> = context.ludoDataStore.data.map { prefs ->
        prefs[keySoundEnabled] ?: true
    }

    val profileFlow: Flow<PlayerProfileState> = context.ludoDataStore.data.map { prefs ->
        PlayerProfileState(
            playerName = prefs[keyProfileName] ?: "Player123",
            coins = prefs[keyProfileCoins] ?: 12560,
            stars = prefs[keyProfileStars] ?: 1250,
            matchesPlayed = prefs[keyMatchesPlayed] ?: 0,
            matchesWon = prefs[keyMatchesWon] ?: 0,
            capturesMade = prefs[keyCapturesMade] ?: 0,
            lastDailyBonusEpochDay = prefs[keyLastBonusDay] ?: -1L,
            unlockedItems = prefs[keyUnlockedItems] ?: setOf("royal_rookie"),
            equippedTitle = prefs[keyEquippedTitle] ?: "Royal Rookie",
        )
    }

    suspend fun saveProfile(profile: PlayerProfileState) {
        context.ludoDataStore.edit { prefs ->
            prefs[keyProfileName] = profile.playerName
            prefs[keyProfileCoins] = profile.coins
            prefs[keyProfileStars] = profile.stars
            prefs[keyMatchesPlayed] = profile.matchesPlayed
            prefs[keyMatchesWon] = profile.matchesWon
            prefs[keyCapturesMade] = profile.capturesMade
            prefs[keyLastBonusDay] = profile.lastDailyBonusEpochDay
            prefs[keyUnlockedItems] = profile.unlockedItems
            prefs[keyEquippedTitle] = profile.equippedTitle
        }
    }

    suspend fun saveGame(state: GameState) {
        val stablePhase = when (state.turnPhase) {
            TurnPhase.ROLLING, TurnPhase.ANIMATING_MOVE -> TurnPhase.WAITING_FOR_ROLL
            else -> state.turnPhase
        }
        val safeState = state.copy(turnPhase = stablePhase)
        val json = encodeGameState(safeState)
        context.ludoDataStore.edit { prefs ->
            prefs[keySavedGameJson] = json
            prefs[keyAutoMoveSingle] = state.autoMoveSingleOption
        }
    }

    suspend fun setAutoMove(enabled: Boolean) {
        context.ludoDataStore.edit { prefs ->
            prefs[keyAutoMoveSingle] = enabled
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.ludoDataStore.edit { prefs ->
            prefs[keySoundEnabled] = enabled
        }
    }

    suspend fun clearSavedGame() {
        context.ludoDataStore.edit { prefs ->
            prefs.remove(keySavedGameJson)
        }
    }

    internal fun encodeGameState(state: GameState): String {
        val root = JSONObject()
        root.put("currentPlayerIndex", state.currentPlayerIndex)
        root.put("diceValue", state.diceValue)
        root.put("turnPhase", state.turnPhase.name)
        root.put("consecutiveSixes", state.consecutiveSixes)
        root.put("autoMoveSingleOption", state.autoMoveSingleOption)
        root.put("moveCount", state.moveCount)
        root.put("category", state.category.name)
        root.put("oneKillStartPawnsOut", state.oneKillStartPawnsOut)
        root.put("aiDifficulty", state.aiDifficulty.name)
        root.put("isTeamUp", state.isTeamUp)

        val winnersArray = JSONArray()
        state.winnerOrder.forEach { winnersArray.put(it.name) }
        root.put("winnerOrder", winnersArray)

        val playersArray = JSONArray()
        state.players.forEach { player ->
            val pObj = JSONObject()
            pObj.put("color", player.color.name)
            pObj.put("name", player.name)
            pObj.put("isComputer", player.isComputer)
            val tokensArray = JSONArray()
            player.tokens.forEach { token ->
                val tObj = JSONObject()
                tObj.put("id", token.id)
                tObj.put("progress", token.progress)
                tObj.put("hasMask", token.hasMask)
                tokensArray.put(tObj)
            }
            pObj.put("tokens", tokensArray)
            playersArray.put(pObj)
        }
        root.put("players", playersArray)
        return root.toString()
    }

    internal fun decodeGameState(raw: String): GameState? {
        val root = JSONObject(raw)
        val playersArray = root.getJSONArray("players")
        if (playersArray.length() < 2) return null

        val players = mutableListOf<Player>()
        for (i in 0 until playersArray.length()) {
            val pObj = playersArray.getJSONObject(i)
            val color = PlayerColor.valueOf(pObj.getString("color"))
            val name = pObj.getString("name")
            val isComputer = pObj.optBoolean("isComputer", false)
            val tokensArray = pObj.getJSONArray("tokens")
            val tokens = mutableListOf<Token>()
            for (j in 0 until tokensArray.length()) {
                val tObj = tokensArray.getJSONObject(j)
                tokens.add(
                    Token(
                        id = tObj.getInt("id"),
                        color = color,
                        progress = tObj.getInt("progress"),
                        hasMask = tObj.optBoolean("hasMask", false),
                    )
                )
            }
            players.add(Player(color = color, name = name, tokens = tokens, isComputer = isComputer))
        }

        val currentPlayerIndex = root.getInt("currentPlayerIndex").coerceIn(0, players.lastIndex)
        val diceValue = root.getInt("diceValue").coerceIn(1, 6)
        val phase = runCatching {
            TurnPhase.valueOf(root.getString("turnPhase"))
        }.getOrDefault(TurnPhase.WAITING_FOR_ROLL)
        val consecutiveSixes = root.optInt("consecutiveSixes", 0)
        val autoMove = root.optBoolean("autoMoveSingleOption", false)
        val moveCount = root.optInt("moveCount", 0)
        val category = runCatching {
            GameCategory.valueOf(root.optString("category", GameCategory.CLASSIC.name))
        }.getOrDefault(GameCategory.CLASSIC)
        val oneKillStartPawnsOut = root.optInt("oneKillStartPawnsOut", 0).coerceIn(0, 2)
        val aiDifficulty = runCatching {
            AiDifficulty.valueOf(root.optString("aiDifficulty", AiDifficulty.MEDIUM.name))
        }.getOrDefault(AiDifficulty.MEDIUM)
        val isTeamUp = root.optBoolean("isTeamUp", false)

        val winnerOrder = mutableListOf<PlayerColor>()
        val winnersArray = root.optJSONArray("winnerOrder")
        if (winnersArray != null) {
            for (i in 0 until winnersArray.length()) {
                runCatching { PlayerColor.valueOf(winnersArray.getString(i)) }
                    .getOrNull()
                    ?.let { winnerOrder.add(it) }
            }
        }

        val banner = when (phase) {
            TurnPhase.SELECTING_TOKEN -> {
                val valid = com.example.game.LudoEngine.legalTokenIds(players[currentPlayerIndex], diceValue, category).size
                StatusBanner.SelectPawn(valid)
            }
            TurnPhase.GAME_OVER -> {
                val winnerName = if (isTeamUp) {
                    val winningTeam = winnerOrder.firstOrNull()?.teamNumber() ?: players[currentPlayerIndex].color.teamNumber()
                    "Team $winningTeam"
                } else {
                    winnerOrder.firstOrNull()?.let { c ->
                        players.firstOrNull { it.color == c }?.name
                    } ?: players[currentPlayerIndex].name
                }
                StatusBanner.Winner(winnerName)
            }
            else -> StatusBanner.TapToRoll
        }

        return GameState(
            players = players,
            currentPlayerIndex = currentPlayerIndex,
            diceValue = diceValue,
            turnPhase = phase,
            consecutiveSixes = consecutiveSixes,
            winnerOrder = winnerOrder,
            autoMoveSingleOption = autoMove,
            statusBanner = banner,
            moveCount = moveCount,
            category = category,
            oneKillStartPawnsOut = oneKillStartPawnsOut,
            aiDifficulty = aiDifficulty,
            isTeamUp = isTeamUp,
        )
    }
}
