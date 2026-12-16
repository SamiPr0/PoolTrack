package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeHeaderTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun greetingFor_followsTheHourAndName() {
    assertEquals("Good morning, Sami", greetingFor(9, "Sami"))
    assertEquals("Good afternoon, Sami", greetingFor(14, "Sami"))
    assertEquals("Good evening, Sami", greetingFor(20, "Sami"))
    assertEquals("Good evening", greetingFor(20, null))
    assertEquals("Good evening", greetingFor(20, " "))
  }

  @Test
  fun showsTheGreetingTheTitleAndTheTrailingControl() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        HomeHeader(
            greeting = "Good evening, Sami",
            trailing = { androidx.compose.material3.Text("S") },
        )
      }
    }

    composeRule.onNodeWithText("Good evening, Sami").assertIsDisplayed()
    composeRule.onNodeWithText(HOME_TITLE).assertIsDisplayed()
    composeRule.onNodeWithText("S").assertIsDisplayed()
  }

  @Test
  fun worksWithoutATrailingControl() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { HomeHeader("Good morning") } }

    composeRule.onNodeWithText("Good morning").assertIsDisplayed()
  }
}
