package com.github.se.pooltrack.model.subscription.pdf

import android.content.ContentResolver
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PdfUriAccessTest {

  private val uri = Uri.parse("content://docs/a.pdf")
  private val resolver = mockk<ContentResolver>(relaxed = true)

  private fun cursor(columnIndex: Int, name: String?, hasRow: Boolean = true) =
      mockk<Cursor>(relaxed = true).also {
        every { it.getColumnIndex(OpenableColumns.DISPLAY_NAME) } returns columnIndex
        every { it.moveToFirst() } returns hasRow
        every { it.getString(columnIndex) } returns name
      }

  private fun answerWith(cursor: Cursor?) {
    every { resolver.query(uri, any(), null, null, null) } returns cursor
  }

  @Test
  fun keepReadable_takesAReadPermission() {
    resolver.keepReadable(uri)

    verify { resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
  }

  @Test
  fun releaseReadable_givesTheReadPermissionBack() {
    resolver.releaseReadable(uri)

    verify { resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
  }

  @Test
  fun releaseReadable_ignoresAPermissionThatIsNotHeld() {
    every { resolver.releasePersistableUriPermission(any(), any()) } throws SecurityException()

    resolver.releaseReadable(uri)
  }

  @Test
  fun displayNameOf_isTheProvidersFileName() {
    answerWith(cursor(columnIndex = 0, name = "Ticket.pdf"))

    assertEquals("Ticket.pdf", resolver.displayNameOf(uri))
  }

  @Test
  fun displayNameOf_fallsBack_withoutAProviderAnswer() {
    answerWith(null)

    assertEquals(DEFAULT_DISPLAY_NAME, resolver.displayNameOf(uri))
  }

  @Test
  fun displayNameOf_fallsBack_withoutANameColumnRowOrValue() {
    answerWith(cursor(columnIndex = -1, name = "x"))
    assertEquals(DEFAULT_DISPLAY_NAME, resolver.displayNameOf(uri))

    answerWith(cursor(columnIndex = 0, name = "x", hasRow = false))
    assertEquals(DEFAULT_DISPLAY_NAME, resolver.displayNameOf(uri))

    answerWith(cursor(columnIndex = 0, name = null))
    assertEquals(DEFAULT_DISPLAY_NAME, resolver.displayNameOf(uri))
  }
}
