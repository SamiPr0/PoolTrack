package com.github.se.pooltrack.ui.entry

import android.text.format.DateFormat
import com.github.se.pooltrack.model.entry.timestamp
import com.github.se.pooltrack.model.swim.METERS_PER_KM
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** What the big number of the hero says: [value] and its [unit], with a [caption] under them. */
data class SwimAmount(val value: String, val unit: String?, val caption: String?)

private const val NOT_RECORDED = "Not recorded"
private const val MINUTES_UNIT = "min"
private const val KM_UNIT = "km"

/** The skeleton of the day line: the weekday, the day and the month. */
private const val DAY_SKELETON = "EEEEdMMMM"

/** The same with the year, for an entry of another year. */
private const val DAY_YEAR_SKELETON = "EEEEdMMMMy"

/**
 * The logged distance in kilometres ("1.25 km"), else the duration old entries have ("55 min"),
 * else "Not recorded" with nothing next to it.
 */
internal fun swimAmount(details: EntryDetails, locale: Locale): SwimAmount =
    when {
      details.entry.swimDistanceMeters != null ->
          SwimAmount(
              String.format(locale, "%.2f", details.entry.swimDistanceMeters / METERS_PER_KM),
              KM_UNIT,
              "swum",
          )
      details.swimDuration != null ->
          SwimAmount(details.swimDuration.toMinutes().toString(), MINUTES_UNIT, "in the water")
      else -> SwimAmount(NOT_RECORDED, unit = null, caption = null)
    }

/**
 * The line above the amount: "MONDAY 16 NOVEMBER · 19:10", with the year when it is not [today]'s.
 */
internal fun entryDateLine(
    details: EntryDetails,
    today: LocalDate,
    zone: ZoneId,
    locale: Locale,
): String {
  val moment = details.entry.timestamp.atZone(zone)
  val skeleton = if (moment.year == today.year) DAY_SKELETON else DAY_YEAR_SKELETON
  val day = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
  val time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
  return "${day.format(moment)} · ${time.format(moment)}".uppercase(locale)
}

/** "Unlimited pass", "Deleted subscription" or "None". */
internal fun subscriptionLabel(details: EntryDetails): String =
    details.subscription?.displayName
        ?: if (details.subscriptionDeleted) "Deleted subscription" else "None"

internal fun sincePreviousLabel(days: Long?): String =
    when (days) {
      null -> "First swim"
      0L -> "Same day"
      1L -> "1 day"
      else -> "$days days"
    }
