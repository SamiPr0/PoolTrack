package com.github.se.pooltrack.model.subscription.repository

import android.util.Log
import com.github.se.pooltrack.model.store.CLOCK_SLACK_MILLIS
import com.github.se.pooltrack.model.store.StoredDocument
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.utils.T0
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SubscriptionDocumentTest {

  private val now = T0 + 1_000_000L
  private val subscription =
      Subscription(
          id = "pass-a",
          uri = "content://pdf",
          displayName = "Ticket.pdf",
          addedAtEpochMilli = T0,
          expiresAtEpochMilli = T0 + 5_000L,
          maxEntries = 10,
          price = 275.5,
      )

  @Before
  fun setUp() {
    mockkStatic(Log::class)
    every { Log.w(any<String>(), any<String>()) } returns 0
  }

  @After fun tearDown() = unmockkAll()

  private fun decode(data: Map<String, Any?>, id: String = "pass-a") =
      subscriptionFromDocument(id, data, now)

  private fun with(field: String, value: Any?) =
      decode(subscription.toDocument() + (field to value))

  @Test
  fun subscriptionFromDocument_roundTripsWithoutThePdf() {
    val decoded = decode(subscription.toDocument())!!

    assertEquals(subscription.copy(uri = ""), decoded)
    assertFalse(decoded.hasPdf)
  }

  @Test
  fun subscriptionFromDocument_acceptsNullsAndTheLimits() {
    val open = subscription.copy(expiresAtEpochMilli = null, maxEntries = null, price = null)
    val atLimits =
        subscription.copy(
            expiresAtEpochMilli = 4_102_444_800_000L,
            maxEntries = MAX_SUBSCRIPTION_ENTRIES,
            price = MAX_SUBSCRIPTION_PRICE,
            displayName = "x".repeat(MAX_DISPLAY_NAME_LENGTH),
        )

    assertEquals(open.copy(uri = ""), decode(open.toDocument()))
    assertEquals(atLimits.copy(uri = ""), decode(atLimits.toDocument()))
    assertEquals(0.0, decode(subscription.toDocument() + ("price" to 0.0))?.price)
  }

  @Test
  fun subscriptionFromDocument_acceptsAnExpiredSubscription() {
    assertEquals(
        T0 + 1L,
        decode(subscription.toDocument() + ("expiresAtEpochMilli" to T0 + 1L))?.expiresAtEpochMilli,
    )
  }

  @Test
  fun subscriptionFromDocument_rejectsMissingAndUnknownFields() {
    assertNull(decode(subscription.toDocument() - "price"))
    assertNull(decode(subscription.toDocument() - "id"))
    assertNull(with("extra", 1))
    assertNull(with("uri", "content://pdf"))
  }

  @Test
  fun subscriptionFromDocument_rejectsAnIdThatDiffersFromTheDocumentId() {
    assertNull(decode(subscription.toDocument(), id = "other"))
  }

  @Test
  fun subscriptionFromDocument_rejectsABadDisplayName() {
    assertNull(with("displayName", ""))
    assertNull(with("displayName", "x".repeat(MAX_DISPLAY_NAME_LENGTH + 1)))
    assertNull(with("displayName", 5))
  }

  @Test
  fun subscriptionFromDocument_rejectsBadTimestamps() {
    assertNull(with("addedAtEpochMilli", 0L))
    assertNull(with("addedAtEpochMilli", now + 2 * 86_400_000L))
    assertNull(with("expiresAtEpochMilli", 0L))
    assertNull(with("expiresAtEpochMilli", 4_102_444_800_001L))
    assertNull(with("expiresAtEpochMilli", "soon"))
  }

  @Test
  fun subscriptionFromDocument_rejectsBadLimitsAndPrices() {
    assertNull(with("maxEntries", 0))
    assertNull(with("maxEntries", MAX_SUBSCRIPTION_ENTRIES + 1))
    assertNull(with("maxEntries", 2.5))
    assertNull(with("price", -1.0))
    assertNull(with("price", MAX_SUBSCRIPTION_PRICE + 1))
    assertNull(with("price", "free"))
  }

  @Test
  fun subscriptionFromBackup_decodesAStoredDocument() {
    val restored = subscriptionFromBackup(StoredDocument("pass-a", subscription.toDocument()))

    assertEquals("pass-a", restored?.id)
  }

  @Test
  fun subscriptionFromBackup_isNull_forAnInvalidDocument() {
    val invalid = subscription.toDocument() + ("maxEntries" to 0)

    assertNull(subscriptionFromBackup(StoredDocument("pass-a", invalid)))
  }

  @Test
  fun activeSubscriptionFromDocument_readsTheActiveId() {
    val setting =
        activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, activeSubscriptionDocument("pass-a"))

    assertEquals(ActiveSubscriptionSetting("pass-a"), setting)
  }

  @Test
  fun activeSubscriptionFromDocument_hasNoId_whenNoneIsActive() {
    val setting =
        activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, activeSubscriptionDocument(null))

    assertEquals(ActiveSubscriptionSetting(null), setting)
  }

  @Test
  fun activeSubscriptionFromDocument_isNull_forAnInvalidDocument() {
    val valid = activeSubscriptionDocument("pass-a")
    val tooLong = activeSubscriptionDocument("x".repeat(65))

    assertNull(activeSubscriptionFromDocument("other", valid))
    assertNull(activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, valid + ("extra" to 1)))
    assertNull(activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, emptyMap()))
    assertNull(activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, activeSubscriptionDocument("")))
    assertNull(activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, tooLong))
    assertNull(
        activeSubscriptionFromDocument(SETTINGS_DOCUMENT_ID, mapOf("activeSubscriptionId" to 5))
    )
  }

  @Test
  fun purchaseDate_isOptional_andLeftOutWhenUnknown() {
    val bought = subscription.copy(purchasedAtEpochMilli = T0)

    assertEquals(bought.copy(uri = ""), decode(bought.toDocument()))
    assertFalse("purchasedAtEpochMilli" in subscription.toDocument())
    assertNull(with("purchasedAtEpochMilli", null)?.purchasedAtEpochMilli)
    assertNull(with("purchasedAtEpochMilli", "today"))
    assertNull(with("purchasedAtEpochMilli", now + 2 * CLOCK_SLACK_MILLIS))
  }
}
