// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.pass

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.textMinWidth
import com.github.se.pooltrack.ui.home.BannerButtonHeight
import com.github.se.pooltrack.ui.icons.DocumentIcon
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

private val DashedCorner = 16.dp
private val DocumentIconSize = 24.dp
/** The room of the glyph, without a fill. */
private val DocumentSlotSize = 40.dp
private val CardPadding = 14.dp
private val DashLength = 6.dp
private val TitleMinWidth = 100.dp

/**
 * What Home shows in place of the ticket while there is no pass: a dashed card with a button to
 * import its PDF.
 */
@Composable
fun NoPassCard(onImport: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val stroke = scheme.outlineVariant
  FlowRow(
      modifier =
          modifier
              .fillMaxWidth()
              .drawBehind {
                drawRoundRect(
                    color = stroke,
                    cornerRadius = CornerRadius(DashedCorner.toPx()),
                    style =
                        Stroke(
                            width = PoolDimens.BorderStrong.toPx(),
                            pathEffect =
                                PathEffect.dashPathEffect(
                                    floatArrayOf(DashLength.toPx(), DashLength.toPx())
                                ),
                        ),
                )
              }
              .padding(CardPadding),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Box(Modifier.size(DocumentSlotSize), contentAlignment = Alignment.Center) {
      Image(
          imageVector = DocumentIcon,
          contentDescription = null,
          colorFilter = ColorFilter.tint(scheme.onPrimaryContainer),
          modifier = Modifier.size(DocumentIconSize),
      )
    }
    Text(
        text = "No pass yet",
        style = MaterialTheme.typography.titleMedium,
        color = scheme.onSurface,
        modifier = Modifier.weight(1f).textMinWidth(TitleMinWidth),
    )
    PoolButton(text = "Import PDF", onClick = onImport, height = BannerButtonHeight)
  }
}
