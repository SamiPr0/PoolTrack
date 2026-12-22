package com.github.se.pooltrack.model.store

import android.util.Log
import com.github.se.pooltrack.model.entry.entryFromDocument
import com.github.se.pooltrack.model.subscription.repository.activeSubscriptionFromDocument
import com.github.se.pooltrack.model.subscription.repository.subscriptionFromDocument
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Decodes the documents of `firebase/firestore/test/fixtures/document-cases.json`, the same ones
 * the rules tests send to the Firestore emulator: the app accepts a document if and only if
 * `firestore.rules` does, except for the cases marked `readable`: data an earlier version stored,
 * which the rules no longer let anyone write but the app must still read.
 */
class DocumentRulesParityTest {

  private val now = System.currentTimeMillis()

  @Before
  fun setUp() {
    mockkStatic(Log::class)
    every { Log.w(any<String>(), any<String>()) } returns 0
  }

  @After fun tearDown() = unmockkAll()

  @Test
  fun everyDocumentIsDecodedWhenTheRulesAcceptIt_orIsAReadableLegacyOne() {
    val cases = Json.parseToJsonElement(FIXTURE.readText()).jsonObject["cases"]!!.jsonArray
    assertTrue(cases.isNotEmpty())

    val mismatches = cases.map { it.jsonObject }.filter { decodes(it) != readable(it) }

    assertEquals(emptyList<String>(), mismatches.map { it.getValue("name").jsonPrimitive.content })
  }

  private fun readable(case: JsonObject): Boolean =
      (case["readable"] ?: case.getValue("valid")).jsonPrimitive.boolean

  private fun decodes(case: JsonObject): Boolean {
    val data = case.getValue("data").jsonObject.mapValues { (_, value) -> value.toKotlin() }
    val id = idOf(case, data)
    return when (case.getValue("collection").jsonPrimitive.content) {
      "entries" -> entryFromDocument(id, data, now) != null
      "subscriptions" -> subscriptionFromDocument(id, data, now) != null
      else -> activeSubscriptionFromDocument(id, data) != null
    }
  }

  private fun idOf(case: JsonObject, data: Map<String, Any?>): String {
    val id = case.getValue("id").jsonPrimitive.content
    if (id != "auto") return id
    return if (case.getValue("collection").jsonPrimitive.content == "subscriptions") {
      data["id"].toString()
    } else {
      "${data["timestampEpochMilli"]}_${data["subscriptionId"] ?: "none"}"
    }
  }

  /** A JSON value as the document store holds it: whole numbers as [Long], `$now` resolved. */
  private fun JsonElement.toKotlin(): Any? =
      when (this) {
        is JsonNull -> null
        is JsonObject -> now + getValue("\$now").jsonPrimitive.content.toLong()
        is JsonArray -> map { it.toKotlin() }
        is JsonPrimitive ->
            when {
              isString -> content
              content == "true" || content == "false" -> content.toBoolean()
              content.toLongOrNull() != null -> content.toLong()
              else -> content.toDouble()
            }
      }

  private companion object {
    val FIXTURE = File("../firebase/firestore/test/fixtures/document-cases.json")
  }
}
