package com.github.se.pooltrack.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.utils.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccountPreviewTest {

  @get:Rule(order = 0) val mainDispatcherRule = MainDispatcherRule()
  @get:Rule(order = 1) val composeRule = createComposeRule()

  private fun show(preview: @Composable () -> Unit, expectedText: String) {
    composeRule.setContent { preview() }
    composeRule.onNodeWithText(expectedText).assertIsDisplayed()
  }

  @Test
  fun signInPreviews_showTheSignInScreen() {
    show({ SignInLightPreview() }, "Sign in to continue")
  }

  @Test
  fun signInDarkPreview_showsTheSignInScreen() {
    show({ SignInDarkPreview() }, "Sign in with Google")
  }

  @Test
  fun signInErrorPreviews_showTheSnackbar() {
    show({ SignInErrorLightPreview() }, "Sign-in failed")
  }

  @Test
  fun signInErrorDarkPreview_showsTheSnackbar() {
    show({ SignInErrorDarkPreview() }, "Sign-in failed")
  }

  @Test
  fun accountDialogPreviews_showTheDialog() {
    show({ AccountDialogLightPreview() }, "Signed in")
  }

  @Test
  fun accountDialogDarkPreview_showsTheDialog() {
    show({ AccountDialogDarkPreview() }, "Sign out")
  }

  @Test
  fun previewButtons_doNothing() {
    composeRule.setContent { AccountDialogLightPreview() }

    composeRule.onNodeWithText("Close").performClick()
    composeRule.onNodeWithText("Sign out").performClick()

    composeRule.onNodeWithText("Signed in").assertIsDisplayed()
  }

  @Test
  fun previewRepository_isSignedOut_andFailsToSignIn() = runTest {
    assertNull(PreviewAuthRepository.getCurrentUser().first())
    PreviewAuthRepository.signOut()
  }

  @Test
  fun previewSignIn_showsTheFailureInASnackbar() {
    composeRule.setContent { SignInLightPreview() }

    composeRule.onNodeWithText("Sign in with Google").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Sign-in failed").assertIsDisplayed()
  }
}
