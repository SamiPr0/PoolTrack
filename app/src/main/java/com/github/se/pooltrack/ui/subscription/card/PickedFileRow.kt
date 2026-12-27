// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.subscription.card

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.github.se.pooltrack.model.subscription.pdf.displayNameOf
import com.github.se.pooltrack.model.subscription.pdf.pdfPageCount
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.singleLineUnlessEnlarged
import com.github.se.pooltrack.ui.components.textMinWidth
import com.github.se.pooltrack.ui.theme.spacing
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The name of a picked file and, for a PDF, how many pages it has. */
internal data class PickedFile(val name: String, val pages: Int?)

/** "PDF · 1 page", "PDF · 3 pages", or "Image" for a file without pages. */
internal fun pickedFileKind(pages: Int?): String =
    when (pages) {
      null -> "Image"
      1 -> "PDF · 1 page"
      else -> "PDF · $pages pages"
    }

internal suspend fun loadPickedFile(
    context: Context,
    uri: String,
    dispatcher: CoroutineDispatcher,
): PickedFile =
    withContext(dispatcher) {
      val parsed = uri.toUri()
      PickedFile(context.contentResolver.displayNameOf(parsed), pdfPageCount(context, parsed))
    }

/** The file at [uri], read off the main thread; null until it is. */
@Composable
internal fun rememberPickedFile(
    uri: String,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): PickedFile? {
  val context = LocalContext.current
  val file = remember(uri) { mutableStateOf<PickedFile?>(null) }
  LaunchedEffect(uri) { file.value = loadPickedFile(context, uri, dispatcher) }
  return file.value
}

/** The picked file of the "add a pass" form: its thumbnail, name, kind and a "Change" button. */
@Composable
internal fun PickedFileRow(
    uri: String,
    file: PickedFile?,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  FlowRow(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
      itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    PassThumbnail(uri = uri)
    Column(Modifier.weight(1f).textMinWidth(FileTextMinWidth)) {
      if (file != null) {
        Text(
            text = file.name,
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onSurface,
            maxLines = singleLineUnlessEnlarged(),
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = pickedFileKind(file.pages),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
      }
    }
    PoolButton(
        text = "Change",
        onClick = onChange,
        style = PoolButtonStyle.Text,
        height = PoolButtonDialogHeight,
        modifier = Modifier.testTag(PICKED_FILE_CHANGE_TAG),
    )
  }
}

private val FileTextMinWidth = 112.dp

internal const val PICKED_FILE_CHANGE_TAG = "PickedFileChange"
