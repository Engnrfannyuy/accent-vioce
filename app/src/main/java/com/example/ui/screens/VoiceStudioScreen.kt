package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.model.AccentOption
import com.example.model.VoicePersona
import com.example.ui.components.AccentFlagCircle
import com.example.ui.components.AccentTopBar
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PurpleCirclePlayButton
import com.example.ui.components.SpeechActivityVisualizerCard
import com.example.ui.components.WaveformMode
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceLavenderSoft
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.GenerationStatus
import com.example.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStudioScreen(
    text: String,
    voicesState: UiState<List<VoicePersona>>,
    accents: List<AccentOption>,
    selectedVoice: VoicePersona?,
    selectedAccent: AccentOption?,
    generationStatus: GenerationStatus,
    playbackState: AudioPlaybackState,
    previewingVoiceId: String?,
    onBackClick: () -> Unit,
    onProClick: () -> Unit,
    onTextChange: (String) -> Unit,
    onClearText: () -> Unit,
    onSeeAllVoices: () -> Unit,
    onRetryLoadVoices: () -> Unit,
    onPreviewSelectedVoice: () -> Unit,
    onSelectAccent: (AccentOption) -> Unit,
    onGenerateSpeech: () -> Unit
) {
    var showAccentPicker by remember { mutableStateOf(false) }
    val isGenerating = generationStatus is GenerationStatus.Generating

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFDFCFF), SurfacePageBg)
                )
            )
    ) {
        AccentTopBar(
            title = "Voice Studio",
            showBack = true,
            showProBadge = true,
            onBackClick = onBackClick,
            onProClick = onProClick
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_headphones),
                        contentDescription = "Voice Studio 3D headphones and microphone",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enter Your Text",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = BrandPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClearText)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("studio_clear_text")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                        ) {
                            if (text.isEmpty()) {
                                Text(
                                    text = "Type or paste what you want your AI voice to say...",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    color = InkMuted
                                )
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = onTextChange,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = InkPrimary,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp
                                ),
                                cursorBrush = SolidColor(BrandPurple),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("studio_text_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${text.length}/1000",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Voice",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = "See all >",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = BrandPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSeeAllVoices)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("studio_see_all_voices")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    selectedVoice != null -> {
                        Surface(
                            onClick = onSeeAllVoices,
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceLavenderSoft,
                            border = BorderStroke(1.2.dp, Color(0xFFD2C4FA)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_selected_voice_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = selectedVoice.avatarRes),
                                    contentDescription = selectedVoice.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedVoice.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        ),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = if (selectedVoice.style.isNotBlank()) {
                                            "${selectedVoice.roleLabel} • ${selectedVoice.style}"
                                        } else {
                                            selectedVoice.roleLabel
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = InkSecondary
                                    )
                                }
                                PurpleCirclePlayButton(
                                    isPlaying = playbackState.activeKey == "preview_${selectedVoice.id}" && playbackState.isPlaying,
                                    isLoading = previewingVoiceId == selectedVoice.id,
                                    size = 38.dp,
                                    onClick = onPreviewSelectedVoice,
                                    testTag = "studio_preview_voice_button"
                                )
                            }
                        }
                    }
                    voicesState is UiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceLavenderSoft,
                            border = BorderStroke(1.2.dp, Color(0xFFD2C4FA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = BrandPurple,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Loading voices from API...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                    else -> {
                        Surface(
                            onClick = onRetryLoadVoices,
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLavender),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = BrandPurple
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = (voicesState as? UiState.Error)?.message ?: "Tap to load voices from API",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Select Accent",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    onClick = { if (accents.isNotEmpty()) showAccentPicker = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_accent_dropdown")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectedAccent?.dropdownLabel
                                ?: if (voicesState is UiState.Loading) "Loading accents..." else "Select Accent",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Choose accent",
                            tint = InkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                val isPreviewLoading = selectedVoice != null && previewingVoiceId == selectedVoice.id
                val isPreviewPlaying = selectedVoice != null &&
                    playbackState.activeKey == "preview_${selectedVoice.id}" &&
                    playbackState.isPlaying

                SpeechActivityVisualizerCard(
                    visible = isGenerating || isPreviewLoading || isPreviewPlaying,
                    title = when {
                        isGenerating -> "Generating Speech..."
                        isPreviewLoading -> "Preparing Voice Preview..."
                        else -> "Playing ${selectedVoice?.name.orEmpty()}"
                    },
                    subtitle = selectedAccent?.shortName ?: "",
                    mode = if (isGenerating || isPreviewLoading) WaveformMode.GENERATING else WaveformMode.PLAYBACK,
                    modifier = Modifier.padding(top = 14.dp)
                )

                if (generationStatus is GenerationStatus.Error) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = generationStatus.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD93850)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                GradientPrimaryButton(
                    text = "Generate Speech",
                    onClick = onGenerateSpeech,
                    isLoading = isGenerating,
                    enabled = text.isNotBlank() && selectedVoice != null,
                    testTag = "generate_speech_button"
                )

                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }

    if (showAccentPicker) {
        ModalBottomSheet(
            onDismissRequest = { showAccentPicker = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Select Accent",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(accents, key = { it.id }) { accent ->
                        val isSelected = accent.id == selectedAccent?.id
                        Surface(
                            onClick = {
                                onSelectAccent(accent)
                                showAccentPicker = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SurfaceLavenderSoft else SurfacePageBg,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) BrandPurple else BorderLavender
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("accent_option_${accent.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccentFlagCircle(flagStyle = accent.flagStyle, size = 36.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = accent.dropdownLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = BrandPurple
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
