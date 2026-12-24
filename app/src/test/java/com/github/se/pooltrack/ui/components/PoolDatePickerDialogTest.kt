package com.github.se.pooltrack.ui.components

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDate
import java.util.Locale
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h914dp")
@RunWith(RobolectricTestRunner::class)
class PoolDatePickerDialogTest {

  @get:Rule val composeRule = createComposeRule()

  private lateinit var previousLocale: Locale

  @Before
  fun setUp() {
    previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.US)
  }

  @After fun tearDown() = Locale.setDefault(previousLocale)

  private fun day(date: String) = composeRule.onNodeWithText(date, substring = true)

  @Test
  fun daysOutsideTheBoundsCannotBeChosen() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolDatePickerDialog(
            selected = LocalDate.of(2025, 5, 15),
            onPicked = {},
            onDismiss = {},
            earliest = LocalDate.of(2025, 5, 10),
            latest = LocalDate.of(2025, 5, 20),
        )
      }
    }

    day("May 9, 2025").assertIsNotEnabled()
    day("May 10, 2025").assertIsEnabled()
    day("May 20, 2025").assertIsEnabled()
    day("May 21, 2025").assertIsNotEnabled()
  }
}
