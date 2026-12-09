package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GlassyBackdrop
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PuzzleTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Compact animated logo badge displaying the official 2048 icon with
 * spring entrance, subtle continuous breathing & light-sweep animation,
 * and playful tile-merge bounce on tap.
 */
@Composable
fun AnimatedLogoMark(
    size: Dp = 44.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val entranceScale = remember { Animatable(0.7f) }
    val entranceTilt = remember { Animatable(-8f) }
    val tapScale = remember { Animatable(1f) }
    val tapTilt = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        launch {
            entranceTilt.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "logoIdle")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoPulse",
    )
    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "logoShimmer",
    )

    val palette = PuzzleTheme.palette
    val cornerShape = RoundedCornerShape(percent = 24)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("app_animated_logo")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                onClick?.invoke()
                scope.launch {
                    tapScale.snapTo(1f)
                    tapTilt.snapTo(0f)
                    launch {
                        tapScale.animateTo(
                            targetValue = 1.18f,
                            animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
                        )
                        tapScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                        )
                    }
                    launch {
                        tapTilt.animateTo(
                            targetValue = -6f,
                            animationSpec = tween(durationMillis = 80),
                        )
                        tapTilt.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val combinedScale = entranceScale.value * idlePulse * tapScale.value
                    scaleX = combinedScale
                    scaleY = combinedScale
                    rotationZ = entranceTilt.value + tapTilt.value
                }
                .shadow(
                    elevation = 6.dp,
                    shape = cornerShape,
                    ambientColor = palette.accentLavenderText.copy(alpha = 0.20f),
                    spotColor = palette.accentLavenderText.copy(alpha = 0.28f),
                )
                .clip(cornerShape)
                .drawWithContent {
                    drawContent()
                    if (shimmerProgress in -0.2f..1.3f) {
                        val startX = this.size.width * shimmerProgress
                        val sweepWidth = this.size.width * 0.45f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.surface.copy(alpha = 0.22f),
                                    Color.Transparent,
                                ),
                                start = Offset(startX - sweepWidth, 0f),
                                end = Offset(startX, this.size.height),
                            ),
                        )
                    }
                },
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_2048),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Brief, tap-skippable animated launch reveal centered on the 2048 logo.
 */
@Composable
fun AnimatedLogoIntroOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = PuzzleTheme.palette
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    val haloScale = remember { Animatable(0.75f) }
    val haloAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            launch {
                logoAlpha.animateTo(1f, animationSpec = tween(220))
            }
            launch {
                logoScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                haloAlpha.animateTo(0.42f, animationSpec = tween(280))
                haloAlpha.animateTo(0f, animationSpec = tween(480))
            }
            launch {
                haloScale.animateTo(
                    targetValue = 1.65f,
                    animationSpec = tween(durationMillis = 740, easing = FastOutSlowInEasing),
                )
            }
            launch {
                delay(140L)
                subtitleAlpha.animateTo(1f, animationSpec = tween(240))
            }
            delay(850L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(240)) + scaleOut(
            targetScale = 1.06f,
            animationSpec = tween(240, easing = FastOutSlowInEasing),
        ),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (PuzzleTheme.isGlassy) Color.Transparent else palette.bg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished,
                )
                .testTag("animated_logo_splash"),
            contentAlignment = Alignment.Center,
        ) {
            if (PuzzleTheme.isGlassy) {
                GlassyBackdrop(modifier = Modifier.fillMaxSize())
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .graphicsLayer {
                                scaleX = haloScale.value
                                scaleY = haloScale.value
                                alpha = haloAlpha.value
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        palette.accentGold.copy(alpha = 0.65f),
                                        palette.accentPeach.copy(alpha = 0.35f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                                alpha = logoAlpha.value
                            }
                            .shadow(
                                elevation = 18.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = palette.accentLavenderText.copy(alpha = 0.24f),
                                spotColor = palette.accentLavenderText.copy(alpha = 0.34f),
                            )
                            .clip(RoundedCornerShape(28.dp)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_2048),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.subtitle_join_tiles),
                    color = palette.muted,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .alpha(subtitleAlpha.value)
                        .padding(top = 2.dp),
                )
            }
        }
    }
}
