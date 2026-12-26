// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.state

import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.entry.timestamp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.model.subscription.expiresAt
import com.github.se.pooltrack.model.swim.METERS_PER_KM
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields

/** What one day of the week strip shows. */
enum class DayStatus {
  /** A day with a swim. */
  Done,
  /** Today, with no swim yet. */
  Today,
  /** A past day with no swim. */
  Missed,
  /** A day still to come. */
  Future,
}

/** One day of the current week (Monday first); [isToday] marks the one the label highlights. */
data class WeekDay(val status: DayStatus, val isToday: Boolean)

/** How a pass runs out. */
enum class PassKind {
  /** It expires on a date. */
  Dated,
  /** It has a fixed number of entries. */
  Limited,
  /** Neither. */
  Open,
}

/**
 * The active pass as the ticket and the banner show it.
 *
 * @property name The pass's label.
 * @property kind How it runs out.
 * @property isExpired Whether its date has passed, or all its entries are used.
 * @property daysLeft Whole days until it expires (0 on the last day), for a [PassKind.Dated] pass
 *   that has not expired.
 * @property monthsLeft Whole months until it expires, for the same pass.
 * @property expiryDate The day it expires, for a [PassKind.Dated] pass.
 * @property addedDate The day it was added.
 * @property entriesLeft The entries left, for a [PassKind.Limited] pass.
 * @property fractionLeft How much of the pass is left, from 0 to 1, or `null` if it never runs out.
 */
data class PassSummary(
    val name: String,
    val kind: PassKind,
    val isExpired: Boolean,
    val daysLeft: Long?,
    val monthsLeft: Int?,
    val expiryDate: LocalDate?,
    val addedDate: LocalDate,
    val entriesLeft: Int?,
    val fractionLeft: Float?,
)

/** One of the latest swims. [distanceMeters] is `null` while it is not logged. */
data class RecentSwim(val at: Instant, val distanceMeters: Int?)

/**
 * Everything the Home screen shows, and nothing it does not.
 *
 * @property isLoading Whether the entries have not been read yet.
 * @property userName The user's first name, or `null` if unknown.
 * @property lastSwim When the user last swam, or `null` if never.
 * @property week The days of the current week, Monday first.
 * @property streakWeeks Consecutive weeks with a swim, ending this week (or last week if there is
 *   none yet this week).
 * @property pass The active pass, or `null` if there is none.
 * @property monthKm The distance swum this month, in km.
 * @property previousMonthKm The distance swum last month, in km.
 * @property bestMonthKm The distance of the best month so far, in km.
 * @property lifetimeKm The distance swum in total, in km.
 * @property firstDistanceMonth The month of the first swim with a logged distance, or `null` if
 *   none.
 * @property recentSwims The latest swims, newest first.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String? = null,
    val lastSwim: Instant? = null,
    val week: List<WeekDay> = emptyList(),
    val streakWeeks: Int = 0,
    val pass: PassSummary? = null,
    val monthKm: Double = 0.0,
    val previousMonthKm: Double = 0.0,
    val bestMonthKm: Double = 0.0,
    val lifetimeKm: Double = 0.0,
    val firstDistanceMonth: YearMonth? = null,
    val recentSwims: List<RecentSwim> = emptyList(),
) {
  /** Whether the user never swam. */
  val isEmpty: Boolean
    get() = lastSwim == null
}

/** How many swims the Home list shows. */
const val RECENT_SWIM_COUNT = 3

/** Builds the [HomeUiState] for [entries] and [pass] as of [now], resolving days in [zone]. */
fun computeHomeUiState(
    entries: List<Entry>,
    pass: Subscription?,
    userName: String?,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): HomeUiState {
  val today = now.atZone(zone).toLocalDate()
  val monday = today.with(WeekFields.ISO.dayOfWeek(), 1L)
  val dated = entries.map { it to it.timestamp.atZone(zone).toLocalDate() }
  val swimDays = dated.map { it.second }.toSet()

  val week =
      (0L..6L).map { offset ->
        val day = monday.plusDays(offset)
        val status =
            when {
              day in swimDays -> DayStatus.Done
              day == today -> DayStatus.Today
              day.isBefore(today) -> DayStatus.Missed
              else -> DayStatus.Future
            }
        WeekDay(status, isToday = day == today)
      }

  val weeksWithSwims = swimDays.map { it.with(WeekFields.ISO.dayOfWeek(), 1L) }.toSet()
  var streakWeek = if (monday in weeksWithSwims) monday else monday.minusWeeks(1)
  var streak = 0
  while (streakWeek in weeksWithSwims) {
    streak++
    streakWeek = streakWeek.minusWeeks(1)
  }

  val kmPerMonth =
      dated
          .groupBy { YearMonth.from(it.second) }
          .mapValues { (_, swims) ->
            swims.sumOf { it.first.swimDistanceMeters ?: 0 } / METERS_PER_KM
          }
  val thisMonth = YearMonth.from(today)

  return HomeUiState(
      isLoading = false,
      userName = userName,
      lastSwim = entries.maxOfOrNull { it.timestampEpochMilli }?.let(Instant::ofEpochMilli),
      week = week,
      streakWeeks = streak,
      pass = pass?.let { summarize(it, entries, today, now, zone) },
      monthKm = kmPerMonth[thisMonth] ?: 0.0,
      previousMonthKm = kmPerMonth[thisMonth.minusMonths(1)] ?: 0.0,
      bestMonthKm = kmPerMonth.values.maxOrNull() ?: 0.0,
      lifetimeKm = kmPerMonth.values.sum(),
      firstDistanceMonth =
          dated
              .filter { it.first.swimDistanceMeters != null }
              .minOfOrNull { YearMonth.from(it.second) },
      recentSwims =
          entries
              .sortedByDescending { it.timestampEpochMilli }
              .take(RECENT_SWIM_COUNT)
              .map { RecentSwim(it.timestamp, it.swimDistanceMeters) },
  )
}

private fun summarize(
    pass: Subscription,
    entries: List<Entry>,
    today: LocalDate,
    now: Instant,
    zone: ZoneId,
): PassSummary {
  val added = pass.addedAt.atZone(zone).toLocalDate()
  val expires = pass.expiresAt
  val maxEntries = pass.maxEntries
  val used = entries.count { it.subscriptionId == pass.id }
  return when {
    expires != null -> {
      val expiry = expires.atZone(zone).toLocalDate()
      val expired = expires.isBefore(now) && expiry != today
      val daysLeft = if (expired) null else ChronoUnit.DAYS.between(today, expiry)
      val total = ChronoUnit.DAYS.between(added, expiry).coerceAtLeast(1)
      PassSummary(
          name = pass.displayName,
          kind = PassKind.Dated,
          isExpired = expired,
          daysLeft = daysLeft,
          monthsLeft = if (expired) null else Period.between(today, expiry).toTotalMonths().toInt(),
          expiryDate = expiry,
          addedDate = added,
          entriesLeft = null,
          fractionLeft =
              if (daysLeft == null) 0f else (daysLeft.toFloat() / total).coerceIn(0f, 1f),
      )
    }
    maxEntries != null -> {
      val left = (maxEntries - used).coerceAtLeast(0)
      PassSummary(
          name = pass.displayName,
          kind = PassKind.Limited,
          isExpired = left == 0,
          daysLeft = null,
          monthsLeft = null,
          expiryDate = null,
          addedDate = added,
          entriesLeft = left,
          fractionLeft = if (maxEntries > 0) left.toFloat() / maxEntries else 0f,
      )
    }
    else ->
        PassSummary(
            name = pass.displayName,
            kind = PassKind.Open,
            isExpired = false,
            daysLeft = null,
            monthsLeft = null,
            expiryDate = null,
            addedDate = added,
            entriesLeft = null,
            fractionLeft = null,
        )
  }
}
