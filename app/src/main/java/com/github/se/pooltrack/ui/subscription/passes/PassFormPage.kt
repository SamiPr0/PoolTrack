package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolFilterChip
import com.github.se.pooltrack.ui.components.PoolSegmentedControl
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.components.TopBarLeading
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.PassThumbnail
import com.github.se.pooltrack.ui.subscription.card.addedDateFormatter
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset

/** A quick preset offered when picking a date-based expiration - covers the common cases. */
internal enum class DatePreset(val label: String, val period: Period) {
  ONE_MONTH("1 month", Period.ofMonths(1)),
  SIX_MONTHS("6 months", Period.ofMonths(6)),
  ONE_YEAR("1 year", Period.ofYears(1)),
}

/** [purchasedOn] plus this preset's period, i.e. the expiration date - not counted from today. */
internal fun DatePreset.expiresAtEpochMilli(
    purchasedOn: LocalDate,
    zone: ZoneId = ZoneId.systemDefault(),
): Long = purchasedOn.plus(period).atStartOfDay(zone).toInstant().toEpochMilli()

/** Which kind of validity a pass has. */
internal enum class ExpirationMode(val label: String) {
  NONE("No limit"),
  DATE("By date"),
  ENTRIES("By entries"),
}

/**
 * The page to add a pass (when [initial] is `null`, with a preview of the file at [pickedUri]) or
 * to edit [initial], which also offers its name. The validity is one of three kinds: no limit, a
 * date (a preset counted from the day it was bought) or a number of entries; the price is optional.
 * [onConfirm] receives the name (blank when adding), the expiration date, the entry limit and the
 * price. The pinned button is disabled until the form is valid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassFormPage(
    initial: Subscription?,
    pickedUri: String?,
    onClose: () -> Unit,
    onConfirm: (name: String, expiresAtEpochMilli: Long?, maxEntries: Int?, price: Double?) -> Unit,
    modifier: Modifier = Modifier,
) {
  val spacing = MaterialTheme.spacing
  val isEditing = initial != null
  var nameText by remember { mutableStateOf(initial?.displayName ?: "") }
  var mode by remember {
    mutableStateOf(
        when {
          initial?.expiresAtEpochMilli != null -> ExpirationMode.DATE
          initial?.maxEntries != null -> ExpirationMode.ENTRIES
          else -> ExpirationMode.NONE
        }
    )
  }
  // While editing, no preset picked means "keep the date it already has".
  val keptExpiry = initial?.expiresAtEpochMilli
  var selectedPreset by remember { mutableStateOf<DatePreset?>(null) }
  var purchaseDate by remember { mutableStateOf(LocalDate.now()) }
  var showPurchaseDatePicker by remember { mutableStateOf(false) }
  var entriesText by remember { mutableStateOf(initial?.maxEntries?.toString() ?: "") }
  var priceText by remember {
    mutableStateOf(
        initial?.price?.let { BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() } ?: ""
    )
  }

  val canConfirm =
      when (mode) {
        ExpirationMode.NONE -> true
        ExpirationMode.DATE -> selectedPreset != null || keptExpiry != null
        ExpirationMode.ENTRIES -> (entriesText.toIntOrNull() ?: 0) > 0
      } && (!isEditing || nameText.isNotBlank())

  Column(
      modifier =
          modifier
              .fillMaxSize()
              .padding(horizontal = spacing.lg)
              .testTag(SubscriptionScreenTestTags.FORM_PAGE)
  ) {
    PoolTopBar(
        title = if (isEditing) "Edit pass" else "Pass details",
        onLeadingClick = onClose,
        leading = TopBarLeading.Close,
        centered = true,
        leadingModifier = Modifier.testTag(SubscriptionScreenTestTags.FORM_CLOSE_BUTTON),
    )
    Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.xl),
    ) {
      if (pickedUri != null) {
        PassThumbnail(uri = pickedUri)
      }
      if (isEditing) {
        OutlinedTextField(
            value = nameText,
            onValueChange = { nameText = it },
            label = { Text("Name") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = poolFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.EDIT_NAME_FIELD),
        )
      }
      FormSection(title = "Validity", hint = "Optional") {
        PoolSegmentedControl(
            options = ExpirationMode.entries,
            selected = mode,
            onSelect = { mode = it },
            label = { it.label },
            optionModifier = { Modifier.testTag(modeTag(it)) },
        )
        when (mode) {
          ExpirationMode.DATE ->
              DateFields(
                  keptExpiry = keptExpiry,
                  selectedPreset = selectedPreset,
                  onSelectPreset = { selectedPreset = it },
                  purchaseDate = purchaseDate,
                  onPurchaseDateClick = { showPurchaseDatePicker = true },
              )
          ExpirationMode.ENTRIES ->
              EntriesField(entriesText = entriesText, onChange = { entriesText = it })
          ExpirationMode.NONE -> Unit
        }
      }
      FormSection(title = "Price", hint = "Optional") {
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Amount") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = poolFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier =
                Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD),
        )
      }
    }
    PoolButton(
        text = if (isEditing) "Save" else "Add pass",
        onClick = {
          val expiresAtEpochMilli =
              if (mode == ExpirationMode.DATE) {
                selectedPreset?.expiresAtEpochMilli(purchasedOn = purchaseDate) ?: keptExpiry
              } else {
                null
              }
          val maxEntries = if (mode == ExpirationMode.ENTRIES) entriesText.toIntOrNull() else null
          onConfirm(nameText, expiresAtEpochMilli, maxEntries, priceText.toDoubleOrNull())
        },
        enabled = canConfirm,
        modifier =
            Modifier.fillMaxWidth()
                .padding(vertical = spacing.lg)
                .testTag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON),
    )
  }

  if (showPurchaseDatePicker) {
    val datePickerState =
        rememberDatePickerState(
            // The picker itself works in UTC, so the selection is anchored there too and
            // converted back the same way, rather than through the device's own zone.
            initialSelectedDateMillis =
                purchaseDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
    DatePickerDialog(
        onDismissRequest = { showPurchaseDatePicker = false },
        confirmButton = {
          TextButton(
              onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                  purchaseDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                }
                showPurchaseDatePicker = false
              },
          ) {
            Text("OK")
          }
        },
        dismissButton = {
          TextButton(onClick = { showPurchaseDatePicker = false }) { Text("Cancel") }
        },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}

private fun modeTag(mode: ExpirationMode): String =
    when (mode) {
      ExpirationMode.NONE -> SubscriptionScreenTestTags.EXPIRATION_NONE_BUTTON
      ExpirationMode.DATE -> SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON
      ExpirationMode.ENTRIES -> SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON
    }

/** A heading with its [hint] ("Optional"), then the controls, straight on the page. */
@Composable
private fun FormSection(title: String, hint: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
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
private fun DateFields(
    keptExpiry: Long?,
    selectedPreset: DatePreset?,
    onSelectPreset: (DatePreset?) -> Unit,
    purchaseDate: LocalDate,
    onPurchaseDateClick: () -> Unit,
) {
  val spacing = MaterialTheme.spacing
  val scheme = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
    Surface(
        onClick = onPurchaseDateClick,
        modifier =
            Modifier.fillMaxWidth()
                .height(BOUGHT_ON_HEIGHT)
                .testTag(SubscriptionScreenTestTags.EXPIRATION_PURCHASE_DATE_BUTTON),
        shape = MaterialTheme.shapes.medium,
        color = scheme.surfaceContainer,
        border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
    ) {
      Row(
          modifier = Modifier.padding(horizontal = spacing.lg),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
              text = "Bought on",
              style = MaterialTheme.typography.bodySmall,
              color = scheme.onSurfaceVariant,
          )
          val bought = purchaseDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
          Text(
              text = addedDateFormatter().format(bought),
              style = MaterialTheme.typography.bodyLarge,
              color = scheme.onSurface,
          )
        }
        Icon(Icons.Filled.DateRange, contentDescription = null, tint = scheme.onSurfaceVariant)
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
      DatePreset.entries.forEach { preset ->
        PoolFilterChip(
            label = preset.label,
            selected = selectedPreset == preset,
            onClick = { onSelectPreset(if (selectedPreset == preset) null else preset) },
            modifier = Modifier.weight(1f),
        )
      }
    }
    val expires =
        selectedPreset?.let { Instant.ofEpochMilli(it.expiresAtEpochMilli(purchaseDate)) }
            ?: keptExpiry?.let { Instant.ofEpochMilli(it) }
    expires?.let {
      Text(
          text = "Expires ${addedDateFormatter().format(it)}",
          style = MaterialTheme.typography.bodyMedium,
          color = scheme.onSurfaceVariant,
          modifier = Modifier.testTag(SubscriptionScreenTestTags.EXPIRES_LINE),
      )
    }
  }
}

/** The "By entries" field: how many entries the pass is good for, with a minus and a plus. */
@Composable
private fun EntriesField(entriesText: String, onChange: (String) -> Unit) {
  val count = entriesText.toIntOrNull() ?: 0
  OutlinedTextField(
      value = entriesText,
      onValueChange = { onChange(it.filter(Char::isDigit)) },
      label = { Text("Number of entries") },
      singleLine = true,
      shape = MaterialTheme.shapes.medium,
      colors = poolFieldColors(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      trailingIcon = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            modifier = Modifier.padding(end = MaterialTheme.spacing.md),
        ) {
          StepButton(
              onClick = { onChange((count - 1).coerceAtLeast(MIN_ENTRIES).toString()) },
              modifier = Modifier.testTag(SubscriptionScreenTestTags.ENTRIES_MINUS),
          ) {
            Text("−", modifier = Modifier.semantics { contentDescription = "Fewer entries" })
          }
          StepButton(
              onClick = { onChange((count + 1).toString()) },
              modifier = Modifier.testTag(SubscriptionScreenTestTags.ENTRIES_PLUS),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "More entries")
          }
        }
      },
      modifier =
          Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD),
  )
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
      border = BorderStroke(PoolDimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(contentAlignment = Alignment.Center) { content() }
  }
}

/** The colors of the text fields of the form: white fields with an ice-blue border. */
@Composable
private fun poolFieldColors(): TextFieldColors {
  val scheme = MaterialTheme.colorScheme
  return OutlinedTextFieldDefaults.colors(
      focusedContainerColor = scheme.surfaceContainer,
      unfocusedContainerColor = scheme.surfaceContainer,
      focusedBorderColor = scheme.primary,
      unfocusedBorderColor = scheme.outlineVariant,
      focusedLabelColor = scheme.primary,
      unfocusedLabelColor = scheme.onSurfaceVariant,
  )
}

/** The fewest entries a pass can be good for. */
private const val MIN_ENTRIES = 1

/** Height of the "Bought on" field. */
private val BOUGHT_ON_HEIGHT = 56.dp
/** Size of the round minus and plus buttons of the entries field. */
private val STEP_BUTTON_SIZE = 36.dp
