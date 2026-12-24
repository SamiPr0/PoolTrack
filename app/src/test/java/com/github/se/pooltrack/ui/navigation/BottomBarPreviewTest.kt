package com.github.se.pooltrack.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class BottomBarPreviewTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertTabsShown() {
    composeRule.setContent { BottomBarLargeFontPreview() }

    bottomBarTabs.forEach { composeRule.onNodeWithText(it.name).assertIsDisplayed() }
  }

  @Test @Config(qualifiers = "w320dp-h640dp-notnight") fun light() = assertTabsShown()

  @Test @Config(qualifiers = "w320dp-h640dp-night") fun dark() = assertTabsShown()
}
