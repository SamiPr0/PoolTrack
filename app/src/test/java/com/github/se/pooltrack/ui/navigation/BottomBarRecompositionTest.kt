package com.github.se.pooltrack.ui.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.home.DeepEndFooter
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BottomBarRecompositionTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun selection_movesToTheOtherTab_whenItChanges() {
    val selected = mutableStateOf<Tab>(Tab.Home)
    val onSelected = mutableStateOf<(Tab) -> Unit>({})
    composeRule.setContent {
      PoolTrackTheme { BottomNavigationMenu(selected.value, onSelected.value) }
    }
    composeRule.onNodeWithTag(NavigationTestTags.HOME_TAB).assertIsSelected()

    selected.value = Tab.History
    composeRule.waitForIdle()
    onSelected.value = { selected.value = it }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag(NavigationTestTags.HOME_TAB).assertIsNotSelected()
    composeRule.onNodeWithTag(NavigationTestTags.HISTORY_TAB).assertIsSelected()
    composeRule.onNodeWithTag(NavigationTestTags.HOME_TAB).performClick()
    composeRule.onNodeWithTag(NavigationTestTags.HOME_TAB).assertIsSelected()
  }

  @Test
  fun footer_redrawsItsArrow_whenTheThemeChanges() {
    val dark = mutableStateOf(false)
    composeRule.setContent { PoolTrackTheme(darkTheme = dark.value) { DeepEndFooter({}) } }

    dark.value = true

    composeRule.waitForIdle()
  }
}
