package com.github.se.pooltrack.ui.entry

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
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
    AlertDialog(
        onDismissRequest = { confirmingDelete = false },
        title = { Text("Delete this swim?") },
        text = { Text("It will be permanently removed from your history.") },
        confirmButton = {
          TextButton(
              onClick = {
                confirmingDelete = false
                viewModel.onDeleteEntry()
                navigationActions?.goBack()
              },
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.CONFIRM_DELETE_BUTTON),
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          TextButton(
              onClick = { confirmingDelete = false },
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.CANCEL_DELETE_BUTTON),
          ) {
            Text("Cancel")
          }
        },
    )
  }
  distanceInput?.let { input ->
    AlertDialog(
        onDismissRequest = viewModel::onDistanceEditCancelled,
        title = { Text("Edit distance") },
        text = {
          OutlinedTextField(
              value = input,
              onValueChange = viewModel::onDistanceInputChanged,
              label = { Text("Distance in metres") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.DISTANCE_FIELD),
          )
        },
        confirmButton = {
          TextButton(
              onClick = viewModel::onDistanceEditSaved,
              enabled = isDistanceInputValid,
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON),
          ) {
            Text("Save")
          }
        },
        dismissButton = {
          TextButton(
              onClick = viewModel::onDistanceEditCancelled,
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.CANCEL_EDIT_BUTTON),
          ) {
            Text("Cancel")
          }
        },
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
