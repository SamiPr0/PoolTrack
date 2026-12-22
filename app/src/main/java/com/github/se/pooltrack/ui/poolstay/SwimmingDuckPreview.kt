package com.github.se.pooltrack.ui.poolstay

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme

private const val SWIM_PREVIEW_PHASE = 0.3f
private val PreviewDuckPadding = 80.dp

/** The duck in mid-swim, with its wake and squeak. */
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
internal fun SwimmingDuckPreview() {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
      DuckAt(phase = { SWIM_PREVIEW_PHASE }, modifier = Modifier.padding(PreviewDuckPadding))
    }
  }
}
