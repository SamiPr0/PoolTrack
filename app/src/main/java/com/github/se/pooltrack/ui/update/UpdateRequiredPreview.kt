package com.github.se.pooltrack.ui.update

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.model.update.AppUpdate
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.io.File

/** A Medium Phone (411 x 914 dp), the Android Studio device the previews are checked on. */
private const val MEDIUM_PHONE = "spec:width=411dp,height=914dp"

/** The download progress the "Downloading" previews show, as in Figma (42%). */
private const val PREVIEW_PROGRESS = 0.42f

/** The size of the previewed update, 12.3 MB as in Figma. */
private const val PREVIEW_SIZE_BYTES = 12_900_000L

private val PreviewUpdate =
    AppUpdate(
        version = "1.2.0",
        notes = "• New look for every screen\n• Faster pass loading\n• Fixes for the swim log",
        apkUrl = "https://example.com/PoolTrack-1.2.0.apk",
        sizeBytes = PREVIEW_SIZE_BYTES,
        sha256 = null,
    )

@Composable
private fun UpdatePreview(state: UpdateUiState, darkTheme: Boolean) {
  PoolTrackTheme(darkTheme = darkTheme) {
    UpdateRequiredContent(state, onConfirm = {}, onCancelDownload = {})
  }
}

@Preview(name = "Available · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun AvailableLightPreview() {
  UpdatePreview(UpdateUiState.Available(PreviewUpdate), darkTheme = false)
}

@Preview(name = "Available · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun AvailableDarkPreview() {
  UpdatePreview(UpdateUiState.Available(PreviewUpdate), darkTheme = true)
}

@Preview(name = "Downloading · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun DownloadingLightPreview() {
  UpdatePreview(UpdateUiState.Downloading(PreviewUpdate, PREVIEW_PROGRESS), darkTheme = false)
}

@Preview(name = "Downloading · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun DownloadingDarkPreview() {
  UpdatePreview(UpdateUiState.Downloading(PreviewUpdate, PREVIEW_PROGRESS), darkTheme = true)
}

@Preview(name = "Ready to install · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun ReadyToInstallLightPreview() {
  UpdatePreview(
      UpdateUiState.ReadyToInstall(PreviewUpdate, File("PoolTrack.apk")),
      darkTheme = false,
  )
}

@Preview(name = "Ready to install · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun ReadyToInstallDarkPreview() {
  UpdatePreview(
      UpdateUiState.ReadyToInstall(PreviewUpdate, File("PoolTrack.apk")),
      darkTheme = true,
  )
}

@Preview(name = "Ready · permission · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun ReadyPermissionLightPreview() {
  UpdatePreview(
      UpdateUiState.ReadyToInstall(PreviewUpdate, File("PoolTrack.apk"), needsPermission = true),
      darkTheme = false,
  )
}

@Preview(name = "Ready · permission · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun ReadyPermissionDarkPreview() {
  UpdatePreview(
      UpdateUiState.ReadyToInstall(PreviewUpdate, File("PoolTrack.apk"), needsPermission = true),
      darkTheme = true,
  )
}

@Preview(name = "Failed · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun FailedLightPreview() {
  UpdatePreview(UpdateUiState.Failed(PreviewUpdate, "Download failed"), darkTheme = false)
}

@Preview(name = "Failed · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun FailedDarkPreview() {
  UpdatePreview(UpdateUiState.Failed(PreviewUpdate, "Download failed"), darkTheme = true)
}

@Preview(name = "Failed · can skip · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun FailedCanSkipLightPreview() {
  UpdatePreview(
      UpdateUiState.Failed(PreviewUpdate, "Download failed", failures = MAX_FAILURES_BEFORE_SKIP),
      darkTheme = false,
  )
}

@Preview(name = "Failed · can skip · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
internal fun FailedCanSkipDarkPreview() {
  UpdatePreview(
      UpdateUiState.Failed(PreviewUpdate, "Download failed", failures = MAX_FAILURES_BEFORE_SKIP),
      darkTheme = true,
  )
}
