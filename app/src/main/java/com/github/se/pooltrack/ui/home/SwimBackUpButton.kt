// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val ButtonEndPadding = 18.dp
private val ButtonVerticalPadding = 9.dp
private val ArrowWidth = 10.dp
private val ArrowHeight = 12.dp
private val ArrowStroke = 2.dp

/** The pill that takes the user back to the top of Home. */
@Composable
internal fun SwimBackUpButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier =
          modifier
              .clip(PillShape)
              .background(scheme.surfaceContainerHigh)
              .border(poolHairlineBorder(), PillShape)
              .clickable(onClick = onClick)
              .padding(
                  start = MaterialTheme.spacing.s14,
                  end = ButtonEndPadding,
                  top = ButtonVerticalPadding,
                  bottom = ButtonVerticalPadding,
              ),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    UpArrow(MaterialTheme.poolColors.highlight)
    Text(
        text = "Swim back up",
        style = MaterialTheme.typography.labelLarge,
        color = scheme.onSurface,
    )
  }
}

/** The up arrow of the "Swim back up" button: a shaft and a head, drawn as in Figma. */
@Composable
private fun UpArrow(color: Color) {
  Canvas(modifier = Modifier.size(ArrowWidth, ArrowHeight)) {
    val stroke = ArrowStroke.toPx()
    val tip = Offset(size.width / 2, stroke / 2)
    drawLine(color, Offset(size.width / 2, size.height), tip, stroke, StrokeCap.Round)
    drawLine(color, Offset(stroke / 2, size.width / 2), tip, stroke, StrokeCap.Round)
    drawLine(color, Offset(size.width - stroke / 2, size.width / 2), tip, stroke, StrokeCap.Round)
  }
}
