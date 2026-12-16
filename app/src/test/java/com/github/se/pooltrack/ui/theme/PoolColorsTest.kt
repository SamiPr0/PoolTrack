package com.github.se.pooltrack.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolColorsTest {

  @Test
  fun heatmap_hasFiveLevelsInBothModes() {
    assertEquals(5, LightPoolColors.heatmap.size)
    assertEquals(5, DarkPoolColors.heatmap.size)
  }

  @Test
  fun heatmapLevel_returnsTheLevelsFill() {
    assertEquals(Color(0xFFDCEBF3), LightPoolColors.heatmapLevel(0))
    assertEquals(Color(0xFF7BD0FF), LightPoolColors.heatmapLevel(2))
    assertEquals(Color(0xFF9DB8C8), DarkPoolColors.heatmapLevel(4))
  }

  @Test
  fun heatmapLevel_clampsOutOfRangeLevels() {
    assertEquals(LightPoolColors.heatmap.first(), LightPoolColors.heatmapLevel(-3))
    assertEquals(LightPoolColors.heatmap.last(), LightPoolColors.heatmapLevel(9))
  }

  @Test
  fun gold_isTheSameInBothModes_andRedIsBrighterAtNight() {
    assertEquals(Color(0xFFF2C94C), LightPoolColors.highlight)
    assertEquals(LightPoolColors.highlight, DarkPoolColors.highlight)
    assertNotEquals(LightPoolColors.accentRed, DarkPoolColors.accentRed)
  }

  @Test
  fun goldText_isDarkerOnLightPages() {
    assertEquals(Color(0xFF805E00), LightPoolColors.highlightStrong)
    assertEquals(Color(0xFFF2C94C), DarkPoolColors.highlightStrong)
  }

  @Test
  fun passCardColors_followTheFigmaVariables() {
    assertEquals(Color(0xFFE3EFF6), LightPoolColors.laneWhite)
    assertEquals(Color(0xFFF7FBFD), DarkPoolColors.laneWhite)
    assertEquals(Color(0xFFC3DBE7), LightPoolColors.barMuted)
    assertEquals(Color(0xFF2C4A68), DarkPoolColors.barMuted)
    assertEquals(Color(0xFFFFFFFF), LightPoolColors.qrPaper)
    assertEquals(LightPoolColors.qrPaper, DarkPoolColors.qrPaper)
  }

  @Test
  fun disabledRoles_differPerMode() {
    assertEquals(Color(0xFFDBE6EC), LightPoolColors.disabledContainer)
    assertEquals(Color(0xFF5D7488), DarkPoolColors.onDisabled)
  }

  @Test
  fun water_getsDarkerTheDeeperItIs_inBothModes() {
    listOf(LightPoolColors, DarkPoolColors).forEach { colors ->
      val luminance = WaterDepth.entries.map { colors.waterAt(it).luminance() }
      assertEquals(luminance.sortedDescending(), luminance)
      assertEquals(4, colors.water.size)
    }
  }

  @Test
  fun waterAt_returnsTheDepthsColor() {
    assertEquals(Color(0xFFE1EFF6), LightPoolColors.waterAt(WaterDepth.Surface))
    assertEquals(Color(0xFF8FBBD2), LightPoolColors.waterAt(WaterDepth.Abyss))
    assertEquals(Color(0xFF2B4559), DarkPoolColors.waterAt(WaterDepth.Surface))
    assertEquals(Color(0xFF121D27), DarkPoolColors.waterAt(WaterDepth.Abyss))
  }

  @Test
  fun water_isNeverRed() {
    listOf(LightPoolColors, DarkPoolColors).forEach { colors ->
      colors.water.forEach { assertTrue(it.red <= it.blue) }
    }
  }

  @Test
  fun onWater_readsAgainstTheWater() {
    assertEquals(Color(0xFF0B2540), LightPoolColors.onWater)
    assertEquals(Color(0xFFF7FBFD), DarkPoolColors.onWater)
  }

  @Test
  fun spacing_followsTheFigmaScale() {
    val spacing = Spacing()

    assertEquals(0.dp, spacing.none)
    assertEquals(2.dp, spacing.xxs)
    assertEquals(4.dp, spacing.xs)
    assertEquals(8.dp, spacing.sm)
    assertEquals(12.dp, spacing.md)
    assertEquals(16.dp, spacing.lg)
    assertEquals(24.dp, spacing.xl)
    assertEquals(32.dp, spacing.xxl)
    assertEquals(48.dp, spacing.xxxl)
  }

  @Test
  fun elevation_followsTheFigmaSteps() {
    assertEquals(1.dp, Elevation.Card)
    assertEquals(4.dp, Elevation.Raised)
    assertEquals(10.dp, Elevation.Overlay)
  }

  @Test
  fun glows_differPerMode_andTheFabGlowDoesNot() {
    assertEquals(Color(0x597FBFE6), LightPoolColors.glowA)
    assertEquals(Color(0x4DA9D3EC), LightPoolColors.glowB)
    assertEquals(Color(0x388FD0EE), DarkPoolColors.glowA)
    assertEquals(Color(0x29D13347), DarkPoolColors.glowB)
    assertEquals(Color(0x59F2C94D), LightPoolColors.glowFab)
    assertEquals(LightPoolColors.glowFab, DarkPoolColors.glowFab)
  }
}
