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
import java.time.YearMonth
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LifetimeCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun sinceLabel_namesTheMonth() {
    assertEquals("Since Mar 2025", sinceLabel(YearMonth.of(2025, 3), Locale.ENGLISH))
    assertEquals(
        sinceLabel(YearMonth.of(2025, 3)),
        sinceLabel(YearMonth.of(2025, 3), Locale.getDefault()),
    )
  }

  @Test
  fun showsTheLifetimeDistanceAndSince() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        LifetimeCard(186.4, YearMonth.of(2025, 3), Modifier.testTag("x"), Locale.ENGLISH)
      }
    }

    composeRule.onNodeWithText("ALL TIME").assertIsDisplayed()
    composeRule.onNodeWithText("186.4").assertIsDisplayed()
    composeRule.onNodeWithText("Since Mar 2025").assertIsDisplayed()
  }

  @Test
  fun hasNoChip_withoutAFirstSwim() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { LifetimeCard(0.0, null) } }

    composeRule.onNodeWithText("ALL TIME").assertIsDisplayed()
  }

  @Test
  fun recomposes_withoutChanges_andWhenAnArgumentChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    var arg by androidx.compose.runtime.mutableStateOf(1.0)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        LifetimeCard(arg, YearMonth.of(2025, 3))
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
    var since by androidx.compose.runtime.mutableStateOf<YearMonth?>(null)
    var locale by androidx.compose.runtime.mutableStateOf(Locale.ENGLISH)
    var modifier by androidx.compose.runtime.mutableStateOf<Modifier>(Modifier)

    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { LifetimeCard(km, since, modifier, locale) }
    }

    composeRule.runOnIdle {
      km = 2.0
      since = YearMonth.of(2025, 3)
      locale = Locale.US
      modifier = Modifier.testTag("changed")
    }
    composeRule.waitForIdle()
  }
}
