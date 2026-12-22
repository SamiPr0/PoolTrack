package com.github.se.pooltrack.ui.subscription.passes

import com.github.se.pooltrack.model.subscription.Subscription
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PassPageTest {

  private val passes =
      listOf(Subscription(id = "a", uri = "", displayName = "Pass", addedAtEpochMilli = 0L))

  @Test
  fun aPageOfAnExistingPassStaysOpen() {
    assertEquals(PassPage.Detail("a"), openPassPage(PassPage.Detail("a"), passes))
    assertEquals(PassPage.Edit("a"), openPassPage(PassPage.Edit("a"), passes))
    assertEquals(PassPage.Add("content://p"), openPassPage(PassPage.Add("content://p"), passes))
  }

  @Test
  fun aPageOfADeletedPassFallsBackToTheList() {
    assertNull(openPassPage(PassPage.Detail("gone"), passes))
    assertNull(openPassPage(PassPage.Edit("gone"), passes))
    assertNull(openPassPage(null, passes))
  }

  @Test
  fun backReturnsFromAnEditToItsPass_andFromTheRestToTheList() {
    assertEquals(PassPage.Detail("a"), pageBehind(PassPage.Edit("a")))
    assertNull(pageBehind(PassPage.Detail("a")))
    assertNull(pageBehind(PassPage.Add("content://p")))
  }
}
