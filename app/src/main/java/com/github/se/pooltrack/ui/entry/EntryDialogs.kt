package com.github.se.pooltrack.ui.entry

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.model.swim.SWIM_DISTANCE_ERROR
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import com.github.se.pooltrack.ui.components.PoolUnderlineTextField

/** Asks to confirm the deletion of the entry (the `Delete` view of the v2 Figma file). */
@Composable
fun DeleteEntryDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
  PoolDialog(
      title = "Delete this swim?",
      onDismissRequest = onDismiss,
      actions = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(EntryDetailsScreenTestTags.CANCEL_DELETE_BUTTON),
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
        )
        PoolButton(
            text = "Delete",
            onClick = onConfirm,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(EntryDetailsScreenTestTags.CONFIRM_DELETE_BUTTON),
            style = PoolButtonStyle.Danger,
            height = PoolButtonDialogHeight,
        )
      },
  ) {
    Text(
        text = "It will be permanently removed from your history.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/**
 * The `Edit distance` dialog: the [input] in metres. Saving is possible once it [isValid]; the
 * message shows under the field as soon as something typed is not.
 */
@Composable
fun EditDistanceDialog(
    input: String,
    isValid: Boolean,
    onInputChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
  PoolDialog(
      title = "Edit distance",
      onDismissRequest = onCancel,
      actions = {
        PoolButton(
            text = "Cancel",
            onClick = onCancel,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(EntryDetailsScreenTestTags.CANCEL_EDIT_BUTTON),
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
        )
        PoolButton(
            text = "Save",
            onClick = onSave,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON),
            style = PoolButtonStyle.Confirm,
            enabled = isValid,
            height = PoolButtonDialogHeight,
        )
      },
  ) {
    PoolUnderlineTextField(
        value = input,
        onValueChange = onInputChange,
        label = "Distance in metres",
        modifier = Modifier.testTag(EntryDetailsScreenTestTags.DISTANCE_FIELD),
        error = SWIM_DISTANCE_ERROR.takeIf { input.isNotEmpty() && !isValid },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
  }
}
