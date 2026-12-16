package com.github.se.pooltrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The spacing scale. Mirrors the `space` variables of the v2 Figma file (`space/6`, `space/10`,
 * `space/14` and `space/20` are [s6], [s10], [s14] and [s20]).
 */
@Immutable
data class Spacing(
    val none: Dp = 0.dp,
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val s6: Dp = 6.dp,
    val sm: Dp = 8.dp,
    val s10: Dp = 10.dp,
    val md: Dp = 12.dp,
    val s14: Dp = 14.dp,
    val lg: Dp = 16.dp,
    val s20: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** `MaterialTheme.spacing.lg`, next to `MaterialTheme.colorScheme` and `.typography`. */
val MaterialTheme.spacing: Spacing
  @Composable @ReadOnlyComposable get() = LocalSpacing.current
