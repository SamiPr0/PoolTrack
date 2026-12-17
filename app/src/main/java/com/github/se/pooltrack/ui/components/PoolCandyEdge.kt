package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/** The height of the candy edge (`Festive / Candy edge` in Figma). */
val PoolCandyEdgeHeight: Dp = 4.dp

/** The width of one red or white stripe of the candy edge. */
private val CandyStripeWidth = 15.dp

/** The opacity of the stripes. */
private const val CANDY_STRIPE_ALPHA = 0.9f

/**
 * The strip of alternating cranberry and white stripes along the top edge of a card: the Christmas
 * thread of the active pass and of the entry details. Mirrors `Festive / Candy edge` of the v2
 * Figma file.
 */
@Composable
fun PoolCandyEdge(modifier: Modifier = Modifier) {
  val red = MaterialTheme.poolColors.accentRed.copy(alpha = CANDY_STRIPE_ALPHA)
  val white = MaterialTheme.poolColors.laneWhite.copy(alpha = CANDY_STRIPE_ALPHA)
  Canvas(modifier = modifier.fillMaxWidth().height(PoolCandyEdgeHeight)) {
    val stripe = CandyStripeWidth.toPx()
    var x = 0f
    var isRed = true
    while (x < size.width) {
      drawRect(
          color = if (isRed) red else white,
          topLeft = Offset(x, 0f),
          size = Size(stripe.coerceAtMost(size.width - x), size.height),
      )
      x += stripe
      isRed = !isRed
    }
  }
}
