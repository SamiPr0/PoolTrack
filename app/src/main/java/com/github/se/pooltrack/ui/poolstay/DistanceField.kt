package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.model.swim.MAX_SWIM_DISTANCE_METERS
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The bordered distance field of the log screen, in metres. Shows the error colour and message once
 * something typed is not a [valid][isDistanceValid] distance.
 */
@Composable
fun DistanceField(
    value: String,
    isDistanceValid: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  val showError = value.isNotEmpty() && !isDistanceValid
  OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      label = { Text("Distance") },
      suffix = { Text("m") },
      singleLine = true,
      isError = showError,
      supportingText = {
        if (showError) Text("Enter a distance between 1 and $MAX_SWIM_DISTANCE_METERS metres")
      },
      shape = MaterialTheme.shapes.medium,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      modifier =
          modifier
              .fillMaxWidth()
              .padding(top = MaterialTheme.spacing.xl)
              .testTag(PoolStayScreenTestTags.DISTANCE_INPUT),
  )
}
