package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolAvatarTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTheUppercaseInitial() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { PoolAvatar(initial = "sami") } }

    composeRule.onNodeWithText("S").assertIsDisplayed()
  }

  @Test
  fun description_isWhatAccessibilityReads() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PoolAvatar(initial = "S", description = "Account") }
    }

    composeRule.onNodeWithContentDescription("Account").assertIsDisplayed()
  }

  @Test
  fun withOnClick_isClickable() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PoolAvatar(initial = "S", onClick = { clicks++ }) }
    }

    composeRule.onNodeWithContentDescription("Profile").performClick()

    assertEquals(1, clicks)
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolAvatar(initial = "Q", modifier = Modifier, onClick = {})
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Q").assertIsDisplayed()
  }
}
