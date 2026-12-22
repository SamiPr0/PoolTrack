package com.github.se.pooltrack.ui.theme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.home.swims.streakLabel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val STREAK_WEEKS = 4

@RunWith(RobolectricTestRunner::class)
class ContrastPreviewTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertPreviewShown() {
    composeRule.setContent { ContrastPreview() }

    composeRule.onNodeWithText(streakLabel(STREAK_WEEKS)).assertIsDisplayed()
    composeRule.onNodeWithText("History").assertIsDisplayed()
  }

  @Test @Config(qualifiers = "notnight") fun light() = assertPreviewShown()

  @Test @Config(qualifiers = "night") fun dark() = assertPreviewShown()
}
