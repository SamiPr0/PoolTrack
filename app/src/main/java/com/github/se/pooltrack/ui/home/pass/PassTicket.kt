package com.github.se.pooltrack.ui.home.pass

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.home.CardPaddingVertical
import com.github.se.pooltrack.ui.home.state.PassKind
import com.github.se.pooltrack.ui.home.state.PassSummary
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

/** How many segments the ticket's progress bar has. */
const val PASS_SEGMENTS = 12
private val SegmentGap = 3.dp
private val SegmentHeight = 8.dp
private val CandyStripe = 15.dp
private val CandyHeight = 4.dp
private const val CANDY_ALPHA = 0.9f
private const val USED_ALPHA = 0.35f

private fun LocalDate.format(locale: Locale): String =
    format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))

/** "UNLIMITED PASS", or "UNLIMITED PASS · EXPIRED". */
fun passLabel(pass: PassSummary, locale: Locale): String =
    pass.name.uppercase(locale) + if (pass.isExpired) " · EXPIRED" else ""

/** The big line of the ticket: what is left, or when the pass expired. */
fun passHeadline(pass: PassSummary, locale: Locale): String =
    when (pass.kind) {
      PassKind.Dated ->
          if (pass.isExpired) "Expired ${pass.expiryDate!!.format(locale)}"
          else timeLeft(pass.monthsLeft!!, pass.daysLeft!!)
      PassKind.Limited -> if (pass.isExpired) "No entries left" else "${pass.entriesLeft} left"
      PassKind.Open -> "No expiry"
    }

/** "8 months left", else "5 days left", or "Last day". */
private fun timeLeft(months: Int, days: Long): String =
    when {
      months >= 1 -> "$months ${if (months == 1) "month" else "months"} left"
      days == 0L -> "Last day"
      else -> "$days ${if (days == 1L) "day" else "days"} left"
    }

/** The small line of the ticket, or `null` when there is none (an expired date). */
fun passFootnote(pass: PassSummary, locale: Locale): String? =
    when {
      pass.kind == PassKind.Dated && pass.isExpired -> null
      pass.kind == PassKind.Dated -> "Valid until ${pass.expiryDate!!.format(locale)}"
      else -> "Added ${pass.addedDate.format(locale)}"
    }

/** How many of the [PASS_SEGMENTS] are still left for [fractionLeft], or `null` for no bar. */
fun segmentsLeft(fractionLeft: Float?): Int? = fractionLeft?.let {
  ceil(it * PASS_SEGMENTS).toInt().coerceIn(0, PASS_SEGMENTS)
}

/**
 * The ticket of the active pass (`Pass ticket` of the Figma file): information only, the QR code is
 * never shown on Home.
 */
@Composable
fun PassTicket(
    pass: PassSummary,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
) {
  val scheme = MaterialTheme.colorScheme
  val left = segmentsLeft(pass.fractionLeft)
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      color = scheme.surfaceContainerHigh,
      border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
  ) {
    Box {
      Column(
          modifier =
              Modifier.padding(
                  horizontal = MaterialTheme.spacing.s20,
                  vertical = CardPaddingVertical,
              ),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      ) {
        Text(
            text = passLabel(pass, locale),
            style = MaterialTheme.typography.labelMedium,
            color = if (pass.isExpired) scheme.secondary else scheme.tertiary,
        )
        Text(
            text = passHeadline(pass, locale),
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
        )
        if (left != null) PassSegments(left)
        passFootnote(pass, locale)?.let {
          Text(
              text = it,
              style = MaterialTheme.typography.bodySmall,
              color = scheme.onSurfaceVariant,
          )
        }
      }
      CandyEdge()
    }
  }
}

@Composable
private fun PassSegments(left: Int) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(SegmentGap),
  ) {
    repeat(PASS_SEGMENTS) { index ->
      val isLeft = index >= PASS_SEGMENTS - left
      Box(
          modifier =
              Modifier.weight(1f)
                  .height(SegmentHeight)
                  .then(if (isLeft) Modifier else Modifier.alpha(USED_ALPHA))
                  .clip(RoundedCornerShape(MaterialTheme.spacing.xxs))
                  .background(if (isLeft) scheme.primary else scheme.outlineVariant)
      )
    }
  }
}

/** The red and white stripe along the top edge of the ticket. */
@Composable
private fun CandyEdge() {
  val pool = MaterialTheme.poolColors
  Row(modifier = Modifier.fillMaxWidth().height(CandyHeight)) {
    repeat(CANDY_STRIPES) { index ->
      Box(
          Modifier.width(CandyStripe)
              .height(CandyHeight)
              .alpha(CANDY_ALPHA)
              .background(if (index % 2 == 0) pool.accentRed else pool.laneWhite)
      )
    }
  }
}

private const val CANDY_STRIPES = 26
