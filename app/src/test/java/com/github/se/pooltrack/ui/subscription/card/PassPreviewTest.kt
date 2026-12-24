package com.github.se.pooltrack.ui.subscription.card

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import com.github.se.pooltrack.model.subscription.pdf.renderPassFirstPage
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.ASYNC_RENDER_TIMEOUT_MILLIS
import com.github.se.pooltrack.utils.MainDispatcherRule
import com.github.se.pooltrack.utils.awaitContentDescription
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PassPreviewTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()
  @get:Rule val composeRule = createComposeRule()

  private val rendered = CopyOnWriteArrayList<String>()
  private var bitmap: Bitmap? = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)

  @Before
  fun setUp() {
    mockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
    every { renderPassFirstPage(any(), any()) } answers
        {
          rendered += secondArg<Uri>().toString()
          bitmap
        }
  }

  @After
  fun tearDown() {
    unmockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
  }

  @Test
  fun showsTheFirstPageOfThePass_onPaper() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PassPreview(uri = "content://pass/1") }
    }

    composeRule.awaitContentDescription("Pass file")
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.PREVIEW).assertIsDisplayed()
  }

  @Test
  fun showsOnlyThePaper_whenThePassCannotBeRendered() {
    bitmap = null
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PassPreview(uri = "content://pass/2", Modifier) }
    }

    composeRule.waitUntil(ASYNC_RENDER_TIMEOUT_MILLIS) { rendered.isNotEmpty() }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.PREVIEW).assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Pass file").assertDoesNotExist()
  }
}
