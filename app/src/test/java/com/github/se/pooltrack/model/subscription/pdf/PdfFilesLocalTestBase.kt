// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.subscription.pdf

import android.content.ContentResolver
import android.content.Context
import android.database.MatrixCursor
import android.net.Uri
import com.github.se.pooltrack.model.ResolverContext
import com.github.se.pooltrack.model.clearPreferencesDataStore
import io.mockk.every
import io.mockk.mockk
import java.io.ByteArrayInputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val POLL_ATTEMPTS = 100
private const val POLL_DELAY_MS = 50L

/** What [PdfFilesLocalTest] and [PdfFilesLocalPerPassTest] share. */
@RunWith(RobolectricTestRunner::class)
abstract class PdfFilesLocalTestBase {

  @get:Rule val temporaryFolder = TemporaryFolder()

  protected val currentUid = MutableStateFlow<String?>("user-1")

  protected lateinit var appContext: Context
  protected lateinit var resolver: ContentResolver
  protected lateinit var pdfFiles: PdfFilesLocal

  @Before
  fun setUp() = runTest {
    appContext = RuntimeEnvironment.getApplication()
    clearPreferencesDataStore(
        appContext,
        "com.github.se.pooltrack.model.subscription.pdf.PdfFilesKt",
        "pdfFilesDataStore",
    )
    resolver = mockk(relaxed = true)
    // A relaxed mock would hand out an endless empty stream, which a copy would never finish.
    every { resolver.openInputStream(any()) } returns null
    pdfFiles = PdfFilesLocal(ResolverContext(appContext, resolver), currentUid)
  }

  protected fun serve(uri: String, content: String) {
    every { resolver.openInputStream(Uri.parse(uri)) } answers
        {
          ByteArrayInputStream(content.toByteArray())
        }
  }

  protected fun fileOf(uri: String) = File(requireNotNull(Uri.parse(uri).path))

  protected fun copiesDirectory() = File(appContext.filesDir, "pdfs")

  /**
   * Waits, in real time (the copies run on another thread), until [condition] holds. It suspends so
   * that the collector started in the background of the test gets to run meanwhile.
   */
  protected suspend fun eventually(what: String, condition: suspend () -> Boolean) {
    repeat(POLL_ATTEMPTS) {
      if (condition()) return
      withContext(Dispatchers.Default) { delay(POLL_DELAY_MS) }
    }
    assertTrue("Never happened: $what", condition())
  }

  protected fun answer(cursor: MatrixCursor) {
    every { resolver.query(any(), any(), any(), any(), any()) } returns cursor
  }
}
