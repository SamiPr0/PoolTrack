package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/** The height of a field of a form page; a focused one grows by its thicker border. */
private val FieldHeight = 60.dp
private val FocusedFieldHeight = 62.dp

/**
 * A text field of a form page (the fields of the v2 Figma `Passes` forms): a rounded outlined box
 * with the [label] above the value, both inside, and an optional [trailing] control.
 */
@Composable
fun PoolFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
  val scheme = MaterialTheme.colorScheme
  val interactionSource = remember { MutableInteractionSource() }
  val focused by interactionSource.collectIsFocusedAsState()
  BasicTextField(
      value = value,
      onValueChange = onValueChange,
      modifier = modifier.fillMaxWidth(),
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
      cursorBrush = SolidColor(scheme.primary),
      keyboardOptions = keyboardOptions,
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Surface(
            modifier = Modifier.heightIn(min = if (focused) FocusedFieldHeight else FieldHeight),
            shape = MaterialTheme.shapes.medium,
            color = scheme.surfaceContainer,
            border =
                if (focused) BorderStroke(PoolDimens.BorderFocus, scheme.primary)
                else poolHairlineBorder(),
        ) {
          FormFieldContent(label, trailing) { innerTextField() }
        }
      },
  )
}

/** A field of a form page that opens a picker when tapped, e.g. "Bought on". */
@Composable
fun PoolFormButton(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      onClick = onClick,
      modifier = modifier.fillMaxWidth().heightIn(min = FieldHeight),
      shape = MaterialTheme.shapes.medium,
      color = scheme.surfaceContainer,
      border = poolHairlineBorder(),
  ) {
    FormFieldContent(label, trailing) {
      Text(text = value, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
    }
  }
}

@Composable
private fun FormFieldContent(
    label: String,
    trailing: (@Composable () -> Unit)?,
    value: @Composable () -> Unit,
) {
  Row(
      modifier =
          Modifier.padding(
              horizontal = MaterialTheme.spacing.lg,
              vertical = MaterialTheme.spacing.sm,
          ),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f)) {
      Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      value()
    }
    trailing?.invoke()
  }
}
