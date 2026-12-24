package com.github.se.pooltrack.ui.subscription.passes

import com.github.se.pooltrack.model.subscription.Subscription
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PassFormStateTest {

  private fun pass(expiresAt: Long? = null, maxEntries: Int? = null, price: Double? = null) =
      Subscription(
          id = "a",
          uri = "",
          displayName = "Pass",
          addedAtEpochMilli = 0L,
          expiresAtEpochMilli = expiresAt,
          maxEntries = maxEntries,
          price = price,
      )

  @Test
  fun aNewPassHasNoLimitAndIsComplete() {
    val form = PassFormState(null)
    assertEquals(ExpirationMode.NONE, form.mode)
    assertTrue(form.isValidityComplete)
    assertNull(form.expiresAtEpochMilli)
    assertNull(form.maxEntries)
    assertNull(form.price)
  }

  @Test
  fun aDateNeedsAPresetOrTheDateThePassAlreadyHas() {
    val form = PassFormState(null).apply { mode = ExpirationMode.DATE }
    assertFalse(form.isValidityComplete)
    form.selectedPreset = DatePreset.ONE_MONTH
    assertTrue(form.isValidityComplete)
    assertEquals(
        DatePreset.ONE_MONTH.expiresAtEpochMilli(form.purchaseDate!!),
        form.expiresAtEpochMilli,
    )

    val kept = PassFormState(pass(expiresAt = 5L))
    assertEquals(ExpirationMode.DATE, kept.mode)
    assertTrue(kept.isValidityComplete)
    assertEquals(5L, kept.expiresAtEpochMilli)
  }

  @Test
  fun aSavedPassWithoutAPurchaseDayNeedsOneBeforeAPreset() {
    val form = PassFormState(pass(expiresAt = 5L))
    assertNull(form.purchaseDate)
    assertNull(form.purchasedAtEpochMilli)
    form.selectedPreset = DatePreset.ONE_MONTH
    assertFalse(form.isValidityComplete)
    assertEquals(5L, form.expiresAtEpochMilli)
    val today = LocalDate.now()
    form.purchaseDate = today
    assertTrue(form.isValidityComplete)
    assertEquals(today.startOfDayEpochMilli(), form.purchasedAtEpochMilli)
    form.mode = ExpirationMode.NONE
    assertNull(form.purchasedAtEpochMilli)
  }

  @Test
  fun entriesAreDigitsOnlyAndNeverSteppedUnderOne() {
    val form = PassFormState(pass(maxEntries = 2))
    assertEquals(ExpirationMode.ENTRIES, form.mode)
    form.stepEntries(-1)
    form.stepEntries(-1)
    assertEquals(1, form.maxEntries)
    form.stepEntries(1)
    assertEquals(2, form.maxEntries)
    form.onEntriesTyped("a")
    assertFalse(form.isValidityComplete)
    assertNull(form.maxEntries)
    form.stepEntries(1)
    assertEquals(1, form.maxEntries)
  }

  @Test
  fun thePriceKeepsDigitsAndThePoint() {
    assertEquals("12", PassFormState(pass(price = 12.0)).priceText)
    val form = PassFormState(null).apply { onPriceTyped("8.5 CHF") }
    assertEquals("8.5", form.priceText)
    assertEquals(8.5, form.price!!, 0.0)
  }
}
