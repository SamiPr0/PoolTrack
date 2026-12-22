package com.github.se.pooltrack.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The sizes of the v2 Figma file that are neither spacing ([Spacing]), corner radii ([Shapes],
 * [PillShape]) nor elevation ([Elevation]). Screens use these instead of their own constants.
 */
object PoolDimens {
  /** The thin border of cards, dialogs and round buttons (`stroke/1`). */
  val BorderHairline: Dp = 1.dp

  /** The border of a secondary button (`stroke/1.5`). */
  val BorderStrong: Dp = 1.5.dp

  /** A round icon button, and the progress ring next to it (`size/44`). */
  val IconButton: Dp = 44.dp

  /** An icon inside a [IconButton] (`size/22`). */
  val IconInButton: Dp = 22.dp

  /** The height of a page's top bar (`size/48`). */
  val TopBarHeight: Dp = 48.dp

  /** The height of a segmented control (`size/48`). */
  val SegmentedControlHeight: Dp = 48.dp

  /** The height of one segment inside a segmented control (`size/44`). */
  val SegmentHeight: Dp = 38.dp

  /** The thick border of a focused field and of today's ring (`stroke/2`). */
  val BorderFocus: Dp = 2.dp

  /** The space between the status bar and the header of a top-level screen. */
  val PageTop: Dp = 20.dp

  /** What a floating action button adds to the Scaffold's margin to float 20 above the water. */
  val FabLift: Dp = 4.dp

  /** A floating action button, and a primary button (`size/56`). */
  val Fab: Dp = 56.dp

  /** The blur of the gold halo under the main button (`color/glow/fab`: 6 down, 9 blur). */
  val Halo: Dp = 9.dp
}
