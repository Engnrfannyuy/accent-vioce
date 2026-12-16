package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlaybackState
import com.example.data.DEFAULT_WAVEFORM
import com.example.ui.components.AccentTopBar
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.WaveformMode
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.ActiveAudioSession
import java.util.Locale

@Composable
fun YourAudioScreen(
    activeAudio: ActiveAudioSession?,
    playbackState: AudioPlaybackState,
    isDownloading: Boolean = false,
    isDownloaded: Boolean = false,
    onBackClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onSaveFavorite: () -> Unit,
    onGenerateAnother: () -> Unit
) {
    val activeKey = activeAudio?.generationId?.let { "gen_$it" } ?: activeAudio?.audioFile?.name
    val isCurrentPlaying = activeKey != null && playbackState.activeKey == activeKey && playbackState.isPlaying
    val isCurrentActive = activeKey != null && playbackState.activeKey == activeKey
    val durationMs = if (isCurrentActive && playbackState.durationMs > 0) {
        playbackState.durationMs
    } else {
        ((activeAudio?.durationSeconds ?: 8L) * 1000L).toInt()
    }
    val currentPosMs = if (isCurrentActive) playbackState.currentPositionMs else 0
    val progress = (currentPosMs.toFloat() / durationMs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val pulseTransition = rememberInfiniteTransition(label = "audioPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
            .navigationBarsPadding()
    ) {
        AccentTopBar(
            title = "Your Audio",
            showBack = true,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Concentric Ripple Circles + Confetti + Big Purple Gradient Play Button
                Box(
                    modifier = Modifier
                        .size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val scale = if (isCurrentPlaying) pulseScale else 1f
                        drawCircle(
                            color = Color(0xFFEBE4FF).copy(alpha = 0.45f),
                            radius = (size.minDimension * 0.48f) * scale,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color(0xFFE0D5FF).copy(alpha = 0.60f),
                            radius = (size.minDimension * 0.36f) * scale,
                            center = Offset(cx, cy)
                        )
                        // Confetti dots matching showcase
                        drawCircle(GoldAccent, 4.dp.toPx(), Offset(size.width * 0.14f, size.height * 0.28f))
                        drawCircle(Color(0xFFFF4D6D), 3.5.dp.toPx(), Offset(size.width * 0.84f, size.height * 0.24f))
                        drawCircle(Color(0xFF4CC9F0), 3.5.dp.toPx(), Offset(size.width * 0.88f, size.height * 0.72f))
                        drawCircle(BrandViolet, 3.dp.toPx(), Offset(size.width * 0.18f, size.height * 0.78f))
                        drawCircle(Color(0xFFFF8C42), 3.dp.toPx(), Offset(size.width * 0.26f, size.height * 0.12f))
                    }

                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .shadow(16.dp, CircleShape, spotColor = BrandPurple)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(listOf(BrandViolet, BrandPurpleDark))
                            )
                            .clickable(enabled = activeAudio != null, onClick = onTogglePlay)
                            .testTag("your_audio_play_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCurrentPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isCurrentPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = activeAudio?.text ?: "Hello! Welcome to Accent Voice Generator.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    ),
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                if (activeAudio != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${activeAudio.voice.name} • ${activeAudio.accent.dropdownLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = BrandPurple
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Animated Interactive Waveform Scrubber
                AnimatedWaveformVisualizer(
                    isAnimating = isCurrentPlaying,
                    bars = activeAudio?.waveformBars ?: DEFAULT_WAVEFORM,
                    progressFraction = progress,
                    mode = WaveformMode.PLAYBACK,
                    activeColor = BrandPurple,
                    activeSecondaryColor = BrandViolet,
                    inactiveColor = Color(0xFFCBBBF9),
                    onSeek = onSeek,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("your_audio_waveform")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationMs(currentPosMs),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = InkSecondary
                    )
                    Text(
                        text = formatDurationMs(durationMs),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3 Square Action Cards: Download, Share, Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isFav = activeAudio?.favorite == true
                    AudioActionTile(
                        icon = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                        label = when {
                            isDownloading -> "Saving..."
                            isDownloaded -> "Downloaded"
                            else -> "Download"
                        },
                        iconTint = if (isDownloaded) BrandPurple else InkPrimary,
                        isLoading = isDownloading,
                        enabled = activeAudio != null && !isDownloading,
                        onClick = onDownload,
                        modifier = Modifier.weight(1f),
                        testTag = "audio_download_button"
                    )
                    AudioActionTile(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        iconTint = InkPrimary,
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                        testTag = "audio_share_button"
                    )
                    AudioActionTile(
                        icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (isFav) "Saved" else "Save",
                        iconTint = if (isFav) Color(0xFFE0485A) else InkPrimary,
                        onClick = onSaveFavorite,
                        modifier = Modifier.weight(1f),
                        testTag = "audio_save_button"
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                GradientPrimaryButton(
                    text = "Generate Another",
                    onClick = onGenerateAnother,
                    testTag = "generate_another_button"
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AudioActionTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, BorderLavender),
        modifier = modifier
            .height(84.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = BrandPurple,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = InkPrimary
            )
        }
    }
}

private fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.getDefault(), "%d:%02d", mins, secs)
}
