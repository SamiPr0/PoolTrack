package com.github.se.pooltrack.ui.account

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.style.TextAlign
import com.github.se.pooltrack.BuildConfig
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppVersionTextTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun appVersionText_showsTheGivenVersion() {
    composeRule.setContent { AppVersionText(version = "9.8.7") }

    composeRule.onNodeWithTag(AppVersionTextTestTags.VERSION).assertTextEquals("Version 9.8.7")
  }

  @Test
  fun appVersionText_defaultsToTheBuildVersion() {
    composeRule.setContent { AppVersionText() }

    composeRule
        .onNodeWithTag(AppVersionTextTestTags.VERSION)
        .assertTextEquals("Version ${BuildConfig.VERSION_NAME}")
  }

  @Test
  fun appVersionText_acceptsATextAlignment() {
    composeRule.setContent { AppVersionText(textAlign = TextAlign.Center) }

    composeRule.onNodeWithTag(AppVersionTextTestTags.VERSION).assertIsDisplayed()
  }
}
