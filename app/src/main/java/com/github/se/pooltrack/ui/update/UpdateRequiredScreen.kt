// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.model.update.AppUpdate
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.icons.ErrorIcon
import com.github.se.pooltrack.ui.icons.GiftIcon
import com.github.se.pooltrack.ui.theme.spacing
import java.util.Locale

object UpdateRequiredScreenTestTags {
  const val SCREEN = "UpdateRequiredScreen"
  const val TITLE = "UpdateRequiredTitle"
  const val VERSION = "UpdateRequiredVersion"
  const val NOTES = "UpdateRequiredNotes"
  const val PROGRESS = "UpdateRequiredProgress"
  const val MESSAGE = "UpdateRequiredMessage"
  const val CONFIRM_BUTTON = "UpdateRequiredConfirmButton"
  const val CANCEL_BUTTON = "UpdateRequiredCancelButton"
  const val SKIP_BUTTON = "UpdateRequiredSkipButton"
}

/** Bytes in a megabyte, to show the size of the update. */
private const val BYTES_PER_MB = 1024.0 * 1024.0
/** Converts a download fraction (0 to 1) to the percentage shown. */
private const val PERCENT = 100
/** The side of the gift, check and error icons above the title. */
private val ICON_SIZE = 64.dp
/** The height of the download progress bar. */
private val PROGRESS_HEIGHT = 8.dp
/** The release notes scroll beyond this height. */
private val NOTES_MAX_HEIGHT = 240.dp
/** A Markdown heading marker, `#` to `######`, with the space after it. */
private val HEADING_MARKER = Regex("^#{1,6}\\s*")
/** A Markdown list marker, `-` or `*`, at the start of a line. */
private val LIST_MARKER = Regex("^[-*]\\s+")
/** Three or more line breaks in a row, i.e. two or more blank lines. */
private val EXTRA_BLANK_LINES = Regex("\n{3,}")

/**
 * Shown instead of the whole app while a newer release exists: the user must install it before
 * using PoolTrack. It guides them through the download and the installation, and only after the
 * update failed several times does it offer to continue without it (until the next launch).
 * `PoolTrackApp` decides when to show it.
 */
@Composable
fun UpdateRequiredScreen(viewModel: UpdateViewModel = viewModel()) {
  val state by viewModel.state.collectAsState()
  UpdateRequiredContent(
      state = state,
      onConfirm = {
        if (state is UpdateUiState.ReadyToInstall) viewModel.onInstallClick()
        else viewModel.onUpdateClick()
      },
      onCancelDownload = viewModel::onCancelDownload,
      onSkip = viewModel::onSkipClick,
  )
}

/** The stateless part of [UpdateRequiredScreen]: its content follows [state]. */
@Composable
fun UpdateRequiredContent(
    state: UpdateUiState,
    onConfirm: () -> Unit,
    onCancelDownload: () -> Unit,
    onSkip: () -> Unit = {},
) {
  when (state) {
    UpdateUiState.None -> Unit
    is UpdateUiState.Available ->
        Screen(title = "Update required", confirmText = "Update", onConfirm = onConfirm) {
          Message("Install the new version to keep using PoolTrack.")
          VersionAndNotes(state.update)
        }
    is UpdateUiState.Downloading ->
        Screen(
            title = "Downloading update",
            confirmText = null,
            onConfirm = onConfirm,
            icon = null,
            cancelText = "Cancel",
            onCancel = onCancelDownload,
        ) {
          Progress(state.progress)
        }
    is UpdateUiState.ReadyToInstall ->
        Screen(
            title = "Ready to install",
            confirmText = "Install",
            onConfirm = onConfirm,
            icon = Icons.Filled.CheckCircle,
        ) {
          Message(
              if (state.needsPermission) {
                "Allow PoolTrack to install apps in the settings that just opened, then come " +
                    "back here."
              } else {
                "PoolTrack will close to finish the update. Open it again afterwards."
              }
          )
        }
    is UpdateUiState.Failed ->
        Screen(
            title = "Update failed",
            confirmText = "Retry",
            onConfirm = onConfirm,
            icon = ErrorIcon,
            isError = true,
            cancelText = if (state.canSkip) "Continue without updating" else null,
            onCancel = onSkip,
            cancelTag = UpdateRequiredScreenTestTags.SKIP_BUTTON,
        ) {
          Message("Couldn't download the update. Check your connection and try again.")
          if (state.canSkip) {
            Message("You can use PoolTrack now. The update is offered again next time you open it.")
          }
        }
  }
}

@Composable
private fun Screen(
    title: String,
    confirmText: String?,
    onConfirm: () -> Unit,
    icon: ImageVector? = GiftIcon,
    isError: Boolean = false,
    cancelText: String? = null,
    onCancel: () -> Unit = {},
    cancelTag: String = UpdateRequiredScreenTestTags.CANCEL_BUTTON,
    content: @Composable () -> Unit,
) {
  val spacing = MaterialTheme.spacing
  // The buttons float over the page, so the content keeps as far from both edges as they are tall:
  // it stays centred, and scrolls when enlarged text would run under them.
  var buttonsHeight by remember { mutableIntStateOf(0) }
  val clearance = with(LocalDensity.current) { buttonsHeight.toDp() }.coerceAtLeast(spacing.xxl)
  Box(
      modifier =
          Modifier.fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .poolGlows()
              .testTag(UpdateRequiredScreenTestTags.SCREEN)
  ) {
    Column(
        modifier =
            Modifier.fillMaxSize()
                .padding(horizontal = spacing.xl, vertical = clearance)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (icon != null) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(ICON_SIZE),
            tint =
                if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
      }
      Text(
          title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag(UpdateRequiredScreenTestTags.TITLE),
      )
      content()
    }
    Column(
        modifier =
            Modifier.align(Alignment.BottomCenter)
                .onSizeChanged { buttonsHeight = it.height }
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = spacing.lg, end = spacing.lg, bottom = spacing.s20),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      if (confirmText != null) {
        PoolButton(
            text = confirmText,
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().testTag(UpdateRequiredScreenTestTags.CONFIRM_BUTTON),
        )
      }
      if (cancelText != null) {
        PoolButton(
            text = cancelText,
            onClick = onCancel,
            style = PoolButtonStyle.Text,
            modifier = Modifier.fillMaxWidth().testTag(cancelTag),
        )
      }
    }
  }
}

@Composable
private fun VersionAndNotes(update: AppUpdate) {
  val size = if (update.sizeBytes > 0) " (${formatSize(update.sizeBytes)})" else ""
  Text(
      "Version ${update.version}$size",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.testTag(UpdateRequiredScreenTestTags.VERSION),
  )
  val notes = update.notes.toPlainNotes()
  if (notes.isNotEmpty()) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(max = NOTES_MAX_HEIGHT)
                .verticalScroll(rememberScrollState())
    ) {
      Text(
          notes,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag(UpdateRequiredScreenTestTags.NOTES),
      )
    }
  }
}

@Composable
private fun Progress(progress: Float?) {
  val modifier =
      Modifier.fillMaxWidth().height(PROGRESS_HEIGHT).testTag(UpdateRequiredScreenTestTags.PROGRESS)
  val color = MaterialTheme.colorScheme.primary
  val track = MaterialTheme.colorScheme.outlineVariant
  if (progress == null) {
    LinearProgressIndicator(
        modifier = modifier,
        color = color,
        trackColor = track,
        strokeCap = StrokeCap.Round,
    )
    ProgressLabel("Starting download…")
  } else {
    LinearProgressIndicator(
        progress = fractionOf(progress),
        modifier = modifier,
        color = color,
        trackColor = track,
        strokeCap = StrokeCap.Round,
    )
    ProgressLabel("${(progress * PERCENT).toInt()}%")
  }
}

/** The fraction as the lambda the progress bar reads while drawing. */
private fun fractionOf(fraction: Float): () -> Float = { fraction }

@Composable
private fun ProgressLabel(text: String) {
  Text(
      text,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
  )
}

@Composable
private fun Message(text: String) {
  Text(
      text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag(UpdateRequiredScreenTestTags.MESSAGE),
  )
}

/** Formats [bytes] in megabytes with one decimal, e.g. `12.3 MB`. */
internal fun formatSize(bytes: Long): String =
    String.format(Locale.getDefault(), "%.1f MB", bytes / BYTES_PER_MB)

/**
 * Turns GitHub's Markdown release notes into plain text the screen can show: headings and bold
 * markers are dropped and list items get a bullet.
 */
internal fun String.toPlainNotes(): String =
    lines()
        .map { line ->
          line
              .trim()
              .replace(HEADING_MARKER, "")
              .replace(LIST_MARKER, "• ")
              .replace("**", "")
              .replace("__", "")
        }
        .joinToString("\n")
        .replace(EXTRA_BLANK_LINES, "\n\n")
        .trim()
