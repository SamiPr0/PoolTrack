package com.github.se.pooltrack.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The side of a Material glyph, in dp and in the units of its path data. */
private val MaterialGlyphSize = 24.dp

/**
 * A square icon of side [size] drawn from SVG [pathData], whose units are dp, moved by ([x], [y]).
 * The fill is black: whoever draws the icon tints it.
 */
internal fun pathIcon(
    name: String,
    pathData: String,
    size: Dp = MaterialGlyphSize,
    fillType: PathFillType = PathFillType.NonZero,
    x: Float = 0f,
    y: Float = 0f,
): ImageVector =
    ImageVector.Builder(
            name = name,
            defaultWidth = size,
            defaultHeight = size,
            viewportWidth = size.value,
            viewportHeight = size.value,
        )
        .apply {
          group(translationX = x, translationY = y) {
            addPath(
                pathData = PathParser().parsePathString(pathData).toNodes(),
                pathFillType = fillType,
                fill = SolidColor(Color.Black),
            )
          }
        }
        .build()
