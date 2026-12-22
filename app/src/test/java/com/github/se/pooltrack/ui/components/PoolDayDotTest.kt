package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolDayDotTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun everyState_withOrWithoutARing_hasTheSameSize() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Row {
          DayDotState.entries.forEach { PoolDayDot(it, Modifier.testTag(it.name)) }
          PoolDayDot(
              DayDotState.Done,
              Modifier.testTag("ringed"),
              ring = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    (DayDotState.entries.map { it.name } + "ringed").forEach {
      composeRule
          .onNodeWithTag(it)
          .assertWidthIsEqualTo(PoolDayDotSize)
          .assertHeightIsEqualTo(PoolDayDotSize)
    }
  }
}
