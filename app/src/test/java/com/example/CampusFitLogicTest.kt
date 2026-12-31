package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.LocalDateHelper
import com.example.data.MinutesError
import com.example.data.MinutesValidationResult
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.data.validateWholeMinutes
import com.example.ui.CampusFitTab
import com.example.ui.CampusFitViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitLogicTest {

    private lateinit var context: Context
    private var fakeNowMillis: Long = 0L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SharedPreferencesCampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        fakeNowMillis = makeMillis(2026, 12, 31, 10, 30)
    }

    private fun makeMillis(year: Int, month1Based: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun newViewModel(): CampusFitViewModel {
        val repo = SharedPreferencesCampusFitRepository.create(context)
        return CampusFitViewModel(repo, clockMillis = { fakeNowMillis })
    }

    @Test
    fun `initial state starts empty with 30 min default goal`() {
        val vm = newViewModel()
        val state = vm.uiState.value
        assertEquals(30, state.dailyGoalMinutes)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertEquals(0, state.todayWaterCount)
        assertTrue(state.todayEntries.isEmpty())
        assertEquals(7, state.weekDays.size)
        assertEquals(0, state.weeklyActiveMinutes)
        assertTrue(state.weekDays.all { it.activeMinutes == 0 && it.waterMl == 0 })
    }

    @Test
    fun `12 min walking plus 18 min badminton reaches 30, deleting walk leaves 18, undo restores 30`() {
        val vm = newViewModel()

        assertNull(vm.logActivity(ActivityType.WALKING, "12"))
        assertEquals(12, vm.uiState.value.todayActiveMinutes)

        fakeNowMillis += 60_000L
        assertNull(vm.logActivity(ActivityType.BADMINTON, "18"))
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertEquals(30, vm.uiState.value.weeklyActiveMinutes)
        assertEquals(1, vm.uiState.value.daysGoalMet)

        val walkEntry = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }
        vm.deleteActivity(walkEntry)
        assertEquals(18, vm.uiState.value.todayActiveMinutes)
        assertEquals(18, vm.uiState.value.weeklyActiveMinutes)
        assertEquals(0, vm.uiState.value.daysGoalMet)

        assertTrue(vm.undoDeleteActivity())
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertEquals(2, vm.uiState.value.todayEntries.size)
    }

    @Test
    fun `two water taps plus undo leaves 250 mL and third undo returns false`() {
        val vm = newViewModel()

        vm.addWater()
        vm.addWater()
        assertEquals(500, vm.uiState.value.todayWaterMl)
        assertEquals(2, vm.uiState.value.todayWaterCount)

        assertTrue(vm.undoLastWaterToday())
        assertEquals(250, vm.uiState.value.todayWaterMl)
        assertEquals(1, vm.uiState.value.todayWaterCount)

        assertTrue(vm.undoLastWaterToday())
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertFalse(vm.undoLastWaterToday())
    }

    @Test
    fun `totals exceed goal without clamping actual value`() {
        val vm = newViewModel()
        assertNull(vm.logActivity(ActivityType.GYM, "45"))
        assertEquals(45, vm.uiState.value.todayActiveMinutes)
        assertEquals(30, vm.uiState.value.dailyGoalMinutes)
        assertEquals(1, vm.uiState.value.daysGoalMet)
    }

    @Test
    fun `invalid minute inputs are rejected inline and do not save`() {
        assertEquals(MinutesValidationResult.Invalid(MinutesError.BLANK), validateWholeMinutes(""))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.BLANK), validateWholeMinutes("   "))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.NOT_WHOLE_NUMBER), validateWholeMinutes("12.5"))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.NOT_WHOLE_NUMBER), validateWholeMinutes("abc"))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE), validateWholeMinutes("0"))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE), validateWholeMinutes("-5"))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE), validateWholeMinutes("1441"))
        assertEquals(MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE), validateWholeMinutes("999999999999"))
        assertEquals(MinutesValidationResult.Valid(1), validateWholeMinutes("1"))
        assertEquals(MinutesValidationResult.Valid(1440), validateWholeMinutes("1440"))

        val vm = newViewModel()
        assertNotNull(vm.logActivity(ActivityType.CYCLING, "0"))
        assertNotNull(vm.logActivity(ActivityType.CYCLING, "15.5"))
        assertNotNull(vm.logActivity(ActivityType.CYCLING, "1441"))
        assertEquals(0, vm.uiState.value.todayActiveMinutes)
        assertTrue(vm.uiState.value.todayEntries.isEmpty())
    }

    @Test
    fun `data and custom goal persist across relaunch using SharedPreferences JSON`() {
        val firstVm = newViewModel()
        assertNull(firstVm.saveDailyGoal("45"))
        assertNull(firstVm.logActivity(ActivityType.WALKING, "12"))
        assertNull(firstVm.logActivity(ActivityType.BADMINTON, "18"))
        firstVm.addWater()

        // Simulate app relaunch with a fresh ViewModel + Repository instance
        val relaunchedVm = newViewModel()
        val state = relaunchedVm.uiState.value
        assertEquals(45, state.dailyGoalMinutes)
        assertEquals(30, state.todayActiveMinutes)
        assertEquals(250, state.todayWaterMl)
        assertEquals(2, state.todayEntries.size)
    }

    @Test
    fun `midnight rollover refreshes today while keeping yesterday in week summary`() {
        val vm = newViewModel()
        val dec31Key = LocalDateHelper.dateKeyFromMillis(fakeNowMillis)
        assertNull(vm.logActivity(ActivityType.WALKING, "20"))
        vm.addWater()

        // Advance clock past midnight to Jan 1, 2027
        fakeNowMillis = makeMillis(2027, 1, 1, 0, 5)
        vm.refreshCurrentDate()
        vm.selectTab(CampusFitTab.WEEK)

        val state = vm.uiState.value
        assertEquals("2027-01-01", state.currentDateKey)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertEquals(20, state.weeklyActiveMinutes)
        assertEquals(250, state.weeklyWaterMl)

        val dec31Summary = state.weekDays.first { it.date == dec31Key }
        assertEquals(20, dec31Summary.activeMinutes)
        assertEquals(250, dec31Summary.waterMl)
    }

    @Test
    fun `clear all removes entries but preserves custom daily goal`() {
        val vm = newViewModel()
        assertNull(vm.saveDailyGoal("40"))
        assertNull(vm.logActivity(ActivityType.OTHER, "15"))
        vm.addWater()

        vm.clearAllEntries()
        val state = vm.uiState.value
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertEquals(0, state.weeklyActiveMinutes)
        assertTrue(state.todayEntries.isEmpty())
        assertEquals(40, state.dailyGoalMinutes)
    }
}
