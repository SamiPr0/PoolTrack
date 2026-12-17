package com.github.se.pooltrack.model.entry

import android.util.Log
import com.github.se.pooltrack.model.store.StoredDocument
import com.github.se.pooltrack.model.swim.MAX_SWIM_DISTANCE_METERS
import com.github.se.pooltrack.model.swim.MAX_SWIM_DURATION_MILLIS
import com.github.se.pooltrack.utils.T0
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class EntryDocumentTest {

  private val now = T0 + 1_000_000L
  private val entry =
      Entry(
          timestampEpochMilli = T0,
          subscriptionId = "pass-a",
          swimDurationMillis = 60_000L,
          swimDistanceMeters = 750,
          awaitingDistance = true,
      )
  private val id = entry.documentId

  @Before
  fun setUp() {
    mockkStatic(Log::class)
    every { Log.w(any<String>(), any<String>()) } returns 0
  }

  @After fun tearDown() = unmockkAll()

  private fun decode(data: Map<String, Any?>, id: String = this.id) =
      entryFromDocument(id, data, now)

  @Test
  fun documentId_isDerivedFromTheIdentifyingFields() {
    assertEquals("${T0}_pass-a", entry.documentId)
    assertEquals("${T0}_none", entry.copy(subscriptionId = null).documentId)
  }

  @Test
  fun entryFromDocument_roundTripsWhatWasStored() {
    assertEquals(entry, decode(entry.toDocument()))
  }

  @Test
  fun entryFromDocument_acceptsAnEntryWithoutItsOptionalKeys() {
    val data = mapOf("timestampEpochMilli" to T0, "subscriptionId" to null)

    assertEquals(Entry(timestampEpochMilli = T0), decode(data, "${T0}_none"))
  }

  @Test
  fun entryFromDocument_acceptsTheLimits() {
    val atLimits =
        entry.copy(
            swimDurationMillis = MAX_SWIM_DURATION_MILLIS,
            swimDistanceMeters = MAX_SWIM_DISTANCE_METERS,
        )

    assertEquals(atLimits, decode(atLimits.toDocument()))
  }

  @Test
  fun entryFromDocument_rejectsAMissingRequiredKey() {
    assertNull(decode(entry.toDocument() - "subscriptionId"))
    assertNull(decode(entry.toDocument() - "timestampEpochMilli"))
  }

  @Test
  fun entryFromDocument_rejectsAnUnknownField() {
    assertNull(decode(entry.toDocument() + ("extra" to 1)))
  }

  @Test
  fun entryFromDocument_rejectsAnIdThatDoesNotMatchTheFields() {
    assertNull(decode(entry.toDocument(), id = "other"))
  }

  @Test
  fun entryFromDocument_rejectsTimestampsOutOfRange() {
    for (timestamp in listOf(0L, 946_684_799_999L, now + 2 * 86_400_000L)) {
      val data = entry.toDocument() + ("timestampEpochMilli" to timestamp)
      assertNull(decode(data, "${timestamp}_pass-a"))
    }
  }

  @Test
  fun entryFromDocument_rejectsWrongTypedOptionalFields() {
    assertNull(decode(entry.toDocument() + ("swimDistanceMeters" to "750")))
    assertNull(decode(entry.toDocument() + ("swimDurationMillis" to 1.5)))
    assertNull(decode(entry.toDocument() + ("awaitingDistance" to "yes")))
    assertNull(decode(entry.toDocument() + ("subscriptionId" to 3), id = "${T0}_3"))
  }

  @Test
  fun entryFromDocument_rejectsOutOfRangeSwimValues() {
    assertNull(decode(entry.toDocument() + ("swimDistanceMeters" to 0)))
    assertNull(decode(entry.toDocument() + ("swimDistanceMeters" to MAX_SWIM_DISTANCE_METERS + 1)))
    assertNull(decode(entry.toDocument() + ("swimDurationMillis" to 0L)))
    assertNull(decode(entry.toDocument() + ("swimDurationMillis" to MAX_SWIM_DURATION_MILLIS + 1)))
  }

  @Test
  fun entryFromDocument_rejectsATooLongSubscriptionId() {
    val long = "x".repeat(65)

    assertNull(decode(entry.toDocument() + ("subscriptionId" to long), id = "${T0}_$long"))
  }

  @Test
  fun entryFromBackup_neverRestoresAwaitingADistance() {
    val restored = entryFromBackup(StoredDocument(id, entry.toDocument()))

    assertEquals(entry.copy(awaitingDistance = false), restored)
  }

  @Test
  fun entryFromBackup_isNull_forAnInvalidDocument() {
    assertNull(
        entryFromBackup(StoredDocument(id, entry.toDocument() + ("swimDistanceMeters" to -1)))
    )
  }
}
