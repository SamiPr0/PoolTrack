package com.github.se.pooltrack.ui.subscription.passes

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.pdf.renderPassFirstPage
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PassDetailPageTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()
  @get:Rule val composeRule = createComposeRule()

  private lateinit var previousLocale: Locale
  private val calls = mutableListOf<String>()
  private val pass =
      Subscription("p", "content://pass.pdf", "Summer pass", 1_700_000_000_000L, price = 20.0)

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

  private fun show(subscription: Subscription = pass, isActive: Boolean = false) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PassDetailPage(
            subscription = subscription,
            isActive = isActive,
            usedCount = 0,
            onBack = { calls += "back" },
            onEdit = { calls += "edit" },
            onDelete = { calls += "delete" },
            onSetActive = { calls += "active" },
            onAttachPdf = { calls += "attach" },
        )
      }
    }
  }

  @Test
  fun topBar_reportsBackEditAndDelete() {
    show()

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.DETAIL_BACK_BUTTON).performClick()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.EDIT_BUTTON).performClick()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.DELETE_BUTTON).performClick()

    assertEquals(listOf("back", "edit", "delete"), calls)
  }

  @Test
  fun inactivePass_offersSetActive() {
    show(isActive = false)

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON).performClick()

    assertEquals(listOf("active"), calls)
  }

  @Test
  fun activePass_hasNoSetActive() {
    show(isActive = true)

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON).assertDoesNotExist()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.CANDY_EDGE).assertIsDisplayed()
  }

  @Test
  fun details_listAddedPriceAndPricePerEntry_andTheFilePreview() {
    show(pass.copy(maxEntries = 40))

    composeRule
        .onNodeWithTag(SubscriptionScreenTestTags.PREVIEW)
        .performScrollTo()
        .assertIsDisplayed()
    composeRule.onNodeWithText("Added").assertExists()
    composeRule.onNodeWithText("Price").assertExists()
    composeRule.onNodeWithText("20.00").assertExists()
    composeRule.onNodeWithText("Per entry").assertExists()
    composeRule.onNodeWithText("0.50").assertExists()
  }

  @Test
  fun details_omitPriceRows_whenNoPrice() {
    show(pass.copy(price = null))

    composeRule.onNodeWithText("Price").assertDoesNotExist()
    composeRule.onNodeWithText("Per entry").assertDoesNotExist()
  }

  @Test
  fun passWithoutFile_offersToAddIt() {
    show(pass.copy(uri = ""))

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.PREVIEW).assertDoesNotExist()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON).performClick()

    assertEquals(listOf("attach"), calls)
  }

  @Test
  fun passWithFile_hasNoAddFileButton() {
    show()

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON).assertDoesNotExist()
  }
}
