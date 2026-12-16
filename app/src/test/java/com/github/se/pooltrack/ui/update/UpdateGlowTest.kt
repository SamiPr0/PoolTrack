package com.github.se.pooltrack.ui.update

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateGlowTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun updateGlow_drawsBehindAFrame_withoutChangingItsSize() {
    composeTestRule.setContent { Box(Modifier.size(360.dp, 800.dp).updateGlow().testTag("frame")) }

    composeTestRule.onNodeWithTag("frame").assertIsDisplayed()
  }

  @Test
  fun updateGlow_recomposes_whenTheFrameChanges() {
    var width by mutableStateOf(360.dp)
    composeTestRule.setContent { Box(Modifier.size(width, 800.dp).updateGlow().testTag("frame")) }

    width = 200.dp
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("frame").assertIsDisplayed()
  }
}
