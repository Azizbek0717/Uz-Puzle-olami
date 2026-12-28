package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val isCompleted: Boolean = false,
    val stars: Int = 0,
    val bestTimeSeconds: Int? = null,
    val bestMoves: Int? = null,
    val completedAtMillis: Long = 0L,
    val hasActiveSave: Boolean = false,
    val savedElapsedSeconds: Int = 0,
    val savedMoves: Int = 0,
    val savedPlacedCount: Int = 0,
    val savedPieceCount: Int = 0,
    val savedStateJson: String = "",
)

@Dao
interface PuzzleDao {
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun observeAllProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId LIMIT 1")
    suspend fun getProgress(levelId: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllProgress()
}

@Database(entities = [LevelProgressEntity::class], version = 1, exportSchema = false)
abstract class PuzzleDatabase : RoomDatabase() {
    abstract fun puzzleDao(): PuzzleDao

    companion object {
        @Volatile
        private var INSTANCE: PuzzleDatabase? = null

        fun getInstance(context: Context): PuzzleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PuzzleDatabase::class.java,
                    "pazl_olami.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
