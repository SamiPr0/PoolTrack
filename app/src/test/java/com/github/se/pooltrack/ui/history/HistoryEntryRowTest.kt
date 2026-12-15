package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryEntryRowTest {

  @get:Rule val composeTestRule = createComposeRule()

  // A Monday.
  private val day = LocalDate.of(2026, 11, 16)

  private fun show(
      texts: EntryRowTexts = EntryRowTexts("1250 m", "19:10 · 50min"),
      isToday: Boolean = false,
      highlighted: Boolean = false,
      onClick: () -> Unit = {},
  ) {
    composeTestRule.setContent {
      HistoryEntryRow(
          day = day,
          isToday = isToday,
          texts = texts,
          highlighted = highlighted,
          onClick = onClick,
      )
    }
  }

  @Test
  fun entryRow_showsTheDateBlockAndBothLines() {
    show()

    composeTestRule.onNodeWithText("16").assertIsDisplayed()
    composeTestRule.onNodeWithText("1250 m").assertIsDisplayed()
    composeTestRule.onNodeWithText("19:10 · 50min").assertIsDisplayed()
  }

  @Test
  fun entryRow_leavesOutTheSecondLine_whenThereIsNone() {
    show(texts = EntryRowTexts("19:10", null))

    composeTestRule.onNodeWithText("19:10").assertIsDisplayed()
  }

  @Test
  fun entryRow_rendersTodayAndHighlightedVariants() {
    show(isToday = true, highlighted = true)

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertIsDisplayed()
  }

  @Test
  fun entryRow_reportsTaps() {
    var taps = 0
    show(onClick = { taps++ })

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ENTRY_ITEM).performClick()

    assertEquals(1, taps)
  }

  @Test
  fun entryRow_followsEveryParameter_whenTheyChange() {
    var currentDay by mutableStateOf(day)
    var today by mutableStateOf(false)
    var texts by mutableStateOf(EntryRowTexts("1250 m", "19:10"))
    var highlighted by mutableStateOf(false)
    var taps = 0
    var onClick by mutableStateOf({ taps += 1 })
    composeTestRule.setContent {
      HistoryEntryRow(
          day = currentDay,
          isToday = today,
          texts = texts,
          highlighted = highlighted,
          onClick = onClick,
          modifier = Modifier.padding(1.dp),
      )
    }

    currentDay = day.plusDays(1)
    today = true
    texts = EntryRowTexts("900 m", null)
    highlighted = true
    onClick = { taps += 10 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ENTRY_ITEM).performClick()

    composeTestRule.onNodeWithText("17").assertIsDisplayed()
    composeTestRule.onNodeWithText("900 m").assertIsDisplayed()
    assertEquals(10, taps)
  }
}
