package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserSettings
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GameState
import com.example.ui.ComboCelebration
import com.example.ui.MilestoneCelebration
import com.example.ui.components.ComboBanner
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameBoard
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlinx.coroutines.delay
import java.text.NumberFormat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayScreen(
    gameState: GameState,
    settings: UserSettings,
    dailyStreak: Int,
    lastScoreDelta: Pair<Long, Int>?,
    comboCelebration: ComboCelebration?,
    milestoneCelebration: MilestoneCelebration?,
    gameOverRestartSeconds: Int?,
    onSwipe: (Direction) -> Unit,
    onNewGame: () -> Unit,
    onUndo: () -> Unit,
    onKeepGoing: () -> Unit,
    onExitDailyToClassic: () -> Unit,
    onOpenDaily: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    val focusRequester = remember { FocusRequester() }
    val numberFormat = remember { NumberFormat.getIntegerInstance() }

    var showDelta by remember { mutableStateOf(false) }
    var deltaValue by remember { mutableStateOf(0) }

    LaunchedEffect(lastScoreDelta) {
        if (lastScoreDelta != null && lastScoreDelta.second > 0) {
            deltaValue = lastScoreDelta.second
            showDelta = true
            delay(550L)
            showDelta = false
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionUp, Key.W -> {
                        onSwipe(Direction.UP); true
                    }
                    Key.DirectionDown, Key.S -> {
                        onSwipe(Direction.DOWN); true
                    }
                    Key.DirectionLeft, Key.A -> {
                        onSwipe(Direction.LEFT); true
                    }
                    Key.DirectionRight, Key.D -> {
                        onSwipe(Direction.RIGHT); true
                    }
                    else -> false
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header: 2048 title + Score & Best cards
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompactWidth = maxWidth < 340.dp
                val titleFontSize = if (isCompactWidth) 38.sp else 46.sp
                val scoreMinWidth = if (isCompactWidth) 76.dp else 88.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            color = palette.text,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = titleFontSize,
                            lineHeight = titleFontSize,
                            letterSpacing = (-2).sp,
                            maxLines = 1,
                        )
                        if (gameState.mode == GameMode.DAILY) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.accentLavender)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.daily_mode_badge_format,
                                            gameState.moves,
                                            gameState.dailyMaxMoves,
                                        ),
                                        color = palette.accentLavenderText,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onExitDailyToClassic() }
                                        .testTag("exit_daily_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.surface,
                                    border = BorderStroke(1.dp, palette.border),
                                ) {
                                    Text(
                                        text = stringResource(R.string.daily_exit_to_classic),
                                        color = palette.text,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.subtitle_join_tiles),
                                color = palette.muted,
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                        StreakFlameBadge(
                            streak = dailyStreak,
                            onClick = onOpenDaily,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box {
                            ScoreCard(
                                label = stringResource(R.string.label_score),
                                value = numberFormat.format(gameState.score),
                                minWidth = scoreMinWidth,
                                modifier = Modifier.testTag("score_card"),
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = showDelta,
                                enter = fadeIn() + slideInVertically { it / 2 },
                                exit = fadeOut() + slideOutVertically { -it / 2 },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 8.dp),
                            ) {
                                Text(
                                    text = "+$deltaValue",
                                    color = palette.gold,
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                        ScoreCard(
                            label = stringResource(R.string.label_best),
                            value = numberFormat.format(gameState.bestScore),
                            minWidth = scoreMinWidth,
                            modifier = Modifier.testTag("best_card"),
                        )
                    }
                }
            }

            // Action Controls: New Game, Undo, Theme Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onNewGame,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("new_game_button"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.primaryText,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_new_game),
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                    )
                }

                val undoEnabled = gameState.canUndo && !gameState.showWinOverlay
                OutlinedButton(
                    onClick = onUndo,
                    enabled = undoEnabled,
                    modifier = Modifier
                        .height(48.dp)
                        .alpha(if (undoEnabled) 1f else 0.45f)
                        .testTag("undo_button"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.text,
                        disabledContainerColor = palette.surface,
                        disabledContentColor = palette.muted,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_undo),
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                    )
                }
            }

            // Centered 4x4 Game Board + Floating Combo Banner
            Box(modifier = Modifier.fillMaxWidth()) {
                GameBoard(
                    gameState = gameState,
                    boardTheme = settings.boardTheme,
                    gameOverRestartSeconds = gameOverRestartSeconds,
                    onSwipe = onSwipe,
                    onKeepGoing = onKeepGoing,
                    onNewGame = onNewGame,
                    onUndo = onUndo,
                    modifier = Modifier.fillMaxWidth(),
                )
                ComboBanner(
                    combo = comboCelebration,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                )
            }

            // How to Play Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.board),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = palette.text,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.how_to_play_title),
                            color = palette.text,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = stringResource(R.string.how_to_play_body),
                            color = palette.muted,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }
        }
        }

        ConfettiCelebrationOverlay(
            celebration = milestoneCelebration,
        )
    }
}

@Composable
private fun StreakFlameBadge(
    streak: Int,
    onClick: () -> Unit,
) {
    val palette = PuzzleTheme.palette
    val hasStreak = streak > 0
    Surface(
        modifier = Modifier
            .padding(top = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("play_daily_streak_badge"),
        shape = RoundedCornerShape(12.dp),
        color = if (hasStreak) palette.accentPeach else palette.surface,
        border = if (hasStreak) null else BorderStroke(1.dp, palette.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (hasStreak) palette.accentPeachText else palette.muted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.play_daily_streak_format, streak),
                color = if (hasStreak) palette.accentPeachText else palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ScoreCard(
    label: String,
    value: String,
    minWidth: androidx.compose.ui.unit.Dp = 88.dp,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    Surface(
        modifier = modifier.widthIn(min = minWidth),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
            )
            Text(
                text = value,
                color = palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                maxLines = 1,
            )
        }
    }
}
