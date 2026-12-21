package com.github.se.pooltrack.ui.account

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.BuildConfig
import com.github.se.pooltrack.model.auth.AuthUser
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccountDialogTest {

  @get:Rule val composeRule = createComposeRule()

  private var dismissals = 0
  private var signOuts = 0

  private fun show(user: AuthUser) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        AccountDialog(user = user, onDismiss = { dismissals++ }, onSignOut = { signOuts++ })
      }
    }
  }

  private fun user(name: String?, email: String?) =
      AuthUser("uid", displayName = name, email = email, isAnonymous = false)

  @Test
  fun showsTheNameBackupLineAndVersion() {
    show(user("Sami", "s@pool.io"))

    composeRule.onNodeWithText("Signed in").assertIsDisplayed()
    composeRule.onNodeWithText("Sami").assertIsDisplayed()
    composeRule.onNodeWithText("S").assertIsDisplayed()
    composeRule
        .onNodeWithText("Subscriptions and entries are backed up to the cloud.")
        .assertIsDisplayed()
    composeRule
        .onNodeWithTag(AppVersionTextTestTags.VERSION)
        .assertTextEquals("Version ${BuildConfig.VERSION_NAME}")
  }

  @Test
  fun closeDismissesWithoutSigningOut() {
    show(user("Sami", null))

    composeRule.onNodeWithText("Close").performClick()

    assertEquals(1, dismissals)
    assertEquals(0, signOuts)
  }

  @Test
  fun signOutCallsBack() {
    show(user("Sami", null))

    composeRule.onNodeWithTag(AccountButtonTestTags.SIGN_OUT_BUTTON).performClick()

    assertEquals(1, signOuts)
  }

  @Test
  fun accountName_prefersTheDisplayName() {
    assertEquals("Sami", accountName(user("Sami", "s@pool.io")))
  }

  @Test
  fun accountName_fallsBackToTheEmail_whenTheNameIsMissingOrBlank() {
    assertEquals("s@pool.io", accountName(user(null, "s@pool.io")))
    assertEquals("s@pool.io", accountName(user("  ", "s@pool.io")))
  }

  @Test
  fun accountName_fallsBackToAGenericLabel_whenThereIsNeitherNameNorEmail() {
    assertEquals("Your Google account", accountName(user(null, null)))
    assertEquals("Your Google account", accountName(user(null, " ")))
  }

  @Test
  fun staysTheSame_whenRecomposed_andShowsBothActionsSideBySide() {
    var ticks by mutableIntStateOf(0)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Text("tick $ticks")
        AccountDialog(
            user = user("Sami", null),
            onDismiss = { dismissals++ },
            onSignOut = { signOuts++ },
        )
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Close").assertIsDisplayed()
    composeRule.onNodeWithText("Sign out").assertIsDisplayed()
    composeRule.onNodeWithText("Sign out").performClick()
    assertEquals(1, signOuts)
  }
}
