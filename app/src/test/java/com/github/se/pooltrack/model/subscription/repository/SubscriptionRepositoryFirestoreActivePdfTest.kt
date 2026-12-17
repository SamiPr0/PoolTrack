package com.github.se.pooltrack.model.subscription.repository

import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.utils.FakeDocumentStore
import com.github.se.pooltrack.utils.FakePdfFiles
import com.github.se.pooltrack.utils.T0
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SubscriptionRepositoryFirestoreActivePdfTest {

  private val store = FakeDocumentStore()
  private val pdfFiles = FakePdfFiles()
  private val repository = SubscriptionRepositoryFirestore(store, pdfFiles)

  private suspend fun backUp(id: String, addedAt: Long) =
      store.set(
          "subscriptions",
          id,
          Subscription(id = id, uri = "", displayName = id, addedAtEpochMilli = addedAt)
              .toDocument(),
      )

  @Test
  fun getActiveSubscription_prefersAPassWithAPdf_whenTheActiveOneHasNone() = runTest {
    backUp("old", addedAt = T0 + 1_000L)
    backUp("new", addedAt = T0 + 2_000L)
    pdfFiles.save("old", "content://docs/old.pdf")
    repository.setActiveSubscription("new")

    assertEquals("old", repository.getActiveSubscription().first()?.id)
  }

  @Test
  fun getActiveSubscription_keepsTheActiveOne_whenNoPassHasAPdf() = runTest {
    backUp("a", addedAt = T0 + 1_000L)
    backUp("b", addedAt = T0 + 2_000L)
    repository.setActiveSubscription("b")

    assertEquals("b", repository.getActiveSubscription().first()?.id)
  }

  @Test
  fun getActiveSubscription_keepsTheActiveOne_whenItHasAPdf() = runTest {
    backUp("a", addedAt = T0 + 1_000L)
    backUp("b", addedAt = T0 + 2_000L)
    pdfFiles.save("a", "content://docs/a.pdf")
    pdfFiles.save("b", "content://docs/b.pdf")
    repository.setActiveSubscription("a")

    assertEquals("a", repository.getActiveSubscription().first()?.id)
  }

  @Test
  fun getActiveSubscription_isNull_whenNoneWasChosen() = runTest {
    backUp("a", addedAt = T0 + 1_000L)
    pdfFiles.save("a", "content://docs/a.pdf")

    assertNull(repository.getActiveSubscription().first())
  }
}
