package com.github.se.pooltrack.model.backup

import com.github.se.pooltrack.model.store.StoredDocument
import com.github.se.pooltrack.model.store.userCollection
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Best-effort mirrors [data] to `users/{uid}/{collection}/{docId}` in Firestore, if a user is
 * currently signed in. A signed-out user, or any failure (offline, quota, etc.), is silently
 * skipped - this must never break the local write it's decorating.
 */
suspend fun mirrorToFirestore(collection: String, docId: String, data: Map<String, Any?>) {
  val uid = Firebase.auth.currentUser?.uid ?: return
  runCatching { userCollection(uid, collection).document(docId).set(data).awaitResult() }
}

/** The best-effort counterpart to [mirrorToFirestore], removing the mirrored document. */
suspend fun deleteFromFirestore(collection: String, docId: String) {
  val uid = Firebase.auth.currentUser?.uid ?: return
  runCatching { userCollection(uid, collection).document(docId).delete().awaitResult() }
}

/**
 * The best-effort counterpart of [mirrorToFirestore] for restoring: every document (id and fields)
 * under `users/{uid}/{collection}`, or `null` if nobody is signed in or the read failed (e.g.
 * offline), so a failed restore is never worse than having no backup.
 */
suspend fun fetchFromFirestore(collection: String): List<StoredDocument>? {
  val uid = Firebase.auth.currentUser?.uid ?: return null
  return runCatching {
    userCollection(uid, collection).get().awaitResult().documents.mapNotNull { doc ->
      doc.data?.let { StoredDocument(doc.id, it) }
    }
  }
      .getOrNull()
}

private fun userCollection(uid: String, collection: String) =
    Firebase.firestore.userCollection(uid, collection)

/**
 * Bridges a Play Services [Task] into a suspend call, without needing the
 * kotlinx-coroutines-play-services artifact just for this one call.
 */
internal suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
  addOnSuccessListener { continuation.resume(it) }
  addOnFailureListener { continuation.resumeWithException(it) }
}
