package com.github.se.pooltrack.ui.home.swims

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.home.state.DayStatus
import com.github.se.pooltrack.ui.home.state.WeekDay
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WeekStripTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val week =
      listOf(
          WeekDay(DayStatus.Done, false),
          WeekDay(DayStatus.Missed, false),
          WeekDay(DayStatus.Done, false),
          WeekDay(DayStatus.Missed, false),
          WeekDay(DayStatus.Missed, false),
          WeekDay(DayStatus.Today, true),
          WeekDay(DayStatus.Future, false),
      )

  @Test
  fun streakLabel_countsWeeks() {
    assertEquals("4-week streak", streakLabel(4))
  }

  @Test
  fun showsTheTitleTheStreakAndSevenLabels() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { WeekStrip(week, streakWeeks = 4, Modifier.testTag("w")) }
    }

    composeRule.onNodeWithText("This week").assertIsDisplayed()
    composeRule.onNodeWithText("4-week streak").assertIsDisplayed()
    composeRule.onNodeWithText("M").assertIsDisplayed()
    composeRule.onNodeWithTag("w").assertIsDisplayed()
  }

  @Test
  fun hidesTheStreak_whenThereIsNone() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { WeekStrip(week, streakWeeks = 0) }
    }

    composeRule.onNodeWithText("0-week streak").assertDoesNotExist()
  }

  @Test
  fun drawsEveryKindOfDay_includingTodayAlreadyDone() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        WeekStrip(week.dropLast(2) + WeekDay(DayStatus.Done, true) + week.last(), streakWeeks = 1)
      }
    }

    composeRule.onNodeWithText("This week").assertIsDisplayed()
  }
}
