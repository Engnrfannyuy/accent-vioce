package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlaybackState
import com.example.model.VoiceGeneration
import com.example.ui.components.AccentTopBar
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceChipInactive
import com.example.ui.theme.SurfaceLavenderSoft
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.UiState
import java.util.Calendar
import java.util.Date

enum class HistoryFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    FAVORITES("Favorites")
}

@Composable
fun HistoryScreen(
    generationsState: UiState<List<VoiceGeneration>>,
    playbackState: AudioPlaybackState,
    playingHistoryId: String?,
    initialFilter: HistoryFilter = HistoryFilter.ALL,
    onOpenDrawer: () -> Unit,
    onPlayGeneration: (VoiceGeneration) -> Unit,
    onOpenGenerationPlayer: (VoiceGeneration) -> Unit,
    onDownloadGeneration: (VoiceGeneration) -> Unit,
    onToggleFavorite: (VoiceGeneration) -> Unit,
    onDeleteGeneration: (VoiceGeneration) -> Unit,
    onClearAll: () -> Unit,
    onGoToStudio: () -> Unit
) {
    var selectedFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val allItems = (generationsState as? UiState.Success)?.data.orEmpty()
    val filteredItems = remember(allItems, selectedFilter) {
        val now = Calendar.getInstance()
        allItems.filter { item ->
            val date = Date(item.createdAtMillis)
            when (selectedFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.FAVORITES -> item.favorite
                HistoryFilter.TODAY -> {
                    val c = Calendar.getInstance().apply { time = date }
                    c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        c.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
                }
                HistoryFilter.THIS_WEEK -> {
                    val c = Calendar.getInstance().apply { time = date }
                    c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        c.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR)
                }
                HistoryFilter.THIS_MONTH -> {
                    val c = Calendar.getInstance().apply { time = date }
                    c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
    ) {
        AccentTopBar(
            title = if (selectedFilter == HistoryFilter.FAVORITES) "Favorites" else "History",
            showMenu = true,
            onMenuClick = onOpenDrawer,
            trailingIcon = {
                IconButton(
                    onClick = { if (allItems.isNotEmpty()) showClearConfirm = true },
                    modifier = Modifier.testTag("history_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear history",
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

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(HistoryFilter.entries) { filter ->
                        val isSelected = selectedFilter == filter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) BrandPurple else SurfaceChipInactive,
                            modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else InkPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (generationsState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandPurple)
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = generationsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD93850),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (filteredItems.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceLavenderSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = BrandPurple,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (selectedFilter == HistoryFilter.FAVORITES) {
                                        "No saved favorites yet"
                                    } else {
                                        "No voice history yet"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Generate your first AI accent speech clip in Voice Studio.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                GradientPrimaryButton(
                                    text = "Open Voice Studio",
                                    onClick = onGoToStudio,
                                    testTag = "history_empty_studio_button"
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredItems, key = { it.id }) { item ->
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
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear All History?") },
            text = { Text("This will delete all your saved voice generations from your account.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    }
                ) {
                    Text("Clear All", color = Color(0xFFD93850), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
