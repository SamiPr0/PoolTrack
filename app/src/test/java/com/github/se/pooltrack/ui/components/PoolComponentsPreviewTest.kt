package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The previews are the review sheet of the shared components: they must keep rendering. */
@RunWith(RobolectricTestRunner::class)
class PoolComponentsPreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun glowPagePreviews_render() {
    composeRule.setContent {
      GlowPageLightPreview()
      GlowPageDarkPreview()
    }

    composeRule.onAllNodesWithText("Your pass").assertCountEquals(2)
  }

  @Test
  fun dialogPreviews_render() {
    composeRule.setContent {
      DialogLightPreview()
      DialogDarkPreview()
    }

    composeRule.onAllNodesWithText("Delete entry?").assertCountEquals(2)
  }

  @Test
  fun fabAndDotsPreviews_render() {
    composeRule.setContent {
      Column {
        Box(Modifier.weight(1f)) { FabAndDotsLightPreview() }
        Box(Modifier.weight(1f)) { FabAndDotsDarkPreview() }
      }
    }

    composeRule.onAllNodesWithText("Add pass").assertCountEquals(2)
  }
}
