package com.github.se.pooltrack.ui.subscription.card

import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.subscription.passes.expiresAtEpochMilli
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PassFormattingTest {

  private lateinit var previousLocale: Locale
  private val now = Instant.parse("2026-11-21T12:00:00Z")
  private val zone = ZoneOffset.UTC
  private val base =
      Subscription(
          id = "p",
          uri = "content://pass",
          displayName = "Pass",
          addedAtEpochMilli = now.minus(Duration.ofDays(10)).toEpochMilli(),
      )

  @Before
  fun setUp() {
    previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.US)
  }

  @After
  fun tearDown() {
    Locale.setDefault(previousLocale)
  }

  private fun expiringIn(days: Long, addedDaysAgo: Long = 10): Subscription =
      base.copy(
          addedAtEpochMilli = now.minus(Duration.ofDays(addedDaysAgo)).toEpochMilli(),
          expiresAtEpochMilli = now.plus(Duration.ofDays(days)).toEpochMilli(),
      )

  @Test
  fun priceLabels_areNull_withoutAPrice() {
    assertNull(priceLabel(base))
    assertNull(pricePerEntryLabel(base))
    assertEquals("29.90", formatAmount(29.9))
  }

  @Test
  fun priceLabels_showThePrice_andThePricePerEntry() {
    val pass = base.copy(price = 20.0, maxEntries = 40)

    assertEquals("20.00", priceLabel(pass))
    assertEquals("0.50", pricePerEntryLabel(pass))
  }

  @Test
  fun addedLabel_usesTheDayMonthYearFormatOfTheDesign() {
    val pass = base.copy(addedAtEpochMilli = Instant.parse("2026-03-02T12:00:00Z").toEpochMilli())

    assertEquals("Added 2 Mar 2026", addedLabel(pass))
  }

  @Test
  fun validity_isNull_whenThePassNeverRunsOut() {
    assertNull(passValidity(base, usedCount = 3, now = now, zone = zone))
    assertNull(passValidity(base.copy(maxEntries = 0), usedCount = 0, now = now, zone = zone))
  }

  @Test
  fun validity_ofADatePass_countsMonthsThenDays() {
    val months = passValidity(expiringIn(240), 0, now, zone)!!
    val days = passValidity(expiringIn(59), 0, now, zone)!!
    val oneDay = passValidity(expiringIn(1), 0, now, zone)!!
    val today =
        passValidity(base.copy(expiresAtEpochMilli = now.toEpochMilli() + 1_000), 0, now, zone)!!

    assertEquals("8 months left", months.label)
    assertEquals("Valid until 19 Jul 2027", months.subtitle)
    assertEquals("59 days left", days.label)
    assertEquals("1 day left", oneDay.label)
    assertEquals("Expires today", today.label)
    assertFalse(months.isOver)
    assertEquals(DATE_BAR_SEGMENTS, months.segments)
  }

  @Test
  fun validity_ofADatePass_fillsTheBarWithTheShareOfTimeLeft() {
    // 10 days gone, 10 left: half of the 12 segments.
    assertEquals(6, passValidity(expiringIn(10), 0, now, zone)!!.filled)
    // Nothing gone yet: all of them.
    assertEquals(
        DATE_BAR_SEGMENTS,
        passValidity(expiringIn(30, addedDaysAgo = 0), 0, now, zone)!!.filled,
    )
    // Added after it expires (bad data): the bar keeps one segment while it still runs.
    val odd =
        base.copy(
            addedAtEpochMilli = now.plus(Duration.ofDays(5)).toEpochMilli(),
            expiresAtEpochMilli = now.plus(Duration.ofDays(2)).toEpochMilli(),
        )
    assertEquals(1, passValidity(odd, 0, now, zone)!!.filled)
  }

  @Test
  fun validity_ofAnExpiredPass_isOverWithAnEmptyBar() {
    val validity = passValidity(expiringIn(-3), 0, now, zone)!!

    assertEquals(EXPIRED_LABEL, validity.label)
    assertTrue(validity.subtitle.startsWith("Valid until "))
    assertTrue(validity.isOver)
    assertEquals(0, validity.filled)
  }

  @Test
  fun validity_ofAnEntryPass_countsEntriesLeft() {
    val pass = base.copy(maxEntries = 10)

    val validity = passValidity(pass, usedCount = 6, now = now, zone = zone)!!

    assertEquals("4 left", validity.label)
    assertEquals(ENTRY_PASS_LABEL, validity.subtitle)
    assertEquals(ENTRY_BAR_SEGMENTS, validity.segments)
    assertEquals(4, validity.filled)
    assertFalse(validity.isOver)
  }

  @Test
  fun validity_ofAnEntryPass_isOverWhenAllEntriesAreUsed_andNeverNegative() {
    val pass = base.copy(maxEntries = 10)

    val validity = passValidity(pass, usedCount = 12, now = now, zone = zone)!!

    assertEquals("0 left", validity.label)
    assertTrue(validity.isOver)
    assertEquals(0, validity.filled)
  }

  @Test
  fun deletionEntriesNote_saysTheSwimsStayInTheHistory() {
    assertEquals("Its swims stay in your history.", DELETION_ENTRIES_NOTE)
  }
}
