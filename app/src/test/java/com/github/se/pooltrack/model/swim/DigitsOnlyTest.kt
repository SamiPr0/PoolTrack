package com.github.se.pooltrack.model.swim

import org.junit.Assert.assertEquals
import org.junit.Test

class DigitsOnlyTest {

  @Test
  fun dropsEverythingButAsciiDigits() = assertEquals("120", digitsOnly(" 1,2m0-٣", maxLength = 9))

  @Test fun cutsAtTheMaximumLength() = assertEquals("123", digitsOnly("12345", maxLength = 3))
}
