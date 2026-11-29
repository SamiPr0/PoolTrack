package com.github.se.pooltrack.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp

/**
 * The bottom bar's icons, taken from the v2 Figma file. Material's core icon set has neither the
 * history nor the card-membership icon, and the design draws each at a fixed 20 dp height in a 22
 * dp square, so they are kept here as paths. Each is placed at ([x], [y]) in that square.
 */
private fun tabIcon(name: String, pathData: String, x: Float, y: Float): ImageVector =
    ImageVector.Builder(
            name = name,
            defaultWidth = 22.dp,
            defaultHeight = 22.dp,
            viewportWidth = 22f,
            viewportHeight = 22f,
        )
        .apply {
          group(translationX = x, translationY = y) {
            addPath(
                pathData = PathParser().parsePathString(pathData).toNodes(),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
          }
        }
        .build()

private const val HOME_FILLED =
    "M 9.4118 20 L 9.4118 12.9412 L 14.1176 12.9412 L 14.1176 20 L 20 20 L 20 10.5882 " +
        "L 23.5294 10.5882 L 11.7647 0 L 0 10.5882 L 3.5294 10.5882 L 3.5294 20 L 9.4118 20 Z"

private const val HOME_OUTLINE =
    "M 11.7647 3.1647 L 17.6471 8.4588 L 17.6471 17.6471 L 15.2941 17.6471 L 15.2941 10.5882 " +
        "L 8.2353 10.5882 L 8.2353 17.6471 L 5.8824 17.6471 L 5.8824 8.4588 L 11.7647 3.1647 Z " +
        "M 11.7647 0 L 0 10.5882 L 3.5294 10.5882 L 3.5294 20 L 10.5882 20 L 10.5882 12.9412 " +
        "L 12.9412 12.9412 L 12.9412 20 L 20 20 L 20 10.5882 L 23.5294 10.5882 L 11.7647 0 Z"

private const val HISTORY =
    "M 13.3333 0 C 7.8111 0 3.3333 4.4778 3.3333 10 L 0 10 L 4.3222 14.3222 L 4.4 14.4778 " +
        "L 8.8889 10 L 5.5556 10 C 5.5556 5.7 9.0333 2.2222 13.3333 2.2222 " +
        "C 17.6333 2.2222 21.1111 5.7 21.1111 10 C 21.1111 14.3 17.6333 17.7778 13.3333 17.7778 " +
        "C 11.1889 17.7778 9.2444 16.9 7.8444 15.4889 L 6.2667 17.0667 " +
        "C 8.0778 18.8778 10.5667 20 13.3333 20 C 18.8556 20 23.3333 15.5222 23.3333 10 " +
        "C 23.3333 4.4778 18.8556 0 13.3333 0 Z " +
        "M 12.2222 5.5556 L 12.2222 11.1111 L 16.9778 13.9333 L 17.7778 12.5889 " +
        "L 13.8889 10.2778 L 13.8889 5.5556 L 12.2222 5.5556 Z"

private const val PASSES_FILLED =
    "M 18 0 L 2 0 C 0.89 0 0 0.89 0 2 L 0 13 C 0 14.11 0.89 15 2 15 L 6 15 L 6 20 L 10 18 " +
        "L 14 20 L 14 15 L 18 15 C 19.11 15 20 14.11 20 13 L 20 2 C 20 0.89 19.11 0 18 0 Z " +
        "M 18 13 L 2 13 L 2 11 L 18 11 L 18 13 Z"

private const val PASSES_OUTLINE = "$PASSES_FILLED M 18 8 L 2 8 L 2 2 L 18 2 L 18 8 Z"

/**
 * The bottom bar's icons: an outline for a tab that is not selected and a filled one for the one
 * that is.
 */
object TabIcons {
  val HomeFilled: ImageVector = tabIcon("HomeFilled", HOME_FILLED, -0.76f, 1f)
  val HomeOutline: ImageVector = tabIcon("HomeOutline", HOME_OUTLINE, -0.76f, 1f)
  /** The history icon has a single style, so it is the same selected or not. */
  val History: ImageVector = tabIcon("History", HISTORY, -0.67f, 1f)
  val PassesFilled: ImageVector = tabIcon("PassesFilled", PASSES_FILLED, 1f, 1f)
  val PassesOutline: ImageVector = tabIcon("PassesOutline", PASSES_OUTLINE, 1f, 1f)
}
