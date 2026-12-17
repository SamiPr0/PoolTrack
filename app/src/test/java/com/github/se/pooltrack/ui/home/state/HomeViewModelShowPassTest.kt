package com.github.se.pooltrack.ui.home.state

import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelShowPassTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()

  private val withPdf =
      Subscription(id = "a", uri = "content://a", displayName = "A", addedAtEpochMilli = 1L)
  private val restored = Subscription(id = "r", uri = "", displayName = "R", addedAtEpochMilli = 2L)

  private fun viewModel(repository: FakeSubscriptionRepository) =
      HomeViewModel(FakeEntryRepository(), repository, FakeAuthRepository())

  @Test
  fun needsPdf_isTrue_whenTheActivePassHasNoPdf() {
    val viewModel = viewModel(FakeSubscriptionRepository(listOf(restored), "r"))

    assertTrue(viewModel.needsPdf)
  }

  @Test
  fun needsPdf_isFalse_whenTheActivePassHasAPdf() {
    val viewModel = viewModel(FakeSubscriptionRepository(listOf(withPdf), "a"))

    assertFalse(viewModel.needsPdf)
  }

  @Test
  fun needsPdf_isFalse_whenNoPassIsActive() {
    assertFalse(viewModel(FakeSubscriptionRepository()).needsPdf)
  }

  @Test
  fun onPdfPicked_attachesThePdfThenOpens_whenAPdfWasPicked() = runTest {
    val repository = FakeSubscriptionRepository(listOf(restored), "r")
    var opened = 0

    viewModel(repository).onPdfPicked("content://picked") { opened++ }

    assertEquals("content://picked", repository.storedSubscriptions.single().uri)
    assertEquals(1, opened)
  }

  @Test
  fun onPdfPicked_doesNothing_whenThePickerWasCancelled() = runTest {
    val repository = FakeSubscriptionRepository(listOf(restored), "r")
    var opened = 0

    viewModel(repository).onPdfPicked(null) { opened++ }

    assertEquals("", repository.storedSubscriptions.single().uri)
    assertEquals(0, opened)
  }

  @Test
  fun onPdfPicked_doesNothing_whenNoPassIsActive() = runTest {
    var opened = 0

    viewModel(FakeSubscriptionRepository()).onPdfPicked("content://picked") { opened++ }

    assertEquals(0, opened)
  }
}
