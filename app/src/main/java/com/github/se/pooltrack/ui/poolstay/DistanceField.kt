package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.model.swim.MAX_SWIM_DISTANCE_METERS
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The distance field of the log screen, in metres: a 12 dp rounded field on the container color,
 * with the primary outline and label (the error color once something typed is not a
 * [valid][isDistanceValid] distance) and the error message 8 dp under it.
 */
@Composable
fun DistanceField(
    value: String,
    isDistanceValid: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val showError = value.isNotEmpty() && !isDistanceValid
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
  ) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Distance") },
        suffix = { Text("m") },
        singleLine = true,
        isError = showError,
        shape = MaterialTheme.shapes.medium,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = scheme.surfaceContainer,
                unfocusedContainerColor = scheme.surfaceContainer,
                errorContainerColor = scheme.surfaceContainer,
                focusedBorderColor = scheme.primary,
                unfocusedBorderColor = scheme.primary,
                errorBorderColor = scheme.error,
                focusedLabelColor = scheme.primary,
                unfocusedLabelColor = scheme.onSurfaceVariant,
                errorLabelColor = scheme.error,
                focusedTextColor = scheme.onSurface,
                unfocusedTextColor = scheme.onSurface,
                errorTextColor = scheme.onSurface,
                focusedSuffixColor = scheme.onSurfaceVariant,
                unfocusedSuffixColor = scheme.onSurfaceVariant,
                errorSuffixColor = scheme.onSurfaceVariant,
            ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().testTag(PoolStayScreenTestTags.DISTANCE_INPUT),
    )
    if (showError) {
      Text(
          text = "Enter a distance between 1 and $MAX_SWIM_DISTANCE_METERS metres",
          style = MaterialTheme.typography.bodySmall,
          color = scheme.error,
          modifier = Modifier.fillMaxWidth().testTag(PoolStayScreenTestTags.DISTANCE_ERROR),
      )
    }
  }
}
