package com.github.se.pooltrack.ui.history

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheet
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The sheet that adds a past entry, while [visible]. On success it closes and a snackbar offers to
 * undo. The snackbar is launched in [scope]: clearing the result would otherwise cancel the effect
 * that shows it.
 */
@Composable
internal fun AddPastEntry(
    viewModel: HistoryViewModel,
    visible: Boolean,
    onClose: () -> Unit,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
) {
  // Remembered across openings, so adding several entries from the same day takes one tap each.
  var lastAddedDate by remember { mutableStateOf(LocalDate.now(ZONE)) }
  var lastAddedTime by remember { mutableStateOf(LocalTime.NOON) }
  val addResult by viewModel.addPastEntryResult.collectAsState()

  LaunchedEffect(addResult) {
    val added = addResult as? AddPastEntryResult.Added ?: return@LaunchedEffect
    onClose()
    viewModel.onAddPastEntryResultHandled()
    scope.launch {
      snackbarHostState.showUndo("Entry added") { viewModel.onDeleteEntry(added.entry) }
    }
  }

  if (visible) {
    AddPastEntrySheet(
        initialDate = lastAddedDate,
        initialTime = lastAddedTime,
        error = (addResult as? AddPastEntryResult.Refused)?.error,
        onInputChanged = viewModel::onAddPastEntryResultHandled,
        onAdd = { date, time ->
          lastAddedDate = date
          lastAddedTime = time
          viewModel.onAddPastEntry(date.atTime(time).atZone(ZONE).toInstant())
        },
        onDismiss = {
          onClose()
          viewModel.onAddPastEntryResultHandled()
        },
    )
  }
}
