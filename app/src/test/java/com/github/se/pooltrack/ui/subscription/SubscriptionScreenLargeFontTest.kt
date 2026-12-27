// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LARGEST_FONT_SCALE = 2f

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp", fontScale = LARGEST_FONT_SCALE)
class SubscriptionScreenLargeFontTest : SubscriptionScreenTestBase() {

  /** Breaks if an enlarged active pass leaves no way down to the other passes. */
  @Test
  fun otherPasses_canBeScrolledTo_underAnEnlargedActivePass() {
    setScreen(repoWith(older, newer, activeId = newer.id))

    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST)
        .performScrollToNode(hasText(older.displayName))

    composeRule.onNodeWithText(older.displayName).assertIsDisplayed()
  }
}
