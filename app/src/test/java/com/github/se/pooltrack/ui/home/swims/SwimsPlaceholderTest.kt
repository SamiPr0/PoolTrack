package com.github.se.pooltrack.ui.home.swims

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwimsPlaceholderTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTheTitle() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { SwimsPlaceholder(Modifier.testTag("p")) }
    }

    composeRule.onNodeWithText("Your swims will show up here").assertIsDisplayed()
  }

  @Test
  fun works_withoutAModifier() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { SwimsPlaceholder() } }

    composeRule.onNodeWithText("Your swims will show up here").assertIsDisplayed()
  }
}
