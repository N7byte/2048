package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val highestTile: Int,
    val moves: Int,
    val isWin: Boolean,
    val isDaily: Boolean,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_completions")
data class DailyCompletionEntity(
    @PrimaryKey val dateKey: String,
    val bestScore: Int,
    val movesUsed: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
)
