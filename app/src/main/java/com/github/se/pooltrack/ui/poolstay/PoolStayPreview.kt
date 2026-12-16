package com.github.se.pooltrack.ui.poolstay

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration

private const val MEDIUM_PHONE = "spec:width=411dp,height=914dp,dpi=420"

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
    PoolStayState.CancelWindow(PreviewEntry, Duration.ofSeconds(55), Duration.ofSeconds(545))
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
private fun LogDistanceTypedLightPreview() = PoolStayPreviewScreen(false, LogDistance, "1250", true)

@Preview(name = "Log distance typed · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceTypedDarkPreview() = PoolStayPreviewScreen(true, LogDistance, "1250", true)

@Preview(name = "Log distance error · Light", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceErrorLightPreview() = PoolStayPreviewScreen(false, LogDistance, "0", false)

@Preview(name = "Log distance error · Dark", device = MEDIUM_PHONE, showBackground = true)
@Composable
private fun LogDistanceErrorDarkPreview() = PoolStayPreviewScreen(true, LogDistance, "0", false)
