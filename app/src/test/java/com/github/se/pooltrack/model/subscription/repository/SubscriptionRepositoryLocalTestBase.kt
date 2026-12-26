// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.model.subscription.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.provider.OpenableColumns
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.se.pooltrack.model.ResolverContext
import com.github.se.pooltrack.model.backup.FirebaseMocks
import com.github.se.pooltrack.model.clearPreferencesDataStore
import com.github.se.pooltrack.model.productionPreferencesDataStore
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** What [SubscriptionRepositoryLocalTest] and [SubscriptionRepositoryLocalChangeTest] share. */
@RunWith(RobolectricTestRunner::class)
abstract class SubscriptionRepositoryLocalTestBase {

  protected val pdfUri = "content://docs/pass.pdf"
  protected val currentUid = MutableStateFlow<String?>("user-1")

  protected lateinit var appContext: Context
  protected lateinit var resolver: ContentResolver
  internal lateinit var firebase: FirebaseMocks
  protected lateinit var repository: SubscriptionRepositoryLocal

  @Before
  fun setUp() = runTest {
    appContext = RuntimeEnvironment.getApplication()
    clearPreferencesDataStore(appContext, FILE_CLASS, PROPERTY)
    resolver = mockk(relaxed = true)
    answerDisplayName("pass.pdf")
    firebase = FirebaseMocks(uid = "user-1")
    repository = SubscriptionRepositoryLocal(ResolverContext(appContext, resolver), currentUid)
  }

  @After
  fun tearDown() {
    unmockkAll()
  }

  protected fun answerCursor(cursor: Cursor?) {
    every { resolver.query(any(), any(), any(), any(), any()) } returns cursor
  }

  protected fun answerDisplayName(name: String?) {
    val cursor = MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME))
    cursor.addRow(arrayOf<Any?>(name))
    answerCursor(cursor)
  }

  protected fun stored(id: String, addedAt: Long) =
      Subscription(id = id, uri = pdfUri, displayName = id, addedAtEpochMilli = addedAt)

  protected suspend fun seedLegacy(subscriptionsJson: String, activeId: String?) {
    productionPreferencesDataStore(appContext, FILE_CLASS, PROPERTY).edit { prefs ->
      prefs[LEGACY_SUBSCRIPTIONS_KEY] = subscriptionsJson
      activeId?.let { prefs[LEGACY_ACTIVE_ID_KEY] = it }
    }
  }

  protected companion object {
    const val FILE_CLASS =
        "com.github.se.pooltrack.model.subscription.repository.SubscriptionRepositoryLocalKt"
    const val PROPERTY = "subscriptionDataStore"
    val LEGACY_SUBSCRIPTIONS_KEY = stringPreferencesKey("subscriptions_json")
    val LEGACY_ACTIVE_ID_KEY = stringPreferencesKey("active_subscription_id")
  }
}
