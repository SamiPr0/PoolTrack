// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.entry

import com.github.se.pooltrack.model.backup.FirebaseMocks
import io.mockk.verify
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val LOGGED_METERS = 400

class EntryRepositoryLocalTest : EntryRepositoryLocalTestBase() {

  @Test
  fun getEntries_isEmpty_whenNothingWasRecorded() = runTest {
    assertEquals(emptyList<Entry>(), repository.getEntries().first())
  }

  @Test
  fun getLastEntryTimestamp_isNull_whenNothingWasRecorded() = runTest {
    assertNull(repository.getLastEntryTimestamp().first())
  }

  @Test
  fun addEntry_storesEntry_withItsSubscription() = runTest {
    repository.addEntry(oldest)

    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  @Test
  fun getEntries_sortsMostRecentFirst() = runTest {
    repository.addEntry(middle)
    repository.addEntry(newest)
    repository.addEntry(oldest)

    assertEquals(listOf(newest, middle, oldest), repository.getEntries().first())
  }

  @Test
  fun getLastEntryTimestamp_isTheNewestEntry_whenSeveralRecorded() = runTest {
    repository.addEntry(middle)
    repository.addEntry(newest)
    repository.addEntry(oldest)

    assertEquals(Instant.ofEpochMilli(NEWEST_AT), repository.getLastEntryTimestamp().first())
  }

  @Test
  fun addEntry_mirrorsEntryToFirestore_whenSignedIn() = runTest {
    repository.addEntry(oldest)

    verify(exactly = 1) { firebase.userDocument.collection("entries") }
    verify(exactly = 1) { firebase.targetCollection.document("1000_pass-a") }
    verify(exactly = 1) {
      firebase.targetDocument.set(
          mapOf(
              "timestampEpochMilli" to OLDEST_AT,
              "subscriptionId" to "pass-a",
              "swimDistanceMeters" to null,
              "awaitingDistance" to false,
          )
      )
    }
  }

  @Test
  fun addEntry_usesNoneInDocId_whenEntryHasNoSubscription() = runTest {
    repository.addEntry(middle)

    verify(exactly = 1) { firebase.targetCollection.document("2000_none") }
    verify(exactly = 1) {
      firebase.targetDocument.set(
          mapOf(
              "timestampEpochMilli" to MIDDLE_AT,
              "subscriptionId" to null,
              "swimDistanceMeters" to null,
              "awaitingDistance" to false,
          )
      )
    }
  }

  @Test
  fun addEntry_stillStoresLocally_whenMirroringFails() = runTest {
    firebase.failWrites()

    repository.addEntry(oldest)

    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  @Test
  fun addEntry_doesNotMirror_whenSignedOut() = runTest {
    val signedOut = FirebaseMocks(uid = null)

    repository.addEntry(oldest)

    verify(exactly = 0) { signedOut.firestore.collection(any()) }
    assertEquals(listOf(oldest), repository.getEntries().first())
  }

  @Test
  fun recordSwimDistance_onlyTouchesTheSignedInAccount() = runTest {
    repository.addEntry(oldest)
    currentUid.value = "user-2"
    repository.addEntry(oldest)

    repository.recordSwimDistance(oldest, LOGGED_METERS)

    currentUid.value = "user-1"
    assertEquals(listOf(oldest), repository.getEntries().first())
    currentUid.value = "user-2"
    assertEquals(
        listOf(oldest.copy(swimDistanceMeters = LOGGED_METERS)),
        repository.getEntries().first(),
    )
  }
}
