package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolTrackTheme

/** Every base component in one column, to compare Light and Dark side by side in Android Studio. */
@Composable
private fun ComponentsSheet() {
  Surface {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      PoolTopBar(title = "Your pass", onLeadingClick = {}) { PoolAvatar(initial = "S") }
      SectionHeader(title = "Recent swims", trailing = "This week")
      PoolButton(text = "Show pass", onClick = {})
      PoolButton(text = "Confirm", onClick = {}, style = PoolButtonStyle.Confirm)
      PoolButton(text = "Delete", onClick = {}, style = PoolButtonStyle.Danger)
      PoolButton(text = "Later", onClick = {}, style = PoolButtonStyle.Secondary)
      PoolButton(text = "Cancel", onClick = {}, style = PoolButtonStyle.Text)
      PoolButton(text = "Unavailable", onClick = {}, enabled = false)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PoolFilterChip(label = "Today", selected = false, onClick = {})
        PoolFilterChip(label = "Today", selected = true, onClick = {})
      }
      PoolSnackbar(message = "Entry added", actionLabel = "Undo")
    }
  }
}

@Preview(name = "Light", showBackground = true)
@Composable
private fun ComponentsLightPreview() {
  PoolTrackTheme(darkTheme = false) { ComponentsSheet() }
}

@Preview(name = "Dark", showBackground = true)
@Composable
private fun ComponentsDarkPreview() {
  PoolTrackTheme(darkTheme = true) { ComponentsSheet() }
}
