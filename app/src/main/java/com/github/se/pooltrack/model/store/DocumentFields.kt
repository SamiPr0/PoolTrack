package com.github.se.pooltrack.model.store

import android.util.Log

private const val TAG = "DocumentDecoding"

/** The earliest timestamp a document may hold: 2000-01-01T00:00:00Z. Mirrors `firestore.rules`. */
const val MIN_EPOCH_MILLI = 946_684_800_000L

/** The latest expiration a subscription may hold: 2100-01-01T00:00:00Z. */
const val MAX_EXPIRATION_EPOCH_MILLI = 4_102_444_800_000L

/** How far ahead of the current time a timestamp may be, for a device clock slightly ahead. */
const val CLOCK_SLACK_MILLIS = 86_400_000L

/** The longest id (document id, subscription id) a document may hold. */
const val MAX_ID_LENGTH = 64

/** Why a document was rejected. */
private class InvalidDocumentException(message: String) : IllegalArgumentException(message)

/**
 * Strict readers over the fields of one stored document. Every reader throws when the field is not
 * exactly what `firestore.rules` accepts (type, bounds), so a document is either fully valid or
 * rejected: nothing is ever coerced or defaulted. Use them through [decodeDocument].
 *
 * @param data The document's fields.
 * @param nowEpochMilli The current time, for the "not in the future" bound.
 */
class DocumentFields(private val data: Map<String, Any?>, private val nowEpochMilli: Long) {

  /** Requires every key of [required] and no key outside [required] and [optional]. */
  fun keys(required: Set<String>, optional: Set<String> = emptySet()) {
    val missing = required - data.keys
    fail(missing.isNotEmpty()) { "missing fields $missing" }
    val unknown = data.keys - required - optional
    fail(unknown.isNotEmpty()) { "unknown fields $unknown" }
  }

  /** A non-null string of 1..[maxLength] characters (code points, as `size()` counts in rules). */
  fun string(key: String, maxLength: Int): String {
    val value = data[key]
    fail(value !is String || value.codePointCount(0, value.length) !in 1..maxLength) {
      "$key must be 1..$maxLength chars"
    }
    return value as String
  }

  /** A string of 1..[maxLength] characters, or `null`. */
  fun nullableString(key: String, maxLength: Int): String? =
      if (data[key] == null) null else string(key, maxLength)

  /**
   * A timestamp from [MIN_EPOCH_MILLI] on that is not in the future (plus [CLOCK_SLACK_MILLIS]).
   */
  fun pastEpochMilli(key: String): Long =
      long(key, MIN_EPOCH_MILLI..(nowEpochMilli + CLOCK_SLACK_MILLIS))

  /** A timestamp as [pastEpochMilli] reads it, or `null`. */
  fun nullablePastEpochMilli(key: String): Long? =
      if (data[key] == null) null else pastEpochMilli(key)

  /** A whole number in [range], or `null`. */
  fun nullableLong(key: String, range: LongRange): Long? =
      if (data[key] == null) null else long(key, range)

  /** A whole number in [range], or `null`. */
  fun nullableInt(key: String, range: IntRange): Int? =
      nullableLong(key, range.first.toLong()..range.last.toLong())?.toInt()

  /** A number (whole or not) in [range], or `null`. */
  fun nullableNumber(key: String, range: ClosedFloatingPointRange<Double>): Double? {
    val value = data[key] ?: return null
    fail(value !is Number || value.toDouble() !in range) { "$key must be a number in $range" }
    return (value as Number).toDouble()
  }

  /** A boolean, [default] when the key is absent. */
  fun boolean(key: String, default: Boolean): Boolean {
    if (key !in data) return default
    fail(data[key] !is Boolean) { "$key must be a boolean" }
    return data[key] as Boolean
  }

  private fun long(key: String, range: LongRange): Long {
    val value = data[key]
    fail(!(value is Long || value is Int) || (value as Number).toLong() !in range) {
      "$key must be a whole number in $range"
    }
    return (value as Number).toLong()
  }

  /** Rejects the document with [message] when [rejected]. */
  fun fail(rejected: Boolean, message: () -> String) {
    if (rejected) throw InvalidDocumentException(message())
  }
}

/**
 * Decodes a document of [collection] with [decode], or returns `null` and logs why when it is not
 * valid. An invalid document is skipped, never repaired.
 */
fun <T> decodeDocument(
    collection: String,
    data: Map<String, Any?>,
    nowEpochMilli: Long = System.currentTimeMillis(),
    decode: DocumentFields.() -> T,
): T? =
    try {
      DocumentFields(data, nowEpochMilli).decode()
    } catch (e: InvalidDocumentException) {
      // Never the document id: it holds the time of a pool visit and the pass it used.
      Log.w(TAG, "Skipping an invalid $collection document: ${e.message}")
      null
    }
