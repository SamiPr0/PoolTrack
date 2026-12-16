package com.github.se.pooltrack.ui.poolstay

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration

/** The Medium Phone: 411 x 914 dp at 420 dpi. */
private const val MEDIUM_PHONE = "spec:width=411dp,height=914dp,dpi=420"

private const val PREVIEW_ELAPSED_SECONDS = 55L
private const val PREVIEW_REMAINING_SECONDS = 545L

/** A distance that is valid, and one that is not (below the minimum). */
private const val TYPED_DISTANCE = "1250"
private const val INVALID_DISTANCE = "0"

private val PreviewEntry = Entry(timestampEpochMilli = 0L, awaitingDistance = true)

@Composable
private fun PoolStayPreviewScreen(
    darkTheme: Boolean,
    state: PoolStayState,
    distanceInput: String,
    isDistanceValid: Boolean,
) {
  PoolTrackTheme(darkTheme = darkTheme) {
    PoolStayContent(state, distanceInput, isDistanceValid, {}, {}, {})
  }
}

private val InThePool =
    PoolStayState.CancelWindow(
        PreviewEntry,
        Duration.ofSeconds(PREVIEW_ELAPSED_SECONDS),
        Duration.ofSeconds(PREVIEW_REMAINING_SECONDS),
    )
private val LogDistance = PoolStayState.LogRequired(PreviewEntry)

@Preview(name = "In the pool · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun InThePoolLightPreview() = PoolStayPreviewScreen(false, InThePool, "", false)

@Preview(name = "In the pool · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun InThePoolDarkPreview() = PoolStayPreviewScreen(true, InThePool, "", false)

@Preview(name = "Log distance · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceLightPreview() = PoolStayPreviewScreen(false, LogDistance, "", false)

@Preview(name = "Log distance · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceDarkPreview() = PoolStayPreviewScreen(true, LogDistance, "", false)

@Preview(name = "Log distance typed · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceTypedLightPreview() =
    PoolStayPreviewScreen(false, LogDistance, TYPED_DISTANCE, true)

@Preview(name = "Log distance typed · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceTypedDarkPreview() =
    PoolStayPreviewScreen(true, LogDistance, TYPED_DISTANCE, true)

@Preview(name = "Log distance error · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceErrorLightPreview() =
    PoolStayPreviewScreen(false, LogDistance, INVALID_DISTANCE, false)

@Preview(name = "Log distance error · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceErrorDarkPreview() =
    PoolStayPreviewScreen(true, LogDistance, INVALID_DISTANCE, false)
