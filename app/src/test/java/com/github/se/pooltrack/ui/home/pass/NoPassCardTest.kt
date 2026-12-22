package com.github.se.pooltrack.ui.home.pass

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NoPassCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun offersToImportAPdf() {
    var imported = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { NoPassCard({ imported++ }, Modifier.testTag("c")) }
    }

    composeRule.onNodeWithText("No pass yet").assertIsDisplayed()
    composeRule.onNodeWithText("Import PDF").performClick()

    assertEquals(1, imported)
  }

  @Test
  fun works_withoutAModifier_inTheLightMode() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { NoPassCard({}) } }

    composeRule.onNodeWithText("No pass yet").assertIsDisplayed()
  }
}
