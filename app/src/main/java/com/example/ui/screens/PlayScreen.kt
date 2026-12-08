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
import com.example.ui.components.AnimatedLogoMark
import com.example.ui.components.GameBoard
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlinx.coroutines.delay
import java.text.NumberFormat

@Composable
fun PlayScreen(
    gameState: GameState,
    settings: UserSettings,
    lastScoreDelta: Pair<Long, Int>?,
    onSwipe: (Direction) -> Unit,
    onNewGame: () -> Unit,
    onUndo: () -> Unit,
    onKeepGoing: () -> Unit,
    onExitDailyToClassic: () -> Unit,
    onLogoClick: () -> Unit = {},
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

    Column(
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
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header: Animated Logo + 2048 title + Score & Best cards
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompactWidth = maxWidth < 350.dp
                val logoSize = if (isCompactWidth) 38.dp else 44.dp
                val titleFontSize = if (isCompactWidth) 32.sp else 40.sp
                val scoreMinWidth = if (isCompactWidth) 74.dp else 88.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AnimatedLogoMark(
                                size = logoSize,
                                onClick = onLogoClick,
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                color = palette.text,
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = titleFontSize,
                                lineHeight = titleFontSize,
                                letterSpacing = (-1.5).sp,
                                maxLines = 1,
                            )
                        }
                        if (gameState.mode == GameMode.DAILY) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.accentLavender)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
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
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.daily_exit_to_classic),
                                    color = palette.muted,
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onExitDailyToClassic() }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("exit_daily_button"),
                                )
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

                OutlinedButton(
                    onClick = onUndo,
                    enabled = gameState.canUndo,
                    modifier = Modifier
                        .height(48.dp)
                        .alpha(if (gameState.canUndo) 1f else 0.45f)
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

            // Centered 4x4 Game Board
            GameBoard(
                gameState = gameState,
                boardTheme = settings.boardTheme,
                onSwipe = onSwipe,
                onKeepGoing = onKeepGoing,
                onNewGame = onNewGame,
                onUndo = onUndo,
                modifier = Modifier.fillMaxWidth(),
            )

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
