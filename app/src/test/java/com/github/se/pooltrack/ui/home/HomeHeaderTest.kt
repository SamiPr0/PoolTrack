package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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

  @Test
  fun recomposes_withoutChanges_andWhenAnArgumentChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    var arg by androidx.compose.runtime.mutableStateOf("Good morning")
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        HomeHeader(arg)
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()
    composeRule.runOnIdle { arg = "Good evening" }
    composeRule.waitForIdle()
  }

  @Test
  fun recomposes_whenEveryParameterChanges() {
    var greeting by androidx.compose.runtime.mutableStateOf("Good morning")
    var modifier by androidx.compose.runtime.mutableStateOf<Modifier>(Modifier)
    var trailing by
        androidx.compose.runtime.mutableStateOf<
            @androidx.compose.runtime.Composable
            androidx.compose.foundation.layout.RowScope.() -> Unit
        >({})

    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { HomeHeader(greeting, modifier, trailing) }
    }

    composeRule.runOnIdle {
      greeting = "Good evening"
      modifier = Modifier.testTag("changed")
      trailing = { androidx.compose.material3.Text("S") }
    }
    composeRule.waitForIdle()
  }
}
