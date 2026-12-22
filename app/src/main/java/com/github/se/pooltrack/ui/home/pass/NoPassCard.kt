package com.github.se.pooltrack.ui.home.pass

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.home.BannerButtonHeight
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

private val DashedCorner = 16.dp
private val DocumentIconSize = 24.dp
/** The room of the glyph, without a fill. */
private val DocumentSlotSize = 40.dp
private val CardPadding = 14.dp
private val DashLength = 6.dp

/** A sheet of paper with a folded corner. */
private val DocumentIcon: ImageVector by lazy {
  materialIcon(name = "Document") {
    materialPath(pathFillType = PathFillType.EvenOdd) {
      moveTo(6f, 2f)
      lineTo(14f, 2f)
      lineTo(20f, 8f)
      lineTo(20f, 20f)
      quadTo(20f, 22f, 18f, 22f)
      lineTo(6f, 22f)
      quadTo(4f, 22f, 4f, 20f)
      lineTo(4f, 4f)
      quadTo(4f, 2f, 6f, 2f)
      close()
      moveTo(8f, 13f)
      horizontalLineToRelative(8f)
      verticalLineToRelative(2f)
      horizontalLineToRelative(-8f)
      close()
      moveTo(8f, 17f)
      horizontalLineToRelative(8f)
      verticalLineToRelative(2f)
      horizontalLineToRelative(-8f)
      close()
    }
  }
}

/**
 * What Home shows in place of the ticket while there is no pass: a dashed card with a button to
 * import its PDF.
 */
@Composable
fun NoPassCard(onImport: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val stroke = scheme.outlineVariant
  Row(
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
      verticalAlignment = Alignment.CenterVertically,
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
        modifier = Modifier.weight(1f),
    )
    PoolButton(text = "Import PDF", onClick = onImport, height = BannerButtonHeight)
  }
}
