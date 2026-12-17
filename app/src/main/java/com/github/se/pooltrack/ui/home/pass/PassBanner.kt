package com.github.se.pooltrack.ui.home.pass

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.home.BannerButtonHeight
import com.github.se.pooltrack.ui.home.state.PassSummary
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val BannerIconSize = 40.dp
private val BannerGlyphSize = 20.dp

/** The two lines of the banner. */
data class PassBannerText(val title: String, val subtitle: String)

/** The most days left at which the banner warns. */
const val BANNER_DAYS = 7L

/** The most entries left at which the banner warns. */
const val BANNER_ENTRIES = 2

/** What the banner says about [pass], or `null` while there is nothing to warn about. */
fun passBannerText(pass: PassSummary): PassBannerText? {
  val keepScanning = "Add a new pass to keep scanning"
  val days = pass.daysLeft
  val entries = pass.entriesLeft
  return when {
    pass.isExpired -> PassBannerText("Add a new pass", "to keep scanning")
    days != null && days == 0L -> PassBannerText("Expires today", keepScanning)
    days != null && days == 1L -> PassBannerText("Expires tomorrow", keepScanning)
    days != null && days <= BANNER_DAYS -> PassBannerText("Expires in $days days", keepScanning)
    entries != null && entries <= BANNER_ENTRIES ->
        PassBannerText("$entries ${if (entries == 1) "entry" else "entries"} left", keepScanning)
    else -> null
  }
}

/**
 * The warning above the ticket when the pass runs out soon or already did (`Banner / Warning` of
 * the Figma file), with a button to add a new pass.
 */
@Composable
fun PassBanner(text: PassBannerText, onAddPass: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      color = scheme.surfaceContainerHigh,
      border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
  ) {
    Row(
        modifier = Modifier.padding(MaterialTheme.spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
          modifier =
              Modifier.size(BannerIconSize)
                  .clip(CircleShape)
                  .background(MaterialTheme.poolColors.accentRed),
          contentAlignment = Alignment.Center,
      ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.poolColors.onAccentRed,
            modifier = Modifier.size(BannerGlyphSize),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
            text = text.title,
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
        )
        Text(
            text = text.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
      }
      PoolButton(text = "Add pass", onClick = onAddPass, height = BannerButtonHeight)
    }
  }
}
