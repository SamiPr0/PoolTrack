package com.github.se.pooltrack.ui.history

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.ui.account.AccountButtonTestTags
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverviewTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryWeekStripTestTags
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendarTestTags
import com.github.se.pooltrack.ui.history.heatmap.year.YearCalendarTestTags
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

private const val UNLINKED_DAYS_AGO = 30L
private const val OLD_DAYS_AGO = 40L
private const val LISTED_ENTRIES = 2
private const val OLDER_DAY_OF_MONTH = 15

/** Adding and linking entries, and the calendar overview. */
class HistoryScreenActionsTest : HistoryScreenRobolectricTestBase() {

  @Test
  fun historyScreen_opensTheAddSheet_whenTheAddButtonIsTapped() {
    show(FakeEntryRepository())

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON).performClick()

    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.SHEET).assertIsDisplayed()
  }

  @Test
  fun historyScreen_addsAPastEntryAndClosesTheSheet_withAnUndoSnackbar() {
    val repository = FakeEntryRepository()
    show(repository)

    addYesterdayAtNoon()

    val expected = today.minusDays(1).atTime(NOON_HOUR, 0).atZone(zone).toInstant().toEpochMilli()
    assertEquals(listOf(expected), repository.storedEntries.map { it.timestampEpochMilli })
    composeTestRule.onAllNodesWithTag(AddPastEntrySheetTestTags.SHEET).assertCountEquals(0)
    composeTestRule.onNodeWithText("Entry added").assertIsDisplayed()
  }

  @Test
  fun historyScreen_removesTheEntry_whenUndoIsTapped() {
    val repository = FakeEntryRepository()
    show(repository)
    addYesterdayAtNoon()

    composeTestRule.onNodeWithText(HistoryScreenTestTags.UNDO_ADD_ACTION).performClick()
    composeTestRule.waitForIdle()

    assertEquals(emptyList<Entry>(), repository.storedEntries)
  }

  @Test
  fun historyScreen_showsAnInlineError_whenTheEntryAlreadyExists() {
    val repository = FakeEntryRepository()
    show(repository)
    addYesterdayAtNoon()

    // The sheet remembers the day and time just added, so adding again hits the same instant.
    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON).performClick()
    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.ADD_BUTTON).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.SHEET).assertIsDisplayed()
    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.ERROR).assertIsDisplayed()
    assertEquals(1, repository.storedEntries.size)
  }

  @Test
  fun historyScreen_offersToLinkUnlinkedEntries_andLinksThemWithUndo() {
    val unlinked =
        Entry(
            entryAt(today.minusDays(UNLINKED_DAYS_AGO)).timestampEpochMilli,
            subscriptionId = null,
        )
    val repository = FakeEntryRepository(listOf(unlinked))
    val viewModel =
        HistoryViewModel(
            repository,
            FakeSubscriptionRepository(listOf(expiredPass)),
        )
    composeTestRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestViewModelOwner()) {
        HistoryScreen(viewModel)
      }
    }

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.LINK_BANNER).assertIsDisplayed()
    composeTestRule.onNodeWithTag(HistoryScreenTestTags.LINK_BUTTON).performClick()
    composeTestRule.waitForIdle()

    assertEquals("pass", repository.storedEntries.single().subscriptionId)
    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.LINK_BANNER).assertCountEquals(0)
    composeTestRule.onNodeWithText("1 entry linked").assertIsDisplayed()

    composeTestRule.onNodeWithText(HistoryScreenTestTags.UNDO_ADD_ACTION).performClick()
    composeTestRule.waitForIdle()
    assertEquals(null, repository.storedEntries.single().subscriptionId)
  }

  @Test
  fun historyScreen_hidesTheLinkBanner_whenNothingCanBeLinked() {
    show(FakeEntryRepository(listOf(Entry(entryAt(today).timestampEpochMilli))))

    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.LINK_BANNER).assertCountEquals(0)
  }

  @Test
  fun historyScreen_showsACompactOverview_withJustTheWeek() {
    show(FakeEntryRepository(listOf(entryAt(today))))

    composeTestRule.onNodeWithTag(HistoryOverviewTestTags.CARD).assertIsDisplayed()
    composeTestRule.onNodeWithTag(HistoryWeekStripTestTags.day(today)).assertExists()
    composeTestRule.onAllNodesWithTag(MonthCalendarTestTags.CALENDAR).assertCountEquals(0)
  }

  @Test
  fun historyScreen_hidesTheOverview_whenThereAreNoEntries() {
    show(FakeEntryRepository())

    composeTestRule.onAllNodesWithTag(HistoryOverviewTestTags.CARD).assertCountEquals(0)
  }

  @Test
  fun historyScreen_expandsTheOverviewToTheMonthCalendar_andCollapsesIt() {
    show(FakeEntryRepository(listOf(entryAt(today))))

    expandCalendar()

    composeTestRule.onNodeWithTag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()
    composeTestRule.onAllNodesWithTag(HistoryWeekStripTestTags.STRIP).assertCountEquals(0)

    expandCalendar()

    composeTestRule.onNodeWithTag(HistoryWeekStripTestTags.STRIP).assertIsDisplayed()
    composeTestRule.onAllNodesWithTag(MonthCalendarTestTags.CALENDAR).assertCountEquals(0)
  }

  @Test
  fun historyScreen_keepsEveryEntryListed_whenADayIsTapped() {
    show(FakeEntryRepository(listOf(entryAt(today), entryAt(today.minusDays(OLD_DAYS_AGO)))))

    composeTestRule.onNodeWithTag(HistoryWeekStripTestTags.day(today)).performClick()
    composeTestRule.waitForIdle()

    composeTestRule
        .onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)
        .assertCountEquals(LISTED_ENTRIES)
    composeTestRule.onAllNodesWithText("No visit on Today").assertCountEquals(0)
  }

  @Test
  fun historyScreen_saysSoWhenTheTappedDayHasNoVisit() {
    show(FakeEntryRepository(listOf(entryAt(today.minusDays(OLD_DAYS_AGO)))))

    composeTestRule.onNodeWithTag(HistoryWeekStripTestTags.day(today)).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("No visit on Today").assertIsDisplayed()
  }

  @Test
  fun historyScreen_zoomsOutToTheYear_withAShadedTilePerMonth() {
    show(FakeEntryRepository(listOf(entryAt(today), entryAt(today.minusDays(OLD_DAYS_AGO)))))
    expandCalendar()

    composeTestRule.onNodeWithTag(MonthCalendarTestTags.ZOOM_OUT).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag(YearCalendarTestTags.CALENDAR).assertIsDisplayed()
    composeTestRule.onAllNodesWithTag(MonthCalendarTestTags.CALENDAR).assertCountEquals(0)
    composeTestRule.onNodeWithTag(YearCalendarTestTags.month(YearMonth.from(today))).assertExists()
  }

  @Test
  fun historyScreen_zoomsBackIntoATappedMonth() {
    val older = today.minusMonths(1).withDayOfMonth(OLDER_DAY_OF_MONTH)
    show(FakeEntryRepository(listOf(entryAt(today), entryAt(older))))
    expandCalendar()
    composeTestRule.onNodeWithTag(MonthCalendarTestTags.ZOOM_OUT).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag(YearCalendarTestTags.month(YearMonth.from(older))).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag(MonthCalendarTestTags.day(older)).assertExists()
    composeTestRule.onAllNodesWithTag(YearCalendarTestTags.CALENDAR).assertCountEquals(0)
  }

  @Test
  fun historyScreen_showsAccountAvatarInTheHeader() {
    show(FakeEntryRepository())

    composeTestRule.onNodeWithTag(AccountButtonTestTags.BUTTON).assertIsDisplayed()
  }
}
