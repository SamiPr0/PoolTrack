package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A field of a dialog: a [label] in the primary color over the value, on a line, with no box (the
 * sheets and dialogs of the v2 Figma file have no box in a box). The line is thick and primary
 * while the field has the focus. When [error] is set the label and the line turn to the error color
 * and the message shows under the field.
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
  val typography = MaterialTheme.typography
  val interactionSource = remember { MutableInteractionSource() }
  val focused by interactionSource.collectIsFocusedAsState()
  val lineColor =
      when {
        error != null -> scheme.error
        focused -> scheme.primary
        else -> scheme.outlineVariant
      }
  val lineWidth =
      if (focused || error != null) PoolDimens.BorderFocus else PoolDimens.BorderHairline
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = typography.bodyLarge.copy(color = scheme.onSurface),
        cursorBrush = SolidColor(if (error != null) scheme.error else scheme.primary),
        keyboardOptions = keyboardOptions,
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth().semantics { if (error != null) error(error) },
        decorationBox = { innerTextField ->
          Column(
              modifier =
                  Modifier.drawBehind {
                        val stroke = lineWidth.toPx()
                        val y = size.height - stroke / 2
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), stroke)
                      }
                      .padding(vertical = MaterialTheme.spacing.sm)
          ) {
            Text(
                text = label,
                style = typography.bodySmall,
                color = if (error != null) scheme.error else scheme.primary,
            )
            innerTextField()
          }
        },
    )
    if (error != null) {
      Text(text = error, style = typography.bodySmall, color = scheme.error)
    }
  }
}
