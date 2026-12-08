package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM game_history ORDER BY timestampMillis DESC")
    fun observeHistory(): Flow<List<GameHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: GameHistoryEntity)

    @Query("DELETE FROM game_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM daily_completions ORDER BY dateKey DESC")
    fun observeDailyCompletions(): Flow<List<DailyCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCompletion(entry: DailyCompletionEntity)

    @Query("DELETE FROM daily_completions")
    suspend fun clearDailyCompletions()
}
