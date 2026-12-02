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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "certified_positions")
data class CertifiedPositionEntity(
    @PrimaryKey val id: String,
    val trialType: Int,
    val passed: Boolean,
    val evalCpWhite: Int,
    val bestMoveUci: String,
    val certifiedAtEpochMs: Long
)

@Entity(tableName = "local_saved_games")
data class LocalSavedGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val whiteName: String,
    val blackName: String,
    val result: String,
    val reason: String,
    val initialFen: String,
    val pgn: String,
    val source: String,
    val chess960: Boolean,
    val accuracyWhite: Double,
    val accuracyBlack: Double,
    val createdAtEpochMs: Long
)

@Entity(tableName = "local_trial_attempts")
data class LocalTrialAttemptEntity(
    @PrimaryKey val id: String,
    val trialNumber: Int,
    val trialTitle: String,
    val positionId: String,
    val passed: Boolean,
    val distinction: Boolean,
    val accuracy: Double,
    val blunders: Int,
    val mistakes: Int,
    val movesCount: Int,
    val peeked: Boolean,
    val tabLeft: Boolean,
    val practiceMode: Boolean,
    val pgn: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "local_daily_results")
data class LocalDailyResultEntity(
    @PrimaryKey val dateKey: String,
    val puzzleId: String,
    val passed: Boolean,
    val tabLeft: Boolean,
    val movesPlayed: Int,
    val createdAtEpochMs: Long
)

@Dao
interface CertifiedPositionDao {
    @Query("SELECT * FROM certified_positions")
    fun observeAll(): Flow<List<CertifiedPositionEntity>>

    @Query("SELECT * FROM certified_positions WHERE id = :id")
    suspend fun getById(id: String): CertifiedPositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CertifiedPositionEntity>)
}

@Dao
interface SavedGameDao {
    @Query("SELECT * FROM local_saved_games ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<LocalSavedGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(game: LocalSavedGameEntity)

    @Query("UPDATE local_saved_games SET title = :title WHERE id = :id")
    suspend fun rename(id: String, title: String)

    @Query("DELETE FROM local_saved_games WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TrialAttemptDao {
    @Query("SELECT * FROM local_trial_attempts ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<LocalTrialAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: LocalTrialAttemptEntity)
}

@Dao
interface DailyResultDao {
    @Query("SELECT * FROM local_daily_results ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<LocalDailyResultEntity>>

    @Query("SELECT * FROM local_daily_results WHERE dateKey = :dateKey")
    suspend fun getByDate(dateKey: String): LocalDailyResultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(result: LocalDailyResultEntity)
}

@Database(
    entities = [
        CertifiedPositionEntity::class,
        LocalSavedGameEntity::class,
        LocalTrialAttemptEntity::class,
        LocalDailyResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZugzwangDatabase : RoomDatabase() {
    abstract fun certifiedPositionDao(): CertifiedPositionDao
    abstract fun savedGameDao(): SavedGameDao
    abstract fun trialAttemptDao(): TrialAttemptDao
    abstract fun dailyResultDao(): DailyResultDao

    companion object {
        @Volatile
        private var INSTANCE: ZugzwangDatabase? = null

        fun getInstance(context: Context): ZugzwangDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZugzwangDatabase::class.java,
                    "zugzwang_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
