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

  @Test
  fun uris_isEmpty_whenNoPdfWasSaved() = runTest {
    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
  }

  @Test
  fun save_remembersThePdfOfThatSubscription() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")
    pdfFiles.save("b", "content://docs/b.pdf")

    assertEquals(
        mapOf("a" to "content://docs/a.pdf", "b" to "content://docs/b.pdf"),
        pdfFiles.uris.first(),
    )
  }

  @Test
  fun save_replacesThePdf_ofTheSameSubscription() = runTest {
    pdfFiles.save("a", "content://docs/old.pdf")
    pdfFiles.save("a", "content://docs/new.pdf")

    assertEquals(mapOf("a" to "content://docs/new.pdf"), pdfFiles.uris.first())
  }

  @Test
  fun remove_forgetsOnlyThatPdf() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")
    pdfFiles.save("b", "content://docs/b.pdf")

    pdfFiles.remove("a")

    assertEquals(mapOf("b" to "content://docs/b.pdf"), pdfFiles.uris.first())
  }

  @Test
  fun remove_givesBackThePersistedPermission_ofThatPdf() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")

    pdfFiles.remove("a")

    verify { resolver.releasePersistableUriPermission(Uri.parse("content://docs/a.pdf"), any()) }
  }

  @Test
  fun remove_keepsThePermission_whileAnotherSubscriptionUsesTheSameFile() = runTest {
    pdfFiles.save("a", "content://docs/shared.pdf")
    pdfFiles.save("b", "content://docs/shared.pdf")

    pdfFiles.remove("a")

    verify(exactly = 0) { resolver.releasePersistableUriPermission(any(), any()) }
  }

  @Test
  fun remove_doesNothing_forASubscriptionWithoutAPdf() = runTest {
    pdfFiles.remove("missing")

    verify(exactly = 0) { resolver.releasePersistableUriPermission(any(), any()) }
  }

  @Test
  fun remove_ignoresAPermissionThatWasAlreadyGone() = runTest {
    every { resolver.releasePersistableUriPermission(any(), any()) } throws SecurityException()
    pdfFiles.save("a", "content://docs/a.pdf")

    pdfFiles.remove("a")

    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
  }

  @Test
  fun uris_areKeptPerAccount() = runTest {
    pdfFiles.save("a", "content://docs/a.pdf")

    currentUid.value = "user-2"
    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())

    currentUid.value = "user-1"
    assertEquals(mapOf("a" to "content://docs/a.pdf"), pdfFiles.uris.first())
  }

  @Test
  fun uris_isEmpty_andSaveFails_whenNobodyIsSignedIn() = runTest {
    currentUid.value = null

    assertEquals(emptyMap<String, String>(), pdfFiles.uris.first())
    assertThrows(IllegalStateException::class.java) {
      kotlinx.coroutines.runBlocking { pdfFiles.save("a", "content://docs/a.pdf") }
    }
  }

  @Test
  fun keepReadable_takesAPersistableReadPermission() {
    pdfFiles.keepReadable("content://docs/a.pdf")

    verify { resolver.takePersistableUriPermission(Uri.parse("content://docs/a.pdf"), any()) }
  }

  @Test
  fun displayNameOf_isTheNameTheContentProviderReports() {
    answer(
        MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)).apply { addRow(arrayOf("pass.pdf")) }
    )

    assertEquals("pass.pdf", pdfFiles.displayNameOf("content://docs/a.pdf"))
  }

  @Test
  fun displayNameOf_fallsBackToAGenericLabel_whenThereIsNoName() {
    answer(MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)))

    assertEquals("Subscription", pdfFiles.displayNameOf("content://docs/a.pdf"))
  }
}
