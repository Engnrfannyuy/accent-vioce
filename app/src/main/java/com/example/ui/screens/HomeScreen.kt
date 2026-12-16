package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlaybackState
import com.example.model.AccentOption
import com.example.model.AccentVoiceCatalog
import com.example.model.UserProfile
import com.example.model.VoiceGeneration
import com.example.model.VoicePersona
import com.example.ui.components.AccentFlagCircle
import com.example.ui.components.AccentTopBar
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.MiniWaveformPill
import com.example.ui.components.PurpleCirclePlayButton
import com.example.ui.components.WaveformMode
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceLavenderSoft
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profileState: UiState<UserProfile>,
    voicesState: UiState<List<VoicePersona>>,
    accents: List<AccentOption>,
    generationsState: UiState<List<VoiceGeneration>>,
    playbackState: AudioPlaybackState,
    previewingVoiceId: String?,
    playingHistoryId: String?,
    onOpenDrawer: () -> Unit,
    onOpenPro: () -> Unit,
    onTryItNow: () -> Unit,
    onPlayHeroSample: () -> Unit,
    onRetryLoadVoices: () -> Unit,
    onSelectPopularAccent: (AccentOption) -> Unit,
    onSeeAllHistory: () -> Unit,
    onPlayGeneration: (VoiceGeneration) -> Unit,
    onOpenGenerationPlayer: (VoiceGeneration) -> Unit,
    onDownloadGeneration: (VoiceGeneration) -> Unit,
    onToggleFavorite: (VoiceGeneration) -> Unit,
    onDeleteGeneration: (VoiceGeneration) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { "Engnr Fannyuy" } ?: "Engnr Fannyuy"
    var showAllAccentsSheet by remember { mutableStateOf(false) }

    val popularAccents = remember(accents) { AccentVoiceCatalog.popularAccents(accents) }
    val recentGenerations = (generationsState as? UiState.Success)?.data.orEmpty().take(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
    ) {
        AccentTopBar(
            showMenu = true,
            showProBadge = true,
            onMenuClick = onOpenDrawer,
            onProClick = onOpenPro
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Hello, $displayName! \uD83D\uDC4B",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Turn your text into amazing speech with any accent.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(22.dp), spotColor = BrandPurple)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF5613EB), BrandPurple, Color(0xFF962CFF))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isHeroPlaying =
                                playbackState.activeKey == "hero_sample" && playbackState.isPlaying
                            val isHeroLoading = previewingVoiceId == "hero"
                            HeroWhiteWaveform(
                                isAnimating = isHeroPlaying || isHeroLoading,
                                isGenerating = isHeroLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                onClick = onPlayHeroSample,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(46.dp)
                                    .testTag("hero_play_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isHeroLoading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isHeroPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Preview voice sample",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onTryItNow,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = BrandPurple
                            ),
                            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 9.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("try_it_now_button")
                        ) {
                            Text(
                                text = "Try it now",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                color = BrandPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Accents",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                    TextButton(
                        onClick = { showAllAccentsSheet = true },
                        enabled = accents.isNotEmpty(),
                        modifier = Modifier.testTag("popular_accents_see_all")
                    ) {
                        Text(
                            text = "See all >",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BrandPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    voicesState is UiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = BrandPurple,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Loading accents from Accent Voice API...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                    voicesState is UiState.Error -> {
                        Surface(
                            onClick = onRetryLoadVoices,
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = voicesState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD93850),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Retry",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BrandPurple
                                )
                            }
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            popularAccents.forEach { accent ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectPopularAccent(accent) }
                                        .padding(vertical = 4.dp)
                                        .testTag("accent_chip_${accent.id}")
                                ) {
                                    AccentFlagCircle(flagStyle = accent.flagStyle, size = 56.dp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = accent.fullName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 15.sp
                                        ),
                                        color = InkPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Generations",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                    TextButton(
                        onClick = onSeeAllHistory,
                        modifier = Modifier.testTag("recent_generations_see_all")
                    ) {
                        Text(
                            text = "See all >",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BrandPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when (generationsState) {
                    is UiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = BrandPurple,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Loading your recent generations...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    is UiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = generationsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD93850),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    is UiState.Success -> {
                        if (recentGenerations.isEmpty()) {
                            Surface(
                                onClick = onTryItNow,
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, BorderLavender),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceLavenderSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = BrandPurple
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "No generations yet",
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Tap Try it now to create your first accent voice clip.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                recentGenerations.forEach { item ->
                                    GenerationRowCard(
                                        generation = item,
                                        isPlaying = playbackState.activeKey == "gen_${item.id}" && playbackState.isPlaying,
                                        isLoading = playingHistoryId == item.id,
                                        onPlayClick = { onPlayGeneration(item) },
                                        onCardClick = { onOpenGenerationPlayer(item) },
                                        onDownload = { onDownloadGeneration(item) },
                                        onToggleFavorite = { onToggleFavorite(item) },
                                        onDelete = { onDeleteGeneration(item) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }

    if (showAllAccentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllAccentsSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "All Accents",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(accents, key = { it.id }) { accent ->
                        Surface(
                            onClick = {
                                showAllAccentsSheet = false
                                onSelectPopularAccent(accent)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfacePageBg,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccentFlagCircle(flagStyle = accent.flagStyle, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = accent.dropdownLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = accent.shortName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroWhiteWaveform(
    isAnimating: Boolean,
    isGenerating: Boolean,
    modifier: Modifier = Modifier
) {
    val amplitudes = listOf(
        0.18f, 0.25f, 0.36f, 0.22f, 0.48f, 0.64f, 0.38f, 0.78f,
        0.94f, 0.52f, 0.70f, 0.88f, 0.44f, 0.62f, 0.96f, 0.68f,
        0.40f, 0.76f, 0.56f, 0.34f, 0.50f, 0.30f, 0.20f, 0.14f
    )
    AnimatedWaveformVisualizer(
        isAnimating = isAnimating,
        bars = amplitudes,
        progressFraction = 1f,
        mode = if (isGenerating) WaveformMode.GENERATING else WaveformMode.PLAYBACK,
        activeColor = Color.White,
        activeSecondaryColor = Color(0xFFE7DFFF),
        inactiveColor = Color.White.copy(alpha = 0.65f),
        modifier = modifier.testTag("hero_animated_waveform")
    )
}

@Composable
fun GenerationRowCard(
    generation: VoiceGeneration,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayClick: () -> Unit,
    onCardClick: () -> Unit,
    onDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, BorderLavender),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("generation_card_${generation.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PurpleCirclePlayButton(
                isPlaying = isPlaying,
                isLoading = isLoading,
                size = 42.dp,
                onClick = onPlayClick,
                testTag = "generation_play_${generation.id}"
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = generation.text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatRelativeTimestamp(Date(generation.createdAtMillis)),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = InkSecondary
                    )
                    if (isPlaying || isLoading) {
                        Spacer(modifier = Modifier.width(8.dp))
                        MiniWaveformPill(
                            isAnimating = true,
                            label = if (isLoading) "Loading" else "Playing"
                        )
                    }
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("generation_more_${generation.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "More options",
                        tint = InkPrimary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Open Audio Player") },
                        leadingIcon = {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onCardClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Download MP3") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Download, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onDownload()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (generation.favorite) "Remove Favorite" else "Add to Favorites") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (generation.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (generation.favorite) BrandPurple else InkPrimary
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleFavorite()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = Color(0xFFD93850)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = Color(0xFFD93850)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

fun formatRelativeTimestamp(date: Date?): String {
    if (date == null) return "Just now"
    val calNow = Calendar.getInstance()
    val calDate = Calendar.getInstance().apply { time = date }
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    return when {
        calNow.get(Calendar.YEAR) == calDate.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) == calDate.get(Calendar.DAY_OF_YEAR) ->
            "Today, ${timeFormat.format(date)}"
        calNow.get(Calendar.YEAR) == calDate.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) - calDate.get(Calendar.DAY_OF_YEAR) == 1 ->
            "Yesterday, ${timeFormat.format(date)}"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
    }
}
