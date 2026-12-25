package com.github.se.pooltrack.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconsTest {

  private fun ImageVector.path(): VectorPath = (root.single() as VectorGroup).single() as VectorPath

  private fun assertDrawnAt(side: Int, icons: List<ImageVector>) = icons.forEach { icon ->
    assertEquals(icon.name, side.dp, icon.defaultWidth)
    assertEquals(icon.name, side.dp, icon.defaultHeight)
    assertEquals(icon.name, side.toFloat(), icon.viewportWidth, 0f)
    assertEquals(icon.name, side.toFloat(), icon.viewportHeight, 0f)
    assertTrue(icon.name, icon.path().pathData.isNotEmpty())
  }

  @Test
  fun glyphs_areMaterialSizedShapes() =
      assertDrawnAt(
          24,
          listOf(
              GiftIcon,
              ErrorIcon,
              QrCodeIcon,
              DocumentIcon,
              ArrowDownwardIcon,
              CalendarTodayIcon,
          ),
      )

  @Test
  fun tabIcons_fillTheTabSquare() =
      assertDrawnAt(
          22,
          with(TabIcons) { listOf(HomeFilled, HomeOutline, History, PassesFilled, PassesOutline) },
      )
}
