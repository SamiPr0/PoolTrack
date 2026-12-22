package com.github.se.pooltrack.ui.entry

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EntryDetailsPageTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val pass =
      Subscription(id = "p", uri = "", displayName = "Unlimited pass", addedAtEpochMilli = 0L)

  private fun details(
      entry: Entry = Entry(1_000_000_000_000L, subscriptionId = "p"),
      duration: Duration? = null,
      cost: Double? = null,
      subscription: Subscription? = pass,
  ) =
      EntryDetails(
          entry = entry,
          swimDuration = duration,
          subscription = subscription,
          costOfEntry = cost,
          daysSincePreviousSwim = 4L,
      )

  private var edits = 0
  private var deletes = 0
  private var backs = 0
  private var addDistances = 0

  private fun show(details: EntryDetails?, darkTheme: Boolean = false) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = darkTheme) {
        EntryDetailsPage(
            details = details,
            onBack = { backs++ },
            onEdit = { edits++ },
            onDelete = { deletes++ },
            onAddDistance = { addDistances++ },
        )
      }
    }
  }

  @Test
  fun aLoggedSwim_showsTheDistanceInKilometres_andNoAddDistance() {
    show(details(Entry(1_000_000_000_000L, swimDistanceMeters = 1250)))

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SWIM_DISTANCE).assertTextContains("1.25")
    composeRule.onNodeWithText("km").assertIsDisplayed()
    composeRule.onNodeWithText("swum").assertIsDisplayed()
    composeRule
        .onAllNodesWithTag(EntryDetailsScreenTestTags.ADD_DISTANCE_BUTTON)
        .assertCountEquals(0)
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.DATE).assertIsDisplayed()
  }

  @Test
  fun aSwimWithoutDistance_offersToAddIt() {
    show(details(), darkTheme = true)

    composeRule.onNodeWithText("Not recorded").assertIsDisplayed()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.ADD_DISTANCE_BUTTON).performClick()

    assertEquals(1, addDistances)
  }

  @Test
  fun anOldEntry_showsItsDuration_andTheCostRow() {
    show(details(duration = Duration.ofMinutes(55), cost = 8.5))

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SWIM_DURATION).assertTextContains("55")
    composeRule.onNodeWithText("in the water").assertIsDisplayed()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.COST).assertIsDisplayed()
    composeRule
        .onAllNodesWithTag(EntryDetailsScreenTestTags.ADD_DISTANCE_BUTTON)
        .assertCountEquals(0)
  }

  @Test
  fun theDetails_namePassAndGap_withoutCostWhenThereIsNone() {
    show(details(subscription = null))

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SUBSCRIPTION).assertTextContains("None")
    composeRule
        .onNodeWithTag(EntryDetailsScreenTestTags.SINCE_PREVIOUS)
        .assertTextContains("4 days")
    composeRule.onAllNodesWithTag(EntryDetailsScreenTestTags.COST).assertCountEquals(0)
  }

  @Test
  fun theTopBarActions_reportTheirTaps() {
    show(details())

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.EDIT_BUTTON).performClick()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.DELETE_BUTTON).performClick()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.BACK_BUTTON).performClick()

    assertEquals(listOf(1, 1, 1), listOf(edits, deletes, backs))
  }

  @Test
  fun anEntryThatNoLongerExists_saysSo_andHasNoActions() {
    show(null)

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.NOT_FOUND_MESSAGE).assertIsDisplayed()
    composeRule.onAllNodesWithTag(EntryDetailsScreenTestTags.EDIT_BUTTON).assertCountEquals(0)
    composeRule.onAllNodesWithTag(EntryDetailsScreenTestTags.DELETE_BUTTON).assertCountEquals(0)
  }
}
