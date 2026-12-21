package com.github.se.pooltrack.ui.history.entry

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LinkBannerTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun linkBanner_saysSomeEntriesAreUnlinked_withoutACount() {
    composeTestRule.setContent { LinkBanner(onLink = {}) }

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.LINK_BANNER).assertIsDisplayed()
    composeTestRule.onNodeWithText("Some entries aren't linked to a pass").assertIsDisplayed()
  }

  @Test
  fun linkBanner_linksWhenTheButtonIsTapped() {
    var links = 0
    composeTestRule.setContent { LinkBanner(onLink = { links++ }) }

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.LINK_BUTTON).performClick()

    assertEquals(1, links)
  }
}
