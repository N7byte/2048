package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoardTheme
import com.example.data.DailySummary
import com.example.data.DateUtils
import com.example.data.GameRepository
import com.example.data.GameStatistics
import com.example.data.PreferencesDataSource
import com.example.data.UserSettings
import com.example.data.local.AppDatabase
import com.example.data.local.GameHistoryEntity
import com.example.feedback.FeedbackManager
import com.example.game.Direction
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    PLAY,
    DAILY,
    STATS,
    HISTORY,
    SETTINGS,
}

enum class HistoryFilter {
    ALL,
    WINS,
    DAILY,
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val prefs = PreferencesDataSource(application)
    private val repository = GameRepository(database.gameDao(), prefs)
    private val feedbackManager = FeedbackManager(application)

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    val statistics: StateFlow<GameStatistics> = repository.statisticsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameStatistics(),
    )

    val history: StateFlow<List<GameHistoryEntity>> = repository.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val dailySummary: StateFlow<DailySummary> = repository.dailySummaryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailySummary(
            todayDateKey = DateUtils.todayKey(),
            formattedDate = DateUtils.formattedTodayHeader(),
            currentStreak = 0,
            bestStreak = 0,
            weekDays = emptyList(),
            previewBoard = List(16) { 0 },
            isTodayCompleted = false,
            hasInProgressToday = false,
            hoursUntilNext = 0,
            minutesUntilNext = 0,
        ),
    )

    private val _selectedTab = MutableStateFlow(AppTab.PLAY)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _historyFilter = MutableStateFlow(HistoryFilter.ALL)
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter.asStateFlow()

    private val _gameState = MutableStateFlow(
        GameState(
            mode = GameMode.CLASSIC,
            tiles = GameEngine.createClassicBoard(),
        ),
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _lastScoreDelta = MutableStateFlow<Pair<Long, Int>?>(null)
    val lastScoreDelta: StateFlow<Pair<Long, Int>?> = _lastScoreDelta.asStateFlow()

    private var clearGhostJob: Job? = null
    private var recordedCurrentClassicRun = false
    private var recordedCurrentDailyRun = false

    init {
        viewModelScope.launch {
            settings.collect { latestSettings ->
                feedbackManager.updateSettings(latestSettings)
            }
        }
        viewModelScope.launch {
            val saved = repository.loadClassicGame()
            if (saved != null && saved.tiles.isNotEmpty()) {
                _gameState.value = saved
                recordedCurrentClassicRun = saved.isGameOver
            } else {
                val best = repository.bestScoreFlow.first()
                val fresh = GameState(
                    mode = GameMode.CLASSIC,
                    tiles = GameEngine.createClassicBoard(),
                    bestScore = best,
                )
                _gameState.value = fresh
                repository.saveClassicGame(fresh)
            }
        }
        viewModelScope.launch {
            repository.bestScoreFlow.collect { best ->
                _gameState.update { state ->
                    if (best > state.bestScore) state.copy(bestScore = best) else state
                }
            }
        }
    }

    fun onForegroundChanged(foregrounded: Boolean) {
        feedbackManager.onForegroundChanged(foregrounded)
    }

    fun playButtonClick() {
        feedbackManager.playButtonClick(settings.value)
    }

    fun selectTab(tab: AppTab) {
        if (_selectedTab.value != tab) {
            feedbackManager.playButtonClick(settings.value)
            _selectedTab.value = tab
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        if (_historyFilter.value != filter) {
            feedbackManager.playButtonClick(settings.value)
            _historyFilter.value = filter
        }
    }

    fun move(direction: Direction) {
        val current = _gameState.value
        val (next, result) = GameEngine.applyMove(current, direction)
        if (!result.moved) return

        val wonJustNow = !current.hasWon && next.hasWon
        val reached2048FirstTime = !current.hasReached2048 && next.hasReached2048
        val gameOverJustNow = !current.isGameOver && next.isGameOver

        _gameState.value = next

        if (result.scoreGained > 0) {
            _lastScoreDelta.value = System.nanoTime() to result.scoreGained
        }

        feedbackManager.onMove(
            moved = result.moved,
            mergedValues = result.mergedValues,
            reached2048FirstTime = reached2048FirstTime,
            gameOverJustNow = gameOverJustNow,
            settings = settings.value,
        )

        clearGhostJob?.cancel()
        clearGhostJob = viewModelScope.launch {
            delay(130L)
            _gameState.update { it.copy(ghostTiles = emptyList()) }
        }

        viewModelScope.launch {
            persistActiveGame(next)
            if (next.mode == GameMode.CLASSIC) {
                if ((wonJustNow || gameOverJustNow) && !recordedCurrentClassicRun) {
                    recordedCurrentClassicRun = true
                    repository.recordCompletedGame(
                        score = next.score,
                        highestTile = next.highestTile,
                        moves = next.moves,
                        isWin = next.hasWon,
                        isDaily = false,
                    )
                }
            } else {
                if ((wonJustNow || gameOverJustNow) && !recordedCurrentDailyRun) {
                    recordedCurrentDailyRun = true
                    repository.recordCompletedGame(
                        score = next.score,
                        highestTile = next.highestTile,
                        moves = next.moves,
                        isWin = next.hasWon,
                        isDaily = true,
                        dailyDateKey = next.dailyDateKey,
                    )
                }
            }
        }
    }

    fun undo() {
        val current = _gameState.value
        if (!current.canUndo) return
        feedbackManager.playUndo(settings.value)
        val undone = GameEngine.undo(current)
        _gameState.value = undone
        if (undone.mode == GameMode.CLASSIC) {
            recordedCurrentClassicRun = false
        } else {
            recordedCurrentDailyRun = false
        }
        viewModelScope.launch {
            persistActiveGame(undone)
        }
    }

    fun keepGoing() {
        feedbackManager.playButtonClick(settings.value)
        val updated = _gameState.value.copy(keepGoing = true)
        _gameState.value = updated
        viewModelScope.launch {
            persistActiveGame(updated)
        }
    }

    fun startNewGame() {
        val current = _gameState.value
        feedbackManager.playNewGame(settings.value)
        viewModelScope.launch {
            if (current.moves >= 4 && !current.isGameOver && !current.hasWon) {
                val alreadyRecorded = if (current.mode == GameMode.CLASSIC) recordedCurrentClassicRun else recordedCurrentDailyRun
                if (!alreadyRecorded) {
                    repository.recordCompletedGame(
                        score = current.score,
                        highestTile = current.highestTile,
                        moves = current.moves,
                        isWin = current.hasWon,
                        isDaily = current.mode == GameMode.DAILY,
                        dailyDateKey = current.dailyDateKey,
                    )
                }
            }
            if (current.mode == GameMode.DAILY) {
                startFreshDailyGame()
            } else {
                startFreshClassicGame(current.bestScore)
            }
        }
    }

    fun switchToClassic() {
        feedbackManager.playButtonClick(settings.value)
        viewModelScope.launch {
            val saved = repository.loadClassicGame()
            if (saved != null && saved.tiles.isNotEmpty()) {
                _gameState.value = saved
                recordedCurrentClassicRun = saved.isGameOver || saved.hasWon
            } else {
                startFreshClassicGame(_gameState.value.bestScore)
            }
            _selectedTab.value = AppTab.PLAY
        }
    }

    fun launchDailyChallenge(forceRestart: Boolean = false) {
        feedbackManager.playNewGame(settings.value)
        viewModelScope.launch {
            val todayKey = DateUtils.todayKey()
            val savedDaily = if (forceRestart) null else repository.loadDailyGame(todayKey)
            if (savedDaily != null && savedDaily.tiles.isNotEmpty() && !savedDaily.isGameOver && !savedDaily.hasWon) {
                _gameState.value = savedDaily
                recordedCurrentDailyRun = false
            } else {
                startFreshDailyGame()
            }
            _selectedTab.value = AppTab.PLAY
        }
    }

    fun setBoardTheme(theme: BoardTheme) {
        feedbackManager.playButtonClick(settings.value)
        viewModelScope.launch { repository.setBoardTheme(theme) }
    }

    fun setMasterSoundEnabled(enabled: Boolean) {
        val updated = settings.value.copy(masterSoundEnabled = enabled)
        feedbackManager.updateSettings(updated)
        if (enabled) {
            feedbackManager.playButtonClick(updated)
        }
        viewModelScope.launch { repository.setMasterSoundEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        val updated = settings.value.copy(soundEnabled = enabled)
        feedbackManager.updateSettings(updated)
        if (enabled) {
            feedbackManager.playButtonClick(updated)
        }
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        val updated = settings.value.copy(musicEnabled = enabled)
        feedbackManager.updateSettings(updated)
        feedbackManager.playButtonClick(updated)
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val updated = settings.value.copy(sfxVolume = clamped)
        feedbackManager.updateSettings(updated)
        viewModelScope.launch { repository.setSfxVolume(clamped) }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val updated = settings.value.copy(musicVolume = clamped)
        feedbackManager.updateSettings(updated)
        viewModelScope.launch { repository.setMusicVolume(clamped) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        val updated = settings.value.copy(hapticsEnabled = enabled)
        feedbackManager.playButtonClick(updated)
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun resetSavedData() {
        feedbackManager.playNewGame(settings.value)
        viewModelScope.launch {
            repository.resetAllSavedData()
            recordedCurrentClassicRun = false
            recordedCurrentDailyRun = false
            val fresh = GameState(
                mode = GameMode.CLASSIC,
                tiles = GameEngine.createClassicBoard(),
                bestScore = 0,
            )
            _gameState.value = fresh
            repository.saveClassicGame(fresh)
        }
    }

    private suspend fun startFreshClassicGame(bestScore: Int) {
        recordedCurrentClassicRun = false
        val fresh = GameState(
            mode = GameMode.CLASSIC,
            tiles = GameEngine.createClassicBoard(),
            bestScore = maxOf(bestScore, _gameState.value.bestScore),
        )
        _gameState.value = fresh
        repository.saveClassicGame(fresh)
    }

    private suspend fun startFreshDailyGame() {
        recordedCurrentDailyRun = false
        val todayKey = DateUtils.todayKey()
        val fresh = GameState(
            mode = GameMode.DAILY,
            tiles = GameEngine.createDailyBoard(todayKey),
            bestScore = _gameState.value.bestScore,
            dailyDateKey = todayKey,
            dailyTargetTile = GameEngine.DAILY_WIN_TILE,
            dailyMaxMoves = GameEngine.DAILY_MAX_MOVES,
        )
        _gameState.value = fresh
        repository.saveDailyGame(fresh)
    }

    private suspend fun persistActiveGame(state: GameState) {
        if (state.mode == GameMode.CLASSIC) {
            repository.saveClassicGame(state)
        } else {
            repository.saveDailyGame(state)
        }
    }

    override fun onCleared() {
        super.onCleared()
        feedbackManager.release()
    }
}
