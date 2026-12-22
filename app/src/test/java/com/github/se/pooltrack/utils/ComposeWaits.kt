package com.github.se.pooltrack.utils

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.waitUntilAtLeastOneExists

/** How long to wait for something rendered or loaded off the main thread, such as a PDF page. */
const val ASYNC_RENDER_TIMEOUT_MILLIS = 5_000L

/**
 * Waits until a node matching [matcher] is on screen. `waitForIdle` does not do this for content
 * produced off the main thread (the pass page of a PDF): it can return before the page is shown.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.awaitNode(
    matcher: SemanticsMatcher,
    timeoutMillis: Long = ASYNC_RENDER_TIMEOUT_MILLIS,
) = waitUntilAtLeastOneExists(matcher, timeoutMillis)

/** [awaitNode] for the node with the content description [description]. */
fun ComposeTestRule.awaitContentDescription(
    description: String,
    timeoutMillis: Long = ASYNC_RENDER_TIMEOUT_MILLIS,
) = awaitNode(hasContentDescription(description), timeoutMillis)

/** [awaitNode] for the node tagged [tag]. */
fun ComposeTestRule.awaitTag(tag: String, timeoutMillis: Long = ASYNC_RENDER_TIMEOUT_MILLIS) =
    awaitNode(hasTestTag(tag), timeoutMillis)
