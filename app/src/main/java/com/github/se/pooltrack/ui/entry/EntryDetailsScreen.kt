package com.github.se.pooltrack.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions

object EntryDetailsScreenTestTags {
  const val NOT_FOUND_MESSAGE = "EntryDetailsScreenNotFoundMessage"
  const val DATE = "EntryDetailsScreenDate"
  const val SWIM_DURATION = "EntryDetailsScreenSwimDuration"
  const val SWIM_DISTANCE = "EntryDetailsScreenSwimDistance"
  const val SUBSCRIPTION = "EntryDetailsScreenSubscription"
  const val COST = "EntryDetailsScreenCost"
  const val SINCE_PREVIOUS = "EntryDetailsScreenSincePrevious"
  const val BACK_BUTTON = "EntryDetailsScreenBackButton"
  const val DELETE_BUTTON = "EntryDetailsScreenDeleteButton"
  const val CONFIRM_DELETE_BUTTON = "EntryDetailsScreenConfirmDeleteButton"
  const val CANCEL_DELETE_BUTTON = "EntryDetailsScreenCancelDeleteButton"
  const val EDIT_BUTTON = "EntryDetailsScreenEditButton"
  const val ADD_DISTANCE_BUTTON = "EntryDetailsScreenAddDistanceButton"
  const val DISTANCE_FIELD = "EntryDetailsScreenDistanceField"
  const val SAVE_DISTANCE_BUTTON = "EntryDetailsScreenSaveDistanceButton"
  const val CANCEL_EDIT_BUTTON = "EntryDetailsScreenCancelEditButton"
}

/** EntryDetailsScreen shows everything known about one confirmed entry, opened from History. */
@Composable
fun EntryDetailsScreen(
    timestampEpochMilli: Long,
    viewModel: EntryDetailsViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  LaunchedEffect(timestampEpochMilli) { viewModel.loadEntry(timestampEpochMilli) }
  val details by viewModel.details.collectAsState()
  val distanceInput by viewModel.distanceInput.collectAsState()
  val isDistanceInputValid by viewModel.isDistanceInputValid.collectAsState()
  var confirmingDelete by remember { mutableStateOf(false) }

  if (confirmingDelete) {
    DeleteEntryDialog(
        onConfirm = {
          confirmingDelete = false
          viewModel.onDeleteEntry()
          navigationActions?.goBack()
        },
        onDismiss = { confirmingDelete = false },
    )
  }
  distanceInput?.let { input ->
    EditDistanceDialog(
        input = input,
        isValid = isDistanceInputValid,
        onInputChange = viewModel::onDistanceInputChanged,
        onSave = viewModel::onDistanceEditSaved,
        onCancel = viewModel::onDistanceEditCancelled,
    )
  }

  EntryDetailsPage(
      details = details,
      onBack = { navigationActions?.goBack() },
      onEdit = viewModel::onEditDistance,
      onDelete = { confirmingDelete = true },
      onAddDistance = viewModel::onEditDistance,
  )
}
