// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// How far the design puts the outer tabs' centres from the screen edges.
private val DesignOuterTabInset = 73.dp

private val FONT_SCALES = listOf(0.85f, 1f, 1.3f, 1.5f, 2f)

/** Text is laid out in whole pixels. */
private const val ROUNDING = 1f

/** The labels of the bottom bar at every font and display size (issue #341). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BottomBarLargeFontTest {

  @get:Rule val composeRule = createComposeRule()

  private var fontScale by mutableStateOf(1f)

  private fun showBar() {
    composeRule.setContent {
      val density = Density(LocalDensity.current.density, fontScale)
      CompositionLocalProvider(LocalDensity provides density) {
        PoolTrackTheme(darkTheme = false) {
          BottomNavigationMenu(selectedTab = Tab.Home, onTabSelected = {})
        }
      }
    }
  }

  private fun labelLayout(tab: Tab): TextLayoutResult {
    val layouts = mutableListOf<TextLayoutResult>()
    composeRule.onNodeWithText(tab.name, useUnmergedTree = true).performSemanticsAction(
        SemanticsActions.GetTextLayoutResult
    ) {
      it(layouts)
    }
    return layouts.single()
  }

  private fun assertLabelsWhole() {
    showBar()
    FONT_SCALES.forEach { scale ->
      fontScale = scale
      composeRule.waitForIdle()
      val bar =
          composeRule
              .onNodeWithTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU)
              .getUnclippedBoundsInRoot()
      bottomBarTabs.forEach { tab ->
        val layout = labelLayout(tab)
        val label = "${tab.name} at font scale $scale"
        assertEquals("$label: lines", 1, layout.lineCount)
        assertTrue("$label: too wide", layout.getLineRight(0) <= layout.size.width + ROUNDING)
        assertFalse("$label: too tall", layout.didOverflowHeight)
        val bottom =
            composeRule
                .onNodeWithText(tab.name, useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
                .bottom
        assertTrue("$label: below the bar", bottom <= bar.bottom)
      }
    }
  }

  @Test @Config(qualifiers = "w240dp-h480dp") fun labelsStayWhole_on240dp() = assertLabelsWhole()

  @Test @Config(qualifiers = "w320dp-h640dp") fun labelsStayWhole_on320dp() = assertLabelsWhole()

  @Test @Config(qualifiers = "w411dp-h914dp") fun labelsStayWhole_on411dp() = assertLabelsWhole()

  private fun assertTabsAsInTheDesign(width: Dp) {
    showBar()

    val centres = bottomBarTabs.map {
      val bounds = composeRule.onNodeWithTag(it.testTag).getUnclippedBoundsInRoot()
      (bounds.left + bounds.right) / 2
    }
    listOf(DesignOuterTabInset, width / 2, width - DesignOuterTabInset).zip(centres).forEach {
        (expected, centre) ->
      assertEquals(expected.value, centre.value, 1f)
    }
  }

  @Test
  @Config(qualifiers = "w360dp-h800dp")
  fun tabs_keepTheirDesignPlace_on360dp() = assertTabsAsInTheDesign(360.dp)

  @Test
  @Config(qualifiers = "w914dp-h411dp")
  fun tabs_keepTheirDesignPlace_inLandscape() = assertTabsAsInTheDesign(914.dp)
}
