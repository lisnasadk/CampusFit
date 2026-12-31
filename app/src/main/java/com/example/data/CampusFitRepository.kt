package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

interface CampusFitRepository {
    fun loadSnapshot(): CampusFitSnapshot
    fun saveActivities(entries: List<ActivityEntry>)
    fun saveWaterEntries(entries: List<WaterEntry>)
    fun saveDailyGoalMinutes(goalMinutes: Int)
    fun clearAllEntries()
}

class SharedPreferencesCampusFitRepository(
    private val prefs: SharedPreferences,
) : CampusFitRepository {

    override fun loadSnapshot(): CampusFitSnapshot {
        val activities = decodeActivities(prefs.getString(KEY_ACTIVITIES, null))
        val water = decodeWaterEntries(prefs.getString(KEY_WATER, null))
        val storedGoal = prefs.getInt(KEY_GOAL_MINUTES, CampusFitConstants.DEFAULT_GOAL_MINUTES)
        val safeGoal = if (storedGoal in CampusFitConstants.MIN_MINUTES..CampusFitConstants.MAX_MINUTES) {
            storedGoal
        } else {
            CampusFitConstants.DEFAULT_GOAL_MINUTES
        }
        return CampusFitSnapshot(
            activities = activities,
            waterEntries = water,
            dailyGoalMinutes = safeGoal,
        )
    }

    override fun saveActivities(entries: List<ActivityEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject().apply {
                put(FIELD_ID, entry.id)
                put(FIELD_DATE, entry.date)
                put(FIELD_TYPE, entry.type.storageKey)
                put(FIELD_MINUTES, entry.minutes)
                put(FIELD_CREATED_AT, entry.createdAtMillis)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_ACTIVITIES, array.toString()).apply()
    }

    override fun saveWaterEntries(entries: List<WaterEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject().apply {
                put(FIELD_ID, entry.id)
                put(FIELD_DATE, entry.date)
                put(FIELD_AMOUNT_ML, entry.amountMl)
                put(FIELD_CREATED_AT, entry.createdAtMillis)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_WATER, array.toString()).apply()
    }

    override fun saveDailyGoalMinutes(goalMinutes: Int) {
        val safeGoal = goalMinutes.coerceIn(
            CampusFitConstants.MIN_MINUTES,
            CampusFitConstants.MAX_MINUTES,
        )
        prefs.edit().putInt(KEY_GOAL_MINUTES, safeGoal).apply()
    }

    override fun clearAllEntries() {
        prefs.edit()
            .remove(KEY_ACTIVITIES)
            .remove(KEY_WATER)
            .apply()
    }

    private fun decodeActivities(json: String?): List<ActivityEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString(FIELD_ID)
                    val date = obj.optString(FIELD_DATE)
                    val minutes = obj.optInt(FIELD_MINUTES, -1)
                    if (id.isBlank() || date.isBlank() || minutes !in CampusFitConstants.MIN_MINUTES..CampusFitConstants.MAX_MINUTES) {
                        continue
                    }
                    add(
                        ActivityEntry(
                            id = id,
                            date = date,
                            type = ActivityType.fromStorageKey(obj.optString(FIELD_TYPE)),
                            minutes = minutes,
                            createdAtMillis = obj.optLong(FIELD_CREATED_AT, 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeWaterEntries(json: String?): List<WaterEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString(FIELD_ID)
                    val date = obj.optString(FIELD_DATE)
                    val amountMl = obj.optInt(FIELD_AMOUNT_ML, -1)
                    if (id.isBlank() || date.isBlank() || amountMl <= 0) {
                        continue
                    }
                    add(
                        WaterEntry(
                            id = id,
                            date = date,
                            amountMl = amountMl,
                            createdAtMillis = obj.optLong(FIELD_CREATED_AT, 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val PREFS_NAME = "campusfit_prefs"
        private const val KEY_ACTIVITIES = "activity_entries_json"
        private const val KEY_WATER = "water_entries_json"
        private const val KEY_GOAL_MINUTES = "daily_goal_minutes"

        private const val FIELD_ID = "id"
        private const val FIELD_DATE = "date"
        private const val FIELD_TYPE = "type"
        private const val FIELD_MINUTES = "minutes"
        private const val FIELD_AMOUNT_ML = "amountMl"
        private const val FIELD_CREATED_AT = "createdAtMillis"

        fun create(context: Context): SharedPreferencesCampusFitRepository {
            val prefs = context.applicationContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE,
            )
            return SharedPreferencesCampusFitRepository(prefs)
        }
    }
}
