package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolFabTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun expanded_showsTheLabel() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolFab(label = "Add pass", icon = Icons.Filled.Add, onClick = {})
      }
    }

    composeRule.onNodeWithText("Add pass").assertExists()
  }

  @Test
  fun collapsedAndLocked_isDescribedByItsLabel_andStaysClickable() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolFab(
            label = "Add pass",
            icon = Icons.Filled.Add,
            onClick = { clicks++ },
            expanded = false,
            locked = true,
        )
      }
    }

    composeRule.onNodeWithText("Add pass").assertDoesNotExist()
    composeRule.onNodeWithContentDescription("Add pass").performClick()

    assertEquals(1, clicks)
  }
}
