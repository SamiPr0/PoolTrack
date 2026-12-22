package com.github.se.pooltrack.ui.poolstay

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SwimmingDuckPreviewTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertDuckShown() {
    composeRule.setContent { SwimmingDuckPreview() }

    composeRule.onNodeWithTag(SWIMMING_DUCK_BODY).assertIsDisplayed()
  }

  @Test @Config(qualifiers = "notnight") fun light() = assertDuckShown()

  @Test @Config(qualifiers = "night") fun dark() = assertDuckShown()
}
