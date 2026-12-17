package com.github.se.pooltrack.ui.history.entry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/**
 * Offers to attach entries that belong to no pass to the one that covers them. Mirrors the `Link
 * banner` component of the v2 Figma file; it doesn't say how many entries there are.
 */
@Composable
internal fun LinkBanner(onLink: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      modifier = modifier.fillMaxWidth().testTag(HistoryScreenTestTags.LINK_BANNER),
      shape = MaterialTheme.shapes.large,
      color = scheme.surfaceContainer,
      border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
  ) {
    Row(
        modifier =
            Modifier.padding(
                start = MaterialTheme.spacing.lg,
                end = MaterialTheme.spacing.sm,
                top = MaterialTheme.spacing.sm,
                bottom = MaterialTheme.spacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = LINK_BANNER_TEXT,
          style = MaterialTheme.typography.bodyMedium,
          color = scheme.onSurface,
          modifier = Modifier.weight(1f),
      )
      Text(
          text = "Link",
          style = MaterialTheme.typography.labelLarge,
          color = scheme.primary,
          modifier =
              Modifier.clip(MaterialTheme.shapes.small)
                  .clickable(onClick = onLink)
                  .padding(
                      horizontal = MaterialTheme.spacing.md,
                      vertical = MaterialTheme.spacing.sm,
                  )
                  .testTag(HistoryScreenTestTags.LINK_BUTTON),
      )
    }
  }
}

internal const val LINK_BANNER_TEXT = "Some entries aren't linked to a pass"
