package com.github.se.pooltrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colors Material's [androidx.compose.material3.ColorScheme] has no role for. Mirrors the
 * matching color variables of the v2 Figma file in both modes.
 *
 * @property highlight Gold: the one main action of a screen (e.g. "Show pass"), never decoration.
 * @property onHighlight The content on [highlight].
 * @property highlightStrong Gold dark enough for text and icons on the page background.
 * @property accentRed Cranberry: decoration and destructive actions only.
 * @property onAccentRed The content on [accentRed].
 * @property laneWhite The white of the candy edge on the active pass (`color/lane-white`).
 * @property barMuted The unfilled segments of a pass's validity bar (`color/chart/bar-muted`).
 * @property qrPaper The paper of a pass preview, white in both modes (`color/qr-paper`).
 * @property disabledContainer The fill of a disabled control.
 * @property onDisabled The content of a disabled control.
 * @property heatmap The five calendar levels, from no visit (0) to the busiest (4).
 * @property onHeatmapBusiest The text on the busiest heatmap level.
 * @property water The bottom bar's water, one color per [WaterDepth], darker the deeper (never
 *   red).
 * @property onWater The labels and icons on the [water].
 * @property tileBg The pool tile of the bottom bar's depth sign (`color/tile-bg`).
 * @property tileEdge The outline of that tile.
 * @property tileText The depth written on that tile.
 * @property heroTop The top of the Home hero's gradient.
 * @property heroBottom The bottom of the Home hero's gradient.
 * @property heroDriftBack The back wave of the Home hero.
 * @property heroDriftFront The front wave of the Home hero.
 * @property lane The pool water of a lane progress bar.
 * @property laneBright The outline of a lane progress bar.
 * @property glowA The big soft glow at the top of a full-page screen (`color/glow-a`).
 * @property glowB The second glow, lower on the page (`color/glow-b`).
 * @property glowFab The soft halo under a main gold action (`color/glow/fab`).
 * @property fabGlow The wide radial glow behind a floating action button (`color/fab-glow`).
 * @property bulbWhite The white Christmas bulb (`color/bulb-white`).
 * @property buoyWhite The white of the lifebuoy (`color/buoy-white`).
 * @property bulbGlows The halos of the red, gold, white and cool bulbs (`color/glow/bulb-*`).
 * @property shimmer The band that sweeps over a loading card (`color/shimmer/peak`).
 * @property scrimTop The fade under the status bar (`color/scrim-top`).
 * @property stateSelected The tint of a picked row (`color/state/selected`).
 */
@Immutable
data class PoolColors(
    val highlight: Color,
    val onHighlight: Color,
    val highlightStrong: Color,
    val accentRed: Color,
    val onAccentRed: Color,
    val laneWhite: Color,
    val barMuted: Color,
    val qrPaper: Color,
    val disabledContainer: Color,
    val onDisabled: Color,
    val heatmap: List<Color>,
    val onHeatmapBusiest: Color,
    val water: List<Color>,
    val onWater: Color,
    val tileBg: Color,
    val tileEdge: Color,
    val tileText: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val heroDriftBack: Color,
    val heroDriftFront: Color,
    val lane: Color,
    val laneBright: Color,
    val glowA: Color,
    val glowB: Color,
    val glowFab: Color,
    val fabGlow: Color,
    val stateSelected: Color,
    val scrimTop: Color,
    val bulbWhite: Color,
    val buoyWhite: Color,
    val bulbGlows: List<Color>,
    val shimmer: Color,
) {
  /** The fill for [level] (0 to 4), clamped to the scale. */
  fun heatmapLevel(level: Int): Color = heatmap[level.coerceIn(0, heatmap.lastIndex)]

  /** The color of the bottom bar's water at [depth]. */
  fun waterAt(depth: WaterDepth): Color = water[depth.ordinal]
}

/** How deep the bottom bar's water is; the Home screen deepens it as the user scrolls. */
enum class WaterDepth {
  Surface,
  Shallow,
  Deep,
  Abyss,
}

val LightPoolColors =
    PoolColors(
        highlight = Color(0xFFF2C94C),
        onHighlight = Color(0xFF5A4200),
        highlightStrong = Color(0xFF805E00),
        accentRed = Color(0xFFB3263A),
        onAccentRed = Color(0xFFFFFFFF),
        laneWhite = Color(0xFFE3EFF6),
        barMuted = Color(0xFFC3DBE7),
        qrPaper = Color(0xFFFFFFFF),
        disabledContainer = Color(0xFFDBE6EC),
        onDisabled = Color(0xFF6A7F8E),
        heatmap =
            listOf(
                Color(0xFFDCEBF3),
                Color(0xFFC3E7FF),
                Color(0xFF7BD0FF),
                Color(0xFF4FB3E0),
                Color(0xFF1A9AD0),
            ),
        onHeatmapBusiest = Color(0xFF0A1424),
        water =
            listOf(
                Color(0xFFE1EFF6),
                Color(0xFFC7E1EE),
                Color(0xFFA9CFE2),
                Color(0xFF8FBBD2),
            ),
        onWater = Color(0xFF0B2540),
        tileBg = Color(0xFFF7FBFD),
        tileEdge = Color(0xFFA9D6EA),
        tileText = Color(0xFF0B2540),
        heroTop = Color(0xFF9CC9E2),
        heroBottom = Color(0xFFD9EBF5),
        heroDriftBack = Color(0xFFD3E7F1),
        heroDriftFront = Color(0xFFFFFFFF),
        lane = Color(0xFF8FC4DD),
        laneBright = Color(0xFFE3F0F7),
        glowA = Color(0x597FBFE6),
        glowB = Color(0x4DA9D3EC),
        glowFab = Color(0x59F2C94D),
        fabGlow = Color(0x33F2C94D),
        stateSelected = Color(0x1200668A),
        scrimTop = Color(0xFFF1F9FD),
        bulbWhite = Color(0xFFFFFFFF),
        buoyWhite = Color(0xFFF7FBFD),
        bulbGlows =
            listOf(Color(0xFFB3263A), Color(0xFFC99A00), Color(0xFFFFFFFF), Color(0xFF008BBB)),
        shimmer = Color(0x1AFFFFFF),
    )

val DarkPoolColors =
    PoolColors(
        highlight = Color(0xFFF2C94C),
        onHighlight = Color(0xFF5A4200),
        highlightStrong = Color(0xFFF2C94C),
        accentRed = Color(0xFFD13447),
        onAccentRed = Color(0xFFF7FBFD),
        laneWhite = Color(0xFFF7FBFD),
        barMuted = Color(0xFF2C4A68),
        qrPaper = Color(0xFFFFFFFF),
        disabledContainer = Color(0xFF1A2A3B),
        onDisabled = Color(0xFF5D7488),
        heatmap =
            listOf(
                Color(0xFF0F1F35),
                Color(0xFF172D47),
                Color(0xFF2C4A68),
                Color(0xFF476B82),
                Color(0xFF9DB8C8),
            ),
        onHeatmapBusiest = Color(0xFF050A14),
        water =
            listOf(
                Color(0xFF2B4559),
                Color(0xFF243A4C),
                Color(0xFF1C2F3D),
                Color(0xFF121D27),
            ),
        onWater = Color(0xFFF7FBFD),
        tileBg = Color(0xFF0D1B30),
        tileEdge = Color(0xFF4AA3C7),
        tileText = Color(0xFFE8F3F7),
        heroTop = Color(0xFF1F4666),
        heroBottom = Color(0xFF08121F),
        heroDriftBack = Color(0xFF7790A0),
        heroDriftFront = Color(0xFF41627A),
        lane = Color(0xFF476B82),
        laneBright = Color(0xFF9DB8C8),
        glowA = Color(0x388FD0EE),
        glowB = Color(0x29D13347),
        glowFab = Color(0x59F2C94D),
        fabGlow = Color(0x33F2C94D),
        stateSelected = Color(0x248FCBE3),
        scrimTop = Color(0xFF050A14),
        bulbWhite = Color(0xFFF7FBFD),
        buoyWhite = Color(0xFFF7FBFD),
        bulbGlows =
            listOf(Color(0xFFD13347), Color(0xFFF2C94C), Color(0xFFF7FBFD), Color(0xFF7BD0FF)),
        shimmer = Color(0x1A9BD6EE),
    )

val LocalPoolColors = staticCompositionLocalOf { LightPoolColors }

/** `MaterialTheme.poolColors.highlight`, next to `MaterialTheme.colorScheme`. */
val MaterialTheme.poolColors: PoolColors
  @Composable @ReadOnlyComposable get() = LocalPoolColors.current
