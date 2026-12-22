package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistorySnackbarHostTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun show(actionLabel: String?, onResult: (SnackbarResult) -> Unit = {}) {
    val state = SnackbarHostState()
    composeTestRule.setContent {
      Box(Modifier.fillMaxSize()) {
        HistorySnackbarHost(state, Modifier.align(Alignment.BottomCenter))
      }
      LaunchedEffect(Unit) {
        onResult(state.showSnackbar("Entry added", actionLabel, duration = SnackbarDuration.Long))
      }
    }
  }

  @Test
  fun snackbarHost_showsTheMessage_andTheAction() {
    show(actionLabel = "Undo")

    composeTestRule.onNodeWithText("Entry added").assertIsDisplayed()
    composeTestRule.onNodeWithText("Undo").assertIsDisplayed()
  }

  @Test
  fun snackbarHost_performsTheAction_whenTapped() {
    var result: SnackbarResult? = null
    show(actionLabel = "Undo") { result = it }

    composeTestRule.onNodeWithText("Undo").performClick()
    composeTestRule.waitForIdle()

    assertEquals(SnackbarResult.ActionPerformed, result)
  }

  @Test
  fun snackbarHost_showsAMessageWithoutAction() {
    show(actionLabel = null)

    composeTestRule.onNodeWithText("Entry added").assertIsDisplayed()
  }
}
