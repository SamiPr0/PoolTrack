package com.github.se.pooltrack.model.subscription.repository

import com.github.se.pooltrack.model.store.MAX_EXPIRATION_EPOCH_MILLI
import com.github.se.pooltrack.model.store.MAX_ID_LENGTH
import com.github.se.pooltrack.model.store.MIN_EPOCH_MILLI
import com.github.se.pooltrack.model.store.StoredDocument
import com.github.se.pooltrack.model.store.decodeDocument
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.hasPdf

/** The collection subscriptions are stored in, in Firestore and in its backup. */
const val SUBSCRIPTIONS_COLLECTION = "subscriptions"

/** The collection holding the one settings document, and that document's id. */
const val SETTINGS_COLLECTION = "settings"
const val SETTINGS_DOCUMENT_ID = "state"

private const val ACTIVE_ID_FIELD = "activeSubscriptionId"

private const val PURCHASED_AT_FIELD = "purchasedAtEpochMilli"

/** The longest display name, in characters. */
const val MAX_DISPLAY_NAME_LENGTH = 500

/** The [name] the user typed for a pass, cut to the longest allowed one, or `null` if blank. */
internal fun chosenName(name: String?): String? =
    name?.trim()?.take(MAX_DISPLAY_NAME_LENGTH)?.ifEmpty { null }

/** The most entries a subscription may be good for. */
const val MAX_SUBSCRIPTION_ENTRIES = 100_000

/** The highest price a subscription may have. */
const val MAX_SUBSCRIPTION_PRICE = 100_000.0

private val SUBSCRIPTION_KEYS =
    setOf(
        "id",
        "displayName",
        "addedAtEpochMilli",
        "expiresAtEpochMilli",
        "maxEntries",
        "price",
    )

private val OPTIONAL_SUBSCRIPTION_KEYS = setOf(PURCHASED_AT_FIELD)

/**
 * The purchase date field, left out entirely when unknown: versions up to 2.0.0 reject a document
 * holding any field they don't know, so passes without one stay readable by them.
 */
internal fun purchaseDateField(purchasedAtEpochMilli: Long?): Map<String, Any?> =
    purchasedAtEpochMilli?.let { mapOf(PURCHASED_AT_FIELD to it) }.orEmpty()

/** The fields a subscription is stored with, which never include its PDF (see [PdfFiles]). */
fun Subscription.toDocument(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "displayName" to displayName,
        "addedAtEpochMilli" to addedAtEpochMilli,
        "expiresAtEpochMilli" to expiresAtEpochMilli,
        "maxEntries" to maxEntries,
        "price" to price,
    ) + purchaseDateField(purchasedAtEpochMilli)

/** The settings document that names the active subscription, or none for `null`. */
fun activeSubscriptionDocument(id: String?): Map<String, Any?> = mapOf(ACTIVE_ID_FIELD to id)

/**
 * Rebuilds the subscription stored as document [id], or `null` (and logs why) unless the document
 * is exactly what `firestore.rules` accepts. The PDF's `uri` was never stored (it only means
 * something on the device that picked it), so the result has none, see [hasPdf].
 */
fun subscriptionFromDocument(
    id: String,
    data: Map<String, Any?>,
    nowEpochMilli: Long = System.currentTimeMillis(),
): Subscription? =
    decodeDocument(SUBSCRIPTIONS_COLLECTION, data, nowEpochMilli) {
      keys(SUBSCRIPTION_KEYS, OPTIONAL_SUBSCRIPTION_KEYS)
      val subscription =
          Subscription(
              id = string("id", MAX_ID_LENGTH),
              uri = "",
              displayName = string("displayName", MAX_DISPLAY_NAME_LENGTH),
              addedAtEpochMilli = pastEpochMilli("addedAtEpochMilli"),
              expiresAtEpochMilli =
                  nullableLong("expiresAtEpochMilli", MIN_EPOCH_MILLI..MAX_EXPIRATION_EPOCH_MILLI),
              maxEntries = nullableInt("maxEntries", 1..MAX_SUBSCRIPTION_ENTRIES),
              price = nullableNumber("price", 0.0..MAX_SUBSCRIPTION_PRICE),
              purchasedAtEpochMilli = nullablePastEpochMilli(PURCHASED_AT_FIELD),
          )
      fail(subscription.id != id) { "the id field does not match the document id" }
      subscription
    }

/** Rebuilds a subscription from a mirrored backup [document], as [subscriptionFromDocument]. */
fun subscriptionFromBackup(document: StoredDocument): Subscription? =
    subscriptionFromDocument(document.id, document.data)

/** The settings document: which subscription is active, `null` for none. */
data class ActiveSubscriptionSetting(val subscriptionId: String?)

/**
 * Reads the settings document [id], or `null` (and logs why) unless it is exactly what
 * `firestore.rules` accepts. A valid document with no active subscription yields a setting whose
 * [ActiveSubscriptionSetting.subscriptionId] is `null`.
 */
fun activeSubscriptionFromDocument(
    id: String,
    data: Map<String, Any?>,
): ActiveSubscriptionSetting? =
    decodeDocument(SETTINGS_COLLECTION, data) {
      fail(id != SETTINGS_DOCUMENT_ID) {
        "the settings document must be called $SETTINGS_DOCUMENT_ID"
      }
      keys(setOf(ACTIVE_ID_FIELD))
      ActiveSubscriptionSetting(nullableString(ACTIVE_ID_FIELD, MAX_ID_LENGTH))
    }
