package com.github.se.pooltrack.ui.subscription.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.Elevation
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/** Height of the candy edge on top of the active pass. */
private val CANDY_EDGE_HEIGHT = 4.dp
/** Width of one red or white stripe of the candy edge. */
private val CANDY_STRIPE_WIDTH = 15.dp
/** Opacity of the candy stripes. */
private const val CANDY_STRIPE_ALPHA = 0.9f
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
  val validity = passValidity(subscription, usedCount)
  // The name leaves room at its end for the thumbnail.
  val nameEndPadding = PASS_THUMBNAIL_WIDTH + MaterialTheme.spacing.sm
  val content: @Composable () -> Unit = {
    Box {
      Column {
        if (isActive) CandyEdge()
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
        ) {
          Text(
              text = subscription.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = scheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier =
                  Modifier.fillMaxWidth().padding(end = if (showExtras) nameEndPadding else 0.dp),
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
            ValidityBar(validity)
          }
          if (showExtras) CardFooter(subscription)
        }
      }
      if (showExtras) {
        PassThumbnail(
            uri = subscription.uri,
            modifier =
                Modifier.align(Alignment.TopEnd)
                    .padding(
                        top = THUMBNAIL_TOP + if (isActive) CANDY_EDGE_HEIGHT else 0.dp,
                        end = THUMBNAIL_END,
                    ),
        )
      }
    }
  }
  val shape = MaterialTheme.shapes.large
  val border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant)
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

/** The date the pass was added at the start and its price, when it has one, at the end. */
@Composable
private fun CardFooter(subscription: Subscription) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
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

/** The 4 dp strip of alternating cranberry and white stripes on top of the active pass. */
@Composable
private fun CandyEdge() {
  val red = MaterialTheme.poolColors.accentRed.copy(alpha = CANDY_STRIPE_ALPHA)
  val white = MaterialTheme.poolColors.laneWhite.copy(alpha = CANDY_STRIPE_ALPHA)
  Canvas(
      modifier =
          Modifier.fillMaxWidth()
              .height(CANDY_EDGE_HEIGHT)
              .testTag(SubscriptionScreenTestTags.CANDY_EDGE),
  ) {
    val stripe = CANDY_STRIPE_WIDTH.toPx()
    var x = 0f
    var isRed = true
    while (x < size.width) {
      drawRect(
          color = if (isRed) red else white,
          topLeft = Offset(x, 0f),
          size = Size(stripe.coerceAtMost(size.width - x), size.height),
      )
      x += stripe
      isRed = !isRed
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
