package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ComboCelebration
import com.example.ui.MilestoneCelebration
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val gravity: Float,
    val widthDp: Float,
    val heightDp: Float,
    val rotationSpeed: Float,
    val initialRotation: Float,
    val swayAmplitude: Float,
    val swayPhase: Float,
    val colorIndex: Int,
    val isCircle: Boolean,
)

@Composable
fun ComboBanner(
    combo: ComboCelebration?,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    AnimatedVisibility(
        visible = combo != null,
        enter = fadeIn(tween(140)) +
            scaleIn(
                initialScale = 0.78f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ) +
            slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut(tween(180)) +
            scaleOut(targetScale = 0.9f) +
            slideOutVertically(targetOffsetY = { -it / 2 }),
        modifier = modifier,
    ) {
        val count = combo?.count ?: 3
        Surface(
            modifier = Modifier.testTag("combo_banner"),
            shape = RoundedCornerShape(20.dp),
            color = palette.accentGold,
            border = BorderStroke(1.5.dp, palette.surface),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = palette.accentGoldText,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.combo_banner_format, count),
                    color = palette.accentGoldText,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

@Composable
fun ConfettiCelebrationOverlay(
    celebration: MilestoneCelebration?,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    if (celebration == null) return

    val confettiColors = remember(palette) {
        listOf(
            palette.accentGold,
            palette.accentPeach,
            palette.accentGreen,
            palette.accentLavender,
            palette.gold,
            palette.primary,
        )
    }

    val particles = remember(celebration.id) {
        val rng = Random(celebration.id)
        List(72) {
            ConfettiParticle(
                startXFraction = 0.1f + rng.nextFloat() * 0.8f,
                startYFraction = -0.05f - rng.nextFloat() * 0.15f,
                velocityX = (rng.nextFloat() - 0.5f) * 0.42f,
                velocityY = 0.22f + rng.nextFloat() * 0.42f,
                gravity = 0.45f + rng.nextFloat() * 0.35f,
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 9f + rng.nextFloat() * 7f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 540f,
                initialRotation = rng.nextFloat() * 360f,
                swayAmplitude = 10f + rng.nextFloat() * 18f,
                swayPhase = rng.nextFloat() * (2f * PI.toFloat()),
                colorIndex = rng.nextInt(confettiColors.size),
                isCircle = rng.nextFloat() < 0.25f,
            )
        }
    }

    val progress = remember(celebration.id) { Animatable(0f) }
    LaunchedEffect(celebration.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2150, easing = LinearEasing),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("milestone_confetti_overlay"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = when {
                t < 0.1f -> t / 0.1f
                t > 0.72f -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (alpha <= 0.01f) return@Canvas

            val seconds = t * 2.15f
            for (p in particles) {
                val sway = sin(seconds * 4.5f + p.swayPhase) * p.swayAmplitude.dp.toPx()
                val x = size.width * (p.startXFraction + p.velocityX * seconds) + sway
                val y = size.height * (p.startYFraction + p.velocityY * seconds + 0.5f * p.gravity * seconds * seconds)
                if (y > size.height + 40f) continue

                val color = confettiColors[p.colorIndex].copy(alpha = alpha)
                val wPx = p.widthDp.dp.toPx()
                val hPx = p.heightDp.dp.toPx()
                val angle = p.initialRotation + p.rotationSpeed * seconds

                rotate(degrees = angle, pivot = Offset(x, y)) {
                    if (p.isCircle) {
                        drawCircle(
                            color = color,
                            radius = wPx * 0.55f,
                            center = Offset(x, y),
                        )
                    } else {
                        drawRect(
                            color = color,
                            topLeft = Offset(x - wPx / 2f, y - hPx / 2f),
                            size = Size(wPx, hPx),
                        )
                    }
                }
            }
        }

        val badgeAlpha = when {
            progress.value < 0.15f -> (progress.value / 0.15f).coerceIn(0f, 1f)
            progress.value > 0.7f -> ((1f - progress.value) / 0.3f).coerceIn(0f, 1f)
            else -> 1f
        }
        if (badgeAlpha > 0.02f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp),
                shape = RoundedCornerShape(22.dp),
                color = palette.accentLavender.copy(alpha = badgeAlpha),
                border = BorderStroke(1.dp, palette.surface.copy(alpha = badgeAlpha)),
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.accentLavenderText.copy(alpha = badgeAlpha),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.milestone_badge_format, celebration.tileValue),
                        color = palette.accentLavenderText.copy(alpha = badgeAlpha),
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                }
            }
        }
    }
}
