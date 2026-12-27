// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.history

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverviewTestTags
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

internal const val NOON_HOUR = 12

/** What [HistoryScreenRobolectricTest] and [HistoryScreenActionsTest] share. */
@Config(qualifiers = "w360dp-h1200dp")
@RunWith(RobolectricTestRunner::class)
abstract class HistoryScreenRobolectricTestBase {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()
  @get:Rule val composeTestRule = createComposeRule()

  protected val zone = ZoneId.systemDefault()
  protected val today = LocalDate.now(zone)

  protected fun entryAt(day: LocalDate, hour: Int = NOON_HOUR, minute: Int = 0) =
      Entry(
          timestampEpochMilli = day.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli(),
          subscriptionId = "sub-1",
      )

  protected fun show(
      repository: FakeEntryRepository,
      navigationActions: NavigationActions? = null,
  ) {
    val viewModel = HistoryViewModel(repository, FakeSubscriptionRepository())
    composeTestRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestViewModelOwner()) {
        HistoryScreen(viewModel, navigationActions)
      }
    }
  }

  /** Gives the header's AccountButton an AccountViewModel on a fake, not on Firebase. */
  protected class TestViewModelOwner : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore = ViewModelStore()
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        AccountViewModel(FakeAuthRepository(initialUser = FakeAuthRepository.GOOGLE_USER))
      }
    }
    override val defaultViewModelCreationExtras: CreationExtras = CreationExtras.Empty
  }

  protected fun timeLabel(entry: Entry): String =
      DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
          .withLocale(Locale.getDefault())
          .withZone(zone)
          .format(Instant.ofEpochMilli(entry.timestampEpochMilli))

  protected fun addYesterdayAtNoon() {
    composeTestRule.onNodeWithTag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON).performClick()
    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).performClick()
    composeTestRule.onNodeWithTag(AddPastEntrySheetTestTags.ADD_BUTTON).performClick()
    composeTestRule.waitForIdle()
  }

  protected val expiredPass =
      Subscription(
          id = "pass",
          uri = "content://pass",
          displayName = "pass",
          addedAtEpochMilli = System.currentTimeMillis(),
          expiresAtEpochMilli = Instant.now().minus(Duration.ofDays(1)).toEpochMilli(),
      )

  protected fun expandCalendar() {
    composeTestRule.onNodeWithTag(HistoryOverviewTestTags.TOGGLE).performClick()
    composeTestRule.waitForIdle()
  }
}
