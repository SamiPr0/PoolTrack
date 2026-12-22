package com.github.se.pooltrack

import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.VectorDrawable
import androidx.core.content.ContextCompat
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Guards the v2 launcher icon: an adaptive icon built only from vector drawables. */
@RunWith(RobolectricTestRunner::class)
class LauncherIconTest {

  private val context = RuntimeEnvironment.getApplication()

  private fun adaptiveIcon(resId: Int): AdaptiveIconDrawable =
      ContextCompat.getDrawable(context, resId) as AdaptiveIconDrawable

  @Test
  fun launcherIcon_hasVectorBackgroundForegroundAndMonochromeLayers() {
    val icon = adaptiveIcon(R.mipmap.ic_launcher)

    assertTrue(icon.background is VectorDrawable)
    assertTrue(icon.foreground is VectorDrawable)
    assertNotNull(icon.monochrome)
  }

  @Test
  fun roundLauncherIcon_hasTheSameLayersAsTheSquareOne() {
    val icon = adaptiveIcon(R.mipmap.ic_launcher_round)

    assertTrue(icon.background is VectorDrawable)
    assertTrue(icon.foreground is VectorDrawable)
    assertNotNull(icon.monochrome)
  }
}
