package com.github.se.pooltrack.model.subscription.zoom

import com.github.se.pooltrack.utils.FakePassZoomRepository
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
class PassZoomRepositoryProviderTest {

  private var previous: PassZoomRepository? = null

  @Before
  fun setUp() {
    previous = PassZoomRepositoryProvider.repositoryOrNull as? PassZoomRepository
  }

  @After
  fun tearDown() {
    PassZoomRepositoryProvider.repositoryOrNull = previous
  }

  @Test
  fun init_createsOnDeviceRepository_whenNoneWasSet() {
    PassZoomRepositoryProvider.repositoryOrNull = null

    PassZoomRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertTrue(PassZoomRepositoryProvider.repository is PassZoomRepositoryLocal)
  }

  @Test
  fun init_keepsExistingRepository_whenOneWasAlreadySet() {
    val fake = FakePassZoomRepository()
    PassZoomRepositoryProvider.repository = fake

    PassZoomRepositoryProvider.init(RuntimeEnvironment.getApplication())

    assertSame(fake, PassZoomRepositoryProvider.repository)
  }
}
