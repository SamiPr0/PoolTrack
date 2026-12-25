package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.spacing

/** Every base component in one column, to compare Light and Dark side by side in Android Studio. */
private const val GLOW_PAGE_HEIGHT_DP = 640

@Composable
private fun ComponentsSheet() {
  Surface {
    Column(
        modifier = Modifier.padding(MaterialTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
    ) {
      PoolTopBar(title = "Your pass", onLeadingClick = {}) { PoolAvatar(initial = "S") }
      SectionHeader(title = "Recent swims", trailing = "This week")
      PoolButton(text = "Show pass", onClick = {})
      PoolButton(text = "Confirm", onClick = {}, style = PoolButtonStyle.Confirm)
      PoolButton(text = "Delete", onClick = {}, style = PoolButtonStyle.Danger)
      PoolButton(text = "Later", onClick = {}, style = PoolButtonStyle.Secondary)
      PoolButton(text = "Cancel", onClick = {}, style = PoolButtonStyle.Text)
      PoolButton(text = "Unavailable", onClick = {}, enabled = false)
      Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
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

/** The shared page pieces: glows, centred top bar, halo and icon buttons, snackbar. */
@Composable
private fun GlowPageSheet() {
  PoolGlowBackground {
    Column(
        modifier = Modifier.padding(MaterialTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
    ) {
      PoolTopBar(title = "Your pass", onLeadingClick = {}, centered = true)
      PoolTopBar(title = "Passes", onLeadingClick = {}, centered = true) {
        PoolTopBarAction(Icons.Filled.Check, "Done", onClick = {})
      }
      PoolButton(text = "Update", onClick = {})
      PoolButton(text = "Accepted", onClick = {}, icon = Icons.Filled.Check)
      PoolButton(text = "No halo", onClick = {}, halo = false)
      PoolButton(text = "Disabled", onClick = {}, icon = Icons.Filled.Check, enabled = false)
      PoolSnackbar(message = "Entry added", actionLabel = "Undo")
      PoolSnackbar(message = "Signed out")
    }
  }
}

@Preview(name = "Glow page Light", showBackground = true, heightDp = GLOW_PAGE_HEIGHT_DP)
@Composable
internal fun GlowPageLightPreview() {
  PoolTrackTheme(darkTheme = false) { GlowPageSheet() }
}

@Preview(name = "Glow page Dark", showBackground = true, heightDp = GLOW_PAGE_HEIGHT_DP)
@Composable
internal fun GlowPageDarkPreview() {
  PoolTrackTheme(darkTheme = true) { GlowPageSheet() }
}

@Composable
private fun DialogSheet() {
  PoolDialog(
      title = "Delete entry?",
      onDismissRequest = {},
      actions = {
        PoolButton("Cancel", {}, style = PoolButtonStyle.Text, height = PoolButtonDialogHeight)
        PoolButton("Delete", {}, style = PoolButtonStyle.Danger, height = PoolButtonDialogHeight)
      },
  ) {
    Text("This cannot be undone.")
  }
}

@Preview(name = "Dialog Light", showBackground = true)
@Composable
internal fun DialogLightPreview() {
  PoolTrackTheme(darkTheme = false) { DialogSheet() }
}

@Preview(name = "Dialog Dark", showBackground = true)
@Composable
internal fun DialogDarkPreview() {
  PoolTrackTheme(darkTheme = true) { DialogSheet() }
}

/** The floating buttons, the day dots, the underline field and the status scrim. */
@Composable
private fun FabAndDotsSheet() {
  PoolGlowBackground {
    Box {
      Column(
          modifier = Modifier.padding(MaterialTheme.spacing.xxl),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxl),
      ) {
        PoolFab(label = "Add pass", icon = Icons.Filled.Add, onClick = {})
        PoolFab(label = "Add entry", icon = Icons.Filled.Add, onClick = {}, expanded = false)
        PoolFab(label = "Locked", icon = Icons.Filled.Add, onClick = {}, locked = true)
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
          DayDotState.entries.forEach { PoolDayDot(it) }
        }
        PoolDayDot(DayDotState.Missed, ring = MaterialTheme.colorScheme.onSurface)
        PoolUnderlineTextField(value = "1250", onValueChange = {}, label = "Distance (m)")
      }
      PoolStatusScrim()
    }
  }
}

@Preview(name = "Fab and dots Light", device = MEDIUM_PHONE)
@Composable
internal fun FabAndDotsLightPreview() {
  PoolTrackTheme(darkTheme = false) { FabAndDotsSheet() }
}

@Preview(name = "Fab and dots Dark", device = MEDIUM_PHONE)
@Composable
internal fun FabAndDotsDarkPreview() {
  PoolTrackTheme(darkTheme = true) { FabAndDotsSheet() }
}
