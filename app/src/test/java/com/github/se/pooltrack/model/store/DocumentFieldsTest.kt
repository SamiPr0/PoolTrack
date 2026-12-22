package com.github.se.pooltrack.model.store

import android.util.Log
import com.github.se.pooltrack.utils.T0
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DocumentFieldsTest {

  private val now = T0 + 10_000L

  @Before
  fun setUp() {
    mockkStatic(Log::class)
    every { Log.w(any<String>(), any<String>()) } returns 0
  }

  @After fun tearDown() = unmockkAll()

  private fun <T> decode(data: Map<String, Any?>, decode: DocumentFields.() -> T): T? =
      decodeDocument("things", "id-1", data, now, decode)

  @Test
  fun decodeDocument_returnsTheDecodedValue_forAValidDocument() {
    assertEquals("a", decode(mapOf("name" to "a")) { string("name", 5) })
  }

  @Test
  fun decodeDocument_isNullAndLogsWhy_forAnInvalidDocument() {
    assertNull(decode(mapOf("name" to "")) { string("name", 5) })
    // The collection and the reason, never the id: an entry's holds the time of a pool visit.
    verify {
      Log.w(any<String>(), match<String> { "things" in it && "name" in it && "id-1" !in it })
    }
  }

  @Test
  fun keys_rejectsAMissingRequiredKey() {
    assertNull(decode(mapOf("a" to 1)) { keys(setOf("a", "b")) })
  }

  @Test
  fun keys_rejectsAnUnknownKey() {
    assertNull(decode(mapOf("a" to 1, "z" to 1)) { keys(setOf("a")) })
  }

  @Test
  fun keys_acceptsRequiredAndOptionalKeys() {
    assertEquals(Unit, decode(mapOf("a" to 1, "o" to 2)) { keys(setOf("a"), setOf("o")) })
    assertEquals(Unit, decode(mapOf("a" to 1)) { keys(setOf("a"), setOf("o")) })
  }

  @Test
  fun string_rejectsWrongTypesAndLengths() {
    assertNull(decode(mapOf("s" to 1)) { string("s", 3) })
    assertNull(decode(mapOf("s" to null)) { string("s", 3) })
    assertNull(decode(mapOf("s" to "")) { string("s", 3) })
    assertNull(decode(mapOf("s" to "abcd")) { string("s", 3) })
    assertEquals("abc", decode(mapOf("s" to "abc")) { string("s", 3) })
  }

  @Test
  fun string_countsCharactersNotUtf16Units() {
    val emojis = "\uD83C\uDFCA".repeat(3)

    assertEquals(emojis, decode(mapOf("s" to emojis)) { string("s", 3) })
    assertNull(decode(mapOf("s" to emojis + "a")) { string("s", 3) })
  }

  @Test
  fun nullableString_acceptsNullAndAbsent_butNotAWrongType() {
    assertEquals(Unit, decode(mapOf("s" to null)) { assertNull(nullableString("s", 3)) })
    assertEquals(Unit, decode(emptyMap()) { assertNull(nullableString("s", 3)) })
    assertNull(decode(mapOf("s" to 5)) { nullableString("s", 3) })
  }

  @Test
  fun pastEpochMilli_acceptsTheBounds_andRejectsOutsideThem() {
    assertEquals(MIN_EPOCH_MILLI, decode(mapOf("t" to MIN_EPOCH_MILLI)) { pastEpochMilli("t") })
    val latest = now + CLOCK_SLACK_MILLIS
    assertEquals(latest, decode(mapOf("t" to latest)) { pastEpochMilli("t") })
    assertNull(decode(mapOf("t" to MIN_EPOCH_MILLI - 1)) { pastEpochMilli("t") })
    assertNull(decode(mapOf("t" to latest + 1)) { pastEpochMilli("t") })
    assertNull(decode(mapOf("t" to null)) { pastEpochMilli("t") })
  }

  @Test
  fun whole_numbers_acceptLongsAndInts_butNotFractionsOrStrings() {
    assertEquals(5L, decode(mapOf("n" to 5L)) { nullableLong("n", 1L..9L) })
    assertEquals(5, decode(mapOf("n" to 5)) { nullableInt("n", 1..9) })
    assertNull(decode(mapOf("n" to 5.0)) { nullableLong("n", 1L..9L) })
    assertNull(decode(mapOf("n" to "5")) { nullableLong("n", 1L..9L) })
    assertNull(decode(mapOf("n" to 0L)) { nullableLong("n", 1L..9L) })
    assertNull(decode(mapOf("n" to 10)) { nullableInt("n", 1..9) })
  }

  @Test
  fun nullableLong_isNull_forNullAndAbsent() {
    assertEquals(Unit, decode(mapOf("n" to null)) { assertNull(nullableLong("n", 1L..9L)) })
    assertEquals(Unit, decode(emptyMap()) { assertNull(nullableInt("n", 1..9)) })
  }

  @Test
  fun nullableNumber_acceptsAnyNumberInRange() {
    assertEquals(2.5, decode(mapOf("p" to 2.5)) { nullableNumber("p", 0.0..10.0) })
    assertEquals(3.0, decode(mapOf("p" to 3L)) { nullableNumber("p", 0.0..10.0) })
    assertNull(decode(mapOf("p" to -0.01)) { nullableNumber("p", 0.0..10.0) })
    assertNull(decode(mapOf("p" to 10.5)) { nullableNumber("p", 0.0..10.0) })
    assertNull(decode(mapOf("p" to "2")) { nullableNumber("p", 0.0..10.0) })
    assertEquals(Unit, decode(mapOf("p" to null)) { assertNull(nullableNumber("p", 0.0..10.0)) })
  }

  @Test
  fun boolean_defaultsWhenAbsent_andRejectsWrongTypes() {
    assertFalse(decode(emptyMap()) { boolean("b", default = false) }!!)
    assertEquals(true, decode(mapOf("b" to true)) { boolean("b", default = false) })
    assertNull(decode(mapOf("b" to "true")) { boolean("b", default = false) })
    assertNull(decode(mapOf("b" to null)) { boolean("b", default = false) })
  }
}
