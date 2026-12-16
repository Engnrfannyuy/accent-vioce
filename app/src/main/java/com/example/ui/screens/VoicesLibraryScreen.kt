package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlaybackState
import com.example.model.VoiceCategory
import com.example.model.VoicePersona
import com.example.ui.components.AccentTopBar
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.MiniWaveformPill
import com.example.ui.components.PurpleCirclePlayButton
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceChipInactive
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.UiState

@Composable
fun VoicesLibraryScreen(
    voicesState: UiState<List<VoicePersona>>,
    selectedVoice: VoicePersona?,
    playbackState: AudioPlaybackState,
    previewingVoiceId: String?,
    onBackClick: () -> Unit,
    onRetryLoadVoices: () -> Unit,
    onSelectVoice: (VoicePersona) -> Unit,
    onPreviewVoice: (VoicePersona) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VoiceCategory.ALL) }

    val allVoices = (voicesState as? UiState.Success)?.data.orEmpty()
    val filteredVoices = remember(allVoices, searchQuery, selectedCategory) {
        allVoices.filter { voice ->
            val matchesCat = selectedCategory == VoiceCategory.ALL || voice.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isBlank() ||
                voice.name.contains(q, ignoreCase = true) ||
                voice.accent.contains(q, ignoreCase = true) ||
                voice.style.contains(q, ignoreCase = true) ||
                voice.roleLabel.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
    ) {
        AccentTopBar(
            title = "Voices Library",
            showBack = true,
            onBackClick = onBackClick,
            trailingIcon = {
                IconButton(
                    onClick = onRetryLoadVoices,
                    modifier = Modifier.testTag("voices_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh voices",
                        tint = InkPrimary
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceChipInactive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search voices",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search voices...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                                cursorBrush = SolidColor(BrandPurple),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voices_search_input")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(VoiceCategory.entries) { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = { selectedCategory = category },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) BrandPurple else SurfaceChipInactive,
                            modifier = Modifier.testTag("voices_filter_${category.name.lowercase()}")
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else InkPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (voicesState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = BrandPurple)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Loading voices from Accent Voice API...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = voicesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD93850),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            GradientPrimaryButton(
                                text = "Retry Loading Voices",
                                showPlayTriangle = false,
                                onClick = onRetryLoadVoices,
                                testTag = "voices_retry_button"
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (filteredVoices.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching voices found.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkSecondary
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredVoices, key = { it.id }) { voice ->
                                    val isSelected = voice.id == selectedVoice?.id
                                    val isPlaying =
                                        playbackState.activeKey == "preview_${voice.id}" && playbackState.isPlaying
                                    val isLoading = previewingVoiceId == voice.id

                                    Surface(
                                        onClick = { onSelectVoice(voice) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color.White,
                                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) BrandPurple else BorderLavender
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("voice_card_${voice.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1.06f)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = voice.avatarRes),
                                                    contentDescription = voice.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(14.dp))
                                                )

                                                if (isPlaying || isLoading) {
                                                    MiniWaveformPill(
                                                        isAnimating = true,
                                                        label = if (isLoading) "Loading" else "Playing",
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(6.dp)
                                                    )
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(4.dp)
                                                        .border(2.dp, Color.White, CircleShape)
                                                        .clip(CircleShape)
                                                ) {
                                                    PurpleCirclePlayButton(
                                                        isPlaying = isPlaying,
                                                        isLoading = isLoading,
                                                        size = 34.dp,
                                                        onClick = { onPreviewVoice(voice) },
                                                        testTag = "voice_preview_${voice.id}"
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Text(
                                                text = voice.name,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = InkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = voice.roleLabel,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                                color = InkSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = voice.accent,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                color = BrandPurple,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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
    }
}
