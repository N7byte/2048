package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.ComboCelebration
import com.example.ui.GameViewModel
import com.example.ui.MilestoneCelebration
import com.example.ui.components.AnimatedLogoIntroOverlay
import com.example.ui.components.FloatingBottomNav
import com.example.ui.components.SideNavRail
import com.example.ui.screens.DailyScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.GlassyBackdrop
import com.example.ui.theme.Puzzle2048Theme
import com.example.ui.theme.PuzzleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> viewModel.onForegroundChanged(true)
                        Lifecycle.Event.ON_PAUSE -> viewModel.onForegroundChanged(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            Puzzle2048Theme(boardTheme = settings.boardTheme) {
                val view = LocalView.current
                val isGlassy = PuzzleTheme.isGlassy
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as? Activity)?.window
                        if (window != null) {
                            val controller = WindowCompat.getInsetsController(window, view)
                            controller.isAppearanceLightStatusBars = !isGlassy
                            controller.isAppearanceLightNavigationBars = !isGlassy
                        }
                    }
                }
                Puzzle2048App(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun Puzzle2048App(viewModel: GameViewModel) {
    val palette = PuzzleTheme.palette
    val isGlassy = PuzzleTheme.isGlassy
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val statistics by viewModel.statistics.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val dailySummary by viewModel.dailySummary.collectAsStateWithLifecycle()
    val lastScoreDelta by viewModel.lastScoreDelta.collectAsStateWithLifecycle()
    val comboCelebration by viewModel.comboCelebration.collectAsStateWithLifecycle()
    val milestoneCelebration by viewModel.milestoneCelebration.collectAsStateWithLifecycle()
    val gameOverRestartSeconds by viewModel.gameOverRestartSeconds.collectAsStateWithLifecycle()

    var showSplashLogo by rememberSaveable { mutableStateOf(true) }

    BackHandler(enabled = selectedTab != AppTab.PLAY) {
        viewModel.selectTab(AppTab.PLAY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isGlassy) {
            GlassyBackdrop(modifier = Modifier.fillMaxSize())
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isGlassy) Color.Transparent else palette.bg),
        ) {
        val useSideRail = maxWidth >= 600.dp

        if (useSideRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                SideNavRail(
                    selectedTab = selectedTab,
                    onSelectTab = viewModel::selectTab,
                )
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        gameState = gameState,
                        settings = settings,
                        statistics = statistics,
                        history = history,
                        historyFilter = historyFilter,
                        dailySummary = dailySummary,
                        lastScoreDelta = lastScoreDelta,
                        comboCelebration = comboCelebration,
                        milestoneCelebration = milestoneCelebration,
                        gameOverRestartSeconds = gameOverRestartSeconds,
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = if (isGlassy) Color.Transparent else palette.bg,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    FloatingBottomNav(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab,
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabContent(
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        gameState = gameState,
                        settings = settings,
                        statistics = statistics,
                        history = history,
                        historyFilter = historyFilter,
                        dailySummary = dailySummary,
                        lastScoreDelta = lastScoreDelta,
                        comboCelebration = comboCelebration,
                        milestoneCelebration = milestoneCelebration,
                        gameOverRestartSeconds = gameOverRestartSeconds,
                    )
                }
            }
        }
        }

        AnimatedLogoIntroOverlay(
            visible = showSplashLogo,
            onFinished = { showSplashLogo = false },
        )
    }
}

@Composable
private fun TabContent(
    selectedTab: AppTab,
    viewModel: GameViewModel,
    gameState: com.example.game.GameState,
    settings: com.example.data.UserSettings,
    statistics: com.example.data.GameStatistics,
    history: List<com.example.data.local.GameHistoryEntity>,
    historyFilter: com.example.ui.HistoryFilter,
    dailySummary: com.example.data.DailySummary,
    lastScoreDelta: Pair<Long, Int>?,
    comboCelebration: ComboCelebration?,
    milestoneCelebration: MilestoneCelebration?,
    gameOverRestartSeconds: Int?,
) {
    Crossfade(
        targetState = selectedTab,
        animationSpec = tween(160),
        label = "tabCrossfade",
    ) { tab ->
        when (tab) {
            AppTab.PLAY -> PlayScreen(
                gameState = gameState,
                settings = settings,
                dailyStreak = dailySummary.currentStreak,
                lastScoreDelta = lastScoreDelta,
                comboCelebration = comboCelebration,
                milestoneCelebration = milestoneCelebration,
                gameOverRestartSeconds = gameOverRestartSeconds,
                onSwipe = viewModel::move,
                onNewGame = viewModel::startNewGame,
                onUndo = viewModel::undo,
                onKeepGoing = viewModel::keepGoing,
                onExitDailyToClassic = viewModel::switchToClassic,
                onOpenDaily = { viewModel.selectTab(AppTab.DAILY) },
            )
            AppTab.DAILY -> DailyScreen(
                dailySummary = dailySummary,
                boardTheme = settings.boardTheme,
                onPlayDaily = { viewModel.launchDailyChallenge() },
            )
            AppTab.STATS -> StatsScreen(
                statistics = statistics,
                boardTheme = settings.boardTheme,
            )
            AppTab.HISTORY -> HistoryScreen(
                history = history,
                filter = historyFilter,
                boardTheme = settings.boardTheme,
                onSelectFilter = viewModel::setHistoryFilter,
            )
            AppTab.SETTINGS -> SettingsScreen(
                settings = settings,
                onSelectBoardTheme = viewModel::setBoardTheme,
                onToggleMasterSound = viewModel::setMasterSoundEnabled,
                onToggleSound = viewModel::setSoundEnabled,
                onToggleMusic = viewModel::setMusicEnabled,
                onSfxVolumeChange = viewModel::setSfxVolume,
                onMusicVolumeChange = viewModel::setMusicVolume,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onResetSavedData = viewModel::resetSavedData,
                onButtonClick = viewModel::playButtonClick,
            )
        }
    }
}
