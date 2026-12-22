package com.github.se.pooltrack.ui.history

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolSnackbar

/** Shows History's messages as [PoolSnackbar]s, with the action ("Undo") when there is one. */
@Composable
internal fun HistorySnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
  SnackbarHost(state, modifier) { data ->
    PoolSnackbar(
        message = data.visuals.message,
        actionLabel = data.visuals.actionLabel,
        onAction = data::performAction,
    )
  }
}

/** Replaces the current message by [message], with an Undo action that runs [onUndo]. */
internal suspend fun SnackbarHostState.showUndo(message: String, onUndo: () -> Unit) {
  currentSnackbarData?.dismiss()
  val outcome =
      showSnackbar(
          message = message,
          actionLabel = HistoryScreenTestTags.UNDO_ADD_ACTION,
          duration = SnackbarDuration.Long,
      )
  if (outcome == SnackbarResult.ActionPerformed) onUndo()
}
