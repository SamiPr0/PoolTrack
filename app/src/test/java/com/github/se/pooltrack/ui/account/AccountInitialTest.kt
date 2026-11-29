package com.github.se.pooltrack.ui.account

import com.github.se.pooltrack.model.auth.AuthUser
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountInitialTest {

  private fun user(displayName: String?, email: String?) =
      AuthUser(uid = "u", displayName = displayName, email = email, isAnonymous = false)

  @Test
  fun usesTheFirstLetterOfTheName_inUpperCase() {
    assertEquals("S", accountInitial(user("sami kabbaj", "x@example.com")))
  }

  @Test
  fun fallsBackToTheEmail_whenThereIsNoName() {
    assertEquals("X", accountInitial(user(null, "x@example.com")))
  }

  @Test
  fun fallsBackToTheEmail_whenTheNameIsBlank() {
    assertEquals("X", accountInitial(user("   ", "x@example.com")))
  }

  @Test
  fun ignoresABlankEmail() {
    assertEquals("?", accountInitial(user(null, "  ")))
  }

  @Test
  fun isAQuestionMark_whenThereIsNeitherNameNorEmail() {
    assertEquals("?", accountInitial(user(null, null)))
  }

  @Test
  fun isAQuestionMark_whenNobodyIsSignedIn() {
    assertEquals("?", accountInitial(null))
  }
}
