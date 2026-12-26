package com.github.se.pooltrack.utils

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/** [draw] rendered into a new bitmap of [width] by [height] pixels, at one pixel per dp. */
fun drawToBitmap(width: Int, height: Int, draw: DrawScope.() -> Unit): ImageBitmap =
    ImageBitmap(width, height).also { bitmap ->
      CanvasDrawScope()
          .draw(
              Density(1f),
              LayoutDirection.Ltr,
              Canvas(bitmap),
              Size(width.toFloat(), height.toFloat()),
              draw,
          )
    }
