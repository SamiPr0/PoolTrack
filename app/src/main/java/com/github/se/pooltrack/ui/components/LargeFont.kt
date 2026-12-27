// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** The font scale the design is drawn at. */
private const val DESIGN_FONT_SCALE = 1f

/** The smallest a [ShrinkToFitText] gets. */
private val SHRUNK_MIN_SIZE = 6.sp

/** How much the user enlarged the text; 1 at the default size and below. */
@Composable
fun textEnlargement(): Float = LocalDensity.current.fontScale.coerceAtLeast(DESIGN_FONT_SCALE)

/**
 * The narrowest a piece of text may be squeezed beside its neighbours: [atDefaultSize], growing
 * with the font size. In a `FlowRow`, the neighbours move to the next line rather than go below it.
 */
@Composable
fun Modifier.textMinWidth(atDefaultSize: Dp): Modifier =
    widthIn(min = atDefaultSize * textEnlargement())

/**
 * One line, cut with an ellipsis by design; as many as it takes once the user enlarges the text.
 */
@Composable
fun singleLineUnlessEnlarged(): Int =
    if (textEnlargement() > DESIGN_FONT_SCALE) Int.MAX_VALUE else 1

/** A one-line [text] in [style] that shrinks, rather than clip, when its slot is too narrow. */
@Composable
fun ShrinkToFitText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    minSize: TextUnit = SHRUNK_MIN_SIZE,
) {
  Text(
      text = text,
      modifier = modifier,
      color = color,
      style = style,
      maxLines = 1,
      softWrap = false,
      autoSize = TextAutoSize.StepBased(minFontSize = minSize, maxFontSize = style.fontSize),
  )
}

/** [content] with the font size enlarged no further than [maxScale], for fixed-size widgets. */
@Composable
fun CappedFontScale(maxScale: Float, content: @Composable () -> Unit) {
  val density = LocalDensity.current
  CompositionLocalProvider(
      LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(maxScale)),
      content = content,
  )
}
