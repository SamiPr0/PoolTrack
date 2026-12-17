package com.github.se.pooltrack.model.update

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private const val BUFFER_SIZE = 64 * 1024
private const val PERCENT = 100

/** The algorithm of the checksum a release publishes for its APK. */
internal const val CHECKSUM_ALGORITHM = "SHA-256"

/** The release description is a few kilobytes; anything above this is not a release. */
internal const val MAX_RELEASE_JSON_BYTES = 1_000_000L

/** The app is a few megabytes; anything far above this is not an update. */
internal const val MAX_APK_BYTES = 100L * 1024 * 1024

/**
 * Empties [dir] of APKs left over from earlier updates and interrupted downloads, recreates it and
 * returns the file the APK of [version] is to be written to.
 */
internal fun prepareApkFile(dir: File, version: String): File {
  dir.deleteRecursively()
  dir.mkdirs()
  return File(dir, "PoolTrack-$version.apk")
}

/**
 * Deletes [file] and says whether it is gone. Failing is harmless: the updates directory is cleared
 * before the next download anyway.
 */
internal fun deleteQuietly(file: File): Boolean = file.delete() || !file.exists()

/**
 * The whole percent, 0 to 100, of [written] bytes out of [total], or null when [total] is unknown.
 */
internal fun percentDone(written: Long, total: Long): Int? =
    if (total > 0) (written * PERCENT / total).toInt().coerceAtMost(PERCENT) else null

/**
 * Copies [input] to [target], feeding [digest] and calling [onProgress] whenever the whole percent
 * changes. Fails with an [IOException] when [total] or the bytes actually read exceed [maxBytes].
 * Returns the number of bytes written.
 */
internal suspend fun copyApk(
    input: InputStream,
    target: File,
    digest: MessageDigest,
    total: Long,
    maxBytes: Long,
    onProgress: suspend (Float) -> Unit,
): Long {
  if (total > maxBytes) throw IOException("Update is larger than $maxBytes bytes")
  var written = 0L
  var lastPercent = -1
  target.outputStream().use { out ->
    val buffer = ByteArray(BUFFER_SIZE)
    while (true) {
      currentCoroutineContext().ensureActive()
      val read = input.read(buffer)
      if (read < 0) break
      out.write(buffer, 0, read)
      digest.update(buffer, 0, read)
      written += read
      if (written > maxBytes) throw IOException("Update is larger than $maxBytes bytes")
      val percent = percentDone(written, total)
      if (percent != null && percent != lastPercent) {
        lastPercent = percent
        onProgress(percent / PERCENT.toFloat())
      }
    }
  }
  return written
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
