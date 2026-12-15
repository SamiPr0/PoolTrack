package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors

/** The look of a [PoolButton]. A disabled button looks the same whatever its style. */
enum class PoolButtonStyle {
  /** Gold: the one main action of a screen. */
  Primary,
  /** Outlined: a second action next to the main one. */
  Secondary,
  /** Ice blue: confirms a dialog. */
  Confirm,
  /** Cranberry: a destructive action, e.g. delete. */
  Danger,
  /** No container: cancel, close and other quiet actions. */
  Text,
}

/** The height of a button on a page; buttons in dialogs use [PoolButtonDialogHeight]. */
val PoolButtonHeight: Dp = 56.dp

/** The size of a button's leading icon, and its gap to the label. */
private val PoolButtonIconSize: Dp = 18.dp
private val PoolButtonIconGap: Dp = 10.dp

/** The height of a button inside a dialog. */
val PoolButtonDialogHeight: Dp = 48.dp

/**
 * The app's button, a pill. Mirrors the `Button` component set of the v2 Figma file: one [style]
 * per variant, and `enabled = false` for the Disabled variant. An optional leading [icon] is drawn
 * before the label in the label's colour.
 */
@Composable
fun PoolButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PoolButtonStyle = PoolButtonStyle.Primary,
    enabled: Boolean = true,
    height: Dp = PoolButtonHeight,
    icon: ImageVector? = null,
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val sized = modifier.height(height)
  val label: @Composable () -> Unit = {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(PoolButtonIconSize))
      Spacer(Modifier.width(PoolButtonIconGap))
    }
    Text(text, style = MaterialTheme.typography.titleSmall)
  }

  @Composable
  fun filled(container: Color, content: Color) =
      ButtonDefaults.buttonColors(
          containerColor = container,
          contentColor = content,
          disabledContainerColor = scheme.surfaceContainerHigh,
          disabledContentColor = scheme.onSurfaceVariant,
      )

  when (style) {
    PoolButtonStyle.Primary ->
        Button(onClick, sized, enabled, PillShape, filled(pool.highlight, pool.onHighlight)) {
          label()
        }
    PoolButtonStyle.Confirm ->
        Button(onClick, sized, enabled, PillShape, filled(scheme.primary, scheme.onPrimary)) {
          label()
        }
    PoolButtonStyle.Danger ->
        Button(onClick, sized, enabled, PillShape, filled(pool.accentRed, pool.onAccentRed)) {
          label()
        }
    PoolButtonStyle.Secondary ->
        OutlinedButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = PillShape,
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = scheme.onSurface,
                    disabledContentColor = scheme.onSurfaceVariant,
                ),
            border = BorderStroke(1.5.dp, scheme.outlineVariant),
        ) {
          label()
        }
    PoolButtonStyle.Text ->
        TextButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = PillShape,
            colors =
                ButtonDefaults.textButtonColors(
                    contentColor = scheme.onSurfaceVariant,
                    disabledContentColor = scheme.onSurfaceVariant,
                ),
        ) {
          label()
        }
  }
}
