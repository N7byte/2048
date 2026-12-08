package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.BoardSnapshot
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameState
import com.example.game.Tile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "puzzle_2048_prefs")

class PreferencesDataSource(private val context: Context) {
    private object Keys {
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val MASTER_SOUND_ENABLED = booleanPreferencesKey("master_sound_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val BEST_SCORE = intPreferencesKey("best_score")
        val CLASSIC_GAME_JSON = stringPreferencesKey("classic_game_json")
        val DAILY_GAME_JSON = stringPreferencesKey("daily_game_json")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val boardTheme = prefs[Keys.BOARD_THEME]
            ?.let { runCatching { BoardTheme.valueOf(it) }.getOrNull() }
            ?: BoardTheme.CREAM
        UserSettings(
            boardTheme = boardTheme,
            masterSoundEnabled = prefs[Keys.MASTER_SOUND_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    val bestScoreFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.BEST_SCORE] ?: 0
    }

    val dailySavedDateKeyFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_GAME_JSON]?.let { json ->
            runCatching { JSONObject(json).optString("dailyDateKey") }.getOrNull()
        }
    }

    suspend fun setBoardTheme(theme: BoardTheme) {
        context.dataStore.edit { it[Keys.BOARD_THEME] = theme.name }
    }

    suspend fun setMasterSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.dataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateBestScore(score: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BEST_SCORE] ?: 0
            if (score > current) {
                prefs[Keys.BEST_SCORE] = score
            }
        }
    }

    suspend fun saveClassicGame(state: GameState) {
        val serialized = serializeGameState(state)
        context.dataStore.edit { prefs ->
            prefs[Keys.CLASSIC_GAME_JSON] = serialized
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (state.bestScore > currentBest) {
                prefs[Keys.BEST_SCORE] = state.bestScore
            }
        }
    }

    suspend fun loadClassicGame(): GameState? {
        val prefs = context.dataStore.data.first()
        val raw = prefs[Keys.CLASSIC_GAME_JSON] ?: return null
        val best = prefs[Keys.BEST_SCORE] ?: 0
        return deserializeGameState(raw, best)
    }

    suspend fun saveDailyGame(state: GameState) {
        val serialized = serializeGameState(state)
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_GAME_JSON] = serialized
        }
    }

    suspend fun loadDailyGame(todayKey: String): GameState? {
        val prefs = context.dataStore.data.first()
        val raw = prefs[Keys.DAILY_GAME_JSON] ?: return null
        val best = prefs[Keys.BEST_SCORE] ?: 0
        val parsed = deserializeGameState(raw, best) ?: return null
        return if (parsed.dailyDateKey == todayKey) parsed else null
    }

    suspend fun clearAllGameAndStatsData() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.BEST_SCORE)
            prefs.remove(Keys.CLASSIC_GAME_JSON)
            prefs.remove(Keys.DAILY_GAME_JSON)
        }
    }

    private fun serializeGameState(state: GameState): String {
        val root = JSONObject()
        root.put("mode", state.mode.name)
        root.put("score", state.score)
        root.put("moves", state.moves)
        root.put("hasWon", state.hasWon)
        root.put("hasReached2048", state.hasReached2048)
        root.put("keepGoing", state.keepGoing)
        root.put("isGameOver", state.isGameOver)
        root.put("dailyDateKey", state.dailyDateKey)
        root.put("dailyTargetTile", state.dailyTargetTile)
        root.put("dailyMaxMoves", state.dailyMaxMoves)
        root.put("tiles", serializeTiles(state.tiles))

        val undoArray = JSONArray()
        for (snap in state.undoStack) {
            val snapObj = JSONObject()
            snapObj.put("score", snap.score)
            snapObj.put("moves", snap.moves)
            snapObj.put("hasWon", snap.hasWon)
            snapObj.put("hasReached2048", snap.hasReached2048)
            snapObj.put("keepGoing", snap.keepGoing)
            snapObj.put("tiles", serializeTiles(snap.tiles))
            undoArray.put(snapObj)
        }
        root.put("undoStack", undoArray)
        return root.toString()
    }

    private fun serializeTiles(tiles: List<Tile>): JSONArray {
        val array = JSONArray()
        for (tile in tiles) {
            val obj = JSONObject()
            obj.put("id", tile.id)
            obj.put("value", tile.value)
            obj.put("row", tile.row)
            obj.put("col", tile.col)
            array.put(obj)
        }
        return array
    }

    private fun deserializeGameState(raw: String, bestScore: Int): GameState? {
        return runCatching {
            val root = JSONObject(raw)
            val mode = runCatching { GameMode.valueOf(root.optString("mode")) }.getOrDefault(GameMode.CLASSIC)
            val tiles = deserializeTiles(root.getJSONArray("tiles"))
            val undoArray = root.optJSONArray("undoStack") ?: JSONArray()
            val undoStack = buildList {
                for (i in 0 until undoArray.length()) {
                    val obj = undoArray.getJSONObject(i)
                    add(
                        BoardSnapshot(
                            tiles = deserializeTiles(obj.getJSONArray("tiles")),
                            score = obj.getInt("score"),
                            moves = obj.getInt("moves"),
                            hasWon = obj.optBoolean("hasWon", false),
                            hasReached2048 = obj.optBoolean("hasReached2048", false),
                            keepGoing = obj.optBoolean("keepGoing", false),
                        ),
                    )
                }
            }
            val maxId = maxOf(
                tiles.maxOfOrNull { it.id } ?: 0L,
                undoStack.flatMap { it.tiles }.maxOfOrNull { it.id } ?: 0L,
            )
            GameEngine.ensureMinTileId(maxId)

            GameState(
                mode = mode,
                tiles = tiles,
                score = root.getInt("score"),
                bestScore = maxOf(bestScore, root.getInt("score")),
                moves = root.getInt("moves"),
                hasWon = root.optBoolean("hasWon", false),
                hasReached2048 = root.optBoolean("hasReached2048", false) || tiles.any { it.value >= GameEngine.CLASSIC_WIN_TILE },
                keepGoing = root.optBoolean("keepGoing", false),
                isGameOver = root.optBoolean("isGameOver", false),
                undoStack = undoStack,
                dailyDateKey = root.optString("dailyDateKey", ""),
                dailyTargetTile = root.optInt("dailyTargetTile", GameEngine.DAILY_WIN_TILE),
                dailyMaxMoves = root.optInt("dailyMaxMoves", GameEngine.DAILY_MAX_MOVES),
            )
        }.getOrNull()
    }

    private fun deserializeTiles(array: JSONArray): List<Tile> = buildList {
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            add(
                Tile(
                    id = obj.getLong("id"),
                    value = obj.getInt("value"),
                    row = obj.getInt("row"),
                    col = obj.getInt("col"),
                ),
            )
        }
    }
}
