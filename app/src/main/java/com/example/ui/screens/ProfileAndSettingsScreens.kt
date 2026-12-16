package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AccentFlagStyle
import com.example.model.AccentOption
import com.example.model.UserProfile
import com.example.model.VoicePersona
import com.example.ui.components.AccentFlagCircle
import com.example.ui.components.AccentTopBar
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralLogoutBg
import com.example.ui.theme.CoralLogoutText
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceLavenderSoft
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.UiState

@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile>,
    fallbackEmail: String,
    onBackClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenAbout: () -> Unit,
    onEditName: (String) -> Unit,
    onLogOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { "Engnr Fannyuy" } ?: "Engnr Fannyuy"
    val email = profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
    ) {
        AccentTopBar(
            title = "My Profile",
            showBack = true,
            onBackClick = onBackClick,
            trailingIcon = {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_icon")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = InkPrimary
                    )
                }
            }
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
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Avatar with circular Edit pencil badge
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clickable { showEditNameDialog = true }
                        .testTag("profile_avatar_edit")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.avatar_profile),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(3.dp, Color.White, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(BrandPurple)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit display name",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = InkPrimary
                )

                if (email.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = onOpenPremium,
                    shape = RoundedCornerShape(50),
                    color = SurfaceLavenderSoft,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier.testTag("profile_pro_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (profile?.proUnlocked != false) "Pro User" else "Free Plan",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrandPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Profile Menu Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.History,
                            label = "My History",
                            onClick = onOpenHistory,
                            testTag = "profile_menu_history"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        ProfileMenuRow(
                            icon = Icons.Rounded.Favorite,
                            label = "Favorites",
                            onClick = onOpenFavorites,
                            testTag = "profile_menu_favorites"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        ProfileMenuRow(
                            icon = Icons.Rounded.Settings,
                            label = "Settings",
                            onClick = onOpenSettings,
                            testTag = "profile_menu_settings"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            label = "Help & Support",
                            onClick = { showHelpDialog = true },
                            testTag = "profile_menu_help"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        ProfileMenuRow(
                            icon = Icons.Rounded.Info,
                            label = "About App",
                            onClick = onOpenAbout,
                            testTag = "profile_menu_about"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Log Out Button
                Surface(
                    onClick = onLogOut,
                    shape = RoundedCornerShape(16.dp),
                    color = CoralLogoutBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_logout_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Log Out",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = CoralLogoutText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showEditNameDialog) {
        var draftName by remember(displayName) { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Edit Display Name") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 80) draftName = it },
                    singleLine = true,
                    label = { Text("Display Name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditName(draftName)
                        showEditNameDialog = false
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Support") },
            text = {
                Text(
                    "Type any text in Voice Studio, choose a voice from Voices Library and an accent, then tap Generate Speech. You can replay, download WAV files, share, or bookmark favorites anytime."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkPrimary,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            ),
            color = InkPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = InkSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    profileState: UiState<UserProfile>,
    voices: List<VoicePersona>,
    accents: List<AccentOption>,
    onBackClick: () -> Unit,
    onUpdatePreference: (String, Any) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val defaultAccent = accents.firstOrNull { it.id == profile.defaultAccentId }
        ?: accents.firstOrNull()
    val defaultVoice = voices.firstOrNull { it.id == profile.defaultVoiceId }
        ?: voices.firstOrNull()

    var showAccentSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePageBg)
            .navigationBarsPadding()
    ) {
        AccentTopBar(
            title = "Settings",
            showBack = true,
            onBackClick = onBackClick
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
                    text = "App Preferences",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Card 1: Default Accent & Default Voice
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAccentSheet = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_default_accent"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Default Accent",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = InkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfacePageBg,
                                border = BorderStroke(1.dp, BorderLavender)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AccentFlagCircle(
                                        flagStyle = defaultAccent?.flagStyle ?: AccentFlagStyle.NIGERIA,
                                        size = 22.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = defaultAccent?.shortName ?: "Nigerian",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = InkPrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showVoiceSheet = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_default_voice"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Default Voice",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = InkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfacePageBg,
                                border = BorderStroke(1.dp, BorderLavender)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = defaultVoice?.avatarRes ?: R.drawable.avatar_aisha
                                        ),
                                        contentDescription = defaultVoice?.name ?: "Default voice",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = defaultVoice?.name ?: "Aisha",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = InkPrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Card 2: Switches (Auto Play, Save History, Notifications)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsSwitchRow(
                            label = "Auto Play",
                            checked = profile.autoPlay,
                            onCheckedChange = { onUpdatePreference("autoPlay", it) },
                            testTag = "settings_switch_autoplay"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        SettingsSwitchRow(
                            label = "Save History",
                            checked = profile.saveHistory,
                            onCheckedChange = { onUpdatePreference("saveHistory", it) },
                            testTag = "settings_switch_save_history"
                        )
                        HorizontalDivider(color = SurfacePageBg, thickness = 1.dp)
                        SettingsSwitchRow(
                            label = "Notifications",
                            checked = profile.notificationsEnabled,
                            onCheckedChange = { onUpdatePreference("notificationsEnabled", it) },
                            testTag = "settings_switch_notifications"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Card 3: Language
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLanguageSheet = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_language"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Language",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = InkPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfacePageBg,
                            border = BorderStroke(1.dp, BorderLavender)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = profile.language,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "About & Support",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = { showRateDialog = true },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLavender),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rate_app")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Rate App",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAccentSheet) {
        ModalBottomSheet(onDismissRequest = { showAccentSheet = false }, containerColor = Color.White) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Default Accent", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                if (accents.isEmpty()) {
                    Text(
                        text = "No accents loaded from API yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(accents, key = { it.id }) { accent ->
                            Surface(
                                onClick = {
                                    onUpdatePreference("defaultAccentId", accent.id)
                                    showAccentSheet = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (accent.id == profile.defaultAccentId) SurfaceLavenderSoft else SurfacePageBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AccentFlagCircle(flagStyle = accent.flagStyle, size = 32.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(accent.dropdownLabel, modifier = Modifier.weight(1f), color = InkPrimary)
                                    if (accent.id == profile.defaultAccentId) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandPurple)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showVoiceSheet) {
        ModalBottomSheet(onDismissRequest = { showVoiceSheet = false }, containerColor = Color.White) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Default Voice", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                if (voices.isEmpty()) {
                    Text(
                        text = "No voices loaded from API yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(voices, key = { it.id }) { voice ->
                            Surface(
                                onClick = {
                                    onUpdatePreference("defaultVoiceId", voice.id)
                                    showVoiceSheet = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (voice.id == profile.defaultVoiceId) SurfaceLavenderSoft else SurfacePageBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = voice.avatarRes),
                                        contentDescription = voice.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${voice.name} ${voice.roleLabel}", color = InkPrimary)
                                        Text(
                                            voice.accent,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                    if (voice.id == profile.defaultVoiceId) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandPurple)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showLanguageSheet) {
        val languages = listOf("English", "French", "Spanish", "Pidgin")
        ModalBottomSheet(onDismissRequest = { showLanguageSheet = false }, containerColor = Color.White) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Language", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                languages.forEach { lang ->
                    Surface(
                        onClick = {
                            onUpdatePreference("language", lang)
                            showLanguageSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (lang == profile.language) SurfaceLavenderSoft else SurfacePageBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang, modifier = Modifier.weight(1f), color = InkPrimary)
                            if (lang == profile.language) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandPurple)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showRateDialog) {
        var stars by remember { mutableIntStateOf(5) }
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = { Text("Rate Accent Voice") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("How are you enjoying Accent Voice Generator?")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { value ->
                            IconButton(onClick = { stars = value }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$value stars",
                                    tint = if (value <= stars) GoldAccent else Color(0xFFD9D5E8),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRateDialog = false }) {
                    Text("Submit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateDialog = false }) {
                    Text("Later")
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = InkPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandPurple,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFDCD8EC),
                uncheckedBorderColor = Color.Transparent
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
