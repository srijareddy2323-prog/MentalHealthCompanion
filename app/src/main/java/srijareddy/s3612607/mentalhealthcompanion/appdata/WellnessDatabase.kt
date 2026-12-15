package srijareddy.s3612607.mentalhealthcompanion.appdata

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "mood_check_ins")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mood: String,
    val emoji: String,
    val note: String,
    val timestampMillis: Long
)

@Entity(tableName = "journal_entries")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val timestampMillis: Long
)

@Entity(tableName = "wellness_sessions")
data class WellnessSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "Meditation" or "Breathing"
    val title: String,
    val durationSeconds: Int,
    val completedAtMillis: Long
)

@Dao
interface MoodDao {
    @Insert
    suspend fun insert(mood: MoodEntity)

    @Update
    suspend fun update(mood: MoodEntity)

    @Delete
    suspend fun delete(mood: MoodEntity)

    @Query("SELECT * FROM mood_check_ins ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<MoodEntity>>

    @Query("SELECT * FROM mood_check_ins WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MoodEntity?

    @Query("SELECT * FROM mood_check_ins WHERE timestampMillis >= :fromMillis ORDER BY timestampMillis ASC")
    fun observeSince(fromMillis: Long): Flow<List<MoodEntity>>
}

@Dao
interface JournalDao {
    @Insert
    suspend fun insert(entry: JournalEntity)

    @Update
    suspend fun update(entry: JournalEntity)

    @Delete
    suspend fun delete(entry: JournalEntity)

    @Query("SELECT * FROM journal_entries ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<JournalEntity>>
}

@Dao
interface WellnessSessionDao {
    @Insert
    suspend fun insert(session: WellnessSessionEntity)

    @Query("SELECT * FROM wellness_sessions ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<WellnessSessionEntity>>

    @Query("SELECT * FROM wellness_sessions WHERE type = :type ORDER BY completedAtMillis DESC")
    fun observeByType(type: String): Flow<List<WellnessSessionEntity>>
}

@Database(
    entities = [
        MoodEntity::class,
        JournalEntity::class,
        WellnessSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WellnessDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    abstract fun journalDao(): JournalDao
    abstract fun wellnessSessionDao(): WellnessSessionDao

    companion object {
        @Volatile
        private var INSTANCE: WellnessDatabase? = null

        fun getInstance(context: Context): WellnessDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WellnessDatabase::class.java,
                    "mental_wellness.db"
                ).build().also { INSTANCE = it }
            }
    }
}