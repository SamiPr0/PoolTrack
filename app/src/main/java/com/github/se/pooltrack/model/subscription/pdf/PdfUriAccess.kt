package com.github.se.pooltrack.model.subscription.pdf

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns

/** The label of a PDF whose provider gives no file name. */
const val DEFAULT_DISPLAY_NAME = "Subscription"

/** Keeps the PDF at [uri] readable across app and device restarts. */
fun ContentResolver.keepReadable(uri: Uri) {
  takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
}

/** Gives back the permission taken by [keepReadable]; a no-op if it is not held (any more). */
fun ContentResolver.releaseReadable(uri: Uri) {
  try {
    releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
  } catch (_: SecurityException) {
    // The permission was not held (any more), so there is nothing to give back.
  }
}

/** The file name of the PDF at [uri] via its content provider, or [DEFAULT_DISPLAY_NAME]. */
fun ContentResolver.displayNameOf(uri: Uri): String =
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
    } ?: DEFAULT_DISPLAY_NAME
