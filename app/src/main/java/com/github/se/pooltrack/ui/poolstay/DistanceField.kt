package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.model.swim.SWIM_DISTANCE_ERROR
import com.github.se.pooltrack.ui.components.PoolFormField
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The distance field of the log screen, in metres: an emphasized [PoolFormField], with the primary
 * outline and label (the error color once something typed is not a [valid][isDistanceValid]
 * distance) and the error message 8 dp under it.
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
    PoolFormField(
        value = value,
        onValueChange = onValueChange,
        label = "Distance",
        isError = showError,
        emphasized = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.testTag(PoolStayScreenTestTags.DISTANCE_INPUT),
    ) {
      Text(
          text = "m",
          style = MaterialTheme.typography.bodyLarge,
          color = scheme.onSurfaceVariant,
      )
    }
    if (showError) {
      Text(
          text = SWIM_DISTANCE_ERROR,
          style = MaterialTheme.typography.bodySmall,
          color = scheme.error,
          modifier = Modifier.fillMaxWidth().testTag(PoolStayScreenTestTags.DISTANCE_ERROR),
      )
    }
  }
}
