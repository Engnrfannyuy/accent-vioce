package com.example.data

import com.example.model.AccentVoiceCatalog
import com.example.model.UserProfile
import com.example.model.VoiceGeneration
import com.example.model.VoicePersona
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class AccentVoiceRepository(
    private val dao: VoiceGenerationDao,
    private val preferencesStore: UserPreferencesStore,
    private val apiClient: AccentVoiceApiClient
) {
    fun observeProfile(): Flow<UserProfile> = preferencesStore.profileFlow

    fun observeGenerations(): Flow<List<VoiceGeneration>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun fetchVoices(baseUrlOverride: String): Result<List<VoicePersona>> {
        return try {
            val dtos = apiClient.fetchVoices(baseUrlOverride)
            val voices = AccentVoiceCatalog.fromApiVoices(dtos)
            if (voices.isEmpty()) {
                Result.failure(IllegalStateException("No voices were returned by the API."))
            } else {
                Result.success(voices)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfileField(key: String, value: Any): Result<Unit> {
        return try {
            preferencesStore.updateField(key, value)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveGeneration(
        text: String,
        voiceId: String,
        voiceName: String,
        accentId: String,
        accentName: String,
        durationSeconds: Long,
        audioFilePath: String?,
        favorite: Boolean = false
    ): Result<String> {
        return try {
            val id = UUID.randomUUID().toString()
            dao.insert(
                VoiceGenerationEntity(
                    id = id,
                    text = text,
                    voiceId = voiceId,
                    voiceName = voiceName,
                    accentId = accentId,
                    accentName = accentName,
                    durationSeconds = durationSeconds,
                    favorite = favorite,
                    audioFilePath = audioFilePath,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(generationId: String, favorite: Boolean): Result<Unit> {
        return try {
            dao.updateFavorite(generationId, favorite)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAudioFilePath(generationId: String, audioFilePath: String) {
        try {
            dao.updateAudioFilePath(generationId, audioFilePath)
        } catch (_: Exception) {
        }
    }

    suspend fun deleteGeneration(generationId: String): Result<Unit> {
        return try {
            dao.deleteById(generationId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllGenerations(): Result<Unit> {
        return try {
            dao.deleteAll()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
