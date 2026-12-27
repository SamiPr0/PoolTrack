// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.github.se.pooltrack.ui.theme.Elevation
import com.github.se.pooltrack.ui.theme.spacing

/** The dimming behind a dialog: `color/scrim` (black) at 40 %. */
const val PoolDialogScrimAlpha = 0.4f

/** Each of the two action buttons of a dialog takes this share of the row (`flex 1` in Figma). */
const val PoolDialogActionWeight = 1f

/** The width of a dialog in the v2 design (a 360 dp screen minus 16 dp on each side). */
val PoolDialogWidth = 328.dp

/** From this font scale the actions of a dialog stack. */
private const val STACKED_ACTIONS_FONT_SCALE = 1.5f

/**
 * A dialog centred in the middle of the page, used for short forms, confirmations, info panels and
 * pickers (never a bottom sheet). Mirrors the dialogs of the v2 Figma file: a [title] (none when
 * the [content] brings its own, like a picker), the [content] and a row of [actions] at the end,
 * e.g. a Text `Cancel` and a Confirm button, built with [PoolButton] at [PoolButtonDialogHeight].
 */
@Composable
fun PoolDialog(
    title: String?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit = {},
) {
  Dialog(
      onDismissRequest = onDismissRequest,
      properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    // A Dialog's content always sits in a DialogWindowProvider.
    val window = (LocalView.current.parent as DialogWindowProvider).window
    SideEffect { window.setDimAmount(PoolDialogScrimAlpha) }
    Surface(
        modifier = modifier.padding(MaterialTheme.spacing.lg).widthIn(max = PoolDialogWidth),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = poolHairlineBorder(),
        shadowElevation = Elevation.Overlay,
    ) {
      Column(
          modifier = Modifier.padding(MaterialTheme.spacing.xl),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
      ) {
        // Scrolls when enlarged text outgrows the screen; the actions below stay in reach.
        Column(
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
        ) {
          if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
          }
          content()
        }
        // Past this much enlargement two labels don't share the row: each action takes its own.
        FlowRow(
            maxItemsInEachRow =
                if (textEnlargement() < STACKED_ACTIONS_FONT_SCALE) Int.MAX_VALUE else 1,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          actions()
        }
      }
    }
  }
}
