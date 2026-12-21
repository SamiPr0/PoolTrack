package com.github.se.pooltrack.ui.home.pass

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PassFabTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun expanded_showsTheLabelAndClicks() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PassFab(expanded = true, onClick = { clicks++ }, modifier = Modifier.testTag("fab"))
      }
    }

    composeRule.onNodeWithText("Show pass", useUnmergedTree = true).assertExists()
    composeRule.onNodeWithTag("fab").performClick()

    assertEquals(1, clicks)
  }

  @Test
  fun collapsed_hidesTheLabel() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PassFab(expanded = false, onClick = {}) }
    }

    composeRule.onNodeWithText("Show pass", useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun locked_staysClickable() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PassFab(
            expanded = true,
            onClick = { clicks++ },
            locked = true,
            modifier = Modifier.testTag("fab"),
        )
      }
    }

    composeRule.onNodeWithTag("fab").performClick()

    assertEquals(1, clicks)
  }
}
