package com.github.se.pooltrack.ui.subscription.quickview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.createBitmap
import com.github.se.pooltrack.ui.subscription.passes.PassTransform
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import kotlin.random.Random

private const val QR_MODULES = 29
private const val QR_FINDER = 7
private const val PAGE_WIDTH = 600
private const val PAGE_HEIGHT = 1000
private const val QR_MODULE_SIZE = 16f
private const val QR_SEED = 7

/** The dark ink of the fake pass page (`qr-ink`). */
private val QR_INK = AndroidColor.rgb(0x0A, 0x14, 0x24)

/** A fake (not scannable) pass page: ink modules on white, only to look at the layout. */
private fun previewPage(): Bitmap {
  val bitmap = createBitmap(PAGE_WIDTH, PAGE_HEIGHT)
  val canvas = Canvas(bitmap)
  canvas.drawColor(AndroidColor.WHITE)
  val ink = Paint().apply { color = QR_INK }
  val random = Random(QR_SEED)
  val left = (PAGE_WIDTH - QR_MODULES * QR_MODULE_SIZE) / 2f
  val top = (PAGE_HEIGHT - QR_MODULES * QR_MODULE_SIZE) / 2f
  for (row in 0 until QR_MODULES) {
    for (column in 0 until QR_MODULES) {
      val inFinder =
          (row < QR_FINDER || row >= QR_MODULES - QR_FINDER) &&
              (column < QR_FINDER || column >= QR_MODULES - QR_FINDER) &&
              !(row >= QR_FINDER && column >= QR_FINDER)
      if (inFinder || random.nextBoolean()) {
        val x = left + column * QR_MODULE_SIZE
        val y = top + row * QR_MODULE_SIZE
        canvas.drawRect(x, y, x + QR_MODULE_SIZE, y + QR_MODULE_SIZE, ink)
      }
    }
  }
  return bitmap
}

@Composable
private fun ShowPassPreview(darkTheme: Boolean, page: Bitmap?) {
  PoolTrackTheme(darkTheme = darkTheme) {
    ShowPassPage(onBack = {}) {
      PassCardAndAccept(
          pageBitmap = page,
          transform = PassTransform(),
          onViewportChanged = { _: Size -> },
          onGesture = { _: Float, _: Offset, _: Offset, _: Size -> },
          onAccepted = {},
      )
    }
  }
}

@Preview(name = "Default · Light", device = "id:pixel_7", showSystemUi = true)
@Composable
internal fun DefaultLightPreview() = ShowPassPreview(darkTheme = false, page = previewPage())

@Preview(name = "Default · Dark", device = "id:pixel_7", showSystemUi = true)
@Composable
internal fun DefaultDarkPreview() = ShowPassPreview(darkTheme = true, page = previewPage())

@Preview(name = "Loading · Light", device = "id:pixel_7", showSystemUi = true)
@Composable
internal fun LoadingLightPreview() = ShowPassPreview(darkTheme = false, page = null)

@Preview(name = "Loading · Dark", device = "id:pixel_7", showSystemUi = true)
@Composable
internal fun LoadingDarkPreview() = ShowPassPreview(darkTheme = true, page = null)
