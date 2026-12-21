package com.github.se.pooltrack.ui.entry

import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EntryDetailsFormatTest {

  private val locale = Locale.UK
  private val zone = ZoneOffset.UTC
  private val today = LocalDate.of(2026, 11, 21)

  private fun details(
      entry: Entry = Entry(millisOf(LocalDateTime.of(2026, 11, 16, 19, 10))),
      duration: Duration? = null,
      subscription: Subscription? = null,
      deleted: Boolean = false,
  ) =
      EntryDetails(
          entry = entry,
          swimDuration = duration,
          subscription = subscription,
          costOfEntry = null,
          daysSincePreviousSwim = null,
          subscriptionDeleted = deleted,
      )

  private fun millisOf(time: LocalDateTime) = time.toInstant(zone).toEpochMilli()

  @Test
  fun swimAmount_isTheDistanceInKilometres_whenLogged() {
    val logged = details(Entry(0L, swimDistanceMeters = 1250))

    assertEquals(SwimAmount("1.25", "km", "swum"), swimAmount(logged, locale))
  }

  @Test
  fun swimAmount_isTheDurationInMinutes_forAnOldEntry() {
    val old = details(duration = Duration.ofMinutes(72))

    assertEquals(SwimAmount("72", "min", "in the water"), swimAmount(old, locale))
  }

  @Test
  fun swimAmount_saysNotRecorded_withNoUnitOrCaption() {
    assertEquals(SwimAmount("Not recorded", null, null), swimAmount(details(), locale))
  }

  @Test
  fun entryDateLine_isUppercase_withTheDayAndTheTime() {
    val line = entryDateLine(details(), today, zone, locale)

    assertEquals(line.uppercase(locale), line)
    listOf("MONDAY", "16", "NOVEMBER", "19:10").forEach { assertTrue(line, line.contains(it)) }
    assertTrue(line, !line.contains("2026"))
  }

  @Test
  fun entryDateLine_addsTheYear_forAnEntryOfAnotherYear() {
    val old = details(Entry(millisOf(LocalDateTime.of(2025, 3, 14, 10, 30))))

    assertTrue(entryDateLine(old, today, zone, locale).contains("2025"))
  }

  @Test
  fun subscriptionLabel_isThePassName_elseDeleted_elseNone() {
    val pass = Subscription(id = "s", uri = "", displayName = "Pool 10x", addedAtEpochMilli = 0L)

    assertEquals("Pool 10x", subscriptionLabel(details(subscription = pass)))
    assertEquals("Deleted subscription", subscriptionLabel(details(deleted = true)))
    assertEquals("None", subscriptionLabel(details()))
  }

  @Test
  fun sincePreviousLabel_wordsTheGap() {
    assertEquals("First swim", sincePreviousLabel(null))
    assertEquals("Same day", sincePreviousLabel(0L))
    assertEquals("1 day", sincePreviousLabel(1L))
    assertEquals("12 days", sincePreviousLabel(12L))
  }
}
