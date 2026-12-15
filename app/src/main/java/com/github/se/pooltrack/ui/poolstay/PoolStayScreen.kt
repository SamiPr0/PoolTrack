package com.github.se.pooltrack.ui.poolstay

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration
import java.util.Locale

object PoolStayScreenTestTags {
  const val ENJOY_MESSAGE = "PoolStayScreenEnjoyMessage"
  const val CANCEL_WINDOW_MESSAGE = "PoolStayScreenCancelWindowMessage"
  const val COUNTDOWN = "PoolStayScreenCountdown"
  const val DUCK = "PoolStayScreenDuck"
  const val CANCEL_BUTTON = "PoolStayScreenCancelButton"
  const val LOG_TITLE = "PoolStayScreenLogTitle"
  const val DISTANCE_INPUT = "PoolStayScreenDistanceInput"
  const val SAVE_BUTTON = "PoolStayScreenSaveButton"
}

/**
 * Shown instead of the whole app from the moment a scan is confirmed until the user logged how far
 * they swam, see [PoolStayViewModel]. `PoolTrackApp` decides when to show it.
 */
@Composable
fun PoolStayScreen(viewModel: PoolStayViewModel = viewModel()) {
  val state by viewModel.state.collectAsState()
  val input by viewModel.distanceInput.collectAsState()
  val isValid by viewModel.isDistanceValid.collectAsState()
  PoolStayContent(
      state = state,
      distanceInput = input,
      isDistanceValid = isValid,
      onDistanceChanged = viewModel::onDistanceChanged,
      onCancelEntry = viewModel::onCancelEntry,
      onSaveDistance = viewModel::onSaveDistance,
  )
}

/** The stateless part of [PoolStayScreen]: its content follows [state]. */
@Composable
fun PoolStayContent(
    state: PoolStayState,
    distanceInput: String,
    isDistanceValid: Boolean,
    onDistanceChanged: (String) -> Unit,
    onCancelEntry: () -> Unit,
    onSaveDistance: () -> Unit,
) {
  Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    when (state) {
      is PoolStayState.CancelWindow -> CancelWindowContent(state.remaining, onCancelEntry)
      is PoolStayState.LogRequired ->
          LogContent(distanceInput, isDistanceValid, onDistanceChanged, onSaveDistance)
      PoolStayState.Loading,
      PoolStayState.None -> Unit
    }
  }
}

@Composable
private fun CancelWindowContent(remaining: Duration, onCancelEntry: () -> Unit) {
  val spacing = MaterialTheme.spacing
  Column(
      modifier = Modifier.fillMaxSize().padding(spacing.xxl),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    CountdownRing(remaining)
    Text(
        text = "You're in. Enjoy your swim!",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = spacing.xl).testTag(PoolStayScreenTestTags.ENJOY_MESSAGE),
    )
    Text(
        text = "Scanned by mistake? You can still cancel this entry.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier =
            Modifier.padding(top = spacing.md, bottom = spacing.xxl)
                .testTag(PoolStayScreenTestTags.CANCEL_WINDOW_MESSAGE),
    )
    PoolButton(
        text = "Cancel entry",
        onClick = onCancelEntry,
        style = PoolButtonStyle.Secondary,
        modifier = Modifier.testTag(PoolStayScreenTestTags.CANCEL_BUTTON),
    )
  }
}

@Composable
private fun LogContent(
    distanceInput: String,
    isDistanceValid: Boolean,
    onDistanceChanged: (String) -> Unit,
    onSaveDistance: () -> Unit,
) {
  // The user has to log a distance to get back to the app, so there is no way out with Back.
  BackHandler(enabled = true) {}
  val spacing = MaterialTheme.spacing
  Column(
      modifier = Modifier.fillMaxSize().imePadding().padding(spacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
          text = "How far did you swim?",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag(PoolStayScreenTestTags.LOG_TITLE),
      )
      DistanceField(distanceInput, isDistanceValid, onDistanceChanged)
    }
    PoolButton(
        text = "Save",
        onClick = onSaveDistance,
        enabled = isDistanceValid,
        modifier = Modifier.fillMaxWidth().testTag(PoolStayScreenTestTags.SAVE_BUTTON),
    )
  }
}

/** Formats [remaining] as `m:ss`, e.g. `9:05`. */
fun formatCountdown(remaining: Duration): String {
  val seconds = remaining.seconds.coerceAtLeast(0)
  return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)
}
