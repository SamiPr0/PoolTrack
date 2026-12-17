package com.github.se.pooltrack.ui.subscription.card

import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.model.subscription.daysUntilExpiration
import com.github.se.pooltrack.model.subscription.expiresAt
import com.github.se.pooltrack.model.subscription.pricePerEntry
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

/** What an expired pass says in place of the time left. */
internal const val EXPIRED_LABEL = "Expired"

/** The line under the name of an entry-limited pass. */
internal const val ENTRY_PASS_LABEL = "Entry pass"

/** Segments of the validity bar of a date-limited pass. */
internal const val DATE_BAR_SEGMENTS = 12

/** Segments of the validity bar of an entry-limited pass. */
internal const val ENTRY_BAR_SEGMENTS = 10

/** From this many days on, the time left is told in months instead of days. */
private const val DAYS_PER_MONTH = 30
private const val MONTHS_FROM_DAYS = 60

// Built fresh on every call rather than cached as a val, so a locale change while the app is
// running (without a process restart) is picked up instead of baked in at class-init time.
/** The date format of the Figma file: "21 Jul 2026". */
internal fun addedDateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()).withZone(ZoneId.systemDefault())

internal fun formatAmount(amount: Double): String =
    String.format(Locale.getDefault(), "%.2f", amount)

/** "29.90", or `null` if no price was recorded. */
internal fun priceLabel(subscription: Subscription): String? =
    subscription.price?.let { formatAmount(it) }

/** "0.50", derived from price and the entry-count limit, or `null` if not computable. */
internal fun pricePerEntryLabel(subscription: Subscription): String? =
    subscription.pricePerEntry?.let { formatAmount(it) }

/** "Added 12 Dec 2026": the start of the footer of a wallet card. */
internal fun addedLabel(subscription: Subscription): String =
    "Added ${addedDateFormatter().format(subscription.addedAt)}"

/**
 * How much of a pass is left, for the label and the segmented bar of a wallet card.
 *
 * @property subtitle "Valid until 21 Jul 2027" or "Entry pass": the line under the name.
 * @property label "8 months left", "4 left", "Expired", ...
 * @property segments how many segments the bar has.
 * @property filled how many of them are still filled.
 * @property isOver whether the pass can no longer be used (expired or all entries used).
 */
internal data class PassValidity(
    val subtitle: String,
    val label: String,
    val segments: Int,
    val filled: Int,
    val isOver: Boolean,
)

/**
 * The [PassValidity] of [subscription], or `null` if it never runs out. [usedCount] is how many
 * confirmed entries were recorded against it, to turn an entry limit into how many are left.
 */
internal fun passValidity(
    subscription: Subscription,
    usedCount: Int,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): PassValidity? {
  subscription.expiresAt?.let { expiresAt ->
    val subtitle = "Valid until ${addedDateFormatter().format(expiresAt)}"
    if (!expiresAt.isAfter(now)) {
      return PassValidity(subtitle, EXPIRED_LABEL, DATE_BAR_SEGMENTS, 0, true)
    }
    val days = subscription.daysUntilExpiration(now, zone) ?: 0
    val label =
        when {
          days >= MONTHS_FROM_DAYS -> "${days / DAYS_PER_MONTH} months left"
          days > 1 -> "$days days left"
          days == 1L -> "1 day left"
          else -> "Expires today"
        }
    val total = Duration.between(subscription.addedAt, expiresAt).toMillis()
    val left = Duration.between(now, expiresAt).toMillis()
    val fraction = if (total <= 0) 0.0 else (left.toDouble() / total).coerceIn(0.0, 1.0)
    val filled = ceil(fraction * DATE_BAR_SEGMENTS).toInt().coerceIn(1, DATE_BAR_SEGMENTS)
    return PassValidity(subtitle, label, DATE_BAR_SEGMENTS, filled, false)
  }
  subscription.maxEntries
      ?.takeIf { it > 0 }
      ?.let { maxEntries ->
        val remaining = (maxEntries - usedCount).coerceIn(0, maxEntries)
        val filled = ceil(remaining.toDouble() / maxEntries * ENTRY_BAR_SEGMENTS).toInt()
        return PassValidity(
            ENTRY_PASS_LABEL,
            "$remaining left",
            ENTRY_BAR_SEGMENTS,
            filled,
            remaining == 0,
        )
      }
  return null
}

/** Tells the user that deleting a subscription leaves the entries made with it in the history. */
internal const val DELETION_ENTRIES_NOTE = "Its swims stay in your history."
