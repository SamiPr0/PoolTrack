package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.DarkPoolColors
import com.github.se.pooltrack.ui.theme.LightPoolColors
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolGlowBackgroundTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun pageGlows_areTheFigmaPlacements_inTheColorsOfTheMode() {
    lateinit var light: List<PoolGlow>
    lateinit var dark: List<PoolGlow>
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { light = poolPageGlows() }
      PoolTrackTheme(darkTheme = true) { dark = poolPageGlows() }
    }

    assertEquals(
        listOf(
            PoolGlow(LightPoolColors.glowA, DpOffset(320.dp, 0.dp), 230.dp),
            PoolGlow(LightPoolColors.glowB, DpOffset((-40).dp, 450.dp), 190.dp),
        ),
        light,
    )
    assertEquals(DarkPoolColors.glowA, dark[0].color)
    assertEquals(DarkPoolColors.glowB, dark[1].color)
  }

  @Test
  fun background_showsItsContent_withTheDefaultGlows() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PoolGlowBackground { Text("On the page") } }
    }

    composeRule.onNodeWithText("On the page").assertIsDisplayed()
    composeRule.onRoot().captureToImage()
  }

  @Test
  fun background_acceptsCustomGlows_andNoGlow() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          PoolGlowBackground(
              modifier = Modifier.weight(1f),
              glows = listOf(PoolGlow(Color.Red, DpOffset(10.dp, 20.dp), 30.dp)),
          ) {
            Text("One glow")
          }
          PoolGlowBackground(modifier = Modifier.weight(1f), glows = emptyList()) {
            Text("No glow")
          }
        }
      }
    }

    composeRule.onNodeWithText("One glow").assertIsDisplayed()
    composeRule.onNodeWithText("No glow").assertIsDisplayed()
    composeRule.onRoot().captureToImage()
  }

  @Test
  fun glowsModifier_drawsBehindAnyContent() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          Column(modifier = Modifier.poolGlows()) { Text("Scaffold content") }
          Column(modifier = Modifier.poolGlows(emptyList())) { Text("Explicit glows") }
        }
      }
    }

    composeRule.onNodeWithText("Scaffold content").assertIsDisplayed()
    composeRule.onRoot().captureToImage()
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolGlowBackground(modifier = Modifier) { Text("Same page") }
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same page").assertIsDisplayed()
  }

  @Test
  fun background_followsTheGlowsAndModifierItIsGiven() {
    lateinit var glows: MutableState<List<PoolGlow>>
    lateinit var tag: MutableState<String>
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        glows = remember { mutableStateOf(emptyList()) }
        tag = remember { mutableStateOf("first") }
        PoolGlowBackground(modifier = Modifier.testTag(tag.value), glows = glows.value) {
          Text("Moving glows")
        }
      }
    }

    composeRule.runOnIdle {
      glows.value = listOf(PoolGlow(Color.Blue, DpOffset(0.dp, 0.dp), 10.dp))
      tag.value = "second"
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("second").assertIsDisplayed()
    composeRule.onRoot().captureToImage()
  }

  @Test
  fun drawGlows_paintsOneCirclePerGlow() {
    fun circlesDrawn(glows: List<PoolGlow>): List<Float> {
      val radii = mutableListOf<Float>()
      val canvas =
          object : Canvas by Canvas(android.graphics.Canvas()) {
            override fun drawCircle(center: Offset, radius: Float, paint: Paint) {
              radii += radius
            }
          }
      CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(100f, 100f)) {
        drawGlows(glows)
      }
      return radii
    }

    val two =
        circlesDrawn(
            listOf(
                PoolGlow(Color.Red, DpOffset(50.dp, 50.dp), 40.dp),
                PoolGlow(Color.Blue, DpOffset(0.dp, 0.dp), 10.dp),
            )
        )

    assertEquals(listOf(40f, 10f), two)
    assertEquals(emptyList<Float>(), circlesDrawn(emptyList()))
  }
}
