package com.example.data

import com.example.data.local.DailyCompletionEntity
import com.example.data.local.GameDao
import com.example.data.local.GameHistoryEntity
import com.example.game.GameEngine
import com.example.game.GameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GameRepository(
    private val gameDao: GameDao,
    private val prefs: PreferencesDataSource,
) {
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
    val bestScoreFlow: Flow<Int> = prefs.bestScoreFlow
    val historyFlow: Flow<List<GameHistoryEntity>> = gameDao.observeHistory()

    val statisticsFlow: Flow<GameStatistics> = combine(
        historyFlow,
        bestScoreFlow,
    ) { history, savedBest ->
        if (history.isEmpty()) {
            GameStatistics(bestScore = savedBest)
        } else {
            val gamesPlayed = history.size
            val wins = history.count { it.isWin }
            val winRate = ((wins.toFloat() / gamesPlayed.toFloat()) * 100f).toInt()
            val bestScore = maxOf(savedBest, history.maxOf { it.score })
            val highestTile = history.maxOf { it.highestTile }
            val averageScore = history.sumOf { it.score } / gamesPlayed
            val totalMoves = history.sumOf { it.moves }
            val milestones = listOf(128, 256, 512, 1024, 2048)
            val counts = milestones.associateWith { milestone ->
                history.count { it.highestTile >= milestone }
            }
            GameStatistics(
                gamesPlayed = gamesPlayed,
                wins = wins,
                winRatePercent = winRate,
                bestScore = bestScore,
                highestTile = highestTile,
                averageScore = averageScore,
                totalMoves = totalMoves,
                tileReachCounts = counts,
            )
        }
    }

    val dailySummaryFlow: Flow<DailySummary> = combine(
        gameDao.observeDailyCompletions(),
        prefs.dailySavedDateKeyFlow,
    ) { completions, savedDateKey ->
        val todayKey = DateUtils.todayKey()
        val completedKeys = completions.map { it.dateKey }.toSet()
        val (currentStreak, bestStreak) = calculateStreaks(completedKeys, todayKey)
        val weekDays = DateUtils.recentSevenDays().map { (key, letter, dayNum) ->
            DailyDayStatus(
                dateKey = key,
                dayLetter = letter,
                dayOfMonth = dayNum,
                isToday = key == todayKey,
                isCompleted = key in completedKeys,
            )
        }
        val starterTiles = GameEngine.createDailyBoard(todayKey)
        val preview = MutableList(16) { 0 }
        for (tile in starterTiles) {
            preview[tile.row * 4 + tile.col] = tile.value
        }
        val (hours, minutes) = DateUtils.timeUntilMidnight()
        DailySummary(
            todayDateKey = todayKey,
            formattedDate = DateUtils.formattedTodayHeader(),
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            weekDays = weekDays,
            previewBoard = preview,
            isTodayCompleted = todayKey in completedKeys,
            hasInProgressToday = savedDateKey == todayKey,
            hoursUntilNext = hours,
            minutesUntilNext = minutes,
        )
    }

    suspend fun setBoardTheme(theme: BoardTheme) = prefs.setBoardTheme(theme)
    suspend fun setMasterSoundEnabled(enabled: Boolean) = prefs.setMasterSoundEnabled(enabled)
    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)
    suspend fun setMusicEnabled(enabled: Boolean) = prefs.setMusicEnabled(enabled)
    suspend fun setSfxVolume(volume: Float) = prefs.setSfxVolume(volume)
    suspend fun setMusicVolume(volume: Float) = prefs.setMusicVolume(volume)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)

    suspend fun loadClassicGame(): GameState? = prefs.loadClassicGame()
    suspend fun saveClassicGame(state: GameState) = prefs.saveClassicGame(state)
    suspend fun loadDailyGame(todayKey: String): GameState? = prefs.loadDailyGame(todayKey)
    suspend fun saveDailyGame(state: GameState) = prefs.saveDailyGame(state)

    suspend fun recordCompletedGame(
        score: Int,
        highestTile: Int,
        moves: Int,
        isWin: Boolean,
        isDaily: Boolean,
        dailyDateKey: String = "",
    ) {
        if (moves <= 0) return
        prefs.updateBestScore(score)
        gameDao.insertHistory(
            GameHistoryEntity(
                score = score,
                highestTile = highestTile,
                moves = moves,
                isWin = isWin,
                isDaily = isDaily,
            ),
        )
        if (isDaily && isWin && dailyDateKey.isNotEmpty()) {
            gameDao.insertDailyCompletion(
                DailyCompletionEntity(
                    dateKey = dailyDateKey,
                    bestScore = score,
                    movesUsed = moves,
                ),
            )
        }
    }

    suspend fun resetAllSavedData() {
        prefs.clearAllGameAndStatsData()
        gameDao.clearHistory()
        gameDao.clearDailyCompletions()
    }

    private fun calculateStreaks(completedKeys: Set<String>, todayKey: String): Pair<Int, Int> {
        if (completedKeys.isEmpty()) return 0 to 0

        // Current streak: count backwards from today (or yesterday if today isn't completed yet)
        var cursor = if (todayKey in completedKeys) todayKey else DateUtils.previousDayKey(todayKey)
        var currentStreak = 0
        while (cursor.isNotEmpty() && cursor in completedKeys) {
            currentStreak++
            cursor = DateUtils.previousDayKey(cursor)
        }

        // Best streak across all recorded dates
        val sortedAsc = completedKeys.sorted()
        var best = 0
        var run = 0
        var expectedPrev = ""
        for (date in sortedAsc) {
            if (run == 0 || DateUtils.previousDayKey(date) == expectedPrev) {
                run++
            } else {
                run = 1
            }
            expectedPrev = date
            if (run > best) best = run
        }
        return currentStreak to maxOf(best, currentStreak)
    }
}
