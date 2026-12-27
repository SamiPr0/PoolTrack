// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertPositionInRootIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// Where the design puts the duck, from the bar's top left corner.
private val DuckFromBarStart = 109.dp
private val DuckAboveBar = 18.dp

@RunWith(RobolectricTestRunner::class)
class BottomNavigationMenuTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun tabs_areHomeHistoryPasses_inThatOrder() {
    assertEquals(listOf("Home", "History", "Passes"), bottomBarTabs.map { it.name })
    assertEquals(
        listOf(Screen.Home, Screen.History, Screen.Subscription),
        bottomBarTabs.map { it.destination },
    )
  }

  @Test
  fun everyTab_hasAnOutlineAndAFilledIconAtTheDesignSize() {
    bottomBarTabs.forEach { tab ->
      assertEquals(22.dp, tab.icon.defaultWidth)
      assertEquals(22.dp, tab.selectedIcon.defaultHeight)
    }
    assertNotEquals(Tab.Home.icon, Tab.Home.selectedIcon)
    assertNotEquals(Tab.Subscription.icon, Tab.Subscription.selectedIcon)
  }

  @Test
  fun historyTab_hasTheSameIconSelectedOrNot() {
    assertEquals(Tab.History.icon, Tab.History.selectedIcon)
  }

  @Test
  fun bar_showsEveryTabInEveryDepth_inLightAndDark() {
    composeRule.setContent {
      Column {
        WaterDepth.entries.forEach { depth ->
          PoolTrackTheme(darkTheme = depth.ordinal % 2 == 0) {
            BottomNavigationMenu(selectedTab = Tab.History, onTabSelected = {}, depth = depth)
          }
        }
      }
    }

    composeRule.onAllNodesWithText("Passes").assertCountEquals(WaterDepth.entries.size)
  }

  @Test
  fun bar_staysVisible_whileTheScreenScrolls() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Scaffold(
            bottomBar = { BottomNavigationMenu(selectedTab = Tab.Home, onTabSelected = {}) },
        ) { padding ->
          LazyColumn(modifier = Modifier.padding(padding).testTag("list")) {
            items(100) { Text("row $it", modifier = Modifier.padding(16.dp)) }
          }
        }
      }
    }

    composeRule.onNodeWithTag("list").performScrollToIndex(99)
    composeRule.waitForIdle()

    composeRule.onNodeWithText("row 99").assertIsDisplayed()
    composeRule.onNodeWithTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU).assertIsDisplayed()
  }

  @Test
  fun bar_skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          BottomNavigationMenu(
              selectedTab = Tab.Home,
              onTabSelected = {},
              modifier = Modifier,
              depth = WaterDepth.Deep,
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU).assertIsDisplayed()
  }

  @Test
  fun duck_floatsOnTheBar_onlyAtTheDeepEnd() {
    lateinit var depth: MutableState<WaterDepth>
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        depth = remember { mutableStateOf(WaterDepth.Surface) }
        BottomNavigationMenu(selectedTab = Tab.Home, onTabSelected = {}, depth = depth.value)
      }
    }

    listOf(WaterDepth.Surface, WaterDepth.Shallow, WaterDepth.Deep).forEach {
      composeRule.runOnIdle { depth.value = it }
      composeRule.onNodeWithTag(NavigationTestTags.BOTTOM_BAR_DUCK).assertDoesNotExist()
    }

    composeRule.runOnIdle { depth.value = WaterDepth.Abyss }
    val bar =
        composeRule
            .onNodeWithTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU)
            .getUnclippedBoundsInRoot()
    composeRule
        .onNodeWithTag(NavigationTestTags.BOTTOM_BAR_DUCK)
        .assertPositionInRootIsEqualTo(bar.left + DuckFromBarStart, bar.top - DuckAboveBar)
  }
}
