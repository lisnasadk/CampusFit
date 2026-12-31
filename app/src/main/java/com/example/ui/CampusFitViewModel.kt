package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitConstants
import com.example.data.CampusFitRepository
import com.example.data.DaySummary
import com.example.data.LocalDateHelper
import com.example.data.MinutesError
import com.example.data.MinutesValidationResult
import com.example.data.WaterEntry
import com.example.data.validateWholeMinutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class CampusFitTab {
    TODAY,
    WEEK,
}

data class CampusFitUiState(
    val currentDateKey: String,
    val selectedTab: CampusFitTab = CampusFitTab.TODAY,
    val selectedWeekDateKey: String,
    val dailyGoalMinutes: Int = CampusFitConstants.DEFAULT_GOAL_MINUTES,
    val todayActiveMinutes: Int = 0,
    val todayWaterMl: Int = 0,
    val todayWaterCount: Int = 0,
    val todayEntries: List<ActivityEntry> = emptyList(),
    val weekDays: List<DaySummary> = emptyList(),
    val weeklyActiveMinutes: Int = 0,
    val weeklyWaterMl: Int = 0,
    val daysGoalMet: Int = 0,
    val selectedDaySummary: DaySummary? = null,
    val isLogSheetOpen: Boolean = false,
    val isEditGoalOpen: Boolean = false,
    val isClearAllDialogOpen: Boolean = false,
    val lastDeletedActivity: ActivityEntry? = null,
)

class CampusFitViewModel(
    private val repository: CampusFitRepository,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private val initialSnapshot = repository.loadSnapshot()
    private val initialDate = LocalDateHelper.dateKeyFromMillis(clockMillis())

    private var allActivities: List<ActivityEntry> = initialSnapshot.activities
    private var allWaterEntries: List<WaterEntry> = initialSnapshot.waterEntries
    private var goalMinutes: Int = initialSnapshot.dailyGoalMinutes
    private var currentDateKey: String = initialDate
    private var selectedTab: CampusFitTab = CampusFitTab.TODAY
    private var selectedWeekDateKey: String = initialDate
    private var isLogSheetOpen: Boolean = false
    private var isEditGoalOpen: Boolean = false
    private var isClearAllDialogOpen: Boolean = false
    private var lastDeletedActivity: ActivityEntry? = null

    private var isSavingActivity: Boolean = false

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CampusFitTab) {
        if (selectedTab == tab) return
        selectedTab = tab
        if (tab == CampusFitTab.WEEK) {
            val weekKeys = LocalDateHelper.lastDays(currentDateKey)
            if (selectedWeekDateKey !in weekKeys) {
                selectedWeekDateKey = currentDateKey
            }
        }
        publishState()
    }

    fun selectWeekDay(dateKey: String) {
        selectedWeekDateKey = dateKey
        publishState()
    }

    fun refreshCurrentDate() {
        val freshDate = LocalDateHelper.dateKeyFromMillis(clockMillis())
        if (freshDate == currentDateKey) return
        val previousToday = currentDateKey
        currentDateKey = freshDate
        val newWeekKeys = LocalDateHelper.lastDays(currentDateKey)
        if (selectedWeekDateKey == previousToday || selectedWeekDateKey !in newWeekKeys) {
            selectedWeekDateKey = currentDateKey
        }
        publishState()
    }

    fun millisUntilNextMidnight(): Long {
        return LocalDateHelper.millisUntilNextMidnight(clockMillis())
    }

    fun openLogSheet() {
        isSavingActivity = false
        isLogSheetOpen = true
        publishState()
    }

    fun closeLogSheet() {
        isLogSheetOpen = false
        isSavingActivity = false
        publishState()
    }

    fun openEditGoalDialog() {
        isEditGoalOpen = true
        publishState()
    }

    fun closeEditGoalDialog() {
        isEditGoalOpen = false
        publishState()
    }

    fun openClearAllDialog() {
        isClearAllDialogOpen = true
        publishState()
    }

    fun closeClearAllDialog() {
        isClearAllDialogOpen = false
        publishState()
    }

    /**
     * Validates and logs a single activity entry for today.
     * Guards against double taps while closing the sheet immediately on valid save.
     */
    fun logActivity(type: ActivityType, minutesInput: String): MinutesError? {
        if (isSavingActivity) return null
        val validation = validateWholeMinutes(minutesInput)
        if (validation is MinutesValidationResult.Invalid) {
            return validation.error
        }
        val validMinutes = (validation as MinutesValidationResult.Valid).minutes
        isSavingActivity = true
        val now = clockMillis()
        val entryDate = LocalDateHelper.dateKeyFromMillis(now)
        currentDateKey = entryDate

        val entry = ActivityEntry(
            id = UUID.randomUUID().toString(),
            date = entryDate,
            type = type,
            minutes = validMinutes,
            createdAtMillis = now,
        )
        allActivities = allActivities + entry
        repository.saveActivities(allActivities)
        isLogSheetOpen = false
        isSavingActivity = false
        publishState()
        return null
    }

    fun deleteActivity(entry: ActivityEntry) {
        if (allActivities.none { it.id == entry.id }) return
        allActivities = allActivities.filterNot { it.id == entry.id }
        lastDeletedActivity = entry
        repository.saveActivities(allActivities)
        publishState()
    }

    fun undoDeleteActivity(): Boolean {
        val entry = lastDeletedActivity ?: return false
        if (allActivities.none { it.id == entry.id }) {
            allActivities = allActivities + entry
            repository.saveActivities(allActivities)
        }
        lastDeletedActivity = null
        publishState()
        return true
    }

    fun addWater() {
        val now = clockMillis()
        val entryDate = LocalDateHelper.dateKeyFromMillis(now)
        currentDateKey = entryDate
        val entry = WaterEntry(
            id = UUID.randomUUID().toString(),
            date = entryDate,
            amountMl = CampusFitConstants.WATER_INCREMENT_ML,
            createdAtMillis = now,
        )
        allWaterEntries = allWaterEntries + entry
        repository.saveWaterEntries(allWaterEntries)
        publishState()
    }

    fun undoLastWaterToday(): Boolean {
        val nowDate = LocalDateHelper.dateKeyFromMillis(clockMillis())
        currentDateKey = nowDate
        val indexToRemove = allWaterEntries.indexOfLast { it.date == currentDateKey }
        if (indexToRemove == -1) return false
        allWaterEntries = allWaterEntries.toMutableList().apply { removeAt(indexToRemove) }
        repository.saveWaterEntries(allWaterEntries)
        publishState()
        return true
    }

    fun saveDailyGoal(goalInput: String): MinutesError? {
        val validation = validateWholeMinutes(goalInput)
        if (validation is MinutesValidationResult.Invalid) {
            return validation.error
        }
        val validGoal = (validation as MinutesValidationResult.Valid).minutes
        goalMinutes = validGoal
        repository.saveDailyGoalMinutes(goalMinutes)
        isEditGoalOpen = false
        publishState()
        return null
    }

    fun clearAllEntries() {
        allActivities = emptyList()
        allWaterEntries = emptyList()
        lastDeletedActivity = null
        isClearAllDialogOpen = false
        repository.clearAllEntries()
        publishState()
    }

    private fun publishState() {
        _uiState.update { buildUiState() }
    }

    private fun buildUiState(): CampusFitUiState {
        val activitiesByDate = allActivities.groupBy { it.date }
        val waterByDate = allWaterEntries.groupBy { it.date }

        val todayActivities = (activitiesByDate[currentDateKey] ?: emptyList())
            .asReversed()
            .sortedByDescending { it.createdAtMillis }
        val todayWaterEntries = waterByDate[currentDateKey] ?: emptyList()

        val weekDateKeys = LocalDateHelper.lastDays(currentDateKey, CampusFitConstants.WEEK_DAYS)
        val weekSummaries = weekDateKeys.map { dateKey ->
            val entriesForDay = (activitiesByDate[dateKey] ?: emptyList())
                .asReversed()
                .sortedByDescending { it.createdAtMillis }
            val waterForDay = (waterByDate[dateKey] ?: emptyList()).sumOf { it.amountMl }
            DaySummary(
                date = dateKey,
                activeMinutes = entriesForDay.sumOf { it.minutes },
                waterMl = waterForDay,
                entries = entriesForDay,
                isToday = dateKey == currentDateKey,
            )
        }

        val selectedSummary = weekSummaries.firstOrNull { it.date == selectedWeekDateKey }
            ?: weekSummaries.lastOrNull()

        return CampusFitUiState(
            currentDateKey = currentDateKey,
            selectedTab = selectedTab,
            selectedWeekDateKey = selectedSummary?.date ?: currentDateKey,
            dailyGoalMinutes = goalMinutes,
            todayActiveMinutes = todayActivities.sumOf { it.minutes },
            todayWaterMl = todayWaterEntries.sumOf { it.amountMl },
            todayWaterCount = todayWaterEntries.size,
            todayEntries = todayActivities,
            weekDays = weekSummaries,
            weeklyActiveMinutes = weekSummaries.sumOf { it.activeMinutes },
            weeklyWaterMl = weekSummaries.sumOf { it.waterMl },
            daysGoalMet = weekSummaries.count { it.activeMinutes >= goalMinutes },
            selectedDaySummary = selectedSummary,
            isLogSheetOpen = isLogSheetOpen,
            isEditGoalOpen = isEditGoalOpen,
            isClearAllDialogOpen = isClearAllDialogOpen,
            lastDeletedActivity = lastDeletedActivity,
        )
    }

    class Factory(
        private val repository: CampusFitRepository,
        private val clockMillis: () -> Long = { System.currentTimeMillis() },
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CampusFitViewModel(repository, clockMillis) as T
        }
    }
}
