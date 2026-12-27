// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/** What the list says when no pass is active: how to make one so. */
@Composable
internal fun NoActivePass(modifier: Modifier = Modifier) {
  Column(
      modifier = modifier,
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
  ) {
    Text(
        text = "No active pass",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "Open a pass and tap Set active to use it.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/** The empty state: a dashed card that says there are no passes and offers to add the first. */
@Composable
internal fun EmptyAddCard(onAdd: () -> Unit, modifier: Modifier = Modifier) {
  val color = MaterialTheme.colorScheme.outline
  val shape = MaterialTheme.shapes.large
  val corner = shape.topStart
  val spacing = MaterialTheme.spacing
  val density = LocalDensity.current
  val stroke =
      remember(density) {
        Stroke(
            width = with(density) { PoolDimens.BorderStrong.toPx() },
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH_LENGTH, DASH_LENGTH)),
        )
      }
  Column(
      modifier =
          modifier
              .fillMaxWidth()
              .clip(shape)
              .drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(corner.toPx(size, this)),
                    style = stroke,
                )
              }
              .padding(spacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.md),
  ) {
    Box(Modifier.size(EMPTY_MARK_SIZE), contentAlignment = Alignment.Center) {
      Icon(
          Icons.Filled.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(spacing.xxl),
      )
    }
    Text(
        text = "No passes yet",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "Passes you add will show up here.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    PoolButton(
        text = "Add pass",
        onClick = onAdd,
        modifier =
            Modifier.width(EMPTY_BUTTON_WIDTH).testTag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON),
    )
  }
}

/** The room of the mark of the empty state, without a fill. */
private val EMPTY_MARK_SIZE = 64.dp

/** The width of the "Add pass" button of the empty state. */
private val EMPTY_BUTTON_WIDTH = 220.dp

/** Length of a dash, and of the gap after it, on the dashed border of the empty state. */
private const val DASH_LENGTH = 6f
