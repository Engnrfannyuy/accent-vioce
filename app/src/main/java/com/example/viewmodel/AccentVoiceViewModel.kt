package com.example.viewmodel

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentVoiceRepository
import com.example.data.AudioPlaybackState
import com.example.data.DEFAULT_WAVEFORM
import com.example.data.VoiceAudioEngine
import com.example.model.AccentOption
import com.example.model.AccentVoiceCatalog
import com.example.model.UserProfile
import com.example.model.VoiceGeneration
import com.example.model.VoicePersona
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "AccentVoiceVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface GenerationStatus {
    data object Idle : GenerationStatus
    data class Generating(val message: String = "Generating speech...") : GenerationStatus
    data class Ready(val audioSession: ActiveAudioSession) : GenerationStatus
    data class Error(val message: String) : GenerationStatus
}

data class ActiveAudioSession(
    val generationId: String?,
    val text: String,
    val voice: VoicePersona,
    val accent: AccentOption,
    val audioFile: File,
    val durationSeconds: Long,
    val waveformBars: List<Float>,
    val favorite: Boolean
)

data class DownloadNotice(
    val message: String,
    val uri: Uri?
)

data class PendingDeviceSave(
    val audioFile: File,
    val suggestedFileName: String,
    val audioKey: String?
)

class AccentVoiceViewModel(
    private val repository: AccentVoiceRepository,
    private val audioEngine: VoiceAudioEngine
) : ViewModel() {

    val playbackState: StateFlow<AudioPlaybackState> = audioEngine.playbackState

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile()
        .map<UserProfile, UiState<UserProfile>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing preferences", error)
            emit(UiState.Success(UserProfile()))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val generationsState: StateFlow<UiState<List<VoiceGeneration>>> = repository.observeGenerations()
        .map<List<VoiceGeneration>, UiState<List<VoiceGeneration>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing history", error)
            emit(UiState.Error(error.message ?: "Failed to load history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private val _voicesState = MutableStateFlow<UiState<List<VoicePersona>>>(UiState.Loading)
    val voicesState: StateFlow<UiState<List<VoicePersona>>> = _voicesState.asStateFlow()

    private val _accents = MutableStateFlow<List<AccentOption>>(emptyList())
    val accents: StateFlow<List<AccentOption>> = _accents.asStateFlow()

    private val _studioText = MutableStateFlow(
        "Hello! Welcome to Accent Voice Generator. Enjoy amazing voices!"
    )
    val studioText: StateFlow<String> = _studioText.asStateFlow()

    private val _selectedVoice = MutableStateFlow<VoicePersona?>(null)
    val selectedVoice: StateFlow<VoicePersona?> = _selectedVoice.asStateFlow()

    private val _selectedAccent = MutableStateFlow<AccentOption?>(null)
    val selectedAccent: StateFlow<AccentOption?> = _selectedAccent.asStateFlow()

    private val _generationStatus = MutableStateFlow<GenerationStatus>(GenerationStatus.Idle)
    val generationStatus: StateFlow<GenerationStatus> = _generationStatus.asStateFlow()

    private val _activeAudio = MutableStateFlow<ActiveAudioSession?>(null)
    val activeAudio: StateFlow<ActiveAudioSession?> = _activeAudio.asStateFlow()

    private val _previewingVoiceId = MutableStateFlow<String?>(null)
    val previewingVoiceId: StateFlow<String?> = _previewingVoiceId.asStateFlow()

    private val _playingHistoryId = MutableStateFlow<String?>(null)
    val playingHistoryId: StateFlow<String?> = _playingHistoryId.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    private val _lastDownloadedKey = MutableStateFlow<String?>(null)
    val lastDownloadedKey: StateFlow<String?> = _lastDownloadedKey.asStateFlow()

    private val _downloadNotice = MutableStateFlow<DownloadNotice?>(null)
    val downloadNotice: StateFlow<DownloadNotice?> = _downloadNotice.asStateFlow()

    private val _pendingDeviceSave = MutableStateFlow<PendingDeviceSave?>(null)
    val pendingDeviceSave: StateFlow<PendingDeviceSave?> = _pendingDeviceSave.asStateFlow()

    init {
        refreshVoices()
    }

    private fun currentBaseUrlOverride(): String {
        return (profileState.value as? UiState.Success)?.data?.apiBaseUrl.orEmpty()
    }

    fun refreshVoices() {
        viewModelScope.launch {
            _voicesState.value = UiState.Loading
            val profile = try {
                repository.observeProfile().first()
            } catch (_: Exception) {
                UserProfile()
            }
            val result = repository.fetchVoices(profile.apiBaseUrl)
            result.onSuccess { loadedVoices ->
                val derivedAccents = AccentVoiceCatalog.deriveAccents(loadedVoices)
                _voicesState.value = UiState.Success(loadedVoices)
                _accents.value = derivedAccents

                val currentVoice = _selectedVoice.value
                val resolvedVoice = loadedVoices.firstOrNull { it.id == currentVoice?.id }
                    ?: loadedVoices.firstOrNull { it.id == profile.defaultVoiceId }
                    ?: loadedVoices.firstOrNull { it.name.contains("Aisha", ignoreCase = true) }
                    ?: loadedVoices.firstOrNull()
                _selectedVoice.value = resolvedVoice

                val currentAccent = _selectedAccent.value
                val resolvedAccent = derivedAccents.firstOrNull { it.id == currentAccent?.id }
                    ?: derivedAccents.firstOrNull { it.id == profile.defaultAccentId }
                    ?: resolvedVoice?.let { v -> derivedAccents.firstOrNull { it.id == v.accent } }
                    ?: derivedAccents.firstOrNull()
                _selectedAccent.value = resolvedAccent
            }.onFailure { error ->
                Log.e(TAG, "Failed to load voices from API", error)
                _voicesState.value = UiState.Error(
                    error.localizedMessage ?: "Failed to load voices from Accent Voice API."
                )
            }
        }
    }

    fun updateStudioText(text: String) {
        if (text.length <= 1000) {
            _studioText.value = text
        }
    }

    fun clearStudioText() {
        _studioText.value = ""
    }

    fun selectVoice(voice: VoicePersona) {
        _selectedVoice.value = voice
        val matchingAccent = _accents.value.firstOrNull {
            it.id.equals(voice.accent, ignoreCase = true)
        }
        if (matchingAccent != null) {
            _selectedAccent.value = matchingAccent
        }
    }

    fun selectAccent(accent: AccentOption) {
        _selectedAccent.value = accent
        val voices = (_voicesState.value as? UiState.Success)?.data.orEmpty()
        val currentVoice = _selectedVoice.value
        if (currentVoice == null || !currentVoice.accent.equals(accent.id, ignoreCase = true)) {
            val matchingVoice = voices.firstOrNull { it.accent.equals(accent.id, ignoreCase = true) }
            if (matchingVoice != null) {
                _selectedVoice.value = matchingVoice
            }
        }
    }

    fun consumeStatusBanner() {
        _statusBanner.value = null
    }

    fun resetGenerationStatus() {
        _generationStatus.value = GenerationStatus.Idle
    }

    fun generateSpeech(onNavigateToAudio: () -> Unit) {
        val input = _studioText.value.trim()
        if (input.isEmpty()) {
            _statusBanner.value = "Please enter some text first."
            return
        }
        val voice = _selectedVoice.value
        val accent = _selectedAccent.value
        if (voice == null || accent == null) {
            _statusBanner.value = "Please load and select a voice first."
            return
        }

        viewModelScope.launch {
            _generationStatus.value = GenerationStatus.Generating("Generating ${accent.shortName} speech...")
            try {
                val result = audioEngine.synthesizeSpeech(
                    baseUrlOverride = currentBaseUrlOverride(),
                    text = input,
                    voiceId = voice.id
                )

                val profile = (profileState.value as? UiState.Success)?.data
                val shouldSaveHistory = profile?.saveHistory ?: true
                var savedId: String? = null
                if (shouldSaveHistory) {
                    val saveResult = repository.saveGeneration(
                        text = input,
                        voiceId = voice.id,
                        voiceName = voice.name,
                        accentId = accent.id,
                        accentName = accent.dropdownLabel,
                        durationSeconds = result.durationSeconds,
                        audioFilePath = result.audioFile.absolutePath,
                        favorite = false
                    )
                    savedId = saveResult.getOrNull()
                }

                val session = ActiveAudioSession(
                    generationId = savedId,
                    text = input,
                    voice = voice,
                    accent = accent,
                    audioFile = result.audioFile,
                    durationSeconds = result.durationSeconds,
                    waveformBars = result.waveformBars,
                    favorite = false
                )
                _activeAudio.value = session
                _generationStatus.value = GenerationStatus.Ready(session)

                if (profile?.autoPlay != false) {
                    audioEngine.playOrToggle(
                        key = savedId ?: result.audioFile.name,
                        file = result.audioFile,
                        scope = viewModelScope,
                        waveformBars = result.waveformBars
                    )
                }
                onNavigateToAudio()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Speech generation failed", e)
                val msg = e.localizedMessage ?: "Speech generation failed. Please try again."
                _generationStatus.value = GenerationStatus.Error(msg)
                _statusBanner.value = msg
            }
        }
    }

    fun previewVoice(voice: VoicePersona) {
        val key = "preview_${voice.id}"
        if (playbackState.value.activeKey == key && playbackState.value.isPlaying) {
            audioEngine.pause()
            return
        }
        viewModelScope.launch {
            _previewingVoiceId.value = voice.id
            try {
                val result = audioEngine.synthesizeSpeech(
                    baseUrlOverride = currentBaseUrlOverride(),
                    text = voice.samplePhrase,
                    voiceId = voice.id
                )
                audioEngine.playOrToggle(
                    key = key,
                    file = result.audioFile,
                    scope = viewModelScope,
                    waveformBars = result.waveformBars
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice preview failed", e)
                _statusBanner.value = e.localizedMessage ?: "Voice preview failed."
            } finally {
                _previewingVoiceId.value = null
            }
        }
    }

    fun playHeroSample() {
        val voice = _selectedVoice.value
            ?: (_voicesState.value as? UiState.Success)?.data?.firstOrNull()
        if (voice == null) {
            _statusBanner.value = "Voices are still loading from the API."
            return
        }
        val key = "hero_sample"
        if (playbackState.value.activeKey == key && playbackState.value.isPlaying) {
            audioEngine.pause()
            return
        }
        viewModelScope.launch {
            _previewingVoiceId.value = "hero"
            try {
                val result = audioEngine.synthesizeSpeech(
                    baseUrlOverride = currentBaseUrlOverride(),
                    text = "Welcome to Accent Voice Generator! Speak in any accent, anywhere.",
                    voiceId = voice.id
                )
                audioEngine.playOrToggle(
                    key = key,
                    file = result.audioFile,
                    scope = viewModelScope,
                    waveformBars = result.waveformBars
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hero sample playback failed", e)
                _statusBanner.value = e.localizedMessage ?: "Unable to play sample."
            } finally {
                _previewingVoiceId.value = null
            }
        }
    }

    fun playOrOpenGeneration(generation: VoiceGeneration, openPlayer: (() -> Unit)? = null) {
        val key = "gen_${generation.id}"
        val voices = (_voicesState.value as? UiState.Success)?.data.orEmpty()
        val matchedVoice = voices.firstOrNull { it.id == generation.voiceId } ?: VoicePersona(
            id = generation.voiceId,
            name = generation.voiceName,
            accent = generation.accentName,
            gender = "Voice",
            style = "",
            category = com.example.model.VoiceCategory.ALL,
            roleLabel = "",
            samplePhrase = generation.text,
            avatarRes = com.example.R.drawable.avatar_aisha
        )
        val matchedAccent = _accents.value.firstOrNull { it.id == generation.accentId } ?: AccentOption(
            id = generation.accentId,
            fullName = generation.accentName,
            shortName = generation.accentName,
            dropdownLabel = generation.accentName,
            flagStyle = AccentVoiceCatalog.mapAccentFlag(generation.accentName)
        )

        val existingFile = generation.audioFilePath?.let { File(it) }?.takeIf { it.exists() }
        if (existingFile != null) {
            val bars = audioEngine.extractWaveformBars(existingFile, 36)
            val session = ActiveAudioSession(
                generationId = generation.id,
                text = generation.text,
                voice = matchedVoice,
                accent = matchedAccent,
                audioFile = existingFile,
                durationSeconds = generation.durationSeconds,
                waveformBars = bars,
                favorite = generation.favorite
            )
            _activeAudio.value = session
            audioEngine.playOrToggle(key, existingFile, viewModelScope, bars)
            openPlayer?.invoke()
            return
        }

        viewModelScope.launch {
            _playingHistoryId.value = generation.id
            try {
                val result = audioEngine.synthesizeSpeech(
                    baseUrlOverride = currentBaseUrlOverride(),
                    text = generation.text,
                    voiceId = generation.voiceId
                )
                repository.updateAudioFilePath(
                    generationId = generation.id,
                    audioFilePath = result.audioFile.absolutePath
                )
                val session = ActiveAudioSession(
                    generationId = generation.id,
                    text = generation.text,
                    voice = matchedVoice,
                    accent = matchedAccent,
                    audioFile = result.audioFile,
                    durationSeconds = result.durationSeconds,
                    waveformBars = result.waveformBars,
                    favorite = generation.favorite
                )
                _activeAudio.value = session
                audioEngine.playOrToggle(key, result.audioFile, viewModelScope, result.waveformBars)
                openPlayer?.invoke()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to replay generation", e)
                _statusBanner.value = e.localizedMessage ?: "Unable to play audio."
            } finally {
                _playingHistoryId.value = null
            }
        }
    }

    fun toggleActiveAudioPlayback() {
        val session = _activeAudio.value ?: return
        val key = session.generationId?.let { "gen_$it" } ?: session.audioFile.name
        audioEngine.playOrToggle(key, session.audioFile, viewModelScope, session.waveformBars)
    }

    fun seekActiveAudio(fraction: Float) {
        audioEngine.seekToFraction(fraction)
    }

    fun toggleActiveFavorite() {
        val session = _activeAudio.value ?: return
        val nextFav = !session.favorite
        _activeAudio.value = session.copy(favorite = nextFav)
        viewModelScope.launch {
            val genId = session.generationId
            if (genId != null) {
                val res = repository.toggleFavorite(genId, nextFav)
                if (res.isSuccess) {
                    _statusBanner.value = if (nextFav) "Saved to Favorites" else "Removed from Favorites"
                } else {
                    _activeAudio.value = session.copy(favorite = !nextFav)
                    _statusBanner.value = "Failed to update favorite."
                }
            } else {
                val saveRes = repository.saveGeneration(
                    text = session.text,
                    voiceId = session.voice.id,
                    voiceName = session.voice.name,
                    accentId = session.accent.id,
                    accentName = session.accent.dropdownLabel,
                    durationSeconds = session.durationSeconds,
                    audioFilePath = session.audioFile.absolutePath,
                    favorite = true
                )
                saveRes.onSuccess { newId ->
                    _activeAudio.value = session.copy(generationId = newId, favorite = true)
                    _statusBanner.value = "Saved to Favorites"
                }.onFailure {
                    _activeAudio.value = session.copy(favorite = false)
                    _statusBanner.value = "Failed to save favorite."
                }
            }
        }
    }

    fun toggleGenerationFavorite(generation: VoiceGeneration) {
        viewModelScope.launch {
            val res = repository.toggleFavorite(
                generationId = generation.id,
                favorite = !generation.favorite
            )
            if (res.isFailure) {
                _statusBanner.value = "Failed to update favorite."
            }
        }
    }

    fun consumeDownloadNotice() {
        _downloadNotice.value = null
    }

    fun consumePendingDeviceSave() {
        _pendingDeviceSave.value = null
    }

    fun buildViewDownloadedAudioIntent(uri: Uri): Intent {
        return audioEngine.buildViewDownloadedAudioIntent(uri)
    }

    fun downloadActiveAudio() {
        val session = _activeAudio.value
        if (session == null) {
            _statusBanner.value = "Generate or select a voice clip first."
            return
        }
        val audioKey = session.generationId?.let { "gen_$it" } ?: session.audioFile.name
        val titleSlug = "${session.voice.name}_${session.accent.shortName}"

        viewModelScope.launch {
            _isDownloading.value = true
            try {
                var fileToSave = session.audioFile
                if (!fileToSave.exists() || fileToSave.length() == 0L) {
                    val res = audioEngine.synthesizeSpeech(
                        baseUrlOverride = currentBaseUrlOverride(),
                        text = session.text,
                        voiceId = session.voice.id
                    )
                    fileToSave = res.audioFile
                    _activeAudio.value = session.copy(
                        audioFile = fileToSave,
                        durationSeconds = res.durationSeconds,
                        waveformBars = res.waveformBars
                    )
                    session.generationId?.let { genId ->
                        repository.updateAudioFilePath(genId, fileToSave.absolutePath)
                    }
                }

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    _pendingDeviceSave.value = PendingDeviceSave(
                        audioFile = fileToSave,
                        suggestedFileName = audioEngine.buildDownloadFileName(titleSlug),
                        audioKey = audioKey
                    )
                    return@launch
                }

                val res = audioEngine.downloadAudioToDownloads(
                    sourceFile = fileToSave,
                    titleSlug = titleSlug
                )
                res.onSuccess { downloaded ->
                    _lastDownloadedKey.value = audioKey
                    _downloadNotice.value = DownloadNotice(
                        message = downloaded.message,
                        uri = downloaded.uri
                    )
                }.onFailure { err ->
                    _statusBanner.value = "Download failed: ${err.localizedMessage}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Download active audio failed", e)
                _statusBanner.value = "Download failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isDownloading.value = false
            }
        }
    }

    fun downloadGeneration(generation: VoiceGeneration) {
        val audioKey = "gen_${generation.id}"
        val titleSlug = "${generation.voiceName}_${generation.accentName}"
        viewModelScope.launch {
            _isDownloading.value = true
            try {
                var fileToSave = generation.audioFilePath?.let { File(it) }?.takeIf {
                    it.exists() && it.length() > 0L
                }
                if (fileToSave == null) {
                    val synth = audioEngine.synthesizeSpeech(
                        baseUrlOverride = currentBaseUrlOverride(),
                        text = generation.text,
                        voiceId = generation.voiceId
                    )
                    fileToSave = synth.audioFile
                    repository.updateAudioFilePath(generation.id, fileToSave.absolutePath)
                }

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    _pendingDeviceSave.value = PendingDeviceSave(
                        audioFile = fileToSave,
                        suggestedFileName = audioEngine.buildDownloadFileName(titleSlug),
                        audioKey = audioKey
                    )
                    return@launch
                }

                val res = audioEngine.downloadAudioToDownloads(
                    sourceFile = fileToSave,
                    titleSlug = titleSlug
                )
                res.onSuccess { downloaded ->
                    _lastDownloadedKey.value = audioKey
                    _downloadNotice.value = DownloadNotice(
                        message = downloaded.message,
                        uri = downloaded.uri
                    )
                }.onFailure { err ->
                    _statusBanner.value = "Download failed: ${err.localizedMessage}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Download generation failed", e)
                _statusBanner.value = "Download failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isDownloading.value = false
            }
        }
    }

    fun saveAudioToPickedUri(pending: PendingDeviceSave, targetUri: Uri) {
        viewModelScope.launch {
            _isDownloading.value = true
            try {
                val res = audioEngine.copyAudioToUri(
                    sourceFile = pending.audioFile,
                    targetUri = targetUri,
                    fileName = pending.suggestedFileName
                )
                res.onSuccess { downloaded ->
                    if (pending.audioKey != null) {
                        _lastDownloadedKey.value = pending.audioKey
                    }
                    _downloadNotice.value = DownloadNotice(
                        message = downloaded.message,
                        uri = downloaded.uri
                    )
                }.onFailure { err ->
                    _statusBanner.value = "Save failed: ${err.localizedMessage}"
                }
            } finally {
                _isDownloading.value = false
            }
        }
    }

    fun buildActiveShareIntent() = _activeAudio.value?.let { session ->
        audioEngine.buildShareIntent(session.audioFile, session.text)
    }

    fun deleteGeneration(generation: VoiceGeneration) {
        viewModelScope.launch {
            if (playbackState.value.activeKey == "gen_${generation.id}") {
                audioEngine.stop()
            }
            val res = repository.deleteGeneration(generation.id)
            if (res.isFailure) {
                _statusBanner.value = "Failed to delete item."
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            audioEngine.stop()
            val res = repository.clearAllGenerations()
            if (res.isSuccess) {
                _statusBanner.value = "History cleared"
            } else {
                _statusBanner.value = "Failed to clear history."
            }
        }
    }

    fun updatePreference(key: String, value: Any) {
        viewModelScope.launch {
            val res = repository.updateProfileField(key, value)
            if (res.isFailure) {
                _statusBanner.value = "Could not save setting."
            } else if (key == "apiBaseUrl") {
                refreshVoices()
            }
        }
    }

    fun updateDisplayName(newName: String) {
        val clean = newName.trim().take(80)
        if (clean.isEmpty()) return
        updatePreference("displayName", clean)
    }

    fun unlockPro() {
        viewModelScope.launch {
            val res = repository.updateProfileField("proUnlocked", true)
            if (res.isSuccess) {
                _statusBanner.value = "Pro features active!"
            }
        }
    }

    fun showMessage(message: String) {
        _statusBanner.value = message
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stop()
    }
}
