package com.github.se.pooltrack.model.entry

import com.github.se.pooltrack.model.store.DocumentFields
import com.github.se.pooltrack.model.store.MAX_ID_LENGTH
import com.github.se.pooltrack.model.store.StoredDocument
import com.github.se.pooltrack.model.store.decodeDocument
import com.github.se.pooltrack.model.swim.MAX_SWIM_DISTANCE_METERS
import com.github.se.pooltrack.model.swim.MAX_SWIM_DURATION_MILLIS

/** The collection entries are stored in, in Firestore and in its backup. */
const val ENTRIES_COLLECTION = "entries"

private const val ID_SEPARATOR = "_"
private const val NO_SUBSCRIPTION = "none"

/** The names of an entry document's fields. */
const val TIMESTAMP_FIELD = "timestampEpochMilli"
const val SUBSCRIPTION_ID_FIELD = "subscriptionId"
const val SWIM_DURATION_FIELD = "swimDurationMillis"
const val SWIM_DISTANCE_FIELD = "swimDistanceMeters"
const val AWAITING_DISTANCE_FIELD = "awaitingDistance"

private val REQUIRED_KEYS = setOf(TIMESTAMP_FIELD, SUBSCRIPTION_ID_FIELD)
private val OPTIONAL_KEYS = setOf(SWIM_DURATION_FIELD, SWIM_DISTANCE_FIELD, AWAITING_DISTANCE_FIELD)

/**
 * The id of an entry's document. Entries have no id of their own (they are matched structurally,
 * see [isSameEntryAs]), so it is derived from the fields that identify one.
 */
val Entry.documentId: String
  get() = "$timestampEpochMilli$ID_SEPARATOR${subscriptionId ?: NO_SUBSCRIPTION}"

/** The fields an entry is stored with. Optional values are written as explicit `null`s. */
fun Entry.toDocument(): Map<String, Any?> =
    mapOf(
        TIMESTAMP_FIELD to timestampEpochMilli,
        SUBSCRIPTION_ID_FIELD to subscriptionId,
        SWIM_DURATION_FIELD to swimDurationMillis,
        SWIM_DISTANCE_FIELD to swimDistanceMeters,
        AWAITING_DISTANCE_FIELD to awaitingDistance,
    )

/**
 * Rebuilds the entry stored as document [id], or `null` (and logs why) unless the document is
 * exactly what `firestore.rules` accepts: see [DocumentFields].
 */
fun entryFromDocument(
    id: String,
    data: Map<String, Any?>,
    nowEpochMilli: Long = System.currentTimeMillis(),
): Entry? =
    decodeDocument(ENTRIES_COLLECTION, id, data, nowEpochMilli) {
      keys(REQUIRED_KEYS, OPTIONAL_KEYS)
      val entry =
          Entry(
              timestampEpochMilli = pastEpochMilli(TIMESTAMP_FIELD),
              subscriptionId = nullableString(SUBSCRIPTION_ID_FIELD, MAX_ID_LENGTH),
              swimDurationMillis = nullableLong(SWIM_DURATION_FIELD, 1L..MAX_SWIM_DURATION_MILLIS),
              swimDistanceMeters = nullableInt(SWIM_DISTANCE_FIELD, 1..MAX_SWIM_DISTANCE_METERS),
              awaitingDistance = boolean(AWAITING_DISTANCE_FIELD, default = false),
          )
      fail(entry.documentId != id) { "the id does not match the fields" }
      entry
    }

/**
 * Rebuilds an entry from a mirrored backup [document], as [entryFromDocument] does. Its
 * [Entry.awaitingDistance] is never restored: an old swim must not send the user back to the "log
 * your distance" screen.
 */
fun entryFromBackup(document: StoredDocument): Entry? =
    entryFromDocument(document.id, document.data)?.copy(awaitingDistance = false)
