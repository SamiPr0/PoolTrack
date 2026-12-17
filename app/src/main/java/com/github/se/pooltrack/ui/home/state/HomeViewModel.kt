package com.github.se.pooltrack.ui.home.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.se.pooltrack.model.auth.AuthRepository
import com.github.se.pooltrack.model.auth.AuthRepositoryProvider
import com.github.se.pooltrack.model.entry.EntryRepository
import com.github.se.pooltrack.model.entry.EntryRepositoryProvider
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.model.subscription.repository.SubscriptionRepository
import com.github.se.pooltrack.model.subscription.repository.SubscriptionRepositoryProvider
import java.time.Instant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home screen. Exposes exactly what the screen shows ([uiState]), plus when the
 * user last entered the pool (so Home can gray out "Show pass" during the reopen cooldown, same
 * rule the Subscription screen itself enforces).
 *
 * @property entryRepository The repository used to read the confirmed entries.
 * @property subscriptionRepository The repository used to read the passes.
 * @property authRepository The repository used to read who is signed in, for the greeting.
 */
class HomeViewModel(
    private val entryRepository: EntryRepository = EntryRepositoryProvider.repository,
    private val subscriptionRepository: SubscriptionRepository =
        SubscriptionRepositoryProvider.repository,
    authRepository: AuthRepository = AuthRepositoryProvider.repository,
) : ViewModel() {

  private val activeSubscription: StateFlow<Subscription?> =
      subscriptionRepository
          .getActiveSubscription()
          .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  /** The state of the screen; [HomeUiState.isLoading] until the entries are read. */
  val uiState: StateFlow<HomeUiState> =
      combine(
              entryRepository.getEntries(),
              subscriptionRepository.getActiveSubscription(),
              authRepository.getCurrentUser(),
          ) { entries, pass, user ->
            computeHomeUiState(entries, pass, user?.displayName?.trim()?.substringBefore(' '))
          }
          .stateIn(viewModelScope, SharingStarted.Eagerly, HomeUiState())

  val lastEntryTimestamp: StateFlow<Instant?> =
      entryRepository.getLastEntryTimestamp().stateIn(viewModelScope, SharingStarted.Eagerly, null)

  /**
   * Whether "Show pass" must first ask for the PDF: the active pass has none (a pass restored from
   * the backup never carries its file), so the Show pass screen would have nothing to show.
   */
  val needsPdf: Boolean
    get() = activeSubscription.value?.hasPdf == false

  /**
   * Attaches the PDF the user picked to the active pass, then calls [onAttached] so the screen can
   * open. Does nothing if the user cancelled the picker ([uri] is `null`) or no pass is active.
   */
  fun onPdfPicked(uri: String?, onAttached: () -> Unit) {
    val active = activeSubscription.value ?: return
    if (uri == null) return
    viewModelScope.launch {
      subscriptionRepository.attachPdf(active.id, uri)
      onAttached()
    }
  }
}
