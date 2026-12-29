// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.subscription.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolCandyEdge
import com.github.se.pooltrack.ui.components.PoolCandyEdgeHeight
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.components.singleLineUnlessEnlarged
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.Elevation
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/** Height of a segment of the validity bar. */
private val BAR_SEGMENT_HEIGHT = 8.dp
/** Gap above the thumbnail, inside the card (below the candy edge on the active pass). */
private val THUMBNAIL_TOP = 15.dp
/** Gap between the thumbnail and the end of the card. */
private val THUMBNAIL_END = 17.dp

/**
 * A pass as a card, the `Wallet card` of the v2 Figma file: its name, what kind of validity it has
 * (the date it runs to, or "Entry pass"), how much of it is left as text and a segmented bar, and
 * (with [showExtras]) a thumbnail of the file on the right and a footer with the date it was added
 * and its price. The active pass wears a candy edge on top; there is no other highlight. Pass
 * [onClick] to make the whole card open the pass; the detail page shows it without.
 *
 * @param usedCount how many entries were recorded against the pass, for an entry-limited one.
 */
@Composable
fun WalletCard(
    subscription: Subscription,
    isActive: Boolean,
    usedCount: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showExtras: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  val content: @Composable () -> Unit = {
    WalletCardContent(subscription, isActive, usedCount, showExtras)
  }
  val shape = MaterialTheme.shapes.large
  val border = poolHairlineBorder()
  if (onClick == null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = scheme.surfaceContainer,
        border = border,
        shadowElevation = Elevation.Card,
        content = content,
    )
  } else {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = scheme.surfaceContainer,
        border = border,
        shadowElevation = Elevation.Card,
        content = content,
    )
  }
}

/** What is on the card: the candy edge, the texts and bar, and the thumbnail over them. */
@Composable
private fun WalletCardContent(
    subscription: Subscription,
    isActive: Boolean,
    usedCount: Int,
    showExtras: Boolean,
) {
  val validity = passValidity(subscription, usedCount)
  Box {
    Column {
      if (isActive) {
        PoolCandyEdge(Modifier.testTag(SubscriptionScreenTestTags.CANDY_EDGE))
      }
      CardTexts(subscription, validity, showExtras)
    }
    if (showExtras) {
      PassThumbnail(
          uri = subscription.uri,
          modifier =
              Modifier.align(Alignment.TopEnd)
                  .padding(
                      top = THUMBNAIL_TOP + if (isActive) PoolCandyEdgeHeight else 0.dp,
                      end = THUMBNAIL_END,
                  ),
      )
    }
  }
}

/** The name, the validity and its bar, and with [showExtras] the footer. */
@Composable
private fun CardTexts(subscription: Subscription, validity: PassValidity?, showExtras: Boolean) {
  val scheme = MaterialTheme.colorScheme
  // The name leaves room at its end for the thumbnail.
  val nameEndPadding = PASS_THUMBNAIL_WIDTH + MaterialTheme.spacing.sm
  Column(
      modifier = Modifier.padding(MaterialTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
  ) {
    // Enlarged, any of these texts can reach the thumbnail, so they all stop short of it.
    Column(
        modifier = Modifier.padding(end = if (showExtras) nameEndPadding else 0.dp),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
    ) {
      Text(
          text = subscription.displayName,
          style = MaterialTheme.typography.titleMedium,
          color = scheme.onSurface,
          maxLines = singleLineUnlessEnlarged(),
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth(),
      )
      if (validity != null) {
        Text(
            text = validity.subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
        )
        Text(
            text = validity.label,
            style = MaterialTheme.typography.titleLarge,
            color = if (validity.isOver) scheme.error else scheme.onSurface,
            modifier = Modifier.testTag(SubscriptionScreenTestTags.VALIDITY_LABEL),
        )
      }
    }
    if (validity != null) ValidityBar(validity)
    if (showExtras) CardFooter(subscription)
  }
}

/** The date the pass was added at the start and its price, when it has one, at the end. */
@Composable
private fun CardFooter(subscription: Subscription) {
  val scheme = MaterialTheme.colorScheme
  FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
        text = addedLabel(subscription),
        style = MaterialTheme.typography.bodySmall,
        color = scheme.onSurfaceVariant,
    )
    priceLabel(subscription)?.let {
      Text(text = it, style = MaterialTheme.typography.labelLarge, color = scheme.onSurface)
    }
  }
}

/**
 * The segmented bar: [PassValidity.filled] of its segments in the primary color, the last ones, as
 * the bar drains from the start; the rest muted.
 */
@Composable
private fun ValidityBar(validity: PassValidity) {
  val scheme = MaterialTheme.colorScheme
  val muted = MaterialTheme.poolColors.barMuted
  Row(
      modifier = Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.VALIDITY_BAR),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
  ) {
    repeat(validity.segments) { index ->
      Box(
          modifier =
              Modifier.weight(1f)
                  .height(BAR_SEGMENT_HEIGHT)
                  .clip(CircleShape)
                  .background(
                      if (index >= validity.segments - validity.filled) scheme.primary else muted
                  )
      )
    }
  }
}
