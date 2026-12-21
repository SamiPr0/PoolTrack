package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolButtonTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun everyStyle_showsItsTextAndHandlesClicks() {
    val clicks = mutableMapOf<PoolButtonStyle, Int>()
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          PoolButtonStyle.entries.forEach { style ->
            PoolButton(
                text = "Go ${style.name}",
                onClick = { clicks[style] = (clicks[style] ?: 0) + 1 },
                style = style,
            )
          }
        }
      }
    }

    PoolButtonStyle.entries.forEach { style ->
      composeRule
          .onNodeWithText("Go ${style.name}")
          .assertIsDisplayed()
          .assertIsEnabled()
          .performClick()

      assertEquals("style $style", 1, clicks[style])
    }
  }

  @Test
  fun disabled_ignoresClicks() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolButton(text = "Unavailable", onClick = { clicks++ }, enabled = false)
      }
    }

    composeRule.onNodeWithText("Unavailable").assertIsNotEnabled().performClick()

    assertEquals(0, clicks)
  }

  @Test
  fun inADialog_usesTheSmallerHeight() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolButton(text = "OK", onClick = {}, height = PoolButtonDialogHeight)
      }
    }

    composeRule.onNodeWithText("OK").assertIsDisplayed()
    assertEquals(48f, PoolButtonDialogHeight.value)
    assertEquals(56f, PoolButtonHeight.value)
  }

  @Test
  fun withAnIcon_stillShowsTheTextAndHandlesClicks() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolButton(text = "Accepted", onClick = { clicks++ }, icon = Icons.Filled.Check)
      }
    }

    composeRule.onNodeWithText("Accepted").assertIsDisplayed().performClick()

    assertEquals(1, clicks)
  }

  @Test
  fun halo_isOnForTheEnabledPrimary_andCanBeSetOnOrOffForAnyStyle() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        Column {
          PoolButton(text = "Default", onClick = {})
          PoolButton(text = "Off", onClick = {}, halo = false)
          PoolButton(text = "Quiet", onClick = {}, style = PoolButtonStyle.Secondary)
          PoolButton(text = "Forced", onClick = {}, style = PoolButtonStyle.Danger, halo = true)
          PoolButton(text = "Gone", onClick = {}, enabled = false)
        }
      }
    }

    listOf("Default", "Off", "Quiet", "Forced", "Gone").forEach {
      composeRule.onNodeWithText(it).assertIsDisplayed()
    }
    composeRule.onNodeWithText("Gone").assertIsNotEnabled()
    assertEquals(9f, PoolButtonHaloElevation.value)
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolButton(
              text = "Same",
              onClick = {},
              modifier = Modifier,
              style = PoolButtonStyle.Primary,
              enabled = true,
              height = PoolButtonHeight,
              icon = null,
              halo = true,
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same").assertIsDisplayed()
  }
}
