package com.github.se.pooltrack.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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
  fun disabledRoles_differPerMode() {
    assertEquals(Color(0xFFDBE6EC), LightPoolColors.disabledContainer)
    assertEquals(Color(0xFF5D7488), DarkPoolColors.onDisabled)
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
}
