package com.github.se.pooltrack.ui.home.state

import com.github.se.pooltrack.model.auth.AuthUser
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()

  private val pass =
      Subscription(id = "a", uri = "content://a", displayName = "A", addedAtEpochMilli = 1L)
  private val entry = Entry(timestampEpochMilli = 1_000L, subscriptionId = "a")
  private val user =
      AuthUser(uid = "u", displayName = "Sami Kabbaj", email = "s@x.y", isAnonymous = false)

  private fun viewModel(
      entries: FakeEntryRepository = FakeEntryRepository(),
      subscriptions: FakeSubscriptionRepository = FakeSubscriptionRepository(),
      auth: FakeAuthRepository = FakeAuthRepository(user),
  ) = HomeViewModel(entries, subscriptions, auth)

  @Test
  fun uiState_isEmptyAndLoaded_whenNothingRecorded() {
    val state = viewModel().uiState.value

    assertFalse(state.isLoading)
    assertEquals(true, state.isEmpty)
    assertNull(state.pass)
  }

  @Test
  fun uiState_greetsByFirstName() {
    assertEquals("Sami", viewModel().uiState.value.userName)
  }

  @Test
  fun uiState_hasNoName_whenNobodyIsSignedIn() {
    assertNull(viewModel(auth = FakeAuthRepository()).uiState.value.userName)
  }

  @Test
  fun uiState_hasNoName_whenTheAccountHasNone() {
    val anonymous = FakeAuthRepository(FakeAuthRepository.ANONYMOUS_USER)

    assertNull(viewModel(auth = anonymous).uiState.value.userName)
  }

  @Test
  fun uiState_showsTheEntriesAndTheActivePass() {
    val state =
        viewModel(
                FakeEntryRepository(listOf(entry)),
                FakeSubscriptionRepository(listOf(pass), "a"),
            )
            .uiState
            .value

    assertEquals(Instant.ofEpochMilli(1_000L), state.lastSwim)
    assertEquals("A", state.pass?.name)
  }

  @Test
  fun uiState_updates_whenAnEntryIsRecorded() = runTest {
    val entries = FakeEntryRepository()
    val viewModel = viewModel(entries)

    entries.addEntry(entry)

    assertEquals(1, viewModel.uiState.value.recentSwims.size)
  }

  @Test
  fun lastEntryTimestamp_isMostRecentEntry_whenEntriesRecorded() {
    val newer = entry.copy(timestampEpochMilli = 3_000L)
    val viewModel = viewModel(FakeEntryRepository(listOf(newer, entry)))

    assertEquals(Instant.ofEpochMilli(3_000L), viewModel.lastEntryTimestamp.value)
  }

  @Test
  fun lastEntryTimestamp_isNull_whenNoEntriesRecorded() {
    assertNull(viewModel().lastEntryTimestamp.value)
  }
}
