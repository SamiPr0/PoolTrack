// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.entry

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.se.pooltrack.model.backup.FirebaseMocks
import com.github.se.pooltrack.model.clearPreferencesDataStore
import com.github.se.pooltrack.model.productionPreferencesDataStore
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

internal const val OLDEST_AT = 1_000L
internal const val MIDDLE_AT = 2_000L
internal const val NEWEST_AT = 3_000L

/** What [EntryRepositoryLocalTest] and [EntryRepositoryLocalChangeTest] share. */
@RunWith(RobolectricTestRunner::class)
abstract class EntryRepositoryLocalTestBase {

  protected val oldest = Entry(timestampEpochMilli = OLDEST_AT, subscriptionId = "pass-a")
  protected val middle = Entry(timestampEpochMilli = MIDDLE_AT, subscriptionId = null)
  protected val newest = Entry(timestampEpochMilli = NEWEST_AT, subscriptionId = "pass-b")

  protected val currentUid = MutableStateFlow<String?>("user-1")

  protected lateinit var appContext: Context
  internal lateinit var firebase: FirebaseMocks
  protected lateinit var repository: EntryRepositoryLocal

  @Before
  fun setUp() = runTest {
    appContext = RuntimeEnvironment.getApplication()
    clearPreferencesDataStore(appContext, FILE_CLASS, PROPERTY)
    firebase = FirebaseMocks(uid = "user-1")
    repository = EntryRepositoryLocal(appContext, currentUid)
  }

  @After
  fun tearDown() {
    unmockkAll()
  }

  protected suspend fun seedLegacy(key: Preferences.Key<String>, raw: String) {
    productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).edit { it[key] = raw }
  }

  protected companion object {
    const val FILE_CLASS = "com.github.se.pooltrack.model.entry.EntryRepositoryLocalKt"
    const val PROPERTY = "entryDataStore"
    val LEGACY_JSON_KEY = stringPreferencesKey("entries_json")
    val LEGACY_TIMESTAMPS_KEY = stringPreferencesKey("entry_timestamps")
  }
}
