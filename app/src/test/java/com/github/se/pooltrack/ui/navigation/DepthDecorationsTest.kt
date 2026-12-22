package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DepthDecorationsTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun bubbles_showMoreTheDeeperTheWater() {
    assertEquals(listOf(0f, 0.4f, 0.7f, 1f), WaterDepth.entries.map(::bubbleAlpha))
  }

  @Test
  fun depthSign_isHiddenAtTheSurface_andSaysTheDepthBelowIt() {
    val depth = mutableStateOf(WaterDepth.Surface)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        BottomNavigationMenu(selectedTab = Tab.Home, onTabSelected = {}, depth = depth.value)
      }
    }
    composeRule.onNodeWithTag(NavigationTestTags.DEPTH_SIGN).assertDoesNotExist()

    mapOf(WaterDepth.Shallow to "1.5 m", WaterDepth.Deep to "3.0 m", WaterDepth.Abyss to "4.5 m")
        .forEach { (below, label) ->
          depth.value = below
          composeRule
              .onNodeWithTag(NavigationTestTags.DEPTH_SIGN, useUnmergedTree = true)
              .assertExists()
          assertEquals(label, depthLabel(below))
        }
  }

  @Test
  fun depthSign_isSkippedByScreenReaders() {
    composeRule.setContent { PoolTrackTheme { DepthSign(WaterDepth.Deep) } }

    composeRule
        .onNodeWithTag(NavigationTestTags.DEPTH_SIGN)
        .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility))
    composeRule.onNodeWithText("3.0 m").assertDoesNotExist()
  }

  @Test
  fun depthSign_letsTapsThroughToTheContentUnderIt() {
    var taps = 0
    composeRule.setContent {
      PoolTrackTheme {
        Box(Modifier.fillMaxSize().clickable { taps++ }) {
          Box(Modifier.align(Alignment.Center)) { DepthSign(WaterDepth.Deep) }
        }
      }
    }

    composeRule.onNodeWithTag(NavigationTestTags.DEPTH_SIGN, useUnmergedTree = true).performClick()

    assertEquals(1, taps)
  }
}
