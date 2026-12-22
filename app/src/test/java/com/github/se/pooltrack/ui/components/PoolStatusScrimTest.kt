package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val TAG = "scrim"
private val StatusBarHeight = 48.dp

@RunWith(RobolectricTestRunner::class)
class PoolStatusScrimTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun endsWhereThePageContentStarts() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PoolStatusScrim(Modifier.testTag(TAG)) }
    }

    showStatusBar(StatusBarHeight)

    composeRule.onNodeWithTag(TAG).assertHeightIsEqualTo(StatusBarHeight + PoolDimens.PageTop)
  }

  @Test
  fun withoutAStatusBar_coversOnlyThePageTop() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PoolStatusScrim(Modifier.testTag(TAG)) }
    }

    composeRule.onNodeWithTag(TAG).assertHeightIsEqualTo(PoolDimens.PageTop)
  }

  /** Robolectric has no system bars: send the window the insets a device would. */
  private fun showStatusBar(height: Dp) {
    val top = with(composeRule.density) { height.roundToPx() }
    val insets =
        WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, top, 0, 0))
            .build()
    composeRule.runOnUiThread {
      ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }
  }
}
