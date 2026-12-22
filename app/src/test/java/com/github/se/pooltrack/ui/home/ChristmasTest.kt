package com.github.se.pooltrack.ui.home

import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private const val TITLE = "Merry swim!"
private const val MESSAGE = "May your water be warm and your lane be free."
private const val ANIMATIONS_OFF = 0f
private const val EARLY_OPENING_MILLIS = 150L
private const val LATE_OPENING_MILLIS = 450L
private const val PAST_OPENING_MILLIS = 2_000L

private const val CHRISTMAS_EVE = "2026-12-24"
private const val CHRISTMAS_DAY = "2026-12-25"
private const val BOXING_DAY = "2026-12-26"
private const val BEFORE_CHRISTMAS = "2026-12-23"
private const val AFTER_CHRISTMAS = "2026-12-27"
private const val ANOTHER_MONTH = "2026-11-25"

private fun clockAt(date: String): Clock =
    Clock.fixed(Instant.parse("${date}T12:00:00Z"), ZoneOffset.UTC)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChristmasTest {

  @get:Rule val composeRule = createComposeRule()

  private fun show(date: String, dark: Boolean = true, open: Boolean = false) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = dark) {
        DeepEndFooter(onSwimBackUp = {}, clock = clockAt(date), initiallyOpen = open)
      }
    }
  }

  private fun openGift() {
    composeRule
        .onNodeWithContentDescription("Gift")
        .performSemanticsAction(SemanticsActions.OnClick)
  }

  private fun tree() = composeRule.onNodeWithTag(SunkenTreeTestTags.TREE, useUnmergedTree = true)

  @Test
  fun christmas_isThe24thToThe26thOfDecember() {
    listOf(CHRISTMAS_EVE, CHRISTMAS_DAY, BOXING_DAY).forEach {
      assertTrue(isChristmas(LocalDate.parse(it)))
    }
    listOf(BEFORE_CHRISTMAS, AFTER_CHRISTMAS, ANOTHER_MONTH).forEach {
      assertFalse(isChristmas(LocalDate.parse(it)))
    }
  }

  @Test
  fun otherDays_theGiftCannotBeOpened() {
    show(BEFORE_CHRISTMAS)

    composeRule.onNodeWithContentDescription("Gift").assertDoesNotExist()
    composeRule.onNodeWithText("The deep end").assertIsDisplayed()
  }

  @Test
  fun tappingTheGift_opensItAndShowsTheMessage() {
    show(CHRISTMAS_DAY)
    composeRule.mainClock.autoAdvance = false
    tree().captureToImage()

    openGift()
    composeRule.mainClock.advanceTimeBy(EARLY_OPENING_MILLIS)
    tree().captureToImage()
    composeRule.onNodeWithText("The deep end").assertIsDisplayed()

    composeRule.mainClock.advanceTimeBy(LATE_OPENING_MILLIS)
    tree().captureToImage()

    composeRule.mainClock.advanceTimeBy(PAST_OPENING_MILLIS)
    tree().captureToImage()
    composeRule.onNodeWithText(TITLE).assertIsDisplayed()
    composeRule.onNodeWithText(MESSAGE).assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Gift").assertDoesNotExist()
  }

  @Test
  fun anOpenGift_stillBurstsBubblesWhenTapped() {
    show(CHRISTMAS_EVE, dark = false, open = true)
    composeRule.mainClock.autoAdvance = false

    composeRule.onNodeWithTag(SunkenTreeTestTags.GIFT, useUnmergedTree = true).performTouchInput {
      click()
    }
    composeRule.mainClock.advanceTimeBy(LATE_OPENING_MILLIS)

    composeRule
        .onNodeWithTag(SunkenTreeTestTags.BUBBLES, useUnmergedTree = true)
        .assertIsDisplayed()
  }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChristmasReducedMotionTest {

  private object NoMotion : MotionDurationScale {
    override val scaleFactor = ANIMATIONS_OFF
  }

  @get:Rule val composeRule = createComposeRule(effectContext = NoMotion)

  @Test
  fun tappingTheGift_goesStraightToTheMessage() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        DeepEndFooter(onSwimBackUp = {}, clock = clockAt(BOXING_DAY))
      }
    }

    composeRule
        .onNodeWithContentDescription("Gift")
        .performSemanticsAction(SemanticsActions.OnClick)
    composeRule.waitForIdle()

    composeRule.onNodeWithText(TITLE).assertIsDisplayed()
    composeRule.onNodeWithTag(SunkenTreeTestTags.TREE, useUnmergedTree = true).captureToImage()
  }
}
