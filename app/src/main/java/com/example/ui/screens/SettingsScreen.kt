package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoardTheme
import com.example.data.UserSettings
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onToggleMasterSound: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onResetSavedData: () -> Unit,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    var showHowToPlayDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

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
            Text(
                text = stringResource(R.string.settings_title),
                color = palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                letterSpacing = (-1).sp,
            )

            // Board Theme Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(stringResource(R.string.settings_board_theme))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (theme in BoardTheme.entries) {
                        val selected = settings.boardTheme == theme
                        val boardBg = BoardThemeColors.boardBackground(theme)
                        val dots = BoardThemeColors.previewDots(theme)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectBoardTheme(theme) }
                                .testTag("board_theme_${theme.name.lowercase()}"),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surface,
                            border = if (selected) {
                                BorderStroke(2.dp, palette.primary)
                            } else {
                                BorderStroke(1.dp, palette.border)
                            },
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp, 8.dp, 8.dp, 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(boardBg)
                                        .padding(5.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(dots[0]),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(dots[1]),
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(dots[2]),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(dots[3]),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = theme.displayName,
                                    color = palette.text,
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Sound Settings Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(stringResource(R.string.settings_sound_section))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_sound_section"),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Column {
                        FeedbackSwitchRow(
                            title = stringResource(R.string.settings_master_sound_title),
                            subtitle = stringResource(R.string.settings_master_sound_sub),
                            checked = settings.masterSoundEnabled,
                            onCheckedChange = onToggleMasterSound,
                            tag = "master_sound_switch",
                        )
                        HorizontalDivider(color = palette.border, thickness = 1.dp)

                        val sfxActive = settings.masterSoundEnabled && settings.soundEnabled
                        FeedbackSwitchRow(
                            title = stringResource(R.string.settings_sound_title),
                            subtitle = stringResource(R.string.settings_sound_sub),
                            checked = settings.soundEnabled,
                            enabled = settings.masterSoundEnabled,
                            onCheckedChange = onToggleSound,
                            tag = "sound_toggle_switch",
                        )
                        VolumeSliderRow(
                            label = stringResource(R.string.settings_sfx_volume),
                            volume = settings.sfxVolume,
                            enabled = sfxActive,
                            onValueChange = onSfxVolumeChange,
                            tag = "sfx_volume_slider",
                        )
                        HorizontalDivider(color = palette.border, thickness = 1.dp)

                        val musicActive = settings.masterSoundEnabled && settings.musicEnabled
                        FeedbackSwitchRow(
                            title = stringResource(R.string.settings_music_title),
                            subtitle = stringResource(R.string.settings_music_sub),
                            checked = settings.musicEnabled,
                            enabled = settings.masterSoundEnabled,
                            onCheckedChange = onToggleMusic,
                            tag = "music_toggle_switch",
                        )
                        VolumeSliderRow(
                            label = stringResource(R.string.settings_music_volume),
                            volume = settings.musicVolume,
                            enabled = musicActive,
                            onValueChange = onMusicVolumeChange,
                            tag = "music_volume_slider",
                        )
                    }
                }
            }

            // Haptics Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(stringResource(R.string.settings_feedback))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    FeedbackSwitchRow(
                        title = stringResource(R.string.settings_haptics_title),
                        subtitle = stringResource(R.string.settings_haptics_sub),
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        tag = "haptics_toggle_switch",
                    )
                }
            }

            // More Actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(stringResource(R.string.settings_more))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable {
                                    onButtonClick()
                                    showHowToPlayDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_how_to_play"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_how_to_play),
                                color = palette.text,
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = palette.muted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        HorizontalDivider(color = palette.border, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable {
                                    onButtonClick()
                                    showResetDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_reset_data"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_reset_data),
                                color = palette.danger,
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = palette.danger,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (showHowToPlayDialog) {
        AlertDialog(
            onDismissRequest = { showHowToPlayDialog = false },
            containerColor = palette.surface,
            titleContentColor = palette.text,
            textContentColor = palette.muted,
            title = {
                Text(
                    text = stringResource(R.string.how_to_play_modal_title),
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.how_to_play_modal_body),
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onButtonClick()
                        showHowToPlayDialog = false
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_got_it),
                        color = palette.text,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = palette.surface,
            titleContentColor = palette.text,
            textContentColor = palette.muted,
            title = {
                Text(
                    text = stringResource(R.string.reset_dialog_title),
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_dialog_body),
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Medium,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onButtonClick()
                        showResetDialog = false
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = palette.muted,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetSavedData()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_reset),
                        color = palette.danger,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = PuzzleTheme.palette.muted,
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.sp,
    )
}

@Composable
private fun FeedbackSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    enabled: Boolean = true,
) {
    val palette = PuzzleTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Text(
                text = subtitle,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.primaryText,
                checkedTrackColor = palette.primary,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.board,
                uncheckedBorderColor = palette.border,
            ),
        )
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    volume: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    tag: String,
) {
    val palette = PuzzleTheme.palette
    val percent = (volume.coerceIn(0f, 1f) * 100f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = palette.muted,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            )
            Text(
                text = "$percent%",
                color = palette.text,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
        Slider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag),
            colors = SliderDefaults.colors(
                thumbColor = palette.primary,
                activeTrackColor = palette.primary,
                inactiveTrackColor = palette.board,
                disabledThumbColor = palette.muted,
                disabledActiveTrackColor = palette.muted,
                disabledInactiveTrackColor = palette.board,
            ),
        )
    }
}
