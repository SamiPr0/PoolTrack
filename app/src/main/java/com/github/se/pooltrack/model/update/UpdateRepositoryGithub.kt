package com.github.se.pooltrack.model.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private const val OWNER = "SamiPr0"
private const val REPO = "PoolTrack"
private const val LATEST_RELEASE_URL = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
private const val TRUSTED_DOWNLOAD_PREFIX = "https://github.com/$OWNER/$REPO/releases/download/"
private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
private const val UPDATES_DIR = "updates"

private val json = Json { ignoreUnknownKeys = true }

/**
 * An [UpdateRepository] that reads the latest GitHub release of the app and installs its APK.
 *
 * The APK is downloaded to the app's cache (so it never needs storage permissions), checked against
 * the size and SHA-256 the release publishes and against this app's package name, then handed to
 * the system installer. Android itself refuses to install an update of a package unless it is
 * signed with the same key, but it would install an APK of another package as a new app, hence the
 * name check.
 */
class UpdateRepositoryGithub(
    context: Context,
    private val http: HttpSource = UrlConnectionSource(),
    private val latestReleaseUrl: String = LATEST_RELEASE_URL,
    private val trustedUrlPrefix: String = TRUSTED_DOWNLOAD_PREFIX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val maxReleaseJsonBytes: Long = MAX_RELEASE_JSON_BYTES,
    private val maxApkBytes: Long = MAX_APK_BYTES,
    private val apkPackageName: (File) -> String? = { apk ->
      context.packageManager.getPackageArchiveInfo(apk.path, 0)?.packageName
    },
) : UpdateRepository {

  private val context = context.applicationContext

  override suspend fun checkForUpdate(currentVersion: String): AppUpdate? =
      withContext(ioDispatcher) {
        try {
          val text =
              http.open(latestReleaseUrl).use { it.body.readTextLimited(maxReleaseJsonBytes) }
          json.decodeFromString<GithubRelease>(text).toAppUpdate(trustedUrlPrefix)?.takeIf {
            isNewerVersion(it.version, currentVersion)
          }
        } catch (_: IOException) {
          null
        } catch (_: IllegalArgumentException) {
          // Malformed JSON (SerializationException is an IllegalArgumentException).
          null
        }
      }

  override fun download(update: AppUpdate): Flow<DownloadStatus> = flow {
    val apk = prepareApkFile(File(context.cacheDir, UPDATES_DIR), update.version)
    try {
      emit(DownloadStatus.Progress(null))
      val digest = MessageDigest.getInstance(CHECKSUM_ALGORITHM)
      val written =
          http.open(update.apkUrl).use { response ->
            val total = if (response.contentLength > 0) response.contentLength else update.sizeBytes
            copyApk(response.body, apk, digest, total, maxApkBytes) {
              emit(DownloadStatus.Progress(it))
            }
          }
      verify(update, written, digest.digest().toHex())
      verifyPackage(apk)
      emit(DownloadStatus.Finished(apk))
    } catch (e: Throwable) {
      deleteQuietly(apk)
      throw e
    }
  }
      .flowOn(ioDispatcher)

  override fun canInstall(): Boolean = context.packageManager.canRequestPackageInstalls()

  override fun install(apk: File): InstallResult {
    if (!canInstall()) {
      val settings =
          Intent(
                  Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                  "package:${context.packageName}".toUri(),
              )
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      return launch(settings, InstallResult.PERMISSION_REQUIRED)
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
    val installer =
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, APK_MIME_TYPE)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    return launch(installer, InstallResult.STARTED)
  }

  private fun launch(intent: Intent, onSuccess: InstallResult): InstallResult =
      try {
        context.startActivity(intent)
        onSuccess
      } catch (_: ActivityNotFoundException) {
        InstallResult.FAILED
      }

  private fun verify(update: AppUpdate, written: Long, sha256: String) {
    if (update.sizeBytes > 0 && written != update.sizeBytes) {
      throw IOException("Incomplete download: $written of ${update.sizeBytes} bytes")
    }
    if (update.sha256 != null && update.sha256 != sha256) {
      throw IOException("Checksum mismatch")
    }
  }

  private fun verifyPackage(apk: File) {
    if (apkPackageName(apk) != context.packageName) {
      throw IOException("The download is not an update of this app")
    }
  }
}
