package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsItsContent_andFillsTheWidthItIsGiven() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Box(Modifier.width(200.dp)) {
          PoolCard(modifier = Modifier.testTag("card")) { Text("Inside") }
        }
      }
    }

    composeRule.onNodeWithText("Inside").assertIsDisplayed()
    composeRule.onNodeWithTag("card").assertWidthIsEqualTo(200.dp)
  }

  @Test
  fun acceptsAnotherColorAndShape() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolCard(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Red,
            shape = RectangleShape,
        ) {
          Text("Custom")
        }
      }
    }

    composeRule.onNodeWithText("Custom").assertIsDisplayed()
  }

  @Test
  fun hairlineBorder_isTheThinOutlineVariantStroke() {
    var width = 0.dp
    var matchesTheme = false
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        val border = poolHairlineBorder()
        width = border.width
        matchesTheme =
            border.brush ==
                androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant)
      }
    }

    composeRule.waitForIdle()
    assertEquals(PoolDimens.BorderHairline, width)
    assertEquals(true, matchesTheme)
  }

  @Test
  fun previews_render() {
    composeRule.setContent {
      PoolCardLightPreview()
      PoolCardDarkPreview()
    }

    composeRule.onAllNodesWithText("Default card").assertCountEquals(2)
  }
}
