// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.update.AppUpdate
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.account.SignInScreen
import com.github.se.pooltrack.ui.account.SignInScreenTestTags
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.poolstay.PoolStayContent
import com.github.se.pooltrack.ui.poolstay.PoolStayScreenTestTags
import com.github.se.pooltrack.ui.poolstay.PoolStayState
import com.github.se.pooltrack.ui.subscription.card.WalletCard
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.update.UpdateRequiredContent
import com.github.se.pooltrack.ui.update.UpdateRequiredScreenTestTags
import com.github.se.pooltrack.ui.update.UpdateUiState
import com.github.se.pooltrack.utils.FakeAuthRepository
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LARGEST_FONT_SCALE = 2f
// Robolectric ignores a method asking for exactly 1, the size of the design.
private const val SMALL_FONT_SCALE = 0.85f
private const val LONG_TEXT_LINES = 60
private const val LONG_PASS_NAME = "The yearly pass of the municipal swimming pool by the lake"

/** A short phone: every control stays reachable, and none covers another. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp", fontScale = LARGEST_FONT_SCALE)
class LargeFontScreensTest {

  @get:Rule val composeRule = createComposeRule()

  private fun show(content: @Composable () -> Unit) {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { content() } }
  }

  private fun top(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot().top

  private fun bottom(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot().bottom

  private fun showDialog() = show {
    PoolDialog(
        title = "Title",
        onDismissRequest = {},
        actions = {
          PoolButton(text = "Cancel", onClick = {})
          PoolButton(text = "Confirm", onClick = {})
        },
    ) {
      Column { repeat(LONG_TEXT_LINES) { Text("Line $it") } }
    }
  }

  /** Breaks if a dialog taller than the screen pushes its actions off it. */
  @Test
  fun dialogActions_stayOnScreen_underContentTallerThanIt() {
    showDialog()

    composeRule.onNodeWithText("Cancel").assertIsDisplayed()
    composeRule.onNodeWithText("Confirm").assertIsDisplayed()
    composeRule.onNodeWithText("Line ${LONG_TEXT_LINES - 1}").performScrollTo().assertIsDisplayed()
  }

  /** Breaks if enlarged dialog actions are squeezed side by side. */
  @Test
  fun dialogActions_stack() {
    showDialog()

    val cancel = composeRule.onNodeWithText("Cancel").getUnclippedBoundsInRoot()
    val confirm = composeRule.onNodeWithText("Confirm").getUnclippedBoundsInRoot()
    assertTrue(confirm.top >= cancel.bottom)
  }

  /** Breaks if dialog actions stack when the text is not enlarged. */
  @Test
  @Config(fontScale = SMALL_FONT_SCALE)
  fun dialogActions_shareARow_whenNotEnlarged() {
    showDialog()

    assertEquals(
        composeRule.onNodeWithText("Cancel").getUnclippedBoundsInRoot().top,
        composeRule.onNodeWithText("Confirm").getUnclippedBoundsInRoot().top,
    )
  }

  /** Breaks if the distance error can't be scrolled clear of the Save button. */
  @Test
  fun poolStay_scrollsTheDistanceErrorClearOfSave() {
    val waiting = Entry(timestampEpochMilli = 0L, awaitingDistance = true)
    show { PoolStayContent(PoolStayState.LogRequired(waiting), "0", false, {}, {}, {}) }

    composeRule.onNodeWithTag(PoolStayScreenTestTags.DISTANCE_ERROR).performScrollTo()

    composeRule.onNodeWithTag(PoolStayScreenTestTags.SAVE_BUTTON).assertIsDisplayed()
    assertTrue(
        bottom(PoolStayScreenTestTags.DISTANCE_ERROR) <= top(PoolStayScreenTestTags.SAVE_BUTTON)
    )
  }

  /** Breaks if the cancel button of a fresh entry is off screen for good. */
  @Test
  fun poolStay_scrollsToCancelEntry() {
    val entry = Entry(timestampEpochMilli = 0L)
    val window = PoolStayState.CancelWindow(entry, Duration.ZERO, Duration.ofMinutes(1))
    show { PoolStayContent(window, "", false, {}, {}, {}) }

    composeRule
        .onNodeWithTag(PoolStayScreenTestTags.CANCEL_BUTTON)
        .performScrollTo()
        .assertIsDisplayed()
  }

  /** Breaks if the update page runs under its buttons. */
  @Test
  fun updatePage_scrollsItsNotesClearOfTheButton() {
    val notes = List(LONG_TEXT_LINES) { "Change $it" }.joinToString("\n")
    val update = AppUpdate("9.9.9", notes, apkUrl = "", sizeBytes = 0L, sha256 = null)
    show { UpdateRequiredContent(UpdateUiState.Available(update), {}, {}) }

    composeRule.onNodeWithTag(UpdateRequiredScreenTestTags.NOTES).performScrollTo()

    composeRule.onNodeWithTag(UpdateRequiredScreenTestTags.CONFIRM_BUTTON).assertIsDisplayed()
    composeRule.onNodeWithTag(UpdateRequiredScreenTestTags.VERSION).performScrollTo()
    assertTrue(
        bottom(UpdateRequiredScreenTestTags.VERSION) <=
            top(UpdateRequiredScreenTestTags.CONFIRM_BUTTON)
    )
  }

  /** Breaks if the sign-in button can't be reached on a short screen. */
  @Test
  @Config(qualifiers = "w360dp-h320dp")
  fun signIn_scrollsToItsButton() {
    val viewModel = AccountViewModel(FakeAuthRepository())
    show { SignInScreen(viewModel) }

    composeRule
        .onNodeWithTag(SignInScreenTestTags.SIGN_IN_BUTTON)
        .performScrollTo()
        .assertIsDisplayed()
  }

  private fun passNameLines(): Int {
    show {
      WalletCard(
          Subscription(id = "a", uri = "", displayName = LONG_PASS_NAME, addedAtEpochMilli = 0L),
          isActive = true,
          usedCount = 0,
      )
    }
    val layouts = mutableListOf<TextLayoutResult>()
    composeRule.onNodeWithText(LONG_PASS_NAME, useUnmergedTree = true).performSemanticsAction(
        SemanticsActions.GetTextLayoutResult
    ) {
      it(layouts)
    }
    return layouts.single().lineCount
  }

  /** Breaks if an enlarged pass name is still cut to one line. */
  @Test fun passName_wraps() = assertTrue(passNameLines() > 1)

  /** Breaks if a long pass name is no longer cut to one line when the text is not enlarged. */
  @Test
  @Config(fontScale = SMALL_FONT_SCALE)
  fun passName_isOneLine_whenNotEnlarged() = assertEquals(1, passNameLines())
}
