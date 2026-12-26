// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.state

import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeUiStateTest {

  // Saturday 21 Nov 2026.
  private val now = Instant.parse("2026-11-21T12:00:00Z")
  private val zone = ZoneOffset.UTC

  private fun entry(at: String, meters: Int? = null, pass: String? = null) =
      Entry(Instant.parse(at).toEpochMilli(), subscriptionId = pass, swimDistanceMeters = meters)

  private fun pass(expires: String? = null, maxEntries: Int? = null, added: String = "2026-03-01") =
      Subscription(
          id = "p",
          uri = "content://p",
          displayName = "Pool",
          addedAtEpochMilli = Instant.parse("${added}T00:00:00Z").toEpochMilli(),
          expiresAtEpochMilli = expires?.let { Instant.parse(it).toEpochMilli() },
          maxEntries = maxEntries,
      )

  private fun state(entries: List<Entry> = emptyList(), pass: Subscription? = null) =
      computeHomeUiState(entries, pass, "Sami", now, zone)

  private val swims =
      listOf(
          entry("2026-11-16T18:10:00Z", 1250),
          entry("2026-11-18T07:15:00Z", 1000),
          entry("2026-11-10T18:20:00Z", 750),
          entry("2026-10-20T10:00:00Z", 2000),
      )

  @Test
  fun initialState_isLoading() {
    assertTrue(HomeUiState().isLoading)
  }

  @Test
  fun noEntries_isEmptyAndNotLoading() {
    val state = state()

    assertFalse(state.isLoading)
    assertTrue(state.isEmpty)
    assertNull(state.lastSwim)
    assertNull(state.firstDistanceMonth)
    assertEquals(0, state.streakWeeks)
    assertEquals(0.0, state.lifetimeKm, 0.0)
    assertEquals("Sami", state.userName)
  }

  @Test
  fun week_marksDoneMissedTodayAndFutureDays() {
    val statuses = state(swims).week.map { it.status }

    assertEquals(
        listOf(
            DayStatus.Done,
            DayStatus.Missed,
            DayStatus.Done,
            DayStatus.Missed,
            DayStatus.Missed,
            DayStatus.Today,
            DayStatus.Future,
        ),
        statuses,
    )
    assertEquals(listOf(5), state(swims).week.indices.filter { state(swims).week[it].isToday })
  }

  @Test
  fun week_marksTodayDone_whenSwamToday() {
    val week = state(listOf(entry("2026-11-21T09:00:00Z"))).week

    assertEquals(DayStatus.Done, week[5].status)
    assertTrue(week[5].isToday)
  }

  @Test
  fun streak_countsConsecutiveWeeksWithASwim() {
    assertEquals(2, state(swims).streakWeeks)
  }

  @Test
  fun streak_endsLastWeek_whenNothingYetThisWeek() {
    val last = listOf(entry("2026-11-10T09:00:00Z"), entry("2026-11-03T09:00:00Z"))

    assertEquals(2, state(last).streakWeeks)
  }

  @Test
  fun streak_isZero_whenLastSwimWasWeeksAgo() {
    assertEquals(0, state(listOf(entry("2026-10-01T09:00:00Z"))).streakWeeks)
  }

  @Test
  fun distances_areSummedPerMonth_inKm() {
    val state = state(swims)

    assertEquals(3.0, state.monthKm, 0.0)
    assertEquals(2.0, state.previousMonthKm, 0.0)
    assertEquals(3.0, state.bestMonthKm, 0.0)
    assertEquals(5.0, state.lifetimeKm, 0.0)
    assertEquals(YearMonth.of(2026, 10), state.firstDistanceMonth)
  }

  @Test
  fun distances_ignoreSwimsWithoutALoggedDistance() {
    assertEquals(0.0, state(listOf(entry("2026-11-16T18:10:00Z"))).monthKm, 0.0)
  }

  /** Breaks if a swim without a distance can set the month the all-time card counts from. */
  @Test
  fun firstDistanceMonth_skipsAnEarlierSwimWithoutADistance() {
    val entries = listOf(entry("2026-09-02T10:00:00Z"), entry("2026-10-20T10:00:00Z", 2000))

    assertEquals(YearMonth.of(2026, 10), state(entries).firstDistanceMonth)
  }

  /** Breaks if the month is taken from the order of the history instead of the swim dates. */
  @Test
  fun firstDistanceMonth_isTheEarliest_whateverTheOrderOfTheHistory() {
    val entries =
        listOf(
            entry("2026-10-20T10:00:00Z", 2000),
            entry("2026-08-05T10:00:00Z", 500),
            entry("2026-11-10T18:20:00Z", 750),
        )

    assertEquals(YearMonth.of(2026, 8), state(entries).firstDistanceMonth)
  }

  /** Breaks if the all-time card shows a month although no distance was ever logged. */
  @Test
  fun firstDistanceMonth_isNull_whenNoSwimHasADistance() {
    val entries = listOf(entry("2026-10-20T10:00:00Z"), entry("2026-11-16T18:10:00Z"))

    assertNull(state(entries).firstDistanceMonth)
  }

  @Test
  fun lastSwimAndRecentSwims_areTheNewestFirst() {
    val state = state(swims)

    assertEquals(Instant.parse("2026-11-18T07:15:00Z"), state.lastSwim)
    assertEquals(
        listOf(1000, 1250, 750),
        state.recentSwims.map { it.distanceMeters },
    )
    assertFalse(state.isEmpty)
  }

  @Test
  fun pass_isNull_whenNoneIsActive() {
    assertNull(state(swims).pass)
  }

  @Test
  fun pass_withAFutureDate_countsMonthsAndDaysLeft() {
    val pass = state(pass = pass(expires = "2027-07-21T00:00:00Z")).pass!!

    assertEquals(PassKind.Dated, pass.kind)
    assertFalse(pass.isExpired)
    assertEquals(8, pass.monthsLeft)
    assertEquals(242L, pass.daysLeft)
    assertEquals("Pool", pass.name)
    assertTrue(pass.fractionLeft!! in 0f..1f)
  }

  @Test
  fun pass_expiringToday_isNotExpiredYet() {
    val pass = state(pass = pass(expires = "2026-11-21T08:00:00Z")).pass!!

    assertFalse(pass.isExpired)
    assertEquals(0L, pass.daysLeft)
  }

  @Test
  fun pass_pastItsDate_isExpiredWithNothingLeft() {
    val pass = state(pass = pass(expires = "2026-10-21T00:00:00Z")).pass!!

    assertTrue(pass.isExpired)
    assertNull(pass.daysLeft)
    assertNull(pass.monthsLeft)
    assertEquals(0f, pass.fractionLeft!!, 0f)
  }

  @Test
  fun pass_withEntries_countsTheOnesLeft() {
    val used = List(4) { entry("2026-11-1${it}T09:00:00Z", pass = "p") }

    val pass = state(used, pass(maxEntries = 10)).pass!!

    assertEquals(PassKind.Limited, pass.kind)
    assertEquals(6, pass.entriesLeft)
    assertEquals(0.6f, pass.fractionLeft!!, 0.001f)
    assertFalse(pass.isExpired)
  }

  @Test
  fun pass_withAllEntriesUsed_isExpired() {
    val used = List(2) { entry("2026-11-1${it}T09:00:00Z", pass = "p") }

    assertTrue(state(used, pass(maxEntries = 2)).pass!!.isExpired)
  }

  @Test
  fun pass_withNoEntriesAllowed_hasNothingLeft() {
    assertEquals(0f, state(pass = pass(maxEntries = 0)).pass!!.fractionLeft!!, 0f)
  }

  @Test
  fun pass_withoutExpiryOrLimit_isOpen() {
    val pass = state(pass = pass()).pass!!

    assertEquals(PassKind.Open, pass.kind)
    assertNull(pass.fractionLeft)
    assertEquals(java.time.LocalDate.of(2026, 3, 1), pass.addedDate)
  }
}
