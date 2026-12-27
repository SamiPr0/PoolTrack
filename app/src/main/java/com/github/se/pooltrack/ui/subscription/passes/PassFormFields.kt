// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.R
import com.github.se.pooltrack.ui.components.PoolFilterChip
import com.github.se.pooltrack.ui.components.PoolFormButton
import com.github.se.pooltrack.ui.components.PoolFormField
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.components.textMinWidth
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.addedDateFormatter
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Instant

/** A heading with its [hint] ("Optional"), then the controls, straight on the page. */
@Composable
internal fun FormSection(title: String, hint: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)) {
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
          text = hint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    content()
  }
}

/**
 * The "By date" fields: the day it was bought, the presets (tap the selected one again to keep the
 * date a pass already has) and the day the result expires.
 */
@Composable
internal fun DateFields(form: PassFormState, onPurchaseDateClick: () -> Unit) {
  val spacing = MaterialTheme.spacing
  val scheme = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
    PoolFormButton(
        label = "Bought on",
        value =
            form.purchaseDate?.let {
              addedDateFormatter().format(Instant.ofEpochMilli(it.startOfDayEpochMilli()))
            } ?: "Not recorded",
        onClick = onPurchaseDateClick,
        modifier = Modifier.testTag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON),
    ) {
      Icon(Icons.Filled.DateRange, contentDescription = null, tint = scheme.onSurfaceVariant)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
      DatePreset.entries.forEach { preset ->
        PoolFilterChip(
            label = preset.label,
            selected = form.selectedPreset == preset,
            onClick = { form.selectedPreset = if (form.selectedPreset == preset) null else preset },
            modifier = Modifier.weight(1f).textMinWidth(PRESET_CHIP_MIN_WIDTH),
        )
      }
    }
    val preset = form.selectedPreset
    val boughtOn = form.purchaseDate
    val expiryLine =
        if (preset != null && boughtOn == null) {
          "Pick the day it was bought to set the expiry"
        } else {
          form.expiresAtEpochMilli?.let {
            "Expires ${addedDateFormatter().format(Instant.ofEpochMilli(it))}"
          }
        }
    expiryLine?.let {
      Text(
          text = it,
          style = MaterialTheme.typography.labelMedium,
          color = scheme.onSurfaceVariant,
          modifier = Modifier.testTag(SubscriptionScreenTestTags.EXPIRES_LINE),
      )
    }
  }
}

/** The "By entries" field: how many entries the pass is good for, with a minus and a plus. */
@Composable
internal fun EntriesField(form: PassFormState) {
  PoolFormField(
      value = form.entriesText,
      onValueChange = form::onEntriesTyped,
      label = "Number of entries",
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      modifier = Modifier.testTag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
      StepButton(
          onClick = { form.stepEntries(-1) },
          modifier = Modifier.testTag(SubscriptionScreenTestTags.ENTRIES_MINUS),
      ) {
        Icon(
            painterResource(R.drawable.ic_remove),
            contentDescription = "Fewer entries",
            modifier = Modifier.size(STEP_ICON_SIZE),
        )
      }
      StepButton(
          onClick = { form.stepEntries(1) },
          modifier = Modifier.testTag(SubscriptionScreenTestTags.ENTRIES_PLUS),
      ) {
        Icon(
            Icons.Filled.Add,
            contentDescription = "More entries",
            modifier = Modifier.size(STEP_ICON_SIZE),
        )
      }
    }
  }
}

/** A round outlined button of the entries field. */
@Composable
private fun StepButton(
    onClick: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
  Surface(
      onClick = onClick,
      modifier = modifier.size(STEP_BUTTON_SIZE),
      shape = PillShape,
      color = Color.Transparent,
      border = poolHairlineBorder(),
  ) {
    Box(contentAlignment = Alignment.Center) { content() }
  }
}

private val STEP_ICON_SIZE = 20.dp

/** Size of the round minus and plus buttons of the entries field. */
private val STEP_BUTTON_SIZE = 36.dp
private val PRESET_CHIP_MIN_WIDTH = 72.dp
