package com.example.data

enum class BoardTheme(val displayName: String) {
    AURORA("Aurora"),
    GLASSY("Glassy"),
    CREAM("Cream"),
    BLUSH("Blush"),
    MINT("Mint"),
    NIGHT("Night"),
}

data class UserSettings(
    val boardTheme: BoardTheme = BoardTheme.CREAM,
    val masterSoundEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val hapticsEnabled: Boolean = true,
) {
    val effectiveSfxVolume: Float
        get() = if (masterSoundEnabled && soundEnabled) sfxVolume.coerceIn(0f, 1f) else 0f

    val effectiveMusicVolume: Float
        get() = if (masterSoundEnabled && musicEnabled) musicVolume.coerceIn(0f, 1f) else 0f
}

data class GameStatistics(
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val winRatePercent: Int = 0,
    val bestScore: Int = 0,
    val highestTile: Int = 0,
    val averageScore: Int = 0,
    val totalMoves: Int = 0,
    val tileReachCounts: Map<Int, Int> = emptyMap(),
)

data class DailyDayStatus(
    val dateKey: String,
    val dayLetter: String,
    val dayOfMonth: String,
    val isToday: Boolean,
    val isCompleted: Boolean,
)

data class DailySummary(
    val todayDateKey: String,
    val formattedDate: String,
    val currentStreak: Int,
    val bestStreak: Int,
    val weekDays: List<DailyDayStatus>,
    val previewBoard: List<Int>,
    val isTodayCompleted: Boolean,
    val hasInProgressToday: Boolean,
    val hoursUntilNext: Int,
    val minutesUntilNext: Int,
)
