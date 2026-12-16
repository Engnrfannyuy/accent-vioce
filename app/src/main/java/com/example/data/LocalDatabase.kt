package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.VoiceGeneration
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "voice_generations")
data class VoiceGenerationEntity(
    @PrimaryKey val id: String,
    val text: String,
    val voiceId: String,
    val voiceName: String,
    val accentId: String,
    val accentName: String,
    val durationSeconds: Long,
    val favorite: Boolean,
    val audioFilePath: String?,
    val createdAtMillis: Long
) {
    fun toDomain(): VoiceGeneration = VoiceGeneration(
        id = id,
        text = text,
        voiceId = voiceId,
        voiceName = voiceName,
        accentId = accentId,
        accentName = accentName,
        durationSeconds = durationSeconds,
        favorite = favorite,
        audioFilePath = audioFilePath,
        createdAtMillis = createdAtMillis
    )
}

@Dao
interface VoiceGenerationDao {
    @Query("SELECT * FROM voice_generations ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<VoiceGenerationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VoiceGenerationEntity)

    @Query("UPDATE voice_generations SET favorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: String, favorite: Boolean)

    @Query("UPDATE voice_generations SET audioFilePath = :path WHERE id = :id")
    suspend fun updateAudioFilePath(id: String, path: String)

    @Query("DELETE FROM voice_generations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM voice_generations")
    suspend fun deleteAll()
}

@Database(entities = [VoiceGenerationEntity::class], version = 1, exportSchema = false)
abstract class AccentVoiceDatabase : RoomDatabase() {
    abstract fun voiceGenerationDao(): VoiceGenerationDao

    companion object {
        @Volatile
        private var INSTANCE: AccentVoiceDatabase? = null

        fun getInstance(context: Context): AccentVoiceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AccentVoiceDatabase::class.java,
                    "accent_voice_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
