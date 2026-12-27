// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.history

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.github.se.pooltrack.model.entry.EntryRepositoryProvider
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.repository.SubscriptionRepositoryProvider
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.repositoryOrNull
import io.mockk.mockk
import io.mockk.verify
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

private const val MORNING_HOUR = 8
private const val LATE_MORNING_HOUR = 9
private const val EVENING_HOUR = 18
private const val WEEKS_BACK = 3L
private const val MONTHS_BACK = 2L
private const val SHOWN_WEEKS = 2
private const val SHOWN_ENTRIES = 3
private const val LONG_SWIM_METERS = 1200
private const val SHORT_SWIM_METERS = 800

// A tall screen: the heatmap card sits above the list and would push the rows out of view.
class HistoryScreenRobolectricTest : HistoryScreenRobolectricTestBase() {

  @Test
  fun historyScreen_showsEmptyState_whenNoEntriesRecorded() {
    show(FakeEntryRepository())

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.EMPTY_MESSAGE).assertIsDisplayed()
    composeTestRule.onNodeWithText("No entries yet").assertIsDisplayed()
    composeTestRule.onNodeWithText("Confirmed pool visits will show up here.").assertIsDisplayed()
    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_LIST).assertCountEquals(0)
  }

  @Test
  fun historyScreen_listsEntriesUnderWeekHeaders() {
    val thisWeekMorning = entryAt(today, hour = MORNING_HOUR)
    val thisWeekEvening = entryAt(today, hour = EVENING_HOUR)
    val older = entryAt(today.minusWeeks(WEEKS_BACK), hour = LATE_MORNING_HOUR)
    show(FakeEntryRepository(listOf(older, thisWeekMorning, thisWeekEvening)))

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.EMPTY_MESSAGE).assertCountEquals(0)
    composeTestRule
        .onAllNodesWithTag(HistoryScreenTestTags.WEEK_HEADER)
        .assertCountEquals(SHOWN_WEEKS)
    composeTestRule
        .onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)
        .assertCountEquals(SHOWN_ENTRIES)
    composeTestRule.onNodeWithText("This week").assertIsDisplayed()
    composeTestRule.onNodeWithText("2 visits").assertDoesNotExist()
    composeTestRule.onNodeWithText(timeLabel(thisWeekMorning)).assertIsDisplayed()
    composeTestRule.onNodeWithText(timeLabel(thisWeekEvening)).assertIsDisplayed()
    composeTestRule.onNodeWithText(timeLabel(older)).assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "en-rUS-w360dp-h1200dp")
  fun historyScreen_startsWeeksOnMonday_evenWithAUsLocale() {
    // A Sunday and the Monday after it: one week in the US (Sunday start), two on Monday start.
    val sunday = today.with(TemporalAdjusters.previous(DayOfWeek.SUNDAY)).minusWeeks(1)
    show(FakeEntryRepository(listOf(entryAt(sunday), entryAt(sunday.plusDays(1)))))

    composeTestRule
        .onAllNodesWithTag(HistoryScreenTestTags.WEEK_HEADER)
        .assertCountEquals(SHOWN_WEEKS)
  }

  @Test
  fun historyScreen_namesTheWeekBeforeThisOne_lastWeek() {
    show(FakeEntryRepository(listOf(entryAt(today.minusWeeks(1)))))

    composeTestRule.onNodeWithText("Last week").assertIsDisplayed()
  }

  @Test
  fun historyScreen_doesNotDelete_whenARowIsSwiped() {
    val entry = entryAt(today)
    val repository = FakeEntryRepository(listOf(entry))
    show(repository)

    composeTestRule
        .onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)
        .onFirst()
        .performTouchInput { swipeLeft() }
    composeTestRule.waitForIdle()

    assertEquals(listOf(entry), repository.storedEntries)
    composeTestRule.onAllNodesWithText("Delete this visit?").assertCountEquals(0)
    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun historyScreen_doesNotDelete_whenTheRowIsOnlyTapped() {
    val entry = entryAt(today)
    val repository = FakeEntryRepository(listOf(entry))
    show(repository)

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ENTRY_ITEM).performClick()

    assertEquals(listOf(entry), repository.storedEntries)
  }

  @Test
  fun historyScreen_showsNewEntry_whenRepositoryChangesAfterComposition() {
    val repository = FakeEntryRepository()
    show(repository)
    composeTestRule.onNodeWithTag(HistoryScreenTestTags.EMPTY_MESSAGE).assertIsDisplayed()

    runBlocking { repository.addEntry(entryAt(today)) }
    composeTestRule.waitForIdle()

    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun historyScreen_showsTheTime_whenNoDistanceWasLogged() {
    val unlogged = entryAt(today, hour = MORNING_HOUR)
    show(FakeEntryRepository(listOf(unlogged)))

    composeTestRule.onNodeWithText(timeLabel(unlogged)).assertIsDisplayed()
  }

  @Test
  fun historyScreen_leadsWithTheLoggedDistance_overTheTime() {
    val logged = entryAt(today, hour = MORNING_HOUR).copy(swimDistanceMeters = LONG_SWIM_METERS)
    val older =
        entryAt(today.minusDays(1), hour = LATE_MORNING_HOUR)
            .copy(swimDistanceMeters = SHORT_SWIM_METERS)
    show(FakeEntryRepository(listOf(logged, older)))

    composeTestRule.onNodeWithText("1.20 km").assertIsDisplayed()
    composeTestRule.onNodeWithText(timeLabel(logged)).assertIsDisplayed()
    composeTestRule.onNodeWithText("0.80 km").assertIsDisplayed()
    composeTestRule.onNodeWithText(timeLabel(older)).assertIsDisplayed()
  }

  @Test
  fun historyScreen_totalsTheWeeksDistance_inItsHeader() {
    val first = entryAt(today, hour = MORNING_HOUR).copy(swimDistanceMeters = LONG_SWIM_METERS)
    val second =
        entryAt(today.minusMonths(MONTHS_BACK), hour = LATE_MORNING_HOUR)
            .copy(swimDistanceMeters = SHORT_SWIM_METERS)
    show(FakeEntryRepository(listOf(first, second)))

    composeTestRule
        .onNode(
            hasTestTag(HistoryScreenTestTags.WEEK_HEADER) and hasAnyDescendant(hasText("1.2 km"))
        )
        .assertExists()
    composeTestRule
        .onNode(
            hasTestTag(HistoryScreenTestTags.WEEK_HEADER) and hasAnyDescendant(hasText("800 m"))
        )
        .assertExists()
  }

  @Test
  fun historyScreen_opensEntryDetails_whenEntryTapped() {
    val entry = entryAt(today)
    val repository = FakeEntryRepository(listOf(entry))
    val navigationActions = mockk<NavigationActions>(relaxed = true)
    show(repository, navigationActions)

    composeTestRule.onNodeWithText(timeLabel(entry)).performClick()

    verify(exactly = 1) { navigationActions.navigateToEntryDetails(entry.timestampEpochMilli) }
    assertEquals(listOf(entry), repository.storedEntries)
  }

  @Test
  fun historyScreen_ignoresEntryTap_whenNoNavigationActions() {
    val entry = entryAt(today)
    show(FakeEntryRepository(listOf(entry)))

    composeTestRule.onNodeWithText(timeLabel(entry)).performClick()

    composeTestRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun historyScreen_navigatesToTappedTab_whenBottomTabSelected() {
    val navigationActions = mockk<NavigationActions>(relaxed = true)
    show(FakeEntryRepository(), navigationActions)

    composeTestRule.onNodeWithTag(NavigationTestTags.HOME_TAB).performClick()
    composeTestRule.onNodeWithTag(NavigationTestTags.SUBSCRIPTION_TAB).performClick()

    verify(exactly = 1) { navigationActions.navigateTo(Screen.Home) }
    verify(exactly = 1) { navigationActions.navigateTo(Screen.Subscription) }
  }

  @Test
  fun historyScreen_ignoresTabTap_whenNoNavigationActions() {
    show(FakeEntryRepository())

    composeTestRule.onNodeWithTag(NavigationTestTags.HOME_TAB).performClick()

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.EMPTY_MESSAGE).assertIsDisplayed()
  }

  @Test
  fun historyViewModel_readsProviderRepository_whenCreatedWithDefaults() {
    val entry = entryAt(today)
    EntryRepositoryProvider.repository = FakeEntryRepository(listOf(entry))
    SubscriptionRepositoryProvider.repository = FakeSubscriptionRepository()
    try {
      assertEquals(listOf(entry), HistoryViewModel().entries.value)
    } finally {
      // The providers are lateinit singletons: un-initialise them so later tests are unaffected.
      EntryRepositoryProvider.repositoryOrNull = null
      SubscriptionRepositoryProvider.repositoryOrNull = null
    }
  }
}
