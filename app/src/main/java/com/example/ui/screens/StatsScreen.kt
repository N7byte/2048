package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoardTheme
import com.example.data.GameStatistics
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import java.text.NumberFormat

@Composable
fun StatsScreen(
    statistics: GameStatistics,
    boardTheme: BoardTheme,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    val milestones = remember { listOf(128, 256, 512, 1024, 2048) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.stats_title),
                    color = palette.text,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-1).sp,
                )
                Text(
                    text = stringResource(R.string.stats_subtitle),
                    color = palette.muted,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }

            // 2x2 Metric Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatHighlightCard(
                        label = stringResource(R.string.stats_games_played),
                        value = numberFormat.format(statistics.gamesPlayed),
                        bg = palette.surface,
                        fg = palette.text,
                        border = palette.border,
                        modifier = Modifier.weight(1f),
                    )
                    StatHighlightCard(
                        label = stringResource(R.string.stats_win_rate),
                        value = "${statistics.winRatePercent}%",
                        bg = palette.accentGreen,
                        fg = palette.accentGreenText,
                        border = null,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatHighlightCard(
                        label = stringResource(R.string.stats_best_score),
                        value = numberFormat.format(statistics.bestScore),
                        bg = palette.accentLavender,
                        fg = palette.accentLavenderText,
                        border = null,
                        modifier = Modifier.weight(1f),
                    )
                    StatHighlightCard(
                        label = stringResource(R.string.stats_highest_tile),
                        value = if (statistics.highestTile > 0) statistics.highestTile.toString() else "—",
                        bg = palette.accentGold,
                        fg = palette.accentGoldText,
                        border = null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Tiles Reached Distribution Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = PuzzleTheme.cardBorder(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = stringResource(R.string.stats_tiles_reached),
                            color = palette.text,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                        )
                        Text(
                            text = stringResource(R.string.stats_games_out_of_format, statistics.gamesPlayed),
                            color = palette.muted,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        )
                    }

                    if (statistics.gamesPlayed == 0) {
                        Text(
                            text = stringResource(R.string.stats_empty_hint),
                            color = palette.muted,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                        )
                    }

                    for (tile in milestones) {
                        val count = statistics.tileReachCounts[tile] ?: 0
                        val targetFraction = if (statistics.gamesPlayed > 0) {
                            (count.toFloat() / statistics.gamesPlayed.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val animatedFraction by animateFloatAsState(
                            targetValue = targetFraction,
                            animationSpec = tween(400),
                            label = "statBar_$tile",
                        )
                        val style = BoardThemeColors.tileStyle(tile, boardTheme)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(style.background)
                                    .then(
                                        if (boardTheme == BoardTheme.GLASSY) {
                                            Modifier.border(
                                                width = 0.8.dp,
                                                color = Color(0x88FFFFFF),
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tile.toString(),
                                    color = style.content,
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(palette.board),
                            ) {
                                if (animatedFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedFraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(style.background),
                                    )
                                }
                            }

                            Text(
                                text = count.toString(),
                                color = palette.text,
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(32.dp),
                            )
                        }
                    }
                }
            }

            // Average Score & Total Moves
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SecondaryStatCard(
                    label = stringResource(R.string.stats_average_score),
                    value = numberFormat.format(statistics.averageScore),
                    modifier = Modifier.weight(1f),
                )
                SecondaryStatCard(
                    label = stringResource(R.string.stats_total_moves),
                    value = numberFormat.format(statistics.totalMoves),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatHighlightCard(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    border: Color?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = if (PuzzleTheme.isGlassy) {
            PuzzleTheme.cardBorder()
        } else {
            border?.let { BorderStroke(1.dp, it) }
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                color = fg.copy(alpha = 0.82f),
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
            )
            Text(
                text = value,
                color = fg,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SecondaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = PuzzleTheme.cardBorder(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
            Text(
                text = value,
                color = palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                maxLines = 1,
            )
        }
    }
}
