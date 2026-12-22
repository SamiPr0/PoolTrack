package com.github.se.pooltrack.ui.history.heatmap

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryWeekStripTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val monday = LocalDate.of(2026, 10, 5)
  private val tuesday = monday.plusDays(1)
  private val wednesday = monday.plusDays(2)
  private val thursday = monday.plusDays(3)

  private fun day(date: LocalDate) = composeRule.onNodeWithTag(HistoryWeekStripTestTags.day(date))

  @Test
  fun eachDaySaysHowOftenTheUserWent_andOnlyComingDaysCannotBeTapped() {
    val tapped = mutableListOf<LocalDate>()
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        HistoryWeekStrip(
            countsByDay = mapOf(monday to 1, tuesday to 2),
            today = wednesday,
            selectedDate = monday,
            onDayClick = { tapped += it },
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
      }
    }

    day(monday).assertContentDescriptionEquals("$monday: 1 entry")
    day(tuesday).assertContentDescriptionEquals("$tuesday: 2 entries")
    day(wednesday).assertContentDescriptionEquals("$wednesday: no entries")
    day(thursday).assertHasNoClickAction()
    day(wednesday).assertHasClickAction()
    day(tuesday).performClick()
    assertEquals(listOf(tuesday), tapped)
  }

  @Test
  fun takesItsModifierAndLocale() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        HistoryWeekStrip(
            countsByDay = emptyMap(),
            today = wednesday,
            selectedDate = null,
            onDayClick = {},
            firstDayOfWeek = DayOfWeek.MONDAY,
            modifier = Modifier.testTag("strip"),
            locale = Locale.FRANCE,
        )
      }
    }

    day(monday).assertIsDisplayed()
  }
}
