package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeBackdropTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun draws_inBothModes() {
    var dark by androidx.compose.runtime.mutableStateOf(false)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = dark) { HomeBackdrop(Modifier.testTag("backdrop")) }
    }
    composeRule.onNodeWithTag("backdrop").assertIsDisplayed()

    dark = true
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("backdrop").assertIsDisplayed()
  }

  @Test
  fun acceptsNoModifier() {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { HomeBackdrop() } }

    composeRule.waitForIdle()
  }
}
