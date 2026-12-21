package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeSkeletonTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun draws_inBothModes() {
    var dark by androidx.compose.runtime.mutableStateOf(false)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = dark) { HomeSkeleton(Modifier.testTag("s")) }
    }
    composeRule.onNodeWithTag("s").assertIsDisplayed()

    dark = true
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("s").assertIsDisplayed()
  }

  @Test
  fun acceptsNoModifier() {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { HomeSkeleton() } }

    composeRule.waitForIdle()
  }

  @Test
  fun recomposes_withoutChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        HomeSkeleton()
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()
  }
}
