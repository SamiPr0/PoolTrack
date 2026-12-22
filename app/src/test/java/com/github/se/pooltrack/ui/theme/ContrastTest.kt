package com.github.se.pooltrack.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.github.se.pooltrack.ui.home.swims.CHIP_ALPHA
import com.github.se.pooltrack.ui.navigation.INACTIVE_TAB_ALPHA
import org.junit.Assert.assertEquals
import org.junit.Test

/** WCAG 2.x AA, for small text. */
private const val MIN_TEXT_CONTRAST = 4.5f

/** The flare WCAG adds to both luminances of a contrast ratio. */
private const val FLARE = 0.05f

private data class TextPair(val name: String, val text: Color, val background: Color) {
  val ratio: Float
    get() {
      val shown = text.compositeOver(background).luminance()
      val behind = background.luminance()
      return (maxOf(shown, behind) + FLARE) / (minOf(shown, behind) + FLARE)
    }
}

/**
 * Every pair of color tokens the app puts small text on, in both modes. Disabled controls and the
 * calendar's future days are inactive, so WCAG exempts them.
 */
private fun textPairs(scheme: ColorScheme, pool: PoolColors): List<TextPair> {
  val surfaces =
      mapOf(
          "background" to scheme.background,
          "surfaceContainerLow" to scheme.surfaceContainerLow,
          "surfaceContainer" to scheme.surfaceContainer,
          "surfaceContainerHigh" to scheme.surfaceContainerHigh,
          "surfaceContainerHighest" to scheme.surfaceContainerHighest,
          "surfaceVariant" to scheme.surfaceVariant,
      )
  val texts =
      mapOf(
          "onBackground" to scheme.onBackground,
          "onSurface" to scheme.onSurface,
          "onSurfaceVariant" to scheme.onSurfaceVariant,
          "primary" to scheme.primary,
          "tertiary" to scheme.tertiary,
          "error" to scheme.error,
          "highlightStrong" to pool.highlightStrong,
      )
  // The page glows lie behind scrolling text, so they count as surfaces at their strongest.
  val glows =
      mapOf(
          "glowA" to pool.glowA.compositeOver(scheme.background),
          "glowB" to pool.glowB.compositeOver(scheme.background),
      )
  val onSurfaces = texts.flatMap { (textName, text) ->
    (surfaces + glows).map { (name, surface) -> TextPair("$textName on $name", text, surface) }
  }

  // Text that sits on a tinted row or on the gradient of the hero.
  val backdrops =
      mapOf(
          "stateSelected" to pool.stateSelected.compositeOver(scheme.background),
          "heroTop" to pool.heroTop,
          "heroBottom" to pool.heroBottom,
      )
  val onBackdrops =
      listOf("onSurface" to scheme.onSurface, "onSurfaceVariant" to scheme.onSurfaceVariant)
          .flatMap { (textName, text) ->
            backdrops.map { (name, backdrop) -> TextPair("$textName on $name", text, backdrop) }
          }
  // The week strip sits straight on the page.
  val streakTint = pool.highlightStrong.copy(alpha = CHIP_ALPHA)
  val onStreakChip =
      TextPair("streak chip", pool.highlightStrong, streakTint.compositeOver(scheme.background))
  val onWater =
      WaterDepth.entries.flatMap { depth ->
        val water = pool.waterAt(depth)
        listOf(
            TextPair("selected tab on $depth water", pool.onWater, water),
            TextPair(
                "other tab on $depth water",
                pool.onWater.copy(alpha = INACTIVE_TAB_ALPHA),
                water,
            ),
        )
      }
  val heatmap =
      pool.heatmap.dropLast(1).mapIndexed { level, fill ->
        TextPair("day on heatmap level $level", scheme.onSurface, fill)
      }
  val filled =
      listOf(
          TextPair("day on the busiest level", pool.onHeatmapBusiest, pool.heatmap.last()),
          TextPair("onPrimary", scheme.onPrimary, scheme.primary),
          TextPair("onPrimaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer),
          TextPair("onSecondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer),
          TextPair("onHighlight", pool.onHighlight, pool.highlight),
          TextPair("onAccentRed", pool.onAccentRed, pool.accentRed),
          TextPair("inverseOnSurface", scheme.inverseOnSurface, scheme.inverseSurface),
          TextPair("inversePrimary", scheme.inversePrimary, scheme.inverseSurface),
          TextPair("tileText", pool.tileText, pool.tileBg),
      )
  return onSurfaces + onBackdrops + onStreakChip + onWater + heatmap + filled
}

class ContrastTest {

  private fun assertReadable(pairs: List<TextPair>) {
    val failing = pairs.filter { it.ratio < MIN_TEXT_CONTRAST }.map { "${it.name}: ${it.ratio}" }

    assertEquals(emptyList<String>(), failing)
  }

  @Test fun light_smallTextMeetsAa() = assertReadable(textPairs(LightColorScheme, LightPoolColors))

  @Test fun dark_smallTextMeetsAa() = assertReadable(textPairs(DarkColorScheme, DarkPoolColors))
}
