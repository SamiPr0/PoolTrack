package com.github.se.pooltrack.ui.subscription.passes

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.pdf.renderPassFirstPage
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h914dp")
@RunWith(RobolectricTestRunner::class)
class PassFormPageTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()
  @get:Rule val composeRule = createComposeRule()

  private data class Saved(
      val name: String,
      val expires: Long?,
      val entries: Int?,
      val price: Double?,
      val purchased: Long? = null,
  )

  private lateinit var previousLocale: Locale
  private val saved = mutableListOf<Saved>()
  private var closed = 0
  private val existing = Subscription("p", "content://pass.pdf", "Summer pass", 1_700_000_000_000L)

  @Before
  fun setUp() {
    previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.US)
    mockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
    every { renderPassFirstPage(any(), any()) } returns
        Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
  }

  @After
  fun tearDown() {
    Locale.setDefault(previousLocale)
    unmockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
  }

  private fun show(initial: Subscription? = null, pickedUri: String? = "content://picked.png") {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PassFormPage(
            initial = initial,
            pickedUri = pickedUri,
            onClose = { closed++ },
            onConfirm = { name, expires, entries, price, purchased ->
              saved += Saved(name, expires, entries, price, purchased)
            },
        )
      }
    }
  }

  private fun tag(tag: String) = composeRule.onNodeWithTag(tag)

  private fun save() = tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).performClick()

  private fun midnight(date: LocalDate): Long =
      date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

  @Test
  fun addPage_showsThePickedFilePreview_andAddsWithNoDetails() {
    show()

    tag(SubscriptionScreenTestTags.THUMBNAIL).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.EXPIRATION_NONE_BUTTON).assertIsSelected()

    save()

    assertEquals(listOf(Saved("", null, null, null)), saved)
  }

  @Test
  fun closeButton_closesThePage() {
    show()

    tag(SubscriptionScreenTestTags.FORM_CLOSE_BUTTON).performClick()

    assertEquals(1, closed)
    assertEquals(emptyList<Saved>(), saved)
  }

  @Test
  fun addByDate_needsAPreset_thenCountsFromTheBuyingDay() {
    show(pickedUri = null)
    tag(SubscriptionScreenTestTags.THUMBNAIL).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsNotEnabled()
    tag(SubscriptionScreenTestTags.EXPIRES_LINE).assertDoesNotExist()

    composeRule.onNodeWithText("6 months").performClick()
    tag(SubscriptionScreenTestTags.EXPIRES_LINE).assertTextContains("Expires ", substring = true)
    save()

    assertEquals(midnight(LocalDate.now().plusMonths(6)), saved.single().expires)
    assertEquals(midnight(LocalDate.now()), saved.single().purchased)
  }

  @Test
  fun purchaseDatePicker_confirmsAndCancels() {
    show()
    tag(SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON).performClick()
    composeRule.onNodeWithText("1 year").performClick()

    tag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON).performClick()
    composeRule.onNodeWithText("Cancel").performClick()
    composeRule.onNodeWithText("OK").assertDoesNotExist()

    tag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON).performClick()
    composeRule.onNodeWithText("OK").performClick()
    composeRule.onNodeWithText("OK").assertDoesNotExist()
    save()

    assertEquals(midnight(LocalDate.now().plusYears(1)), saved.single().expires)
  }

  @Test
  fun addByEntries_needsAPositiveCount_andHasAStepper() {
    show()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsNotEnabled()

    tag(SubscriptionScreenTestTags.ENTRIES_PLUS).performClick()
    tag(SubscriptionScreenTestTags.ENTRIES_PLUS).performClick()
    tag(SubscriptionScreenTestTags.ENTRIES_MINUS).performClick()
    tag(SubscriptionScreenTestTags.ENTRIES_MINUS).performClick()
    tag(SubscriptionScreenTestTags.ENTRIES_MINUS).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).assertTextContains("1")
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).performTextClearance()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).performTextInput("1a0")
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsEnabled()
    save()

    assertEquals(Saved("", null, 10, null), saved.single())
  }

  @Test
  fun price_ignoresNonNumericCharacters_andMalformedPriceIsDropped() {
    show()
    tag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD).performTextInput("2x9.50")
    save()
    tag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD).performTextClearance()
    tag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD).performTextInput("1.2.3")
    save()

    assertEquals(29.5, saved[0].price!!, 0.0)
    assertNull(saved[1].price)
  }

  @Test
  fun editPage_prefillsEverything_andSavesTheNewName() {
    show(existing.copy(expiresAtEpochMilli = 1_900_000_000_000L, price = 12.0), pickedUri = null)

    composeRule.onNodeWithText("Edit pass").assertExists()
    tag(SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON).assertIsSelected()
    tag(SubscriptionScreenTestTags.EXPIRES_LINE).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).assertTextContains("Summer pass")
    tag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD).assertTextContains("12")
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).performTextClearance()
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsNotEnabled()
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).performTextInput("Winter pass")
    save()

    assertEquals(Saved("Winter pass", 1_900_000_000_000L, null, 12.0), saved.single())
  }

  @Test
  fun editPage_aPresetReplacesTheKeptDate_andTappingItAgainGoesBack() {
    show(existing.copy(expiresAtEpochMilli = 1_900_000_000_000L), pickedUri = null)

    composeRule.onNodeWithText("1 month").performClick()
    composeRule.onNodeWithText("1 month").performClick()
    save()

    assertEquals(1_900_000_000_000L, saved.single().expires)
  }

  @Test
  fun addPage_aSecondPresetReplacesTheFirst_andTappingTheSelectedOneClearsIt() {
    show(pickedUri = "content://picked.png")

    tag(SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON).performClick()
    composeRule.onNodeWithText("1 month").performClick()
    composeRule.onNodeWithText("6 months").performClick()
    tag(SubscriptionScreenTestTags.EXPIRES_LINE).assertIsDisplayed()
    composeRule.onNodeWithText("6 months").performClick()

    tag(SubscriptionScreenTestTags.EXPIRES_LINE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsNotEnabled()
  }

  @Test
  fun editPage_ofAnEntryPass_prefillsTheLimit_andSwitchingToNoLimitDropsIt() {
    show(existing.copy(maxEntries = 8), pickedUri = null)

    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).assertIsSelected()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).assertTextContains("8")
    tag(SubscriptionScreenTestTags.EXPIRATION_NONE_BUTTON).performClick()
    save()

    assertEquals(Saved("Summer pass", null, null, null), saved.single())
  }

  @Test
  fun editPage_switchingFromDateToEntries_clearsTheDate() {
    show(existing.copy(expiresAtEpochMilli = 1_900_000_000_000L), pickedUri = null)

    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).performTextInput("5")
    save()

    assertEquals(Saved("Summer pass", null, 5, null), saved.single())
  }

  @Test
  fun addPage_savesTheTypedName() {
    show()

    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).performTextReplacement("Winter pass")
    save()

    assertEquals("Winter pass", saved.single().name)
  }

  private val boughtOn = LocalDate.of(2025, 3, 10)

  private fun boughtButtonShows(value: String) =
      tag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON)
          .assertTextContains(value, substring = true)

  @Test
  fun editPage_showsTheSavedPurchaseDate_andCountsAPresetFromIt() {
    show(
        existing.copy(
            expiresAtEpochMilli = midnight(boughtOn.plusMonths(1)),
            purchasedAtEpochMilli = midnight(boughtOn),
        ),
        pickedUri = null,
    )

    boughtButtonShows("10 Mar 2025")
    composeRule.onNodeWithText("1 year").performClick()
    save()

    assertEquals(midnight(boughtOn.plusYears(1)), saved.single().expires)
    assertEquals(midnight(boughtOn), saved.single().purchased)
  }

  @Test
  fun editPage_ofAPassWithoutAPurchaseDate_showsNone_andSavesNone() {
    show(existing.copy(expiresAtEpochMilli = 1_900_000_000_000L), pickedUri = null)

    boughtButtonShows("Not recorded")
    save()

    assertEquals(Saved("Summer pass", 1_900_000_000_000L, null, null, null), saved.single())
  }

  @Test
  fun editPage_withoutAPurchaseDate_needsOneBeforeAPresetCanBeSaved() {
    show(existing.copy(expiresAtEpochMilli = 1_900_000_000_000L), pickedUri = null)

    composeRule.onNodeWithText("1 month").performClick()

    tag(SubscriptionScreenTestTags.EXPIRES_LINE)
        .assertTextContains("Pick the day", substring = true)
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).assertIsNotEnabled()

    // The picker opens on today; confirming it records that day.
    tag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON).performClick()
    composeRule.onNodeWithText("OK").performClick()
    save()

    assertEquals(midnight(LocalDate.now().plusMonths(1)), saved.single().expires)
    assertEquals(midnight(LocalDate.now()), saved.single().purchased)
  }

  @Test
  fun addByEntries_savesNoPurchaseDate() {
    show()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.ENTRIES_PLUS).performClick()
    save()

    assertNull(saved.single().purchased)
  }
}
