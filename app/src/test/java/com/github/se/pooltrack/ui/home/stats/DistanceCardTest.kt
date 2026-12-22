package com.github.se.pooltrack.ui.home.stats

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Month
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DistanceCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun deltaLabel_comparesWithLastMonth() {
    assertEquals("+1.2 km vs Oct", deltaLabel(7.4, 6.2, Month.OCTOBER, Locale.ENGLISH))
    assertEquals("-0.5 km vs Oct", deltaLabel(5.0, 5.5, Month.OCTOBER, Locale.ENGLISH))
    assertNull(deltaLabel(5.0, 0.0, Month.OCTOBER, Locale.ENGLISH))
    assertEquals(
        deltaLabel(2.0, 1.0, Month.MAY, Locale.getDefault()),
        deltaLabel(2.0, 1.0, Month.MAY),
    )
  }

  @Test
  fun showsTheMonthTheDeltaAndTheBest() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        DistanceCard(7.4, 6.2, 10.0, Month.OCTOBER, Modifier.testTag("d"), Locale.ENGLISH)
      }
    }

    composeRule.onNodeWithText("DISTANCE THIS MONTH").assertIsDisplayed()
    composeRule.onNodeWithText("7.4").assertIsDisplayed()
    composeRule.onNodeWithText("+1.2 km vs Oct").assertIsDisplayed()
    composeRule.onNodeWithText("Best month 10 km").assertIsDisplayed()
  }

  @Test
  fun works_withNoBestMonthYet_andTheDefaultLocale() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { DistanceCard(0.0, 0.0, 0.0, Month.OCTOBER) }
    }

    composeRule.onNodeWithText("0 km").assertIsDisplayed()
  }

  @Test
  fun recomposes_withoutChanges_andWhenAnArgumentChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    var arg by androidx.compose.runtime.mutableStateOf(1.0)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        DistanceCard(arg, 1.0, 2.0, Month.MAY)
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()
    composeRule.runOnIdle { arg = 2.0 }
    composeRule.waitForIdle()
  }

  @Test
  fun recomposes_whenEveryParameterChanges() {
    var km by androidx.compose.runtime.mutableStateOf(1.0)
    var month by androidx.compose.runtime.mutableStateOf(Month.MAY)
    var locale by androidx.compose.runtime.mutableStateOf(Locale.ENGLISH)
    var modifier by androidx.compose.runtime.mutableStateOf<Modifier>(Modifier)

    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { DistanceCard(km, 1.0, 2.0, month, modifier, locale) }
    }

    composeRule.runOnIdle {
      km = 2.0
      month = Month.JUNE
      locale = Locale.US
      modifier = Modifier.testTag("changed")
    }
    composeRule.waitForIdle()
  }
}
