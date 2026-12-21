package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A field of a dialog: a [label] in the primary color over the value, on a line, with no box (the
 * sheets and dialogs of the v2 Figma file have no box in a box). When [error] is set the label and
 * the line turn to the error color and the message shows under the field.
 */
@Composable
fun PoolUnderlineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
  val scheme = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        keyboardOptions = keyboardOptions,
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = scheme.onSurface,
                unfocusedIndicatorColor = scheme.onSurface,
                errorIndicatorColor = scheme.error,
                focusedLabelColor = scheme.primary,
                unfocusedLabelColor = scheme.primary,
                errorLabelColor = scheme.error,
                focusedTextColor = scheme.onSurface,
                unfocusedTextColor = scheme.onSurface,
                errorTextColor = scheme.onSurface,
            ),
        modifier = modifier.fillMaxWidth(),
    )
    if (error != null) {
      Text(text = error, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
    }
  }
}
