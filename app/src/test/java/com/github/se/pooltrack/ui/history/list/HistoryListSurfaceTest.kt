package com.github.se.pooltrack.ui.history.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.poolColors
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * The History list has no background of its own, so the page shows through it, except for the
 * rounded surfaces of a highlighted row and of a pinned week header. Each component is drawn over a
 * [PAGE] color and read back pixel by pixel.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HistoryListSurfaceTest {

  @get:Rule val composeTestRule = createComposeRule()

  private var surfaceColor = Color.Unspecified
  private var selectedColor = Color.Unspecified

  private fun show(dark: Boolean, content: @Composable () -> Unit) {
    composeTestRule.setContent {
      PoolTrackTheme(darkTheme = dark) {
        surfaceColor = MaterialTheme.colorScheme.surfaceContainer
        selectedColor = MaterialTheme.poolColors.stateSelected
        Box(Modifier.background(PAGE).testTag(PAGE_TAG)) { content() }
      }
    }
  }

  /** The colors at the top left corner and just inside the left edge, halfway down the top part. */
  private fun cornerAndEdge(): Pair<Int, Int> {
    val pixels = composeTestRule.onNodeWithTag(PAGE_TAG).captureToImage().toPixelMap()
    return pixels[0, 0].toArgb() to pixels[1, pixels.height / 2].toArgb()
  }

  private fun row(highlighted: Boolean): @Composable () -> Unit = {
    HistoryEntryRow(
        day = LocalDate.of(2026, 11, 16),
        isToday = false,
        texts = EntryRowTexts("1250 m", "19:10"),
        highlighted = highlighted,
        onClick = {},
    )
  }

  @Test
  fun entryRow_letsThePageShowThrough_inLight() {
    show(dark = false, row(highlighted = false))

    assertEquals(PAGE.toArgb() to PAGE.toArgb(), cornerAndEdge())
  }

  @Test
  fun entryRow_letsThePageShowThrough_inDark() {
    show(dark = true, row(highlighted = false))

    assertEquals(PAGE.toArgb() to PAGE.toArgb(), cornerAndEdge())
  }

  @Test
  fun highlightedRow_isTintedWithRoundedCorners() {
    show(dark = false, row(highlighted = true))

    val tinted = selectedColor.compositeOver(PAGE).toArgb()
    assertEquals(PAGE.toArgb() to tinted, cornerAndEdge())
  }

  @Test
  fun weekHeader_letsThePageShowThrough_whenNotPinned() {
    show(dark = true) { WeekHeader(label = "This week", meters = 1300) }

    assertEquals(PAGE.toArgb() to PAGE.toArgb(), cornerAndEdge())
  }

  @Test
  fun pinnedWeekHeader_hasARoundedOpaqueSurface() {
    show(dark = true) { WeekHeader(label = "This week", meters = 1300, pinned = true) }

    assertEquals(PAGE.toArgb() to surfaceColor.toArgb(), cornerAndEdge())
  }

  @Test
  fun pinnedState_isTrueOnlyWhileTheHeaderIsAtTheTopOfTheList() {
    val state = LazyListState()
    val header = state.pinnedState(KEY)
    val missing = state.pinnedState("no such header")
    assertFalse(header.value)
    composeTestRule.setContent {
      LazyColumn(
          state = state,
          modifier = Modifier.height(200.dp),
          contentPadding = PaddingValues(top = 16.dp),
      ) {
        item { Box(Modifier.height(50.dp)) }
        stickyHeader(key = KEY) { Box(Modifier.height(50.dp)) }
        items(20) { Box(Modifier.height(50.dp)) }
      }
    }
    composeTestRule.runOnIdle { assertFalse(header.value) }

    composeTestRule.runOnIdle { state.requestScrollToItem(SCROLLED_PAST_HEADER) }

    composeTestRule.runOnIdle {
      assertTrue(header.value)
      assertFalse(missing.value)
    }
  }
}

/** A color no theme uses, so that anything painted over the page is noticed. */
private val PAGE = Color.Red
private const val PAGE_TAG = "page"
private const val KEY = "week"
private const val SCROLLED_PAST_HEADER = 4
