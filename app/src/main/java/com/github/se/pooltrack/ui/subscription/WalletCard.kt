package com.github.se.pooltrack.ui.subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val CANDY_EDGE_HEIGHT = 4.dp
private val CANDY_STRIPE_WIDTH = 8.dp
private val BAR_SEGMENT_HEIGHT = 6.dp

/**
 * A pass as a card, the `Wallet card` of the v2 Figma file: its name, whether it is active or
 * expired, how much of it is left as text and a segmented bar, and (with [showFooter]) the date it
 * was added and its price. The active pass wears a candy edge on top; there is no other highlight.
 * Pass [onClick] to make the whole card open the pass; the detail page shows it without.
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
    showFooter: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  val validity = passValidity(subscription, usedCount)
  val content: @Composable () -> Unit = {
    Column {
      if (isActive) CandyEdge()
      Column(
          modifier = Modifier.padding(MaterialTheme.spacing.lg),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
              text = subscription.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = scheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
          )
          if (validity?.isOver == true) {
            Text(
                text = EXPIRED_LABEL,
                style = MaterialTheme.typography.labelLarge,
                color = scheme.error,
            )
          } else if (isActive) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary,
                modifier = Modifier.testTag(SubscriptionScreenTestTags.ACTIVE_BADGE),
            )
          }
        }
        if (validity != null) {
          // "Expired" already sits in the header, so the line only says what is left.
          if (validity.label != EXPIRED_LABEL) {
            Text(
                text = validity.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (validity.isOver) scheme.error else scheme.onSurfaceVariant,
                modifier = Modifier.testTag(SubscriptionScreenTestTags.VALIDITY_LABEL),
            )
          }
          ValidityBar(validity)
        }
        if (showFooter) {
          Text(
              text = footerLabel(subscription),
              style = MaterialTheme.typography.bodySmall,
              color = scheme.onSurfaceVariant,
          )
        }
      }
    }
  }
  val shape = MaterialTheme.shapes.large
  val border = BorderStroke(1.dp, scheme.outlineVariant)
  if (onClick == null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = scheme.surfaceContainer,
        border = border,
        content = content,
    )
  } else {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = scheme.surfaceContainer,
        border = border,
        content = content,
    )
  }
}

/** The 4 dp strip of alternating cranberry and white stripes on top of the active pass. */
@Composable
private fun CandyEdge() {
  val red = MaterialTheme.poolColors.accentRed
  val white = MaterialTheme.poolColors.onAccentRed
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
 * The segmented bar: [PassValidity.filled] of its segments in the primary color, the rest muted.
 */
@Composable
private fun ValidityBar(validity: PassValidity) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier = Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.VALIDITY_BAR),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
  ) {
    repeat(validity.segments) { index ->
      Row(
          modifier =
              Modifier.weight(1f)
                  .height(BAR_SEGMENT_HEIGHT)
                  .clip(CircleShape)
                  .background(
                      if (index < validity.filled) scheme.primary else scheme.outlineVariant
                  )
      ) {}
    }
  }
}
