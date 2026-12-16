package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AccentVoiceApiClient
import com.example.data.AccentVoiceDatabase
import com.example.data.AccentVoiceRepository
import com.example.data.UserPreferencesStore
import com.example.data.VoiceAudioEngine
import com.example.ui.components.AccentBottomBar
import com.example.ui.components.BottomTab
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.GoPremiumScreen
import com.example.ui.screens.HistoryFilter
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.screens.VoicesLibraryScreen
import com.example.ui.screens.YourAudioScreen
import com.example.ui.theme.AccentVoiceTheme
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandDeepBgEnd
import com.example.ui.theme.BrandDeepBgStart
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceLavenderSoft
import com.example.ui.theme.SurfacePageBg
import com.example.viewmodel.AccentVoiceViewModel
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val STUDIO = "studio"
    const val VOICES = "voices"
    const val AUDIO = "audio"
    const val HISTORY = "history"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val PREMIUM = "premium"
    const val ABOUT = "about"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AccentVoiceTheme {
                AccentVoiceApp()
            }
        }
    }
}

@Composable
private fun AccentVoiceApp() {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val viewModel: AccentVoiceViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AccentVoiceDatabase.getInstance(app)
                val prefs = UserPreferencesStore(app)
                val apiClient = AccentVoiceApiClient()
                AccentVoiceViewModel(
                    repository = AccentVoiceRepository(
                        dao = db.voiceGenerationDao(),
                        preferencesStore = prefs,
                        apiClient = apiClient
                    ),
                    audioEngine = VoiceAudioEngine(app, apiClient)
                )
            }
        }
    )

    AccentVoiceMainShell(viewModel = viewModel)
}

@Composable
private fun AccentVoiceMainShell(
    viewModel: AccentVoiceViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val voicesState by viewModel.voicesState.collectAsStateWithLifecycle()
    val accents by viewModel.accents.collectAsStateWithLifecycle()
    val generationsState by viewModel.generationsState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val studioText by viewModel.studioText.collectAsStateWithLifecycle()
    val selectedVoice by viewModel.selectedVoice.collectAsStateWithLifecycle()
    val selectedAccent by viewModel.selectedAccent.collectAsStateWithLifecycle()
    val generationStatus by viewModel.generationStatus.collectAsStateWithLifecycle()
    val activeAudio by viewModel.activeAudio.collectAsStateWithLifecycle()
    val previewingVoiceId by viewModel.previewingVoiceId.collectAsStateWithLifecycle()
    val playingHistoryId by viewModel.playingHistoryId.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isDownloading by viewModel.isDownloading.collectAsStateWithLifecycle()
    val lastDownloadedKey by viewModel.lastDownloadedKey.collectAsStateWithLifecycle()
    val downloadNotice by viewModel.downloadNotice.collectAsStateWithLifecycle()
    val pendingDeviceSave by viewModel.pendingDeviceSave.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { uri ->
        val pending = pendingDeviceSave
        viewModel.consumePendingDeviceSave()
        if (uri != null && pending != null) {
            viewModel.saveAudioToPickedUri(pending, uri)
        }
    }

    val loadedVoices = (voicesState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    LaunchedEffect(pendingDeviceSave) {
        val pending = pendingDeviceSave
        if (pending != null) {
            saveDocumentLauncher.launch(pending.suggestedFileName)
        }
    }

    LaunchedEffect(downloadNotice) {
        val notice = downloadNotice
        if (notice != null) {
            val result = snackbarHostState.showSnackbar(
                message = notice.message,
                actionLabel = if (notice.uri != null) "Open" else null,
                duration = SnackbarDuration.Long
            )
            viewModel.consumeDownloadNotice()
            if (result == SnackbarResult.ActionPerformed && notice.uri != null) {
                try {
                    val viewIntent = viewModel.buildViewDownloadedAudioIntent(notice.uri)
                    context.startActivity(Intent.createChooser(viewIntent, "Open MP3 Audio"))
                } catch (_: Exception) {
                    viewModel.showMessage("Saved to device Downloads/AccentVoice.")
                }
            }
        }
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusBanner()
        }
    }

    fun navigateTopTab(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute in setOf(
        Routes.HOME,
        Routes.STUDIO,
        Routes.VOICES,
        Routes.HISTORY,
        Routes.FAVORITES,
        Routes.PROFILE
    )

    val activeTab = when (currentRoute) {
        Routes.HOME -> BottomTab.HOME
        Routes.STUDIO -> BottomTab.STUDIO
        Routes.VOICES -> BottomTab.VOICES
        Routes.PROFILE -> BottomTab.PROFILE
        else -> null
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == Routes.HOME || currentRoute == Routes.HISTORY || currentRoute == Routes.FAVORITES,
        drawerContent = {
            AppDrawerSheet(
                displayName = profile?.displayName ?: "Engnr Fannyuy",
                userEmail = profile?.email ?: "engnrbenignfannyuy@gmail.com",
                currentRoute = currentRoute,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    if (route in setOf(Routes.HOME, Routes.STUDIO, Routes.VOICES, Routes.PROFILE)) {
                        navigateTopTab(route)
                    } else {
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = SurfacePageBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    AccentBottomBar(
                        activeTab = activeTab,
                        onSelectHome = { navigateTopTab(Routes.HOME) },
                        onSelectStudio = { navigateTopTab(Routes.STUDIO) },
                        onCenterCreate = {
                            viewModel.resetGenerationStatus()
                            navigateTopTab(Routes.STUDIO)
                        },
                        onSelectVoices = { navigateTopTab(Routes.VOICES) },
                        onSelectProfile = { navigateTopTab(Routes.PROFILE) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            profileState = profileState,
                            voicesState = voicesState,
                            accents = accents,
                            generationsState = generationsState,
                            playbackState = playbackState,
                            previewingVoiceId = previewingVoiceId,
                            playingHistoryId = playingHistoryId,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onOpenPro = { navController.navigate(Routes.PREMIUM) },
                            onTryItNow = {
                                viewModel.resetGenerationStatus()
                                navigateTopTab(Routes.STUDIO)
                            },
                            onPlayHeroSample = { viewModel.playHeroSample() },
                            onRetryLoadVoices = { viewModel.refreshVoices() },
                            onSelectPopularAccent = { accent ->
                                viewModel.selectAccent(accent)
                                viewModel.resetGenerationStatus()
                                navigateTopTab(Routes.STUDIO)
                            },
                            onSeeAllHistory = {
                                navController.navigate(Routes.HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onPlayGeneration = { gen -> viewModel.playOrOpenGeneration(gen) },
                            onOpenGenerationPlayer = { gen ->
                                viewModel.playOrOpenGeneration(gen) {
                                    navController.navigate(Routes.AUDIO) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDownloadGeneration = { gen -> viewModel.downloadGeneration(gen) },
                            onToggleFavorite = { gen -> viewModel.toggleGenerationFavorite(gen) },
                            onDeleteGeneration = { gen -> viewModel.deleteGeneration(gen) }
                        )
                    }

                    composable(Routes.STUDIO) {
                        VoiceStudioScreen(
                            text = studioText,
                            voicesState = voicesState,
                            accents = accents,
                            selectedVoice = selectedVoice,
                            selectedAccent = selectedAccent,
                            generationStatus = generationStatus,
                            playbackState = playbackState,
                            previewingVoiceId = previewingVoiceId,
                            onBackClick = { navController.popBackStack() },
                            onProClick = { navController.navigate(Routes.PREMIUM) },
                            onTextChange = { viewModel.updateStudioText(it) },
                            onClearText = { viewModel.clearStudioText() },
                            onSeeAllVoices = { navigateTopTab(Routes.VOICES) },
                            onRetryLoadVoices = { viewModel.refreshVoices() },
                            onPreviewSelectedVoice = {
                                selectedVoice?.let { viewModel.previewVoice(it) }
                            },
                            onSelectAccent = { viewModel.selectAccent(it) },
                            onGenerateSpeech = {
                                viewModel.generateSpeech {
                                    navController.navigate(Routes.AUDIO) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }

                    composable(Routes.VOICES) {
                        VoicesLibraryScreen(
                            voicesState = voicesState,
                            selectedVoice = selectedVoice,
                            playbackState = playbackState,
                            previewingVoiceId = previewingVoiceId,
                            onBackClick = { navController.popBackStack() },
                            onRetryLoadVoices = { viewModel.refreshVoices() },
                            onSelectVoice = { voice ->
                                viewModel.selectVoice(voice)
                                navigateTopTab(Routes.STUDIO)
                            },
                            onPreviewVoice = { voice -> viewModel.previewVoice(voice) }
                        )
                    }

                    composable(Routes.AUDIO) {
                        val activeKey = activeAudio?.generationId?.let { "gen_$it" } ?: activeAudio?.audioFile?.name
                        YourAudioScreen(
                            activeAudio = activeAudio,
                            playbackState = playbackState,
                            isDownloading = isDownloading,
                            isDownloaded = activeKey != null && lastDownloadedKey == activeKey,
                            onBackClick = { navController.popBackStack() },
                            onTogglePlay = { viewModel.toggleActiveAudioPlayback() },
                            onSeek = { fraction -> viewModel.seekActiveAudio(fraction) },
                            onDownload = { viewModel.downloadActiveAudio() },
                            onShare = {
                                val intent = viewModel.buildActiveShareIntent()
                                if (intent != null) {
                                    context.startActivity(Intent.createChooser(intent, "Share Audio"))
                                }
                            },
                            onSaveFavorite = { viewModel.toggleActiveFavorite() },
                            onGenerateAnother = {
                                viewModel.resetGenerationStatus()
                                navController.navigate(Routes.STUDIO) {
                                    popUpTo(Routes.AUDIO) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.HISTORY) {
                        HistoryScreen(
                            generationsState = generationsState,
                            playbackState = playbackState,
                            playingHistoryId = playingHistoryId,
                            initialFilter = HistoryFilter.ALL,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onPlayGeneration = { gen -> viewModel.playOrOpenGeneration(gen) },
                            onOpenGenerationPlayer = { gen ->
                                viewModel.playOrOpenGeneration(gen) {
                                    navController.navigate(Routes.AUDIO) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDownloadGeneration = { gen -> viewModel.downloadGeneration(gen) },
                            onToggleFavorite = { gen -> viewModel.toggleGenerationFavorite(gen) },
                            onDeleteGeneration = { gen -> viewModel.deleteGeneration(gen) },
                            onClearAll = { viewModel.clearAllHistory() },
                            onGoToStudio = {
                                viewModel.resetGenerationStatus()
                                navigateTopTab(Routes.STUDIO)
                            }
                        )
                    }

                    composable(Routes.FAVORITES) {
                        HistoryScreen(
                            generationsState = generationsState,
                            playbackState = playbackState,
                            playingHistoryId = playingHistoryId,
                            initialFilter = HistoryFilter.FAVORITES,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onPlayGeneration = { gen -> viewModel.playOrOpenGeneration(gen) },
                            onOpenGenerationPlayer = { gen ->
                                viewModel.playOrOpenGeneration(gen) {
                                    navController.navigate(Routes.AUDIO) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDownloadGeneration = { gen -> viewModel.downloadGeneration(gen) },
                            onToggleFavorite = { gen -> viewModel.toggleGenerationFavorite(gen) },
                            onDeleteGeneration = { gen -> viewModel.deleteGeneration(gen) },
                            onClearAll = { viewModel.clearAllHistory() },
                            onGoToStudio = {
                                viewModel.resetGenerationStatus()
                                navigateTopTab(Routes.STUDIO)
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            profileState = profileState,
                            fallbackEmail = profile?.email ?: "engnrbenignfannyuy@gmail.com",
                            onBackClick = { navController.popBackStack() },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenHistory = { navController.navigate(Routes.HISTORY) },
                            onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                            onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                            onOpenAbout = { navController.navigate(Routes.ABOUT) },
                            onEditName = { newName -> viewModel.updateDisplayName(newName) },
                            onLogOut = {
                                viewModel.showMessage("Authentication is disabled. Local guest session active.")
                                navigateTopTab(Routes.HOME)
                            }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            profileState = profileState,
                            voices = loadedVoices,
                            accents = accents,
                            onBackClick = { navController.popBackStack() },
                            onUpdatePreference = { key, value -> viewModel.updatePreference(key, value) }
                        )
                    }

                    composable(Routes.PREMIUM) {
                        val isPro = profile?.proUnlocked != false
                        GoPremiumScreen(
                            isProUnlocked = isPro,
                            onBackClick = { navController.popBackStack() },
                            onUpgradeNow = {
                                viewModel.unlockPro()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.ABOUT) {
                        AboutAppScreen(
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

private data class DrawerNavOption(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun AppDrawerSheet(
    displayName: String,
    userEmail: String,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        DrawerNavOption(Routes.HOME, "Home", Icons.Rounded.Home),
        DrawerNavOption(Routes.STUDIO, "Voice Studio", Icons.Rounded.Mic),
        DrawerNavOption(Routes.VOICES, "Voices Library", Icons.Rounded.Group),
        DrawerNavOption(Routes.HISTORY, "History", Icons.Rounded.History),
        DrawerNavOption(Routes.FAVORITES, "Favorites", Icons.Rounded.Favorite),
        DrawerNavOption(Routes.PROFILE, "My Profile", Icons.Rounded.Person),
        DrawerNavOption(Routes.SETTINGS, "Settings", Icons.Rounded.Settings),
        DrawerNavOption(Routes.PREMIUM, "Go Premium", Icons.Rounded.WorkspacePremium),
        DrawerNavOption(Routes.ABOUT, "About App", Icons.Rounded.Info)
    )

    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier = Modifier.width(292.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BrandDeepBgStart, BrandDeepBgEnd)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_app_logo_art),
                    contentDescription = "Accent Voice",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    if (userEmail.isNotBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color(0xFFDCD3FF)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        items.forEach { option ->
            val selected = currentRoute == option.route
            NavigationDrawerItem(
                label = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                },
                selected = selected,
                onClick = { onNavigate(option.route) },
                icon = {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        tint = if (option.route == Routes.PREMIUM) GoldAccent else if (selected) BrandPurple else InkPrimary
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = SurfaceLavenderSoft,
                    selectedTextColor = BrandPurple,
                    unselectedTextColor = InkPrimary
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
            if (option.route == Routes.FAVORITES) {
                HorizontalDivider(
                    color = BorderLavender.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}
