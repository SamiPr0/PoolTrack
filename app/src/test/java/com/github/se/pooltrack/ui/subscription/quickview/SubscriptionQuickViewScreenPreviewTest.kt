package com.github.se.pooltrack.ui.subscription.quickview

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SubscriptionQuickViewScreenPreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun assertShowsPass() {
    composeRule.onNodeWithText("Your pass").assertIsDisplayed()
    composeRule.onNodeWithTag(SubscriptionQuickViewScreenTestTags.PDF_IMAGE).assertIsDisplayed()
  }

  private fun assertShowsLoading() {
    composeRule.onNodeWithText("Your pass").assertIsDisplayed()
    composeRule
        .onNodeWithTag(SubscriptionQuickViewScreenTestTags.LOADING_INDICATOR)
        .assertIsDisplayed()
  }

  @Test
  fun defaultLightPreview_showsThePass() {
    composeRule.setContent { DefaultLightPreview() }
    assertShowsPass()
  }

  @Test
  fun defaultDarkPreview_showsThePass() {
    composeRule.setContent { DefaultDarkPreview() }
    assertShowsPass()
  }

  @Test
  fun loadingLightPreview_showsTheLoadingCard() {
    composeRule.setContent { LoadingLightPreview() }
    assertShowsLoading()
  }

  @Test
  fun loadingDarkPreview_showsTheLoadingCard() {
    composeRule.setContent { LoadingDarkPreview() }
    assertShowsLoading()
  }
}
