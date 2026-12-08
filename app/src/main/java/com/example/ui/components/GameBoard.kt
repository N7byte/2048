package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.R
import com.example.data.BoardTheme
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GameState
import com.example.game.Tile
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import java.text.NumberFormat
import kotlin.math.abs

@Composable
fun GameBoard(
    gameState: GameState,
    boardTheme: BoardTheme,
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

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(boardBg)
            .testTag("game_board")
            .pointerInput(swipeThresholdPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break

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
                                    .background(cellBg),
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
            val formattedScore = remember(gameState.score) {
                NumberFormat.getIntegerInstance().format(gameState.score)
            }
            BoardOverlay(
                title = stringResource(R.string.game_over_title),
                titleColor = palette.text,
                subtitle = if (gameState.mode == GameMode.DAILY && gameState.moves >= gameState.dailyMaxMoves) {
                    stringResource(R.string.daily_game_over_subtitle_format, formattedScore)
                } else {
                    stringResource(R.string.game_over_subtitle_format, formattedScore)
                },
                primaryLabel = stringResource(R.string.action_try_again),
                onPrimaryClick = onNewGame,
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
    val targetX = (cellSize + spacing) * tile.col
    val targetY = (cellSize + spacing) * tile.row

    val animX by animateDpAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
        label = "tileX",
    )
    val animY by animateDpAsState(
        targetValue = targetY,
        animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
        label = "tileY",
    )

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
    val fontSize = when {
        tile.value >= 1024 -> 21.sp
        tile.value >= 128 -> 25.sp
        else -> 29.sp
    }

    Box(
        modifier = Modifier
            .offset(x = animX, y = animY)
            .size(cellSize)
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(14.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(14.dp))
            .background(tileStyle.background),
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
) {
    val palette = PuzzleTheme.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.overlay)
            .padding(24.dp),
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
                fontSize = 36.sp,
                lineHeight = 40.sp,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onPrimaryClick,
                modifier = Modifier
                    .width(220.dp)
                    .height(48.dp)
                    .testTag(primaryTag),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.primaryText,
                ),
            ) {
                Text(
                    text = primaryLabel,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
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
                    border = BorderStroke(1.dp, palette.border),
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
