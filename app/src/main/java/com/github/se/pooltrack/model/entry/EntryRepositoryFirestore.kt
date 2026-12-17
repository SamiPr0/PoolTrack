package com.github.se.pooltrack.model.entry

import com.github.se.pooltrack.model.store.DocumentStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Keeps the confirmed entries in the [DocumentStore], so they follow the account to any device and
 * stay readable and writable offline.
 */
class EntryRepositoryFirestore(private val store: DocumentStore) : EntryRepository {

  override fun getEntries(): Flow<List<Entry>> =
      store.observe(ENTRIES_COLLECTION).map { documents ->
        documents
            .mapNotNull { entryFromDocument(it.id, it.data) }
            .sortedByDescending { it.timestamp }
      }

  override suspend fun addEntry(entry: Entry) {
    store.set(ENTRIES_COLLECTION, entry.documentId, entry.toDocument())
  }

  override suspend fun deleteEntry(entry: Entry) {
    store.delete(ENTRIES_COLLECTION, entry.documentId)
  }

  override suspend fun recordSwimDuration(entry: Entry, durationMillis: Long) {
    store.update(
        ENTRIES_COLLECTION,
        entry.documentId,
        mapOf(SWIM_DURATION_FIELD to durationMillis),
    )
  }

  override suspend fun recordSwimDistance(entry: Entry, meters: Int) {
    store.update(
        ENTRIES_COLLECTION,
        entry.documentId,
        mapOf(SWIM_DISTANCE_FIELD to meters, AWAITING_DISTANCE_FIELD to false),
    )
  }
}
