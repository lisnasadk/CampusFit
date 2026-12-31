package com.example.data

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * API 24-safe local calendar date utilities backed by [Calendar] and [SimpleDateFormat].
 * Avoids java.time so the app runs cleanly on minSdk 24 without core library desugaring.
 */
object LocalDateHelper {

    private const val STORAGE_PATTERN = "yyyy-MM-dd"

    fun dateKeyFromMillis(millis: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    /**
     * Returns the last [count] local calendar date keys ending with [todayKey], ordered oldest to newest.
     */
    fun lastDays(todayKey: String, count: Int = CampusFitConstants.WEEK_DAYS): List<String> {
        val base = parseDateKeyToCalendar(todayKey)
        return (count - 1 downTo 0).map { daysAgo ->
            val cal = base.clone() as Calendar
            cal.add(Calendar.DAY_OF_MONTH, -daysAgo)
            dateKeyFromMillis(cal.timeInMillis)
        }
    }

    /**
     * Calculates milliseconds remaining until the next local midnight, plus a small buffer
     * so date refreshes land cleanly on the new day.
     */
    fun millisUntilNextMidnight(nowMillis: Long, bufferMillis: Long = 250L): Long {
        val nextMidnight = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - nowMillis).coerceAtLeast(1_000L) + bufferMillis
    }

    fun formatFullDate(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val date = parseDateKeyToCalendar(dateKey).time
        return SimpleDateFormat("EEE, d MMM", locale).format(date)
    }

    fun formatLongDate(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val date = parseDateKeyToCalendar(dateKey).time
        return SimpleDateFormat("EEEE, d MMM", locale).format(date)
    }

    fun formatShortDayOfWeek(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val date = parseDateKeyToCalendar(dateKey).time
        return SimpleDateFormat("EEE", locale).format(date)
    }

    fun formatDayOfMonth(dateKey: String): String {
        val parts = dateKey.split("-")
        return parts.getOrNull(2)?.trimStart('0')?.ifEmpty { "0" } ?: dateKey
    }

    fun formatTime(millis: Long, locale: Locale = Locale.getDefault()): String {
        return DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(Date(millis))
    }

    private fun parseDateKeyToCalendar(dateKey: String): Calendar {
        val parser = SimpleDateFormat(STORAGE_PATTERN, Locale.US).apply {
            isLenient = false
        }
        val parsed = runCatching { parser.parse(dateKey) }.getOrNull()
        return Calendar.getInstance().apply {
            if (parsed != null) {
                time = parsed
            }
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
