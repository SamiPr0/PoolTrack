package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
class PoolCandyEdgeTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun height_isFourDp() {
    assertEquals(4.dp, PoolCandyEdgeHeight)
  }

  private fun assertFillsItsWidth(dark: Boolean) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = dark) {
        // 100 dp is not a whole number of 15 dp stripes: the last one is cut short.
        PoolCandyEdge(Modifier.width(100.dp).testTag("edge"))
      }
    }

    composeRule
        .onNodeWithTag("edge")
        .assertIsDisplayed()
        .assertWidthIsEqualTo(100.dp)
        .assertHeightIsEqualTo(PoolCandyEdgeHeight)
        // Drawing it runs the stripe loop.
        .captureToImage()
  }

  @Test fun fillsTheWidthItIsGiven_atItsHeight_inLight() = assertFillsItsWidth(dark = false)

  @Test fun fillsTheWidthItIsGiven_atItsHeight_inDark() = assertFillsItsWidth(dark = true)
}
