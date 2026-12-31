package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class CampusFitUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var viewModel: CampusFitViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPreferencesCampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        viewModel = CampusFitViewModel(SharedPreferencesCampusFitRepository.create(context))
        composeRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
    }

    @Test
    fun `full flow walking 12 plus badminton 18 equals 30, delete walk leaves 18, water twice then undo leaves 250`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("0")
        composeRule.onNodeWithTag("today_water_value").assertTextEquals("0")

        // Log 12 min Walking
        composeRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("activity_type_walking").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("activity_type_walking").performClick()
        composeRule.onNodeWithTag("minutes_input").performTextInput("12")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("today_active_minutes_value").performScrollTo().assertTextEquals("12")

        // Log 18 min Badminton
        composeRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("activity_type_badminton").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("activity_type_badminton").performClick()
        composeRule.onNodeWithTag("minutes_input").performTextInput("18")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("today_active_minutes_value").performScrollTo().assertTextEquals("30")
        composeRule.onNodeWithText("Goal met").assertIsDisplayed()

        // Delete the Walking entry
        val walkEntry = viewModel.uiState.value.todayEntries.first { it.minutes == 12 }
        composeRule.onNodeWithTag("delete_activity_${walkEntry.id}")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("today_active_minutes_value").performScrollTo().assertTextEquals("18")

        // Tap +250 mL twice then Undo once
        composeRule.onNodeWithTag("water_add_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("water_add_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_water_value").assertTextEquals("500")

        composeRule.onNodeWithTag("water_undo_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_water_value").assertTextEquals("250")

        // Switch to Week tab and verify total is 18
        composeRule.onNodeWithTag("nav_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("week_total_minutes").assertTextEquals("18")
    }
}
