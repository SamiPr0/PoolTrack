package com.github.se.pooltrack.model.subscription.repository

import com.github.se.pooltrack.model.store.DocumentStore
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.model.subscription.pdf.PdfFiles
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Keeps the subscriptions in the [DocumentStore], so they follow the account to any device and stay
 * readable and writable offline. Only the PDF stays on the device, in [pdfFiles].
 */
class SubscriptionRepositoryFirestore(
    private val store: DocumentStore,
    private val pdfFiles: PdfFiles,
) : SubscriptionRepository {

  override fun getSubscriptions(): Flow<List<Subscription>> =
      combine(store.observe(SUBSCRIPTIONS_COLLECTION), pdfFiles.uris) { documents, uris ->
        documents
            .mapNotNull { document ->
              subscriptionFromDocument(document.id, document.data)
                  ?.copy(uri = uris[document.id].orEmpty())
            }
            .sortedByDescending { it.addedAtEpochMilli }
      }

  override fun getActiveSubscription(): Flow<Subscription?> =
      combine(getSubscriptions(), activeId()) { subscriptions, id ->
        val chosen = subscriptions.find { it.id == id }
        // A restored pass has no PDF, so while the user has another pass that does, prefer it:
        // Home can then show a pass right away instead of asking for the file first.
        if (chosen != null && !chosen.hasPdf) subscriptions.firstOrNull { it.hasPdf } ?: chosen
        else chosen
      }

  override suspend fun addSubscription(
      uri: String,
      expiresAtEpochMilli: Long?,
      maxEntries: Int?,
      price: Double?,
      name: String?,
      purchasedAtEpochMilli: Long?,
  ): Subscription {
    pdfFiles.keepReadable(uri)
    val subscription =
        Subscription(
            id = UUID.randomUUID().toString(),
            uri = uri,
            displayName = chosenName(name) ?: pdfFiles.displayNameOf(uri),
            addedAtEpochMilli = System.currentTimeMillis(),
            expiresAtEpochMilli = expiresAtEpochMilli,
            maxEntries = maxEntries,
            price = price,
            purchasedAtEpochMilli = purchasedAtEpochMilli,
        )
    pdfFiles.save(subscription.id, uri)
    store.set(SUBSCRIPTIONS_COLLECTION, subscription.id, subscription.toDocument())
    setActiveSubscription(subscription.id)
    return subscription
  }

  override suspend fun updateSubscription(
      id: String,
      displayName: String,
      expiresAtEpochMilli: Long?,
      maxEntries: Int?,
      price: Double?,
      purchasedAtEpochMilli: Long?,
  ) {
    store.update(
        SUBSCRIPTIONS_COLLECTION,
        id,
        mapOf(
            "displayName" to displayName,
            "expiresAtEpochMilli" to expiresAtEpochMilli,
            "maxEntries" to maxEntries,
            "price" to price,
        ) + purchaseDateField(purchasedAtEpochMilli),
    )
  }

  override suspend fun attachPdf(id: String, uri: String) {
    pdfFiles.keepReadable(uri)
    pdfFiles.save(id, uri)
  }

  override suspend fun setActiveSubscription(id: String) {
    store.set(SETTINGS_COLLECTION, SETTINGS_DOCUMENT_ID, activeSubscriptionDocument(id))
  }

  override suspend fun deleteSubscription(id: String) {
    val wasActive = activeId().first() == id
    store.delete(SUBSCRIPTIONS_COLLECTION, id)
    pdfFiles.remove(id)
    if (wasActive)
        store.set(SETTINGS_COLLECTION, SETTINGS_DOCUMENT_ID, activeSubscriptionDocument(null))
  }

  /** Emits the id of the active subscription, or `null` if none is. */
  private fun activeId(): Flow<String?> =
      store.observe(SETTINGS_COLLECTION).map { documents ->
        documents
            .find { it.id == SETTINGS_DOCUMENT_ID }
            ?.let { activeSubscriptionFromDocument(it.id, it.data)?.subscriptionId }
      }
}
