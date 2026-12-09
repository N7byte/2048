package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.BoardTheme
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GameState
import com.example.game.Tile
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.math.abs

private data class FloatingScorePopup(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
)

@Composable
fun GameBoard(
    gameState: GameState,
    boardTheme: BoardTheme,
    gameOverRestartSeconds: Int? = null,
    onSwipe: (Direction) -> Unit,
    onKeepGoing: () -> Unit,
    onNewGame: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    val boardBg = BoardThemeColors.boardBackground(boardTheme)
    val cellBg = BoardThemeColors.emptyCellBackground(boardTheme)
    val swipeThresholdPx = with(LocalDensity.current) { 26.dp.toPx() }
    val canSwipe = !gameState.showWinOverlay && !gameState.showGameOverOverlay
    val floatingPopups = remember { mutableStateListOf<FloatingScorePopup>() }
    val seenMergedIds = remember { mutableSetOf<Long>() }

    LaunchedEffect(gameState.moves, gameState.tiles) {
        if (gameState.moves == 0) {
            seenMergedIds.clear()
            floatingPopups.clear()
        }
        for (tile in gameState.tiles) {
            if (tile.isMerged && seenMergedIds.add(tile.id)) {
                floatingPopups.add(
                    FloatingScorePopup(
                        id = tile.id,
                        value = tile.value,
                        row = tile.row,
                        col = tile.col,
                    ),
                )
            }
        }
    }

    val isGlassyBoard = boardTheme == BoardTheme.GLASSY
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(boardBg)
            .then(
                if (isGlassyBoard) {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0x28FFFFFF),
                                    Color(0x0AFFFFFF),
                                    Color(0x1438BDF8),
                                ),
                            ),
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0x94FFFFFF),
                                    Color(0x28FFFFFF),
                                    Color(0x52FFFFFF),
                                ),
                            ),
                            shape = RoundedCornerShape(22.dp),
                        )
                } else {
                    Modifier
                },
            )
            .testTag("game_board")
            .pointerInput(swipeThresholdPx, canSwipe) {
                if (!canSwipe) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break

                        val delta = change.position - change.previousPosition
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!triggered && (abs(totalDx) > swipeThresholdPx || abs(totalDy) > swipeThresholdPx)) {
                            triggered = true
                            change.consume()
                            val direction = if (abs(totalDx) > abs(totalDy)) {
                                if (totalDx > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (totalDy > 0f) Direction.DOWN else Direction.UP
                            }
                            onSwipe(direction)
                        }

                        if (!change.pressed) break
                    }
                }
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
        ) {
            val spacing = 10.dp
            val cellSize = (maxWidth - spacing * 3) / 4

            // Static 4x4 grid background slots
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                repeat(4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cellBg)
                                    .then(
                                        if (isGlassyBoard) {
                                            Modifier.border(
                                                width = 0.75.dp,
                                                color = Color(0x26FFFFFF),
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                    }
                }
            }

            // Ghost merging tiles sliding into merge destination
            for (ghost in gameState.ghostTiles) {
                key("ghost_${ghost.id}") {
                    AnimatedTileView(
                        tile = ghost,
                        cellSize = cellSize,
                        spacing = spacing,
                        boardTheme = boardTheme,
                    )
                }
            }

            // Active tiles with smooth position, spawn, and merge animations
            for (tile in gameState.tiles) {
                key(tile.id) {
                    AnimatedTileView(
                        tile = tile,
                        cellSize = cellSize,
                        spacing = spacing,
                        boardTheme = boardTheme,
                    )
                }
            }

            // Floating "+N" score popups rising and fading over merged tiles
            for (popup in floatingPopups) {
                key("popup_${popup.id}") {
                    FloatingTileScorePopup(
                        popup = popup,
                        cellSize = cellSize,
                        spacing = spacing,
                        onFinished = { floatingPopups.removeAll { it.id == popup.id } },
                    )
                }
            }
        }

        // Win overlay
        AnimatedVisibility(
            visible = gameState.showWinOverlay,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
        ) {
            BoardOverlay(
                title = if (gameState.mode == GameMode.DAILY) {
                    stringResource(R.string.daily_win_title)
                } else {
                    stringResource(R.string.win_title)
                },
                titleColor = palette.gold,
                subtitle = if (gameState.mode == GameMode.DAILY) {
                    stringResource(
                        R.string.daily_win_subtitle_format,
                        gameState.dailyTargetTile,
                        gameState.moves,
                    )
                } else {
                    stringResource(R.string.win_subtitle)
                },
                primaryLabel = stringResource(R.string.action_keep_going),
                onPrimaryClick = onKeepGoing,
                secondaryLabel = stringResource(R.string.action_new_game),
                onSecondaryClick = onNewGame,
                primaryTag = "win_keep_going_button",
                secondaryTag = "win_new_game_button",
            )
        }

        // Game Over overlay
        AnimatedVisibility(
            visible = gameState.showGameOverOverlay,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
        ) {
            val numberFormat = remember { NumberFormat.getIntegerInstance() }
            val formattedScore = remember(gameState.score) {
                numberFormat.format(gameState.score)
            }
            val gapToBest = (gameState.bestScore - gameState.score).coerceAtLeast(0)
            val bestGapNote = when {
                gapToBest > 0 -> stringResource(
                    R.string.game_over_best_gap_format,
                    numberFormat.format(gapToBest),
                )
                gameState.score > 0 -> stringResource(R.string.game_over_new_best)
                else -> null
            }
            val countdownNote = gameOverRestartSeconds?.let { sec ->
                stringResource(R.string.game_over_auto_restart_format, sec)
            }
            BoardOverlay(
                title = stringResource(R.string.game_over_title),
                titleColor = palette.text,
                subtitle = if (gameState.mode == GameMode.DAILY && gameState.moves >= gameState.dailyMaxMoves) {
                    stringResource(R.string.daily_game_over_subtitle_format, formattedScore)
                } else {
                    stringResource(R.string.game_over_subtitle_format, formattedScore)
                },
                highlightNote = bestGapNote,
                countdownNote = countdownNote,
                primaryLabel = stringResource(R.string.action_try_again),
                onPrimaryClick = onNewGame,
                emphasizePrimary = true,
                secondaryLabel = if (gameState.canUndo) stringResource(R.string.action_undo_last_move) else null,
                onSecondaryClick = onUndo,
                primaryTag = "gameover_try_again_button",
                secondaryTag = "gameover_undo_button",
            )
        }
    }
}

@Composable
private fun AnimatedTileView(
    tile: Tile,
    cellSize: Dp,
    spacing: Dp,
    boardTheme: BoardTheme,
) {
    val initialX = (cellSize + spacing) * tile.fromCol
    val initialY = (cellSize + spacing) * tile.fromRow
    val targetX = (cellSize + spacing) * tile.col
    val targetY = (cellSize + spacing) * tile.row

    val animX = remember(tile.id) { Animatable(initialX, Dp.VectorConverter) }
    val animY = remember(tile.id) { Animatable(initialY, Dp.VectorConverter) }

    LaunchedEffect(targetX, targetY) {
        if (animX.value != targetX) {
            launch {
                animX.animateTo(
                    targetValue = targetX,
                    animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
                )
            }
        }
        if (animY.value != targetY) {
            launch {
                animY.animateTo(
                    targetValue = targetY,
                    animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    val scaleAnim = remember(tile.id) {
        Animatable(if (tile.isNew) 0.25f else 1f)
    }

    LaunchedEffect(tile.isNew, tile.isMerged, tile.value) {
        when {
            tile.isNew -> {
                scaleAnim.snapTo(0.25f)
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            tile.isMerged -> {
                scaleAnim.snapTo(1.16f)
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            else -> {
                if (scaleAnim.value != 1f) {
                    scaleAnim.animateTo(1f, tween(80))
                }
            }
        }
    }

    val tileStyle = BoardThemeColors.tileStyle(tile.value, boardTheme)
    val isGlassyTile = boardTheme == BoardTheme.GLASSY
    val fontSize = when {
        tile.value >= 1024 -> 21.sp
        tile.value >= 128 -> 25.sp
        else -> 29.sp
    }

    Box(
        modifier = Modifier
            .offset(x = animX.value, y = animY.value)
            .size(cellSize)
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .then(
                if (isGlassyTile) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(14.dp),
                        clip = false,
                    )
                },
            )
            .clip(RoundedCornerShape(14.dp))
            .background(tileStyle.background)
            .then(
                if (isGlassyTile) {
                    Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x36FFFFFF),
                                    Color.Transparent,
                                ),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0x9EFFFFFF),
                                    Color(0x2EFFFFFF),
                                    Color(0x5CE0F2FE),
                                ),
                            ),
                            shape = RoundedCornerShape(14.dp),
                        )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tile.value.toString(),
            color = tileStyle.content,
            fontFamily = ManropeFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            maxLines = 1,
        )
    }
}

@Composable
private fun FloatingTileScorePopup(
    popup: FloatingScorePopup,
    cellSize: Dp,
    spacing: Dp,
    onFinished: () -> Unit,
) {
    val palette = PuzzleTheme.palette
    val riseTarget = if (popup.row == 0) (-12).dp else (-28).dp
    val offsetY = remember(popup.id) { Animatable(0.dp, Dp.VectorConverter) }
    val alpha = remember(popup.id) { Animatable(0f) }
    val scale = remember(popup.id) { Animatable(0.8f) }

    LaunchedEffect(popup.id) {
        launch {
            scale.animateTo(
                targetValue = 1.08f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 140),
            )
        }
        launch {
            offsetY.animateTo(
                targetValue = riseTarget,
                animationSpec = tween(durationMillis = 640, easing = FastOutSlowInEasing),
            )
        }
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 120))
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 520))
        onFinished()
    }

    val cellX = (cellSize + spacing) * popup.col
    val cellY = (cellSize + spacing) * popup.row

    Box(
        modifier = Modifier
            .offset(x = cellX, y = cellY + offsetY.value)
            .size(cellSize)
            .zIndex(10f)
            .graphicsLayer {
                this.alpha = alpha.value
                this.scaleX = scale.value
                this.scaleY = scale.value
            }
            .testTag("floating_score_${popup.id}"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            modifier = Modifier.padding(top = 2.dp),
            shape = RoundedCornerShape(12.dp),
            color = palette.accentGold,
            border = BorderStroke(1.dp, palette.surface),
            shadowElevation = 4.dp,
        ) {
            Text(
                text = "+${popup.value}",
                color = palette.accentGoldText,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BoardOverlay(
    title: String,
    titleColor: Color,
    subtitle: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String?,
    onSecondaryClick: () -> Unit,
    primaryTag: String,
    secondaryTag: String,
    highlightNote: String? = null,
    countdownNote: String? = null,
    emphasizePrimary: Boolean = false,
) {
    val palette = PuzzleTheme.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.overlay)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                color = titleColor,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            if (highlightNote != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accentPeach,
                    modifier = Modifier.testTag("gameover_best_gap"),
                ) {
                    Text(
                        text = highlightNote,
                        color = palette.accentPeachText,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
            if (countdownNote != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = countdownNote,
                    color = palette.muted,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("gameover_countdown_text"),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onPrimaryClick,
                modifier = Modifier
                    .width(if (emphasizePrimary) 252.dp else 220.dp)
                    .height(if (emphasizePrimary) 54.dp else 48.dp)
                    .testTag(primaryTag),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.primaryText,
                ),
            ) {
                if (emphasizePrimary) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = primaryLabel,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (emphasizePrimary) 17.sp else 15.sp,
                )
            }
            if (secondaryLabel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier
                        .width(220.dp)
                        .height(48.dp)
                        .testTag(secondaryTag),
                    shape = RoundedCornerShape(24.dp),
                    border = PuzzleTheme.cardBorder(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.text,
                    ),
                ) {
                    Text(
                        text = secondaryLabel,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }
        }
    }
}
