package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoardTheme
import com.example.data.DateUtils
import com.example.data.local.GameHistoryEntity
import com.example.ui.HistoryFilter
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import java.text.NumberFormat

@Composable
fun HistoryScreen(
    history: List<GameHistoryEntity>,
    filter: HistoryFilter,
    boardTheme: BoardTheme,
    onSelectFilter: (HistoryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    val filteredGames = remember(history, filter) {
        when (filter) {
            HistoryFilter.ALL -> history
            HistoryFilter.WINS -> history.filter { it.isWin }
            HistoryFilter.DAILY -> history.filter { it.isDaily }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.history_title),
                    color = palette.text,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-1).sp,
                )
                Text(
                    text = stringResource(R.string.history_count_format, history.size),
                    color = palette.muted,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }

            // Filter Pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill(
                    label = stringResource(R.string.filter_all),
                    selected = filter == HistoryFilter.ALL,
                    onClick = { onSelectFilter(HistoryFilter.ALL) },
                    tag = "history_filter_all",
                )
                FilterPill(
                    label = stringResource(R.string.filter_wins),
                    selected = filter == HistoryFilter.WINS,
                    onClick = { onSelectFilter(HistoryFilter.WINS) },
                    tag = "history_filter_wins",
                )
                FilterPill(
                    label = stringResource(R.string.filter_daily),
                    selected = filter == HistoryFilter.DAILY,
                    onClick = { onSelectFilter(HistoryFilter.DAILY) },
                    tag = "history_filter_daily",
                )
            }

            if (filteredGames.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = PuzzleTheme.cardBorder(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.board),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = palette.text,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.history_empty_title),
                            color = palette.text,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.history_empty_subtitle),
                            color = palette.muted,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredGames, key = { it.id }) { game ->
                        HistoryRowCard(
                            game = game,
                            boardTheme = boardTheme,
                            numberFormat = numberFormat,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val palette = PuzzleTheme.palette
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) palette.primary else palette.surface,
        border = if (selected) null else PuzzleTheme.cardBorder(),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = if (selected) palette.primaryText else palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun HistoryRowCard(
    game: GameHistoryEntity,
    boardTheme: BoardTheme,
    numberFormat: NumberFormat,
) {
    val palette = PuzzleTheme.palette
    val tileStyle = BoardThemeColors.tileStyle(game.highestTile.coerceAtLeast(2), boardTheme)
    val tileFontSize = if (game.highestTile >= 1024) 14.sp else 17.sp

    val tagText: String
    val tagBg: androidx.compose.ui.graphics.Color
    val tagFg: androidx.compose.ui.graphics.Color
    when {
        game.isDaily -> {
            tagText = stringResource(R.string.tag_daily)
            tagBg = palette.accentLavender
            tagFg = palette.accentLavenderText
        }
        game.isWin -> {
            tagText = stringResource(R.string.tag_won)
            tagBg = palette.accentGold
            tagFg = palette.accentGoldText
        }
        else -> {
            tagText = stringResource(R.string.tag_over)
            tagBg = palette.board
            tagFg = palette.muted
        }
    }

    val dateLabel = remember(game.timestampMillis) {
        DateUtils.formatHistoryTimestamp(game.timestampMillis)
    }
    val metaText = stringResource(
        R.string.history_meta_format,
        dateLabel,
        numberFormat.format(game.moves),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = PuzzleTheme.cardBorder(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tileStyle.background)
                    .then(
                        if (boardTheme == BoardTheme.GLASSY) {
                            Modifier.border(
                                width = 0.8.dp,
                                color = Color(0x88FFFFFF),
                                shape = RoundedCornerShape(14.dp),
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = game.highestTile.toString(),
                    color = tileStyle.content,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = tileFontSize,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = numberFormat.format(game.score),
                    color = palette.text,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                )
                Text(
                    text = metaText,
                    color = palette.muted,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(tagBg)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = tagText,
                    color = tagFg,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
