package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val keyFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val fullDateFormatter = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
    private val shortDateFormatter = SimpleDateFormat("d MMM", Locale.getDefault())
    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String =
        synchronized(keyFormatter) { keyFormatter.format(Date(nowMillis)) }

    fun formattedTodayHeader(nowMillis: Long = System.currentTimeMillis()): String =
        synchronized(fullDateFormatter) { fullDateFormatter.format(Date(nowMillis)) }

    fun formatHistoryTimestamp(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val today = todayKey(nowMillis)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterday = todayKey(cal.timeInMillis)
        val itemDay = todayKey(timestampMillis)
        return when (itemDay) {
            today -> synchronized(timeFormatter) { "Today, ${timeFormatter.format(Date(timestampMillis))}" }
            yesterday -> "Yesterday"
            else -> synchronized(shortDateFormatter) { shortDateFormatter.format(Date(timestampMillis)) }
        }
    }

    fun recentSevenDays(nowMillis: Long = System.currentTimeMillis()): List<Triple<String, String, String>> {
        val result = mutableListOf<Triple<String, String, String>>()
        val dayLetters = arrayOf("S", "M", "T", "W", "T", "F", "S")
        for (offset in -6..0) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val key = todayKey(cal.timeInMillis)
            val letter = dayLetters[cal.get(Calendar.DAY_OF_WEEK) - 1]
            val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()
            result.add(Triple(key, letter, dayNum))
        }
        return result
    }

    fun timeUntilMidnight(nowMillis: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val midnight = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMinutes = ((midnight.timeInMillis - nowMillis) / 60_000L).coerceAtLeast(0L)
        val hours = (diffMinutes / 60L).toInt()
        val minutes = (diffMinutes % 60L).toInt()
        return hours to minutes
    }

    fun previousDayKey(dateKey: String): String {
        val parsed = synchronized(keyFormatter) { keyFormatter.parse(dateKey) } ?: return ""
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return todayKey(cal.timeInMillis)
    }
}
