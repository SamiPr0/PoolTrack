package com.github.se.pooltrack.ui.theme

import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes as MaterialShapes
import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ThemeTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun resolveScheme(darkTheme: Boolean?): ColorScheme {
    lateinit var scheme: ColorScheme
    composeRule.setContent {
      if (darkTheme == null) {
        PoolTrackTheme { scheme = MaterialTheme.colorScheme }
      } else {
        PoolTrackTheme(darkTheme = darkTheme) { scheme = MaterialTheme.colorScheme }
      }
    }
    composeRule.waitForIdle()
    return scheme
  }

  private fun lightAppearanceStatusBars(): Boolean {
    val window = composeRule.activity.window
    return WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars
  }

  private fun assertLight(scheme: ColorScheme) {
    assertEquals(Color(0xFF00668A), scheme.primary)
    assertEquals(Color(0xFFFFFFFF), scheme.onPrimary)
    assertEquals(Color(0xFFC3E7FF), scheme.primaryContainer)
    assertEquals(Color(0xFF062B3D), scheme.onPrimaryContainer)
    assertEquals(Color(0xFFB3263A), scheme.secondary)
    assertEquals(Color(0xFFFFFFFF), scheme.onSecondary)
    assertEquals(Color(0xFFB3263A), scheme.secondaryContainer)
    assertEquals(Color(0xFFFFFFFF), scheme.onSecondaryContainer)
    assertEquals(Color(0xFF00668A), scheme.tertiary)
    assertEquals(Color(0xFFFFFFFF), scheme.onTertiary)
    assertEquals(Color(0xFFC3E7FF), scheme.tertiaryContainer)
    assertEquals(Color(0xFF001E2C), scheme.onTertiaryContainer)
    assertEquals(Color(0xFFBA1A1A), scheme.error)
    assertEquals(Color(0xFFFFFFFF), scheme.onError)
    assertEquals(Color(0xFFFFDAD6), scheme.errorContainer)
    assertEquals(Color(0xFF410002), scheme.onErrorContainer)
    assertEquals(Color(0xFF71787D), scheme.outline)
    assertEquals(Color(0xFFF7FBFD), scheme.background)
    assertEquals(Color(0xFF0A1424), scheme.onBackground)
    assertEquals(Color(0xFFF7FBFD), scheme.surface)
    assertEquals(Color(0xFF0A1424), scheme.onSurface)
    assertEquals(Color(0xFFDCEBF3), scheme.surfaceVariant)
    assertEquals(Color(0xFF41484D), scheme.onSurfaceVariant)
    assertEquals(Color(0xFFFFFFFF), scheme.surfaceContainerLowest)
    assertEquals(Color(0xFFF7FBFD), scheme.surfaceContainerLow)
    assertEquals(Color(0xFFFFFFFF), scheme.surfaceContainer)
    assertEquals(Color(0xFFEAF4F9), scheme.surfaceContainerHigh)
    assertEquals(Color(0xFFDCEBF3), scheme.surfaceContainerHighest)
    assertEquals(Color(0xFF2E3133), scheme.inverseSurface)
    assertEquals(Color(0xFFF0F1F3), scheme.inverseOnSurface)
    assertEquals(Color(0xFF7BD0FF), scheme.inversePrimary)
    assertEquals(Color(0xFF00668A), scheme.surfaceTint)
    assertEquals(Color(0xFFB4D2E2), scheme.outlineVariant)
    assertEquals(Color(0xFF000000), scheme.scrim)
  }

  private fun assertDark(scheme: ColorScheme) {
    assertEquals(Color(0xFF8FCBE3), scheme.primary)
    assertEquals(Color(0xFF001E2C), scheme.onPrimary)
    assertEquals(Color(0xFF0B3A50), scheme.primaryContainer)
    assertEquals(Color(0xFFC3E7FF), scheme.onPrimaryContainer)
    assertEquals(Color(0xFFF5949F), scheme.secondary)
    assertEquals(Color(0xFF4A0D16), scheme.onSecondary)
    assertEquals(Color(0xFF8E1C2D), scheme.secondaryContainer)
    assertEquals(Color(0xFFFFE1E3), scheme.onSecondaryContainer)
    assertEquals(Color(0xFFFBE7A1), scheme.tertiary)
    assertEquals(Color(0xFF5A4200), scheme.onTertiary)
    assertEquals(Color(0xFF5A4200), scheme.tertiaryContainer)
    assertEquals(Color(0xFFFBE7A1), scheme.onTertiaryContainer)
    assertEquals(Color(0xFFFFB4AB), scheme.error)
    assertEquals(Color(0xFF410002), scheme.onError)
    assertEquals(Color(0xFF93000A), scheme.errorContainer)
    assertEquals(Color(0xFFFFDAD6), scheme.onErrorContainer)
    assertEquals(Color(0xFF71787D), scheme.outline)
    assertEquals(Color(0xFF050A14), scheme.background)
    assertEquals(Color(0xFFF7FBFD), scheme.onBackground)
    assertEquals(Color(0xFF050A14), scheme.surface)
    assertEquals(Color(0xFFF7FBFD), scheme.onSurface)
    assertEquals(Color(0xFF172D47), scheme.surfaceVariant)
    assertEquals(Color(0xFFA4C4D4), scheme.onSurfaceVariant)
    assertEquals(Color(0xFF050A14), scheme.surfaceContainerLowest)
    assertEquals(Color(0xFF0A1424), scheme.surfaceContainerLow)
    assertEquals(Color(0xFF0F1F35), scheme.surfaceContainer)
    assertEquals(Color(0xFF172D47), scheme.surfaceContainerHigh)
    assertEquals(Color(0xFF2C4A68), scheme.surfaceContainerHighest)
    assertEquals(Color(0xFFF0F1F3), scheme.inverseSurface)
    assertEquals(Color(0xFF191C1E), scheme.inverseOnSurface)
    assertEquals(Color(0xFF00668A), scheme.inversePrimary)
    assertEquals(Color(0xFF8FCBE3), scheme.surfaceTint)
    assertEquals(Color(0xFF2C4A68), scheme.outlineVariant)
    assertEquals(Color(0xFF000000), scheme.scrim)
  }

  @Test
  fun poolTrackTheme_usesTheLightPalette_whenNotDark() {
    assertLight(resolveScheme(darkTheme = false))
  }

  @Test
  fun poolTrackTheme_usesTheDarkPalette_whenDark() {
    assertDark(resolveScheme(darkTheme = true))
  }

  @Test
  @Config(qualifiers = "notnight")
  fun poolTrackTheme_followsTheSystem_lightByDefault() {
    assertLight(resolveScheme(darkTheme = null))
  }

  @Test
  @Config(qualifiers = "night")
  fun poolTrackTheme_followsTheSystem_darkByDefault() {
    assertDark(resolveScheme(darkTheme = null))
  }

  @Test
  fun poolTrackTheme_usesDarkStatusBarIcons_inLightTheme() {
    resolveScheme(darkTheme = false)

    assertTrue(lightAppearanceStatusBars())
  }

  @Test
  fun poolTrackTheme_usesLightStatusBarIcons_inDarkTheme() {
    resolveScheme(darkTheme = true)

    assertFalse(lightAppearanceStatusBars())
  }

  @Test
  fun poolTrackTheme_providesTheAppTypographyAndShapes() {
    lateinit var typography: MaterialTypography
    lateinit var shapes: MaterialShapes
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        typography = MaterialTheme.typography
        shapes = MaterialTheme.shapes
      }
    }
    composeRule.waitForIdle()

    assertEquals(Typography, typography)
    assertEquals(Shapes, shapes)
  }

  @Test
  fun poolTrackTheme_providesTheModesPoolColors() {
    var light: PoolColors? = null
    var dark: PoolColors? = null
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { light = MaterialTheme.poolColors }
      PoolTrackTheme(darkTheme = true) { dark = MaterialTheme.poolColors }
    }
    composeRule.waitForIdle()

    assertSame(LightPoolColors, light)
    assertSame(DarkPoolColors, dark)
  }

  @Test
  fun poolTrackTheme_providesTheSpacingScale() {
    var spacing: Spacing? = null
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { spacing = MaterialTheme.spacing } }
    composeRule.waitForIdle()

    assertEquals(Spacing(), spacing)
    assertEquals(16.dp, spacing?.lg)
  }

  @Test
  fun seed_isTheBrandBlue() {
    assertEquals(Color(0xFF008BBB), seed)
  }

  @Test
  fun typography_followsTheFigmaScale() {
    assertEquals(57.sp, Typography.displayLarge.fontSize)
    assertEquals(FontWeight.Bold, Typography.displayLarge.fontWeight)
    assertEquals((-0.25).sp, Typography.displayLarge.letterSpacing)
    assertEquals(22.sp, Typography.titleLarge.fontSize)
    assertEquals(28.sp, Typography.titleLarge.lineHeight)
    assertEquals(FontWeight.SemiBold, Typography.titleLarge.fontWeight)
    assertEquals(14.sp, Typography.titleSmall.fontSize)
    assertEquals(16.sp, Typography.bodyLarge.fontSize)
    assertEquals(24.sp, Typography.bodyLarge.lineHeight)
    assertEquals(0.5.sp, Typography.bodyLarge.letterSpacing)
    assertEquals(FontWeight.Medium, Typography.labelLarge.fontWeight)
    assertEquals(12.sp, Typography.labelSmall.fontSize)
    assertEquals(1.2.sp, Typography.labelSmall.letterSpacing)
  }

  @Test
  fun typography_usesTheHeadingFamilyForHeadingsAndTheBodyFamilyForText() {
    assertEquals(HeadingFontFamily, Typography.headlineMedium.fontFamily)
    assertEquals(HeadingFontFamily, Typography.titleMedium.fontFamily)
    assertEquals(BodyFontFamily, Typography.bodyMedium.fontFamily)
    assertEquals(BodyFontFamily, Typography.labelMedium.fontFamily)
  }
}
