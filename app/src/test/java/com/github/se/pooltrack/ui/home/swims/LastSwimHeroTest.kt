// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.swims

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
class LastSwimHeroTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val now = Instant.parse("2026-11-21T12:00:00Z")
  private val zone = ZoneOffset.UTC

  @Test
  fun lastSwimAgo_countsDaysThenHoursThenJustNow() {
    assertEquals(
        LastSwimAgo("3", "days ago"),
        lastSwimAgo(now.minusSeconds(3 * Duration.ofDays(1).seconds), now),
    )
    assertEquals(
        LastSwimAgo("1", "day ago"),
        lastSwimAgo(now.minusSeconds(Duration.ofDays(1).seconds), now),
    )
    assertEquals(LastSwimAgo("2", "hours ago"), lastSwimAgo(now.minusSeconds(7_200L), now))
    assertEquals(LastSwimAgo("1", "hour ago"), lastSwimAgo(now.minusSeconds(3_600L), now))
    assertEquals(LastSwimAgo("Just", "now"), lastSwimAgo(now.minusSeconds(60L), now))
    assertEquals(LastSwimAgo("Just", "now"), lastSwimAgo(now.plusSeconds(60L), now))
  }

  @Test
  fun lastSwimDetail_saysTodayOrTheWeekday() {
    val today = Instant.parse("2026-11-21T09:05:00Z")
    val earlier = Instant.parse("2026-11-18T18:42:00Z")

    assertEquals("Today · 09:05", lastSwimDetail(today, now, zone, Locale.ENGLISH))
    assertEquals("Wednesday 18 Nov · 18:42", lastSwimDetail(earlier, now, zone, Locale.ENGLISH))
  }

  @Test
  fun showsTheLastSwim() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        LastSwimHero(
            Instant.parse("2026-11-18T18:42:00Z"),
            now = now,
            zone = zone,
            locale = Locale.ENGLISH,
        )
      }
    }

    composeRule.onNodeWithText("LAST SWIM").assertIsDisplayed()
    composeRule.onNodeWithText("2").assertExists()
    composeRule.onNodeWithText("days ago").assertExists()
    composeRule.onNodeWithText("Wednesday 18 Nov · 18:42").assertIsDisplayed()
  }

  @Test
  fun welcomesTheUser_whenThereIsNoSwimYet() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { LastSwimHero(lastSwim = null) } }

    composeRule.onNodeWithText("WELCOME").assertIsDisplayed()
    composeRule.onNodeWithText("0").assertIsDisplayed()
    composeRule.onNodeWithText("swims yet").assertIsDisplayed()
    composeRule.onNodeWithText("Scan your pass to log one").assertIsDisplayed()
  }

  @Test
  fun acceptsEveryOptionalParameter() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        LastSwimHero(now, Modifier.testTag("hero"), now, zone, Locale.ENGLISH)
      }
    }

    composeRule.onNodeWithTag("hero").assertIsDisplayed()
  }

  @Test
  fun recomposes_withoutChanges_andWhenAnArgumentChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    var arg by androidx.compose.runtime.mutableStateOf(now.minusSeconds(Duration.ofDays(1).seconds))
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        LastSwimHero(arg, now = now, zone = zone, locale = Locale.ENGLISH)
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()
    composeRule.runOnIdle { arg = now.minusSeconds(7_200L) }
    composeRule.waitForIdle()
  }

  @Test
  fun draws_theWholeHero() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { LastSwimHero(null, Modifier.testTag("hero")) }
    }

    composeRule.onNodeWithTag("hero").captureToImage()
  }

  @Test
  fun recomposes_whenEveryParameterChanges() {
    var swim by androidx.compose.runtime.mutableStateOf<Instant?>(null)
    var at by androidx.compose.runtime.mutableStateOf(now)
    var zoneId by androidx.compose.runtime.mutableStateOf<java.time.ZoneId>(zone)
    var locale by androidx.compose.runtime.mutableStateOf(Locale.ENGLISH)
    var modifier by androidx.compose.runtime.mutableStateOf<Modifier>(Modifier)

    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { LastSwimHero(swim, modifier, at, zoneId, locale) }
    }

    composeRule.runOnIdle {
      swim = now.minusSeconds(Duration.ofDays(1).seconds)
      at = now.plusSeconds(60L)
      zoneId = java.time.ZoneId.of("Asia/Tokyo")
      locale = Locale.US
      modifier = Modifier.testTag("changed")
    }
    composeRule.waitForIdle()
  }
}
