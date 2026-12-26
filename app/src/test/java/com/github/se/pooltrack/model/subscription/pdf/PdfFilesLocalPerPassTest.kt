// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.subscription.pdf

import android.database.MatrixCursor
import android.net.Uri
import android.provider.OpenableColumns
import io.mockk.every
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** The PDFs of each subscription and account. */
class PdfFilesLocalPerPassTest : PdfFilesLocalTestBase() {

  /** Breaks if a PDF is reported before any was saved. */
  @Test
  fun uris_isEmpty_whenNoPdfWasSaved() = runTest {
    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
  }

  /** Breaks if a saved PDF is not remembered for its own subscription. */
  @Test
  fun save_remembersThePdfOfThatSubscription() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")
    pdfFiles.save("b", "content://docs/b.pdf")

    assertEquals(
        mapOf("a" to "content://docs/a.pdf", "b" to "content://docs/b.pdf"),
        pdfFiles.uris.first(),
    )
  }

  /** Breaks if saving again keeps the old PDF of the subscription. */
  @Test
  fun save_replacesThePdf_ofTheSameSubscription() = runTest {
    pdfFiles.save("a", "content://docs/old.pdf")
    pdfFiles.save("a", "content://docs/new.pdf")

    assertEquals(mapOf("a" to "content://docs/new.pdf"), pdfFiles.uris.first())
  }

  /** Breaks if removing one PDF forgets another. */
  @Test
  fun remove_forgetsOnlyThatPdf() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")
    pdfFiles.save("b", "content://docs/b.pdf")

    pdfFiles.remove("a")

    assertEquals(mapOf("b" to "content://docs/b.pdf"), pdfFiles.uris.first())
  }

  /** Breaks if removing a PDF keeps its persisted read permission. */
  @Test
  fun remove_givesBackThePersistedPermission_ofThatPdf() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")

    pdfFiles.remove("a")

    verify { resolver.releasePersistableUriPermission(Uri.parse("content://docs/a.pdf"), any()) }
  }

  /** Breaks if removing a PDF revokes a permission that another subscription still needs. */
  @Test
  fun remove_keepsThePermission_whileAnotherSubscriptionUsesTheSameFile() = runTest {
    pdfFiles.save("a", "content://docs/shared.pdf")
    pdfFiles.save("b", "content://docs/shared.pdf")

    pdfFiles.remove("a")

    verify(exactly = 0) { resolver.releasePersistableUriPermission(any(), any()) }
  }

  /** Breaks if removing a PDF that does not exist releases a permission. */
  @Test
  fun remove_doesNothing_forASubscriptionWithoutAPdf() = runTest {
    pdfFiles.remove("missing")

    verify(exactly = 0) { resolver.releasePersistableUriPermission(any(), any()) }
  }

  /** Breaks if a permission already gone stops the PDF from being removed. */
  @Test
  fun remove_ignoresAPermissionThatWasAlreadyGone() = runTest {
    every { resolver.releasePersistableUriPermission(any(), any()) } throws SecurityException()
    pdfFiles.save("a", "content://docs/a.pdf")

    pdfFiles.remove("a")

    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
  }

  /** Breaks if one account sees the PDFs of another. */
  @Test
  fun uris_areKeptPerAccount() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")

    currentUid.value = "user-2"
    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())

    currentUid.value = "user-1"
    assertEquals(mapOf("a" to "content://docs/a.pdf"), pdfFiles.uris.first())
  }

  /** Breaks if a PDF can be read or saved while nobody is signed in. */
  @Test
  fun uris_isEmpty_andSaveFails_whenNobodyIsSignedIn() = runTest {
    currentUid.value = null

    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
    assertThrows(IllegalStateException::class.java) {
      kotlinx.coroutines.runBlocking { pdfFiles.save("a", "content://docs/a.pdf") }
    }
  }

  /** Breaks if a picked file does not get a persistable read permission. */
  @Test
  fun keepReadable_takesAPersistableReadPermission() {
    pdfFiles.keepReadable("content://docs/a.pdf")

    verify { resolver.takePersistableUriPermission(Uri.parse("content://docs/a.pdf"), any()) }
  }

  /** Breaks if the file is not named as its content provider reports it. */
  @Test
  fun displayNameOf_isTheNameTheContentProviderReports() {
    answer(
        MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)).apply { addRow(arrayOf("pass.pdf")) }
    )

    assertEquals("pass.pdf", pdfFiles.displayNameOf("content://docs/a.pdf"))
  }

  /** Breaks if a file without a name gets no generic label. */
  @Test
  fun displayNameOf_fallsBackToAGenericLabel_whenThereIsNoName() {
    answer(MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)))

    assertEquals("Subscription", pdfFiles.displayNameOf("content://docs/a.pdf"))
  }
}
