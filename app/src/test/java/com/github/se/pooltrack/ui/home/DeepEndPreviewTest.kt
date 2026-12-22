package com.github.se.pooltrack.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class DeepEndPreviewTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertEasterEggsShown() {
    composeRule.setContent { DeepEndPreview() }

    composeRule.onNodeWithTag(SunkenTreeTestTags.TREE).assertIsDisplayed()
    composeRule.onNodeWithTag(NavigationTestTags.BOTTOM_BAR_DUCK).assertIsDisplayed()
  }

  @Test @Config(qualifiers = "w411dp-h914dp-notnight") fun light() = assertEasterEggsShown()

  @Test @Config(qualifiers = "w411dp-h914dp-night") fun dark() = assertEasterEggsShown()

  private fun assertChristmasShown() {
    composeRule.setContent { ChristmasPreview() }

    composeRule.onNodeWithText("Merry swim!").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Gift").assertIsDisplayed()
  }

  @Test @Config(qualifiers = "w411dp-h914dp-notnight") fun christmasLight() = assertChristmasShown()

  @Test @Config(qualifiers = "w411dp-h914dp-night") fun christmasDark() = assertChristmasShown()
}
