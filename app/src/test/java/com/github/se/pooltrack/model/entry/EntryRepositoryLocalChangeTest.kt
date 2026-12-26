// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.entry

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.se.pooltrack.model.productionPreferencesDataStore
import io.mockk.verify
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FIRST_METERS = 600
private const val CORRECTED_METERS = 50
private const val MIRRORED_METERS = 800
private const val LATE_METERS = 1_200
private const val ADDED_METERS = 1_500

/** Deleting and updating entries, accounts and legacy data. */
class EntryRepositoryLocalChangeTest : EntryRepositoryLocalTestBase() {

  /** Breaks if deleting one entry removes another. */
  @Test
  fun deleteEntry_removesOnlyThatEntry() = runTest {
    repository.addEntry(oldest)
    repository.addEntry(middle)
    repository.addEntry(newest)

    repository.deleteEntry(middle)

    assertEquals(listOf(newest, oldest), repository.getEntries().first())
  }

  /** Breaks if entries with the same time but different passes are deleted together. */
  @Test
  fun deleteEntry_keepsEntryWithSameTimestampButOtherSubscription() = runTest {
    val sameTimeOtherPass = oldest.copy(subscriptionId = "pass-b")
    repository.addEntry(oldest)
    repository.addEntry(sameTimeOtherPass)

    repository.deleteEntry(oldest)

    assertEquals(listOf(sameTimeOtherPass), repository.getEntries().first())
  }

  /** Breaks if an entry cannot be deleted once its distance was recorded elsewhere. */
  @Test
  fun deleteEntry_removesTheEntry_evenFromAStaleSnapshotWithoutItsDistance() = runTest {
    repository.addEntry(oldest)
    repository.recordSwimDistance(oldest, FIRST_METERS)

    repository.deleteEntry(oldest)

    assertEquals(emptyList<Entry>(), repository.getEntries().first())
  }

  /** Breaks if a distance lands on another entry or leaves it awaiting one. */
  @Test
  fun recordSwimDistance_storesDistanceAndClearsTheMarker_onThatEntryOnly() = runTest {
    val waiting = newest.copy(awaitingDistance = true)
    repository.addEntry(oldest)
    repository.addEntry(waiting)

    repository.recordSwimDistance(waiting, LATE_METERS)

    assertEquals(
        listOf(newest.copy(swimDistanceMeters = LATE_METERS, awaitingDistance = false), oldest),
        repository.getEntries().first(),
    )
  }

  /** Breaks if a distance is lost when recorded from an outdated copy of the entry. */
  @Test
  fun recordSwimDistance_findsTheEntry_fromAStaleSnapshot() = runTest {
    val stored = oldest.copy(awaitingDistance = true)
    repository.addEntry(stored)

    repository.recordSwimDistance(oldest, CORRECTED_METERS)

    assertEquals(
        listOf(stored.copy(swimDistanceMeters = CORRECTED_METERS, awaitingDistance = false)),
        repository.getEntries().first(),
    )
  }

  /** Breaks if a recorded distance does not reach the backup. */
  @Test
  fun recordSwimDistance_mirrorsUpdatedEntryToFirestore() = runTest {
    repository.addEntry(oldest.copy(awaitingDistance = true))

    repository.recordSwimDistance(oldest, MIRRORED_METERS)

    verify(exactly = 1) {
      firebase.targetDocument.set(
          mapOf(
              "timestampEpochMilli" to OLDEST_AT,
              "subscriptionId" to "pass-a",
              "swimDistanceMeters" to MIRRORED_METERS,
              "awaitingDistance" to false,
          )
      )
    }
  }

  /** Breaks if a distance recorded late brings a cancelled entry back. */
  @Test
  fun recordSwimDistance_doesNothing_whenEntryWasCancelled() = runTest {
    repository.addEntry(oldest)
    repository.deleteEntry(oldest)

    repository.recordSwimDistance(oldest, MIRRORED_METERS)

    assertEquals(emptyList<Entry>(), repository.getEntries().first())
  }

  /** Breaks if old stored entries fail to load or get wrong default fields. */
  @Test
  fun getEntries_ignoresTheSwimTime_andDefaultsTheNewFields_forOldEntries() = runTest {
    productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).edit {
      it[stringPreferencesKey("entries_json_user-1")] =
          """[{"timestampEpochMilli":1000,"subscriptionId":"pass-a","swimDurationMillis":7}]"""
    }

    val entry = repository.getEntries().first().single()

    assertEquals(oldest, entry)
    assertNull(entry.swimDistanceMeters)
    assertFalse(entry.awaitingDistance)
  }

  /** Breaks if the awaiting marker or the distance is lost in storage. */
  @Test
  fun getEntries_keepsTheAwaitingMarkerAndDistance_acrossStorage() = runTest {
    val waiting = oldest.copy(awaitingDistance = true)
    repository.addEntry(waiting)
    repository.addEntry(newest.copy(swimDistanceMeters = ADDED_METERS))

    assertEquals(
        listOf(newest.copy(swimDistanceMeters = ADDED_METERS), waiting),
        repository.getEntries().first(),
    )
  }

  /** Breaks if a deleted entry stays in the backup. */
  @Test
  fun deleteEntry_removesMirroredDocument_whenSignedIn() = runTest {
    repository.addEntry(oldest)
    firebase.clearRecordedCalls()

    repository.deleteEntry(oldest)

    verify(exactly = 1) { firebase.userDocument.collection("entries") }
    verify(exactly = 1) { firebase.targetCollection.document("1000_pass-a") }
    verify(exactly = 1) { firebase.targetDocument.delete() }
  }

  /** Breaks if deleting an entry never recorded removes another. */
  @Test
  fun deleteEntry_isANoOp_whenEntryWasNeverRecorded() = runTest {
    repository.addEntry(oldest)

    repository.deleteEntry(newest)

    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  /** Breaks if one account sees the entries of another. */
  @Test
  fun getEntries_onlyShowsTheSignedInAccountsEntries() = runTest {
    repository.addEntry(oldest)

    currentUid.value = "user-2"
    assertEquals(emptyList<Entry>(), repository.getEntries().first())
    repository.addEntry(newest)
    assertEquals(listOf(newest), repository.getEntries().first())

    currentUid.value = "user-1"
    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  /** Breaks if deleting in one account removes another's entry. */
  @Test
  fun deleteEntry_leavesOtherAccountsEntriesUntouched() = runTest {
    repository.addEntry(oldest)
    currentUid.value = "user-2"
    repository.addEntry(oldest)

    repository.deleteEntry(oldest)

    assertEquals(emptyList<Entry>(), repository.getEntries().first())
    currentUid.value = "user-1"
    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  /** Breaks if entries are shown while nobody is signed in. */
  @Test
  fun getEntries_isEmpty_whenSignedOut() = runTest {
    repository.addEntry(oldest)

    currentUid.value = null

    assertEquals(emptyList<Entry>(), repository.getEntries().first())
  }

  /** Breaks if an entry is added while nobody is signed in. */
  @Test
  fun addEntry_fails_whenSignedOut() = runTest {
    currentUid.value = null

    val error = runCatching { repository.addEntry(oldest) }.exceptionOrNull()

    assertTrue(error is IllegalStateException)
  }

  /** Breaks if an entry is deleted while nobody is signed in. */
  @Test
  fun deleteEntry_fails_whenSignedOut() = runTest {
    currentUid.value = null

    val error = runCatching { repository.deleteEntry(oldest) }.exceptionOrNull()

    assertTrue(error is IllegalStateException)
  }

  /** Breaks if legacy JSON entries are lost, or claimed by a second account. */
  @Test
  fun getEntries_claimsLegacyJsonEntries_forFirstAccountOnly() = runTest {
    seedLegacy(LEGACY_JSON_KEY, Json.encodeToString(listOf(oldest, newest)))

    assertEquals(listOf(newest, oldest), repository.getEntries().first())

    currentUid.value = "user-2"
    assertEquals(emptyList<Entry>(), repository.getEntries().first())
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_JSON_KEY])
  }

  /** Breaks if legacy timestamp entries are lost or linked to a pass. */
  @Test
  fun getEntries_claimsLegacyTimestamps_withoutSubscription() = runTest {
    seedLegacy(LEGACY_TIMESTAMPS_KEY, "2026-09-01T10:00:00Z\n\n2026-09-02T11:30:00Z\n")

    assertEquals(
        listOf(
            Entry(timestampEpochMilli = Instant.parse("2026-09-02T11:30:00Z").toEpochMilli()),
            Entry(timestampEpochMilli = Instant.parse("2026-09-01T10:00:00Z").toEpochMilli()),
        ),
        repository.getEntries().first(),
    )
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_TIMESTAMPS_KEY])
  }

  /** Breaks if adding an entry drops the legacy entries not yet claimed. */
  @Test
  fun addEntry_keepsLegacyEntries_whenClaimingThem() = runTest {
    seedLegacy(LEGACY_TIMESTAMPS_KEY, "2026-09-01T10:00:00Z")
    val legacy = Entry(timestampEpochMilli = Instant.parse("2026-09-01T10:00:00Z").toEpochMilli())

    repository.addEntry(newest)

    assertEquals(
        listOf(legacy, newest).sortedByDescending { it.timestampEpochMilli },
        repository.getEntries().first(),
    )
  }

  /** Breaks if a legacy entry cannot be deleted or comes back. */
  @Test
  fun deleteEntry_claimsLegacyEntriesBeforeDeleting() = runTest {
    seedLegacy(LEGACY_TIMESTAMPS_KEY, "2026-09-01T10:00:00Z")
    val legacy = Entry(timestampEpochMilli = Instant.parse("2026-09-01T10:00:00Z").toEpochMilli())

    repository.deleteEntry(legacy)

    assertEquals(emptyList<Entry>(), repository.getEntries().first())
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_TIMESTAMPS_KEY])
  }

  /** Breaks if legacy data is mixed into an account that already has entries. */
  @Test
  fun getEntries_dropsLegacyEntries_whenAccountAlreadyHasItsOwn() = runTest {
    repository.addEntry(newest)
    seedLegacy(LEGACY_JSON_KEY, Json.encodeToString(listOf(oldest)))

    assertEquals(listOf(newest), repository.getEntries().first())
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_JSON_KEY])
  }
}
