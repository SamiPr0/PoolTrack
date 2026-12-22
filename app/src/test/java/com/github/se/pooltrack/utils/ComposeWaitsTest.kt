package com.github.se.pooltrack.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import kotlin.concurrent.thread
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val SHORT_TIMEOUT_MILLIS = 100L

@RunWith(RobolectricTestRunner::class)
class ComposeWaitsTest {

  @get:Rule val composeRule = createComposeRule()

  /** Shows the node only once a background thread has finished, like a rendered PDF page. */
  private fun showAfterBackgroundWork(shown: () -> Boolean) {
    composeRule.setContent {
      if (shown()) {
        Box(Modifier.testTag(TAG).semantics { contentDescription = DESCRIPTION }) { Text("page") }
      }
    }
  }

  @Test
  fun awaitTagAndDescription_waitForANodeAddedOffTheMainThread() {
    var shown by mutableStateOf(false)
    showAfterBackgroundWork { shown }

    thread { shown = true }
    composeRule.awaitTag(TAG)
    composeRule.awaitContentDescription(DESCRIPTION)

    composeRule.onNodeWithTag(TAG).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(DESCRIPTION).assertIsDisplayed()
  }

  @Test
  fun awaitNode_fails_whenTheNodeNeverAppears() {
    showAfterBackgroundWork { false }

    assertThrows(ComposeTimeoutException::class.java) {
      composeRule.awaitTag(TAG, SHORT_TIMEOUT_MILLIS)
    }
  }

  private companion object {
    const val TAG = "page"
    const val DESCRIPTION = "Pass page"
  }
}
