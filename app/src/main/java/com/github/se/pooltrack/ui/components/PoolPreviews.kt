package com.github.se.pooltrack.ui.components

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** The Medium Phone of Android Studio, 411 x 914 dp. */
internal const val MEDIUM_PHONE = "spec:width=411dp,height=914dp,dpi=420"

/**
 * Light and Dark on the Medium Phone: put it on a preview to compare a screen state with its Figma
 * frame in Android Studio, one preview per state.
 */
@Preview(name = "Light", device = MEDIUM_PHONE, showBackground = true)
@Preview(
    name = "Dark",
    device = MEDIUM_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class PoolPreviews
