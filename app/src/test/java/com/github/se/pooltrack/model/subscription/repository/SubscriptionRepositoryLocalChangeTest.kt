package com.github.se.pooltrack.model.subscription.repository

import android.net.Uri
import com.github.se.pooltrack.model.productionPreferencesDataStore
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FIRST_EXPIRY = 9_000L
private const val NEW_EXPIRY = 7_000L
private const val ADDED_ENTRIES = 5
private const val ADDED_PRICE = 12.5
private const val EDITED_ENTRIES = 10
private const val EDITED_PRICE = 60.0
private const val LEGACY_ADDED_AT = 2_000L
private const val BOUGHT_AT = 1_000L
private const val REBOUGHT_AT = 2_000L

/** Updating and deleting, accounts, legacy data and attached PDFs. */
class SubscriptionRepositoryLocalChangeTest : SubscriptionRepositoryLocalTestBase() {

  @Test
  fun updateSubscription_changesOnlyEditableFields_andKeepsActiveness() = runTest {
    val first = repository.addSubscription(uri = pdfUri, expiresAtEpochMilli = FIRST_EXPIRY)
    val second = repository.addSubscription(uri = pdfUri)

    repository.updateSubscription(
        id = first.id,
        displayName = "Renamed",
        expiresAtEpochMilli = null,
        maxEntries = ADDED_ENTRIES,
        price = ADDED_PRICE,
    )

    val expected =
        first.copy(
            displayName = "Renamed",
            expiresAtEpochMilli = null,
            maxEntries = ADDED_ENTRIES,
            price = ADDED_PRICE,
        )
    assertEquals(listOf(second, expected), repository.getSubscriptions().first())
    assertEquals(second, repository.getActiveSubscription().first())
  }

  @Test
  fun updateSubscription_updatesActiveSubscription_whenEditingTheActiveOne() = runTest {
    val only = repository.addSubscription(uri = pdfUri)

    repository.updateSubscription(only.id, "New name", NEW_EXPIRY, null, null)

    assertEquals(
        only.copy(displayName = "New name", expiresAtEpochMilli = NEW_EXPIRY),
        repository.getActiveSubscription().first(),
    )
  }

  @Test
  fun updateSubscription_mirrorsUpdatedFieldsToFirestore() = runTest {
    val added = repository.addSubscription(uri = pdfUri)
    firebase.clearRecordedCalls()

    repository.updateSubscription(added.id, "Renamed", null, EDITED_ENTRIES, EDITED_PRICE)

    verify(exactly = 1) { firebase.targetCollection.document(added.id) }
    verify(exactly = 1) {
      firebase.targetDocument.set(
          mapOf(
              "id" to added.id,
              "displayName" to "Renamed",
              "addedAtEpochMilli" to added.addedAtEpochMilli,
              "expiresAtEpochMilli" to null,
              "maxEntries" to EDITED_ENTRIES,
              "price" to EDITED_PRICE,
          )
      )
    }
  }

  @Test
  fun updateSubscription_isANoOp_whenIdIsUnknown() = runTest {
    val added = repository.addSubscription(uri = pdfUri)
    firebase.clearRecordedCalls()

    repository.updateSubscription("unknown", "X", null, null, null)

    assertEquals(listOf(added), repository.getSubscriptions().first())
    verify(exactly = 0) { firebase.targetCollection.document(any()) }
  }

  @Test
  fun updateSubscription_stillStoresLocally_whenMirroringFails() = runTest {
    val added = repository.addSubscription(uri = pdfUri)
    firebase.failWrites()

    repository.updateSubscription(added.id, "Renamed", null, null, null)

    assertEquals("Renamed", repository.getSubscriptions().first().single().displayName)
  }

  @Test
  fun deleteSubscription_removesOnlyThatSubscription() = runTest {
    val first = repository.addSubscription(uri = pdfUri)
    val second = repository.addSubscription(uri = pdfUri)

    repository.deleteSubscription(first.id)

    assertEquals(listOf(second), repository.getSubscriptions().first())
    assertEquals(second, repository.getActiveSubscription().first())
  }

  @Test
  fun deleteSubscription_leavesNoActiveSubscription_whenDeletingTheActiveOne() = runTest {
    val only = repository.addSubscription(uri = pdfUri)

    repository.deleteSubscription(only.id)

    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
    assertNull(repository.getActiveSubscription().first())
  }

  @Test
  fun deleteSubscription_removesMirroredDocument_whenSignedIn() = runTest {
    val added = repository.addSubscription(uri = pdfUri)
    firebase.clearRecordedCalls()

    repository.deleteSubscription(added.id)

    verify(exactly = 1) { firebase.userDocument.collection("subscriptions") }
    verify(exactly = 1) { firebase.targetCollection.document(added.id) }
    verify(exactly = 1) { firebase.targetDocument.delete() }
  }

  @Test
  fun deleteSubscription_isANoOp_whenIdIsUnknown() = runTest {
    val added = repository.addSubscription(uri = pdfUri)

    repository.deleteSubscription("unknown")

    assertEquals(listOf(added), repository.getSubscriptions().first())
    assertEquals(added, repository.getActiveSubscription().first())
  }

  @Test
  fun getSubscriptions_onlyShowsTheSignedInAccountsSubscriptions() = runTest {
    val mine = repository.addSubscription(uri = pdfUri)

    currentUid.value = "user-2"
    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
    assertNull(repository.getActiveSubscription().first())
    val theirs = repository.addSubscription(uri = pdfUri)
    assertEquals(listOf(theirs), repository.getSubscriptions().first())

    currentUid.value = "user-1"
    assertEquals(listOf(mine), repository.getSubscriptions().first())
    assertEquals(mine, repository.getActiveSubscription().first())
  }

  @Test
  fun setActiveSubscription_onlyAffectsTheSignedInAccount() = runTest {
    val mine = repository.addSubscription(uri = pdfUri)
    currentUid.value = "user-2"

    repository.setActiveSubscription(mine.id)

    currentUid.value = "user-1"
    assertEquals(mine, repository.getActiveSubscription().first())
  }

  @Test
  fun getSubscriptions_isEmpty_whenSignedOut() = runTest {
    repository.addSubscription(uri = pdfUri)

    currentUid.value = null

    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
    assertNull(repository.getActiveSubscription().first())
  }

  @Test
  fun writes_fail_whenSignedOut() = runTest {
    currentUid.value = null

    assertTrue(
        runCatching { repository.addSubscription(uri = pdfUri) }.exceptionOrNull()
            is IllegalStateException
    )
    assertTrue(
        runCatching { repository.setActiveSubscription("a") }.exceptionOrNull()
            is IllegalStateException
    )
    assertTrue(
        runCatching { repository.updateSubscription("a", "n", null, null, null) }.exceptionOrNull()
            is IllegalStateException
    )
    assertTrue(
        runCatching { repository.deleteSubscription("a") }.exceptionOrNull()
            is IllegalStateException
    )
    verify(exactly = 0) { resolver.takePersistableUriPermission(any(), any()) }
  }

  @Test
  fun getSubscriptions_claimsLegacySubscriptions_forFirstAccountOnly() = runTest {
    val legacy = stored(id = "legacy", addedAt = LEGACY_ADDED_AT)
    seedLegacy(Json.encodeToString(listOf(legacy)), activeId = "legacy")

    assertEquals(listOf(legacy), repository.getSubscriptions().first())
    assertEquals(legacy, repository.getActiveSubscription().first())

    currentUid.value = "user-2"
    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_SUBSCRIPTIONS_KEY])
    assertNull(prefs[LEGACY_ACTIVE_ID_KEY])
  }

  @Test
  fun addSubscription_keepsLegacySubscriptions_whenClaimingThem() = runTest {
    val legacy = stored(id = "legacy", addedAt = LEGACY_ADDED_AT)
    seedLegacy(Json.encodeToString(listOf(legacy)), activeId = null)

    val added = repository.addSubscription(uri = pdfUri)

    assertEquals(listOf(added, legacy), repository.getSubscriptions().first())
  }

  @Test
  fun setActiveSubscription_dropsLegacyData_whenAccountAlreadyHasItsOwn() = runTest {
    val mine = repository.addSubscription(uri = pdfUri)
    seedLegacy(Json.encodeToString(listOf(stored(id = "legacy", addedAt = 1L))), "legacy")

    repository.setActiveSubscription(mine.id)

    assertEquals(listOf(mine), repository.getSubscriptions().first())
    assertEquals(mine, repository.getActiveSubscription().first())
    val prefs = productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).data.first()
    assertNull(prefs[LEGACY_SUBSCRIPTIONS_KEY])
  }

  @Test
  fun deleteSubscription_claimsLegacySubscriptionsBeforeDeleting() = runTest {
    val legacy = stored(id = "legacy", addedAt = LEGACY_ADDED_AT)
    seedLegacy(Json.encodeToString(listOf(legacy)), activeId = "legacy")

    repository.deleteSubscription("legacy")

    assertEquals(emptyList<Subscription>(), repository.getSubscriptions().first())
    assertNull(repository.getActiveSubscription().first())
  }

  @Test
  fun attachPdf_setsTheUri_ofThatSubscriptionOnly() = runTest {
    val first = repository.addSubscription(pdfUri)
    val second = repository.addSubscription("content://docs/other.pdf")

    repository.attachPdf(first.id, "content://docs/new.pdf")

    val stored = repository.getSubscriptions().first().associateBy { it.id }
    assertEquals("content://docs/new.pdf", stored.getValue(first.id).uri)
    assertEquals("content://docs/other.pdf", stored.getValue(second.id).uri)
    verify { resolver.takePersistableUriPermission(Uri.parse("content://docs/new.pdf"), any()) }
  }

  @Test
  fun attachPdf_doesNothing_forAnUnknownSubscription() = runTest {
    val subscription = repository.addSubscription(pdfUri)

    repository.attachPdf("missing", "content://docs/new.pdf")

    assertEquals(listOf(subscription), repository.getSubscriptions().first())
  }

  @Test
  fun addSubscription_keepsTheTypedName_overTheFileName() = runTest {
    val added = repository.addSubscription(uri = pdfUri, name = " Summer pass ")

    assertEquals("Summer pass", added.displayName)
  }

  @Test
  fun purchaseDate_isStoredOnAdd_changedOnEdit_andKeptWhenAnEditHasNone() = runTest {
    val added = repository.addSubscription(uri = pdfUri, purchasedAtEpochMilli = BOUGHT_AT)
    suspend fun stored() = repository.getSubscriptions().first().single().purchasedAtEpochMilli
    assertEquals(BOUGHT_AT, stored())

    repository.updateSubscription(added.id, "Renamed", null, null, null, REBOUGHT_AT)
    assertEquals(REBOUGHT_AT, stored())

    repository.updateSubscription(added.id, "Renamed again", null, null, null)
    assertEquals(REBOUGHT_AT, stored())
  }
}
