// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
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

/** The height of a button inside a dialog. */
val PoolButtonDialogHeight: Dp = 48.dp

/** The blur of the gold halo under a button (`color/glow/fab`: 6 down, 9 blur in Figma). */
val PoolButtonHaloElevation: Dp = PoolDimens.Halo

/** The soft gold glow under a pill button or the add button (`color/glow/fab` in Figma). */
@Composable
fun Modifier.poolButtonHalo(): Modifier {
  val glow = MaterialTheme.poolColors.glowFab
  return shadow(PoolButtonHaloElevation, PillShape, ambientColor = glow, spotColor = glow)
}

/**
 * The app's button, a pill. Mirrors the `Button` component set of the v2 Figma file: one [style]
 * per variant, and `enabled = false` for the Disabled variant. An optional [icon] comes before the
 * text. [halo] draws the soft gold glow under the button; by default only the enabled
 * [PoolButtonStyle.Primary] has it, as in Figma.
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
    halo: Boolean = style == PoolButtonStyle.Primary,
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val haloed = if (halo && enabled) modifier.poolButtonHalo() else modifier
  // A minimum: the button grows with an enlarged label.
  val sized = haloed.heightIn(min = height)
  val label: @Composable RowScope.() -> Unit = {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
      Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    }
    Text(text, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
  }

  when (style) {
    PoolButtonStyle.Primary ->
        FilledButton(onClick, sized, enabled, pool.highlight, pool.onHighlight, label)
    PoolButtonStyle.Confirm ->
        FilledButton(onClick, sized, enabled, scheme.primary, scheme.onPrimary, label)
    PoolButtonStyle.Danger ->
        FilledButton(onClick, sized, enabled, pool.accentRed, pool.onAccentRed, label)
    PoolButtonStyle.Secondary -> SecondaryButton(onClick, sized, enabled, label)
    PoolButtonStyle.Text -> QuietButton(onClick, sized, enabled, label)
  }
}

/** A button filled with [container], for the primary, confirm and danger styles. */
@Composable
private fun FilledButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    container: Color,
    content: Color,
    label: @Composable RowScope.() -> Unit,
) {
  val colors =
      ButtonDefaults.buttonColors(
          containerColor = container,
          contentColor = content,
          disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      )
  Button(onClick, modifier, enabled, PillShape, colors, content = label)
}

@Composable
private fun SecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    label: @Composable RowScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  OutlinedButton(
      onClick = onClick,
      modifier = modifier,
      enabled = enabled,
      shape = PillShape,
      colors =
          ButtonDefaults.outlinedButtonColors(
              contentColor = scheme.onSurface,
              disabledContentColor = scheme.onSurfaceVariant,
          ),
      border = BorderStroke(PoolDimens.BorderStrong, scheme.outlineVariant),
      content = label,
  )
}

/** The button of the text style: no container. */
@Composable
private fun QuietButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    label: @Composable RowScope.() -> Unit,
) {
  val color = MaterialTheme.colorScheme.onSurfaceVariant
  TextButton(
      onClick = onClick,
      modifier = modifier,
      enabled = enabled,
      shape = PillShape,
      colors = ButtonDefaults.textButtonColors(contentColor = color, disabledContentColor = color),
      content = label,
  )
}
