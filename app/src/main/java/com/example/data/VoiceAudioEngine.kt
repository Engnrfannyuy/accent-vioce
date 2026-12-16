package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlin.math.abs

private const val TAG = "VoiceAudioEngine"

data class GeneratedSpeechResult(
    val audioFile: File,
    val durationSeconds: Long,
    val waveformBars: List<Float>
)

data class DeviceDownloadResult(
    val message: String,
    val uri: Uri?,
    val fileName: String
)

data class AudioPlaybackState(
    val activeKey: String? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val waveformBars: List<Float> = DEFAULT_WAVEFORM
)

val DEFAULT_WAVEFORM: List<Float> = listOf(
    0.22f, 0.35f, 0.62f, 0.45f, 0.85f, 0.55f, 0.30f, 0.72f, 0.95f, 0.48f,
    0.65f, 0.88f, 0.42f, 0.25f, 0.76f, 0.92f, 0.58f, 0.38f, 0.68f, 0.84f,
    0.50f, 0.32f, 0.78f, 0.96f, 0.60f, 0.44f, 0.80f, 0.52f, 0.28f, 0.66f,
    0.90f, 0.54f, 0.36f, 0.70f, 0.48f, 0.24f
)

class VoiceAudioEngine(
    private val appContext: Context,
    private val apiClient: AccentVoiceApiClient
) {
    private val audioStorageDir by lazy {
        File(appContext.filesDir, "voices").apply { mkdirs() }
    }

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    suspend fun synthesizeSpeech(
        baseUrlOverride: String,
        text: String,
        voiceId: String
    ): GeneratedSpeechResult = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Please enter text to generate speech." }
        require(trimmed.length <= 2000) { "Text must be 2,000 characters or fewer." }

        val mp3Bytes = apiClient.synthesizeSpeechMp3(
            overrideUrl = baseUrlOverride,
            text = trimmed,
            voiceId = voiceId
        )

        val outFile = File(audioStorageDir, "voice_${UUID.randomUUID()}.mp3")
        outFile.writeBytes(mp3Bytes)

        val durationSeconds = readAudioDurationSeconds(outFile, mp3Bytes.size)
        val waveform = extractWaveformBars(outFile, 36)

        GeneratedSpeechResult(
            audioFile = outFile,
            durationSeconds = durationSeconds,
            waveformBars = waveform
        )
    }

    private fun readAudioDurationSeconds(file: File, byteCount: Int): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val msStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val ms = msStr?.toLongOrNull() ?: 0L
            if (ms > 0L) {
                kotlin.math.ceil(ms / 1000.0).toLong().coerceAtLeast(1L)
            } else {
                (byteCount / 6_000L).coerceAtLeast(1L)
            }
        } catch (_: Exception) {
            (byteCount / 6_000L).coerceAtLeast(1L)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun extractWaveformBars(file: File, barCount: Int = 36): List<Float> {
        val decodedPcm = decodeMp3ToPcm16(file)
        if (decodedPcm.size >= barCount * 4) {
            val sampleCount = decodedPcm.size / 2
            val buf = ByteBuffer.wrap(decodedPcm).order(ByteOrder.LITTLE_ENDIAN)
            val samplesPerBar = (sampleCount / barCount).coerceAtLeast(1)
            val rawPeaks = FloatArray(barCount)
            var maxPeak = 1f

            for (i in 0 until barCount) {
                var peak = 0
                val startIdx = i * samplesPerBar
                val endIdx = ((i + 1) * samplesPerBar).coerceAtMost(sampleCount)
                val step = ((endIdx - startIdx) / 64).coerceAtLeast(1)
                var idx = startIdx
                while (idx < endIdx) {
                    val sample = abs(buf.getShort(idx * 2).toInt())
                    if (sample > peak) peak = sample
                    idx += step
                }
                rawPeaks[i] = peak.toFloat()
                if (peak > maxPeak) maxPeak = peak.toFloat()
            }

            return rawPeaks.map { value ->
                (0.18f + 0.82f * (value / maxPeak)).coerceIn(0.18f, 1.0f)
            }
        }

        // Lightweight deterministic fallback if MediaCodec cannot decode on host/test JVM
        val bytes = try {
            if (file.exists()) file.readBytes() else ByteArray(0)
        } catch (_: Exception) {
            ByteArray(0)
        }
        if (bytes.size < barCount * 4) return DEFAULT_WAVEFORM
        val chunk = bytes.size / barCount
        val raw = FloatArray(barCount)
        var maxVal = 1f
        for (i in 0 until barCount) {
            var acc = 0f
            val start = i * chunk
            val end = ((i + 1) * chunk).coerceAtMost(bytes.size)
            val step = ((end - start) / 32).coerceAtLeast(1)
            var j = start
            var n = 0
            while (j < end) {
                acc += abs(bytes[j].toInt())
                n++
                j += step
            }
            val avg = if (n > 0) acc / n else 0f
            raw[i] = avg
            if (avg > maxVal) maxVal = avg
        }
        return raw.map { (0.22f + 0.78f * (it / maxVal)).coerceIn(0.20f, 1.0f) }
    }

    private fun decodeMp3ToPcm16(file: File): ByteArray {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            extractor.setDataSource(file.absolutePath)
            var audioTrack = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val trackFormat = extractor.getTrackFormat(i)
                val mime = trackFormat.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    format = trackFormat
                    break
                }
            }
            if (audioTrack < 0 || format == null) return ByteArray(0)
            extractor.selectTrack(audioTrack)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return ByteArray(0)
            codec = MediaCodec.createDecoderByType(mime).apply {
                configure(format, null, null, 0)
                start()
            }

            val pcmOut = ByteArrayOutputStream()
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val maxBytes = 1_500_000

            while (!outputDone && pcmOut.size() < maxBytes) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        val sampleSize = if (inBuf != null) extractor.readSampleData(inBuf, 0) else -1
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(info, 5_000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        val chunk = ByteArray(info.size)
                        outBuf.position(info.offset)
                        outBuf.get(chunk)
                        pcmOut.write(chunk)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                } else if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone) {
                    break
                }
            }
            pcmOut.toByteArray()
        } catch (_: Throwable) {
            ByteArray(0)
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Throwable) {
            }
            try {
                extractor.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun playOrToggle(
        key: String,
        file: File,
        scope: CoroutineScope,
        waveformBars: List<Float> = DEFAULT_WAVEFORM
    ) {
        val current = _playbackState.value
        if (current.activeKey == key && mediaPlayer != null) {
            if (current.isPlaying) {
                pause()
            } else {
                resume(scope)
            }
            return
        }

        stop()
        if (!file.exists()) {
            Log.w(TAG, "Audio file does not exist: ${file.absolutePath}")
            return
        }

        try {
            val bars = if (waveformBars == DEFAULT_WAVEFORM && file.length() > 64L) {
                extractWaveformBars(file, 36)
            } else {
                waveformBars
            }
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        currentPositionMs = duration
                    )
                    progressJob?.cancel()
                }
                start()
            }
            mediaPlayer = player
            _playbackState.value = AudioPlaybackState(
                activeKey = key,
                isPlaying = true,
                currentPositionMs = 0,
                durationMs = player.duration.coerceAtLeast(1000),
                waveformBars = bars
            )
            startProgressTicker(scope)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play MP3 file", e)
            stop()
        }
    }

    fun pause() {
        try {
            mediaPlayer?.takeIf { it.isPlaying }?.pause()
            progressJob?.cancel()
            _playbackState.value = _playbackState.value.copy(isPlaying = false)
        } catch (e: Exception) {
            Log.w(TAG, "Pause failed", e)
        }
    }

    fun resume(scope: CoroutineScope) {
        val player = mediaPlayer ?: return
        try {
            if (_playbackState.value.currentPositionMs >= _playbackState.value.durationMs - 100) {
                player.seekTo(0)
            }
            player.start()
            _playbackState.value = _playbackState.value.copy(isPlaying = true)
            startProgressTicker(scope)
        } catch (e: Exception) {
            Log.w(TAG, "Resume failed", e)
        }
    }

    fun seekToFraction(fraction: Float) {
        val player = mediaPlayer ?: return
        try {
            val dur = player.duration.coerceAtLeast(1)
            val target = (dur * fraction.coerceIn(0f, 1f)).toInt()
            player.seekTo(target)
            _playbackState.value = _playbackState.value.copy(currentPositionMs = target)
        } catch (e: Exception) {
            Log.w(TAG, "Seek failed", e)
        }
    }

    private fun startProgressTicker(scope: CoroutineScope) {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && player.isPlaying) {
                    _playbackState.value = _playbackState.value.copy(
                        currentPositionMs = player.currentPosition,
                        durationMs = player.duration.coerceAtLeast(1000)
                    )
                }
                delay(60L)
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _playbackState.value = AudioPlaybackState()
    }

    fun buildDownloadFileName(titleSlug: String): String {
        val cleanSlug = titleSlug
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "accent_voice" }
        val suffix = System.currentTimeMillis() % 100000
        return "AccentVoice_${cleanSlug}_$suffix.mp3"
    }

    suspend fun downloadAudioToDownloads(
        sourceFile: File,
        titleSlug: String
    ): Result<DeviceDownloadResult> = withContext(Dispatchers.IO) {
        try {
            if (!sourceFile.exists() || sourceFile.length() == 0L) {
                return@withContext Result.failure(IllegalStateException("Audio file unavailable."))
            }
            val safeName = buildDownloadFileName(titleSlug)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = appContext.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    put(MediaStore.Downloads.MIME_TYPE, "audio/mpeg")
                    put(
                        MediaStore.Downloads.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/AccentVoice"
                    )
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Could not create download entry in Downloads.")
                    )
                try {
                    val outStream = resolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Could not open Downloads output stream.")
                    outStream.use { out ->
                        sourceFile.inputStream().use { input ->
                            val copied = input.copyTo(out)
                            if (copied <= 0L) {
                                throw IllegalStateException("No audio bytes were written.")
                            }
                            out.flush()
                        }
                    }
                    val completeValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(uri, completeValues, null, null)
                    Result.success(
                        DeviceDownloadResult(
                            message = "Saved to Downloads/AccentVoice/$safeName",
                            uri = uri,
                            fileName = safeName
                        )
                    )
                } catch (writeErr: Exception) {
                    try {
                        resolver.delete(uri, null, null)
                    } catch (_: Exception) {
                    }
                    throw writeErr
                }
            } else {
                val targetDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: appContext.filesDir
                if (!targetDir.exists()) targetDir.mkdirs()
                val outFile = File(targetDir, safeName)
                sourceFile.copyTo(outFile, overwrite = true)
                val uri = FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    outFile
                )
                Result.success(
                    DeviceDownloadResult(
                        message = "Saved to ${outFile.name}",
                        uri = uri,
                        fileName = safeName
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download audio", e)
            Result.failure(e)
        }
    }

    suspend fun copyAudioToUri(
        sourceFile: File,
        targetUri: Uri,
        fileName: String
    ): Result<DeviceDownloadResult> = withContext(Dispatchers.IO) {
        try {
            if (!sourceFile.exists() || sourceFile.length() == 0L) {
                return@withContext Result.failure(IllegalStateException("Audio file unavailable."))
            }
            val outStream = appContext.contentResolver.openOutputStream(targetUri)
                ?: return@withContext Result.failure(IllegalStateException("Could not open selected file location."))
            outStream.use { out ->
                sourceFile.inputStream().use { input ->
                    val copied = input.copyTo(out)
                    if (copied <= 0L) {
                        throw IllegalStateException("No audio bytes were written.")
                    }
                    out.flush()
                }
            }
            Result.success(
                DeviceDownloadResult(
                    message = "Saved $fileName to device",
                    uri = targetUri,
                    fileName = fileName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save audio to chosen location", e)
            Result.failure(e)
        }
    }

    fun buildViewDownloadedAudioIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "audio/mpeg")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildShareIntent(sourceFile: File, textPreview: String): Intent? {
        if (!sourceFile.exists()) return null
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            sourceFile
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/mpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Accent Voice Audio")
            putExtra(Intent.EXTRA_TEXT, "\"$textPreview\" — Generated with Accent Voice")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
