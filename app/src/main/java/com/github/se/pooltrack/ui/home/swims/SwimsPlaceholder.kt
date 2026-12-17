package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.home.SwimTileSize
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

private const val PLACEHOLDER_ROWS = 2
private val TitleLineHeight = 10.dp
private val SubtitleLineHeight = 8.dp
private val DistanceLineWidth = 40.dp
/** Widths of the placeholder lines as a share of the room they have. */
private const val TITLE_LINE_SHARE = 0.7f
private const val SUBTITLE_LINE_SHARE = 0.4f
private const val PLACEHOLDER_ALPHA = 0.6f

/**
 * What Home shows under the title "Your swims will show up here" while nothing was logged: a card
 * of empty rows.
 */
@Composable
fun SwimsPlaceholder(modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val spacing = MaterialTheme.spacing
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(spacing.lg),
  ) {
    SectionHeader(title = "Your swims will show up here")
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = scheme.surfaceContainer.copy(alpha = PLACEHOLDER_ALPHA),
        border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
    ) {
      Column(
          modifier = Modifier.padding(spacing.lg),
          verticalArrangement = Arrangement.spacedBy(spacing.lg),
      ) {
        repeat(PLACEHOLDER_ROWS) {
          Row(
              horizontalArrangement = Arrangement.spacedBy(spacing.md),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Block(Modifier.size(SwimTileSize), MaterialTheme.shapes.medium)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
              Block(
                  Modifier.fillMaxWidth(TITLE_LINE_SHARE).height(TitleLineHeight),
                  MaterialTheme.shapes.extraSmall,
              )
              Block(
                  Modifier.fillMaxWidth(SUBTITLE_LINE_SHARE).height(SubtitleLineHeight),
                  MaterialTheme.shapes.extraSmall,
              )
            }
            Block(
                Modifier.width(DistanceLineWidth).height(TitleLineHeight),
                MaterialTheme.shapes.extraSmall,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Block(modifier: Modifier, shape: Shape) {
  Box(modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh))
}
