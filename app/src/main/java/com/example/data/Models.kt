package com.example.data

import androidx.annotation.StringRes
import com.example.R

object CampusFitConstants {
    const val DEFAULT_GOAL_MINUTES = 30
    const val WATER_INCREMENT_ML = 250
    const val MIN_MINUTES = 1
    const val MAX_MINUTES = 1440
    const val WEEK_DAYS = 7
}

enum class ActivityType(
    val storageKey: String,
    @StringRes val labelRes: Int,
) {
    WALKING("walking", R.string.activity_walking),
    CYCLING("cycling", R.string.activity_cycling),
    BADMINTON("badminton", R.string.activity_badminton),
    GYM("gym", R.string.activity_gym),
    OTHER("other", R.string.activity_other);

    companion object {
        fun fromStorageKey(key: String?): ActivityType {
            return entries.firstOrNull { it.storageKey == key } ?: OTHER
        }
    }
}

data class ActivityEntry(
    val id: String,
    val date: String,
    val type: ActivityType,
    val minutes: Int,
    val createdAtMillis: Long,
)

data class WaterEntry(
    val id: String,
    val date: String,
    val amountMl: Int,
    val createdAtMillis: Long,
)

data class DaySummary(
    val date: String,
    val activeMinutes: Int,
    val waterMl: Int,
    val entries: List<ActivityEntry>,
    val isToday: Boolean,
)

data class CampusFitSnapshot(
    val activities: List<ActivityEntry> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList(),
    val dailyGoalMinutes: Int = CampusFitConstants.DEFAULT_GOAL_MINUTES,
)
