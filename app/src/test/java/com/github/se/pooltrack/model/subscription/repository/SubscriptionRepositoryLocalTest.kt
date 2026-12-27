// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.subscription.repository

import android.content.Intent
import android.database.MatrixCursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.se.pooltrack.model.ResolverContext
import com.github.se.pooltrack.model.backup.FirebaseMocks
import com.github.se.pooltrack.model.productionPreferencesDataStore
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import io.mockk.verify
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.RuntimeEnvironment

private const val EXPIRES_AT = 9_000L
private const val MAX_ENTRIES = 10
private const val PRICE = 60.0
private const val NON_NAME_VALUE = 12L
private const val FIRST_ADDED_AT = 2_000L
private const val SECOND_ADDED_AT = 3_000L
private const val LAST_ADDED_AT = 4_000L

class SubscriptionRepositoryLocalTest : SubscriptionRepositoryLocalTestBase() {

  @Test
  fun getSubscriptions_isEmpty_whenNothingWasAdded() = runTest {
    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
  }

  @Test
  fun getActiveSubscription_isNull_whenNothingWasAdded() = runTest {
    assertNull(repository.getActiveSubscription().first())
  }

  @Test
  fun addSubscription_storesSubscriptionAndMakesItActive() = runTest {
    val before = System.currentTimeMillis()
    val added =
        repository.addSubscription(
            uri = pdfUri,
            expiresAtEpochMilli = EXPIRES_AT,
            maxEntries = MAX_ENTRIES,
            price = PRICE,
        )
    val after = System.currentTimeMillis()

    // The production code reads the system clock, so only its range can be asserted.
    assertTrue(added.addedAtEpochMilli in before..after)
    val expected =
        Subscription(
            id = added.id,
            uri = pdfUri,
            displayName = "pass.pdf",
            addedAtEpochMilli = added.addedAtEpochMilli,
            expiresAtEpochMilli = EXPIRES_AT,
            maxEntries = MAX_ENTRIES,
            price = PRICE,
        )
    assertEquals(expected, added)
    assertEquals(UUID.fromString(added.id).toString(), added.id)
    assertEquals(listOf(expected), repository.getSubscriptions().first())
    assertEquals(expected, repository.getActiveSubscription().first())
  }

  @Test
  fun addSubscription_leavesOptionalFieldsNull_whenNotGiven() = runTest {
    val added = repository.addSubscription(uri = pdfUri)

    assertNull(added.expiresAtEpochMilli)
    assertNull(added.maxEntries)
    assertNull(added.price)
  }

  @Test
  fun addSubscription_generatesDistinctIds_whenAddedTwice() = runTest {
    val first = repository.addSubscription(uri = pdfUri)
    val second = repository.addSubscription(uri = pdfUri)

    assertNotEquals(first.id, second.id)
  }

  @Test
  fun addSubscription_requestsPersistableReadPermission() = runTest {
    repository.addSubscription(uri = pdfUri)

    verify(exactly = 1) {
      resolver.takePersistableUriPermission(
          Uri.parse(pdfUri),
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }
  }

  @Test
  fun addSubscription_usesGenericName_whenProviderReturnsNoCursor() = runTest {
    answerCursor(null)

    assertEquals("Subscription", repository.addSubscription(uri = pdfUri).displayName)
  }

  @Test
  fun addSubscription_usesGenericName_whenCursorIsEmpty() = runTest {
    answerCursor(MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)))

    assertEquals("Subscription", repository.addSubscription(uri = pdfUri).displayName)
  }

  @Test
  fun addSubscription_usesGenericName_whenCursorHasNoDisplayNameColumn() = runTest {
    val cursor = MatrixCursor(arrayOf(OpenableColumns.SIZE))
    cursor.addRow(arrayOf<Any?>(NON_NAME_VALUE))
    answerCursor(cursor)

    assertEquals("Subscription", repository.addSubscription(uri = pdfUri).displayName)
  }

  @Test
  fun addSubscription_usesGenericName_whenDisplayNameIsNull() = runTest {
    answerDisplayName(null)

    assertEquals("Subscription", repository.addSubscription(uri = pdfUri).displayName)
  }

  @Test
  fun addSubscription_mirrorsFieldsWithoutUriToFirestore_whenSignedIn() = runTest {
    val added =
        repository.addSubscription(
            uri = pdfUri,
            expiresAtEpochMilli = EXPIRES_AT,
            maxEntries = null,
            price = PRICE,
        )

    verify(exactly = 1) { firebase.userDocument.collection("subscriptions") }
    verify(exactly = 1) { firebase.targetCollection.document(added.id) }
    verify(exactly = 1) {
      firebase.targetDocument.set(
          mapOf(
              "id" to added.id,
              "displayName" to "pass.pdf",
              "addedAtEpochMilli" to added.addedAtEpochMilli,
              "expiresAtEpochMilli" to EXPIRES_AT,
              "maxEntries" to null,
              "price" to PRICE,
          )
      )
    }
  }

  @Test
  fun addSubscription_stillStoresLocally_whenMirroringFails() = runTest {
    firebase.failWrites()

    val added = repository.addSubscription(uri = pdfUri)

    assertEquals(listOf(added), repository.getSubscriptions().first())
  }

  @Test
  fun addSubscription_doesNotMirror_whenSignedOut() = runTest {
    val signedOut = FirebaseMocks(uid = null)
    val signedOutRepository =
        SubscriptionRepositoryLocal(
            ResolverContext(RuntimeEnvironment.getApplication(), resolver),
            currentUid,
        )

    val added = signedOutRepository.addSubscription(uri = pdfUri)

    verify(exactly = 0) { signedOut.firestore.collection(any()) }
    assertEquals(listOf(added), signedOutRepository.getSubscriptions().first())
  }

  @Test
  fun getSubscriptions_sortsMostRecentlyAddedFirst() = runTest {
    val oldest = stored(id = "a", addedAt = FIRST_ADDED_AT)
    val newest = stored(id = "b", addedAt = LAST_ADDED_AT)
    val middle = stored(id = "c", addedAt = SECOND_ADDED_AT)
    productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).edit {
      it[stringPreferencesKey("subscriptions_json_user-1")] =
          Json.encodeToString(listOf(oldest, newest, middle))
    }

    assertEquals(listOf(newest, middle, oldest), repository.getSubscriptions().first())
  }

  @Test
  fun addSubscription_makesNewestTheActiveOne_whenSeveralAdded() = runTest {
    repository.addSubscription(uri = pdfUri)
    val second = repository.addSubscription(uri = pdfUri)

    assertEquals(second, repository.getActiveSubscription().first())
  }

  @Test
  fun setActiveSubscription_switchesActiveSubscription() = runTest {
    val first = repository.addSubscription(uri = pdfUri)
    repository.addSubscription(uri = pdfUri)

    repository.setActiveSubscription(first.id)

    assertEquals(first, repository.getActiveSubscription().first())
  }

  @Test
  fun getActiveSubscription_isNull_whenActiveIdMatchesNothing() = runTest {
    repository.addSubscription(uri = pdfUri)

    repository.setActiveSubscription("unknown")

    assertNull(repository.getActiveSubscription().first())
  }
}
