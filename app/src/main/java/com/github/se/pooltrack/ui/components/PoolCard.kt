package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.spacing

/** The hairline outline that every card, banner and pill of the v2 Figma file wears. */
@Composable
fun poolHairlineBorder(): BorderStroke =
    BorderStroke(PoolDimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant)

/**
 * A full-width surface with the hairline outline: the shell of the v2 cards (`Distance card`, `Pass
 * banner`, the rows of a list, ...). Pass a [color] for a raised or tinted card and a [shape] for a
 * different corner radius.
 */
@Composable
fun PoolCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable () -> Unit,
) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = shape,
      color = color,
      border = poolHairlineBorder(),
      content = content,
  )
}

@Composable
private fun PoolCardSheet() {
  val scheme = MaterialTheme.colorScheme
  Column(
      modifier = Modifier.padding(MaterialTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
  ) {
    PoolCard { Text("Default card", modifier = Modifier.padding(MaterialTheme.spacing.lg)) }
    PoolCard(color = scheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
      Text("Raised card", modifier = Modifier.padding(MaterialTheme.spacing.lg))
    }
  }
}

@Preview(name = "Card Light", showBackground = true)
@Composable
internal fun PoolCardLightPreview() {
  PoolTrackTheme(darkTheme = false) { PoolCardSheet() }
}

@Preview(name = "Card Dark", showBackground = true)
@Composable
internal fun PoolCardDarkPreview() {
  PoolTrackTheme(darkTheme = true) { PoolCardSheet() }
}
