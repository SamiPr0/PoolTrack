// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription.passes

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EmptyPassesTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  /** Breaks if the no-active-pass message ignores the modifier it is given. */
  @Test
  fun noActivePass_appliesItsModifier() {
    composeRule.setContent { NoActivePass(Modifier.testTag(TAG)) }

    composeRule.onNodeWithTag(TAG).assertIsDisplayed()
  }

  private companion object {
    const val TAG = "noActivePass"
  }
}
