package com.github.se.pooltrack.ui.history.entry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AddEntryFabTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun addEntryFab_showsItsLabel_whenExpanded() {
    composeTestRule.setContent {
      Box(Modifier.fillMaxSize()) { AddEntryFab(onClick = {}, expanded = true) }
    }

    composeTestRule.onNodeWithText("Add past entry", useUnmergedTree = true).assertExists()
  }

  @Test
  fun addEntryFab_showsOnlyTheIcon_whenCollapsed() {
    composeTestRule.setContent {
      Box(Modifier.fillMaxSize()) { AddEntryFab(onClick = {}, expanded = false) }
    }

    composeTestRule.onNodeWithText("Add past entry").assertDoesNotExist()
  }

  @Test
  fun addEntryFab_reportsTaps() {
    var taps = 0
    composeTestRule.setContent {
      Box(Modifier.fillMaxSize()) { AddEntryFab(onClick = { taps++ }, expanded = true) }
    }

    composeTestRule.onNode(hasClickAction()).performClick()

    assertEquals(1, taps)
  }
}
