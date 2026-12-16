package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DEFAULT_WAVEFORM
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceLavenderSoft
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class WaveformMode {
    PLAYBACK,
    GENERATING
}

@Composable
fun AnimatedWaveformVisualizer(
    isAnimating: Boolean,
    modifier: Modifier = Modifier,
    bars: List<Float> = DEFAULT_WAVEFORM,
    progressFraction: Float = 1f,
    mode: WaveformMode = WaveformMode.PLAYBACK,
    activeColor: Color = BrandPurple,
    activeSecondaryColor: Color = BrandViolet,
    inactiveColor: Color = Color(0xFFD6CCFA),
    onSeek: ((Float) -> Unit)? = null
) {
    val activity by animateFloatAsState(
        targetValue = if (isAnimating) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "waveform_activity"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "waveform_transition")
    val primaryPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "primary_phase"
    )
    val secondaryPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "secondary_phase"
    )

    val safeBars = if (bars.isEmpty()) DEFAULT_WAVEFORM else bars

    Canvas(
        modifier = modifier
            .then(
                if (onSeek != null) {
                    Modifier.pointerInput(safeBars.size) {
                        detectTapGestures { offset ->
                            if (size.width > 0) {
                                onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val count = safeBars.size.coerceAtLeast(1)
        val totalW = size.width
        val totalH = size.height
        val slotW = totalW / count
        val barW = (slotW * 0.56f).coerceAtLeast(2.dp.toPx())
        val corner = CornerRadius(barW / 2f, barW / 2f)

        val generatingColors = listOf(
            activeColor,
            activeSecondaryColor,
            Color(0xFFFF3DA8),
            Color(0xFF4CC9F0)
        )

        safeBars.forEachIndexed { index, baseAmp ->
            val fraction = (index + 0.5f) / count.toFloat()
            val isActive = mode == WaveformMode.GENERATING || fraction <= progressFraction

            val harmonicA = sin(primaryPhase + index * 0.48f)
            val harmonicB = cos(secondaryPhase - index * 0.31f)
            val pulseWave = 0.5f + 0.5f * (harmonicA * 0.65f + harmonicB * 0.35f)

            val animatedAmp = when (mode) {
                WaveformMode.GENERATING -> {
                    val centerWeight = 1f - (abs(fraction - 0.5f) * 0.55f)
                    val dynamic = (0.24f + 0.76f * pulseWave * centerWeight)
                    (baseAmp * (1f - activity) + dynamic * activity).coerceIn(0.16f, 1f)
                }
                WaveformMode.PLAYBACK -> {
                    if (isActive && activity > 0.01f) {
                        val distanceFromHead = abs(fraction - progressFraction)
                        val headBoost = if (distanceFromHead < 0.08f) 0.14f * activity else 0f
                        val modulated = baseAmp * (0.64f + 0.52f * pulseWave) + headBoost
                        (baseAmp * (1f - activity) + modulated * activity).coerceIn(0.14f, 1f)
                    } else {
                        baseAmp.coerceIn(0.14f, 1f)
                    }
                }
            }

            val barH = (totalH * animatedAmp).coerceAtLeast(4.dp.toPx())
            val x = index * slotW + (slotW - barW) / 2f
            val y = (totalH - barH) / 2f

            val barColor = when {
                mode == WaveformMode.GENERATING -> {
                    val cIdx = (index / 3) % generatingColors.size
                    generatingColors[cIdx].copy(alpha = 0.85f + 0.15f * pulseWave)
                }
                isActive -> {
                    if (activeColor == Color.White) {
                        Color.White.copy(alpha = 0.88f + 0.12f * activity)
                    } else {
                        Brush.verticalGradient(listOf(activeSecondaryColor, activeColor))
                    }
                }
                else -> inactiveColor
            }

            if (isAnimating && isActive) {
                val glowColor = if (mode == WaveformMode.GENERATING) {
                    activeSecondaryColor.copy(alpha = 0.18f * activity)
                } else {
                    activeColor.copy(alpha = 0.16f * activity)
                }
                drawRoundRect(
                    color = glowColor,
                    topLeft = Offset(x - 1.5.dp.toPx(), (y - 2.dp.toPx()).coerceAtLeast(0f)),
                    size = Size(barW + 3.dp.toPx(), (barH + 4.dp.toPx()).coerceAtMost(totalH)),
                    cornerRadius = CornerRadius((barW + 3.dp.toPx()) / 2f, (barW + 3.dp.toPx()) / 2f)
                )
            }

            when (barColor) {
                is Brush -> drawRoundRect(
                    brush = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = corner
                )
                is Color -> drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = corner
                )
            }
        }
    }
}

@Composable
fun SpeechActivityVisualizerCard(
    visible: Boolean,
    title: String,
    subtitle: String,
    mode: WaveformMode,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
        exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceLavenderSoft,
            border = BorderStroke(1.2.dp, Color(0xFFD2C4FA)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("speech_activity_visualizer_card")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(BrandPurple)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = InkPrimary
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedWaveformVisualizer(
                    isAnimating = visible,
                    mode = mode,
                    bars = studioVisualizerBars,
                    activeColor = BrandPurple,
                    activeSecondaryColor = BrandViolet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("studio_animated_waveform")
                )
            }
        }
    }
}

@Composable
fun MiniWaveformPill(
    isAnimating: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, BorderLavender),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedWaveformVisualizer(
                isAnimating = isAnimating,
                bars = miniVisualizerBars,
                mode = WaveformMode.GENERATING,
                activeColor = BrandPurple,
                activeSecondaryColor = BrandViolet,
                modifier = Modifier
                    .width(28.dp)
                    .height(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = BrandPurple
            )
        }
    }
}

private val studioVisualizerBars = listOf(
    0.25f, 0.42f, 0.65f, 0.52f, 0.84f, 0.60f, 0.38f, 0.74f, 0.92f, 0.56f,
    0.70f, 0.88f, 0.46f, 0.64f, 0.94f, 0.68f, 0.44f, 0.78f, 0.60f, 0.36f,
    0.58f, 0.82f, 0.50f, 0.30f
)

private val miniVisualizerBars = listOf(0.4f, 0.85f, 0.6f, 0.95f, 0.5f, 0.75f)
