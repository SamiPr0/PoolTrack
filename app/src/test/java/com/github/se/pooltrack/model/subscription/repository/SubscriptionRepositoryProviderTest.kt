package com.github.se.pooltrack.model.subscription.repository

import com.github.se.pooltrack.model.auth.AuthRepository
import com.github.se.pooltrack.model.auth.AuthRepositoryProvider
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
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
class SubscriptionRepositoryProviderTest {

  private var previous: SubscriptionRepository? = null

  private lateinit var previousAuth: AuthRepository
  private val auth = FakeAuthRepository(initialUser = FakeAuthRepository.GOOGLE_USER)

  @Before
  fun setUp() {
    // init() reads AuthRepositoryProvider, whose default builds the real Firebase repository.
    FirebaseTestApp.ensureInitialized(RuntimeEnvironment.getApplication())
    previousAuth = AuthRepositoryProvider.repository
    AuthRepositoryProvider.repository = auth
    previous = SubscriptionRepositoryProvider.repositoryOrNull as? SubscriptionRepository
  }

  @After
  fun tearDown() {
    SubscriptionRepositoryProvider.repositoryOrNull = previous
    AuthRepositoryProvider.repository = previousAuth
  }

  @Test
  fun init_createsFirestoreRepository_whenNoneWasSet() {
    SubscriptionRepositoryProvider.repositoryOrNull = null

    SubscriptionRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertTrue(SubscriptionRepositoryProvider.repository is SubscriptionRepositoryFirestore)
  }

  @Test
  fun init_keepsExistingRepository_whenOneWasAlreadySet() {
    val fake = FakeSubscriptionRepository()
    SubscriptionRepositoryProvider.repository = fake

    SubscriptionRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertSame(fake, SubscriptionRepositoryProvider.repository)
  }
}
