package com.github.se.pooltrack.model.entry

import com.github.se.pooltrack.model.auth.AuthRepository
import com.github.se.pooltrack.model.auth.AuthRepositoryProvider
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FirebaseTestApp
import com.github.se.pooltrack.utils.repositoryOrNull
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class EntryRepositoryProviderTest {

  private var previous: EntryRepository? = null

  private lateinit var previousAuth: AuthRepository
  private val auth = FakeAuthRepository(initialUser = FakeAuthRepository.GOOGLE_USER)

  @Before
  fun setUp() {
    // init() reads AuthRepositoryProvider, whose default builds the real Firebase repository.
    FirebaseTestApp.ensureInitialized(RuntimeEnvironment.getApplication())
    previousAuth = AuthRepositoryProvider.repository
    AuthRepositoryProvider.repository = auth
    previous = EntryRepositoryProvider.repositoryOrNull as? EntryRepository
  }

  @After
  fun tearDown() {
    EntryRepositoryProvider.repositoryOrNull = previous
    AuthRepositoryProvider.repository = previousAuth
  }

  @Test
  fun init_createsFirestoreRepository_whenNoneWasSet() {
    EntryRepositoryProvider.repositoryOrNull = null

    EntryRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertTrue(EntryRepositoryProvider.repository is EntryRepositoryFirestore)
  }

  @Test
  fun init_keepsExistingRepository_whenOneWasAlreadySet() {
    val fake = FakeEntryRepository()
    EntryRepositoryProvider.repository = fake

    EntryRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertSame(fake, EntryRepositoryProvider.repository)
  }
}
