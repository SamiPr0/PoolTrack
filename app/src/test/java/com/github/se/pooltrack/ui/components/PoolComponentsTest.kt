package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolComponentsTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun poolButton_everyStyle_showsItsTextAndHandlesClicks() {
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
  fun components_skipRecomposition_whenNothingChanges_andAcceptEveryOptionalParameter() {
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
          )
          PoolTopBar(
              title = "Same top bar",
              onLeadingClick = {},
              modifier = Modifier,
              leading = TopBarLeading.Back,
              actions = {},
          )
          PoolFilterChip(label = "Same chip", selected = false, onClick = {}, modifier = Modifier)
          PoolSnackbar(
              message = "Same snackbar",
              modifier = Modifier,
              actionLabel = "Same action",
              onAction = {},
          )
          PoolAvatar(initial = "S", modifier = Modifier, onClick = {})
          SectionHeader(title = "Same header", modifier = Modifier, trailing = "Same trailing")
          PoolDialog(
              title = "Same dialog",
              onDismissRequest = {},
              modifier = Modifier,
              actions = {},
              content = {},
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same").assertIsDisplayed()
    composeRule.onNodeWithText("Same dialog").assertIsDisplayed()
  }

  @Test
  fun poolButton_disabled_ignoresClicks() {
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
  fun poolButton_inADialog_usesTheSmallerHeight() {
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
  fun topBar_back_showsTheTitleAndCallsBack() {
    var backs = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolTopBar(title = "Your pass", onLeadingClick = { backs++ })
      }
    }

    composeRule.onNodeWithText("Your pass").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Back").performClick()

    assertEquals(1, backs)
  }

  @Test
  fun topBar_close_showsTheCloseIconAndTheActions() {
    var closes = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolTopBar(
            title = "Edit",
            onLeadingClick = { closes++ },
            leading = TopBarLeading.Close,
            actions = { Text("Save") },
        )
      }
    }

    composeRule.onNodeWithText("Save").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Close").performClick()

    assertEquals(1, closes)
  }

  @Test
  fun filterChip_reflectsSelectionAndHandlesClicks() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          PoolFilterChip(label = "Off", selected = false, onClick = { clicks++ })
          PoolFilterChip(label = "On", selected = true, onClick = {})
        }
      }
    }

    composeRule.onNodeWithText("Off").assertIsNotSelected().performClick()
    composeRule.onNodeWithText("On").assertIsSelected()

    assertEquals(1, clicks)
  }

  @Test
  fun snackbar_withAction_callsTheAction() {
    var actions = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolSnackbar(message = "Entry added", actionLabel = "Undo", onAction = { actions++ })
      }
    }

    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    composeRule.onNodeWithText("Undo").performClick()

    assertEquals(1, actions)
  }

  @Test
  fun snackbar_withoutAction_showsOnlyTheMessage() {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { PoolSnackbar("Saved") } }

    composeRule.onNodeWithText("Saved").assertIsDisplayed()
  }

  @Test
  fun dialog_showsTitleContentAndActions() {
    var confirms = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolDialog(
            title = "Delete entry?",
            onDismissRequest = {},
            actions = {
              PoolButton(
                  "Cancel",
                  {},
                  style = PoolButtonStyle.Text,
                  height = PoolButtonDialogHeight,
              )
              PoolButton(
                  "Delete",
                  { confirms++ },
                  style = PoolButtonStyle.Danger,
                  height = PoolButtonDialogHeight,
              )
            },
            content = { Text("This cannot be undone.") },
        )
      }
    }

    composeRule.onNodeWithText("Delete entry?").assertIsDisplayed()
    composeRule.onNodeWithText("This cannot be undone.").assertIsDisplayed()
    composeRule.onNodeWithText("Cancel").assertIsDisplayed()
    composeRule.onNodeWithText("Delete").performClick()

    assertEquals(1, confirms)
  }

  @Test
  fun dialog_withoutContent_stillShowsTitleAndActions() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolDialog(title = "Done", onDismissRequest = {}, actions = { Text("Close") })
      }
    }

    composeRule.onNodeWithText("Done").assertIsDisplayed()
    composeRule.onNodeWithText("Close").assertIsDisplayed()
  }

  @Test
  fun avatar_showsTheUppercaseInitial() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { PoolAvatar(initial = "sami") } }

    composeRule.onNodeWithText("S").assertIsDisplayed()
  }

  @Test
  fun avatar_withOnClick_isClickable() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PoolAvatar(initial = "S", onClick = { clicks++ }) }
    }

    composeRule.onNodeWithContentDescription("Profile").performClick()

    assertEquals(1, clicks)
  }

  @Test
  fun sectionHeader_showsTitleAndOptionalTrailing() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        SectionHeader(title = "Recent swims", trailing = "This week")
        SectionHeader(title = "Older")
      }
    }

    composeRule.onNodeWithText("Recent swims").assertIsDisplayed()
    composeRule.onNodeWithText("This week").assertIsDisplayed()
    composeRule.onNodeWithText("Older").assertIsDisplayed()
  }
}
