package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecentSwimsTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val zone = ZoneOffset.UTC
  private val monday = RecentSwim(Instant.parse("2026-11-16T19:10:00Z"), 1250)
  private val thursday = RecentSwim(Instant.parse("2026-11-12T07:15:00Z"), null)

  @Test
  fun swimTitle_namesTheWeekdayAndThePartOfTheDay() {
    fun title(at: String) = swimTitle(RecentSwim(Instant.parse(at), null), zone, Locale.ENGLISH)

    assertEquals("Thursday morning", title("2026-11-12T07:15:00Z"))
    assertEquals("Thursday afternoon", title("2026-11-12T13:00:00Z"))
    assertEquals("Monday evening", title("2026-11-16T19:10:00Z"))
    assertEquals("Monday night", title("2026-11-16T23:30:00Z"))
  }

  @Test
  fun swimDistanceLabel_isInKm_orADash() {
    assertEquals("1.25 km", swimDistanceLabel(monday, Locale.ENGLISH))
    assertEquals("–", swimDistanceLabel(thursday, Locale.ENGLISH))
  }

  @Test
  fun showsEveryRow() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        RecentSwims(listOf(monday, thursday), Modifier.testTag("r"), zone, Locale.ENGLISH)
      }
    }

    composeRule.onAllNodesWithText("NOV").assertCountEquals(2)
    composeRule.onNodeWithText("16").assertIsDisplayed()
    composeRule.onNodeWithText("Monday evening").assertIsDisplayed()
    composeRule.onNodeWithText("19:10").assertIsDisplayed()
    composeRule.onNodeWithText("1.25 km").assertIsDisplayed()
    composeRule.onNodeWithText("Thursday morning").assertIsDisplayed()
    composeRule.onNodeWithText("–").assertIsDisplayed()
  }

  @Test
  fun works_withTheDefaultZoneAndLocale() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { RecentSwims(listOf(monday)) } }

    composeRule.onNodeWithText("1.25 km").assertExists()
  }
}
