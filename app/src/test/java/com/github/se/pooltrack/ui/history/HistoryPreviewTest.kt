package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.history.entry.LINK_BANNER_TEXT
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The review previews of History render without a ViewModel, in Light and Dark. */
@RunWith(RobolectricTestRunner::class)
class HistoryPreviewTest {
  @get:Rule val composeTestRule = createComposeRule()

  private fun show(dark: Boolean, view: @Composable () -> Unit) {
    composeTestRule.setContent {
      PoolTrackTheme(darkTheme = dark) { Box(Modifier.size(PHONE_WIDTH, PHONE_HEIGHT)) { view() } }
    }
  }

  @Test
  fun defaultView_rendersInLight() {
    show(false) { DefaultView() }
    composeTestRule.onNodeWithText("This week").assertExists()
  }

  @Test
  fun defaultView_rendersInDark() {
    show(true) { DefaultView() }
    composeTestRule.onNodeWithText("This week").assertExists()
  }

  @Test
  fun linkBannerView_showsTheBanner() {
    show(false) { LinkBannerView() }
    composeTestRule.onNodeWithText(LINK_BANNER_TEXT).assertExists()
  }

  @Test
  fun monthView_showsTheMonth() {
    show(false) { MonthView() }
    composeTestRule.onNodeWithText("November 2026").assertExists()
  }

  @Test
  fun yearView_showsTheYear() {
    show(false) { YearView() }
    composeTestRule.onNodeWithText("2026").assertExists()
  }

  @Test
  fun scrolledView_showsTheWeekHeader() {
    show(false) { ScrolledView() }
    composeTestRule.onNodeWithText("Last week").assertExists()
  }

  @Test
  fun scrolledView_rendersInDark() {
    show(true) { ScrolledView() }
    composeTestRule.onNodeWithText("Last week").assertExists()
  }

  @Test
  fun emptyView_showsTheEmptyMessage() {
    show(false) { EmptyView() }
    composeTestRule.onNodeWithText("No entries yet").assertExists()
  }

  @Test
  fun entryAddedView_showsTheSnackbar() {
    show(false) { EntryAddedView() }
    composeTestRule.onNodeWithText("Entry added").assertExists()
  }
}

/** The size of the Medium Phone the previews are laid out for. */
private val PHONE_WIDTH = 411.dp
private val PHONE_HEIGHT = 914.dp
