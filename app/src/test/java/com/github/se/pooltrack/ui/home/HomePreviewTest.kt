package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.theme.WaterDepth
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Composes the page of every Home preview, so the previews cannot break unnoticed. */
@Config(qualifiers = "w411dp-h914dp")
@RunWith(RobolectricTestRunner::class)
class HomePreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun show(state: HomeUiState, depth: WaterDepth, scrolled: Int) {
    composeRule.setContent { HomePage(state, depth, scrolled) }
    composeRule.onNodeWithText(HOME_TITLE).assertExists()
  }

  @Test fun default() = show(PreviewDefault, WaterDepth.Surface, 0)

  @Test fun empty() = show(PreviewEmpty, WaterDepth.Surface, 0)

  @Test fun expired() = show(PreviewExpired, WaterDepth.Surface, 0)

  @Test fun loading() = show(HomeUiState(userName = "Sami"), WaterDepth.Surface, 0)

  @Test fun scrolledShallow() = show(PreviewDefault, WaterDepth.Shallow, SCROLLED_SHALLOW)

  @Test fun scrolledDeep() = show(PreviewDefault, WaterDepth.Deep, SCROLLED_DEEP)

  @Test fun scrolledToTheEnd() = show(PreviewDefault, WaterDepth.Abyss, SCROLLED_FAR)

  @Test
  @Config(qualifiers = "w411dp-h914dp-night")
  fun defaultInDark() = show(PreviewDefault, WaterDepth.Surface, 0)
}
