package com.github.se.pooltrack.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.entry.EntryRepository
import com.github.se.pooltrack.model.entry.EntryRepositoryProvider
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.SubscriptionRepository
import com.github.se.pooltrack.model.subscription.SubscriptionRepositoryProvider
import com.github.se.pooltrack.model.subscription.hasPdf
import java.time.Instant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home screen. Exposes stats derived from the confirmed entries, when the user
 * last entered the pool (so Home can gray out its "open subscription" shortcut during the reopen
 * cooldown, same rule the Subscription screen itself enforces), and money/expiration stats derived
 * from the subscriptions themselves.
 *
 * @property entryRepository The repository used to read the confirmed entries.
 * @property subscriptionRepository The repository used to read the subscriptions.
 */
class HomeViewModel(
    private val entryRepository: EntryRepository = EntryRepositoryProvider.repository,
    private val subscriptionRepository: SubscriptionRepository =
        SubscriptionRepositoryProvider.repository,
) : ViewModel() {

  val stats: StateFlow<HomeStats> =
      entryRepository
          .getEntries()
          .map { entries: List<Entry> -> computeHomeStats(entries) }
          .stateIn(viewModelScope, SharingStarted.Eagerly, computeHomeStats(emptyList()))

  val lastEntryTimestamp: StateFlow<Instant?> =
      entryRepository.getLastEntryTimestamp().stateIn(viewModelScope, SharingStarted.Eagerly, null)

  val activeSubscription: StateFlow<Subscription?> =
      subscriptionRepository
          .getActiveSubscription()
          .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  /** The sum of every recorded subscription price, ignoring those with no price recorded. */
  val totalSpent: StateFlow<Double> =
      subscriptionRepository
          .getSubscriptions()
          .map { subscriptions -> subscriptions.sumOf { it.price ?: 0.0 } }
          .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

  /** How many confirmed entries were recorded against the currently active subscription. */
  val activeSubscriptionUsedEntries: StateFlow<Int> =
      combine(entryRepository.getEntries(), activeSubscription) { entries, active ->
            if (active == null) 0 else entries.count { it.subscriptionId == active.id }
          }
          .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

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
