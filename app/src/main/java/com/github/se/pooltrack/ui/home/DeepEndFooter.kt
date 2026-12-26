// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Clock
import java.time.LocalDate

private val FooterHeight = 204.dp
/** Position and width of the text column. */
private val TextStart = 23.dp
private val TextTop = 57.dp
private val TextWidth = 188.dp
private val TextBottom = 10.dp
/** Where the [SunkenTree] sits in the footer. */
private val TreeStart = 211.dp
private val TreeTop = 47.dp

/**
 * The end of Home (`Deep end footer` of the Figma file): a dark pool floor with a lane line, a
 * joke, a [SunkenTree] and a button, [onSwimBackUp], that takes the user back to the top. At
 * Christmas (see [isChristmas], by [clock]) the tree's gift opens and its message replaces the
 * joke, until the footer leaves the screen. It grows when large text needs the room.
 */
@Composable
fun DeepEndFooter(
    onSwimBackUp: () -> Unit,
    modifier: Modifier = Modifier,
    clock: Clock = Clock.systemDefaultZone(),
    initiallyOpen: Boolean = false,
) {
  val christmas = isChristmas(LocalDate.now(clock))
  val gift = rememberGiftState(initiallyOpen)
  val showMessage by remember { derivedStateOf { gift.openness >= MESSAGE_AT } }
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  PoolCard(modifier.heightIn(min = FooterHeight), scheme.surfaceContainerLow) {
    Box {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawFloor(pool.lane, scheme.background)
        drawLane(pool.accentRed, pool.laneWhite)
      }
      Column(
          modifier =
              Modifier.padding(start = TextStart, top = TextTop, bottom = TextBottom)
                  .width(TextWidth),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
      ) {
        FooterMessage(showMessage, openness = { gift.openness })
        SwimBackUpButton(onSwimBackUp, Modifier.padding(top = MaterialTheme.spacing.s6))
      }
      SunkenTree(
          modifier = Modifier.padding(start = TreeStart, top = TreeTop),
          christmas = christmas,
          gift = gift,
      )
    }
  }
}

/** The joke, or the gift's message once [showMessage]; [openness] is read while drawing. */
@Composable
private fun FooterMessage(showMessage: Boolean, openness: () -> Float) {
  val scheme = MaterialTheme.colorScheme
  Column(
      modifier =
          Modifier.semantics(mergeDescendants = true) {
                if (showMessage) liveRegion = LiveRegionMode.Polite
              }
              .graphicsLayer {
                if (showMessage) alpha = (openness() - MESSAGE_AT) / (PROGRESS_END - MESSAGE_AT)
              },
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
  ) {
    Text(
        text = if (showMessage) "Merry swim!" else "The deep end",
        style = MaterialTheme.typography.headlineSmall,
        color = scheme.onSurface,
    )
    Text(
        text =
            if (showMessage) "May your water be warm and your lane be free."
            else "Even the duck went home.",
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
        color = scheme.onSurfaceVariant,
    )
  }
}
