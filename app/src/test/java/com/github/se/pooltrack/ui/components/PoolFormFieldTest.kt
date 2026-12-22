package com.github.se.pooltrack.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolFormFieldTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun aWrongValue_keepsItsLabelAndValue_inAPlainField() {
    composeRule.setContent {
      PoolTrackTheme {
        PoolFormField(
            value = "abc",
            onValueChange = {},
            label = "Amount",
            isError = true,
            modifier = Modifier.testTag("field"),
        )
      }
    }

    composeRule.onNodeWithTag("field").assertTextContains("abc")
    composeRule.onNodeWithText("Amount", useUnmergedTree = true).assertExists()
  }
}
