// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolDatePickerDialog
import com.github.se.pooltrack.ui.components.PoolFormField
import com.github.se.pooltrack.ui.components.PoolSegmentedControl
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.components.TopBarLeading
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.PickedFileRow
import com.github.se.pooltrack.ui.subscription.card.rememberPickedFile
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate

/**
 * The page to add a pass (when [initial] is `null`, with the file picked at [pickedUri], which
 * [onChangeFile] replaces) or to edit [initial]. The name starts as the file's. The validity is one
 * of three kinds: no limit, a date (a preset counted from the day it was bought) or a number of
 * entries; the price is optional. [onConfirm] receives the name (blank to keep the file's), the
 * expiration date, the entry limit, the price and the day it was bought (`null` unless it is a
 * date-based pass with a known one; a pass saved without it shows none, never today). The pinned
 * button is disabled until the form is valid.
 */
@Composable
fun PassFormPage(
    initial: Subscription?,
    pickedUri: String?,
    onClose: () -> Unit,
    onConfirm:
        (
            name: String,
            expiresAtEpochMilli: Long?,
            maxEntries: Int?,
            price: Double?,
            purchasedAtEpochMilli: Long?,
        ) -> Unit,
    modifier: Modifier = Modifier,
    onChangeFile: () -> Unit = {},
) {
  val spacing = MaterialTheme.spacing
  val isEditing = initial != null
  val pickedFile = pickedUri?.let { rememberPickedFile(it) }
  // Until the user types, the name is the pass's, or the picked file's.
  var typedName by remember(pickedUri) { mutableStateOf<String?>(null) }
  val fileName = pickedFile?.name.orEmpty()
  val nameText = typedName ?: if (initial == null) fileName else initial.displayName
  val form = remember { PassFormState(initial) }
  var showPurchaseDatePicker by remember { mutableStateOf(false) }
  val canConfirm = form.isValidityComplete && (!isEditing || nameText.isNotBlank())

  Column(
      modifier =
          modifier
              .fillMaxSize()
              .padding(start = spacing.lg, top = PoolDimens.PageTop, end = spacing.lg)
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
        PickedFileRow(uri = pickedUri, file = pickedFile, onChange = onChangeFile)
      }
      PoolFormField(
          value = nameText,
          onValueChange = { typedName = it },
          label = "Name",
          modifier = Modifier.testTag(SubscriptionScreenTestTags.EDIT_NAME_FIELD),
      )
      ValiditySection(form, onPurchaseDateClick = { showPurchaseDatePicker = true })
      PriceSection(form)
    }
    PoolButton(
        text = if (isEditing) "Save" else "Add pass",
        onClick = {
          // A new pass keeps the file's name unless the user typed one.
          val name = if (isEditing) nameText else typedName.orEmpty()
          onConfirm(
              name,
              form.expiresAtEpochMilli,
              form.maxEntries,
              form.price,
              form.purchasedAtEpochMilli,
          )
        },
        enabled = canConfirm,
        modifier =
            Modifier.fillMaxWidth()
                .padding(top = spacing.lg, bottom = spacing.s20)
                .testTag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON),
    )
  }

  if (showPurchaseDatePicker) {
    PurchaseDatePicker(form, onDismiss = { showPurchaseDatePicker = false })
  }
}

/** The kind of validity and the fields that go with it. */
@Composable
private fun ValiditySection(form: PassFormState, onPurchaseDateClick: () -> Unit) {
  FormSection(title = "Validity", hint = "Optional") {
    PoolSegmentedControl(
        options = ExpirationMode.entries,
        selected = form.mode,
        onSelect = { form.mode = it },
        label = { it.label },
        optionModifier = { Modifier.testTag(modeTag(it)) },
    )
    when (form.mode) {
      ExpirationMode.DATE -> DateFields(form, onPurchaseDateClick = onPurchaseDateClick)
      ExpirationMode.ENTRIES -> EntriesField(form)
      ExpirationMode.NONE -> Unit
    }
  }
}

@Composable
private fun PriceSection(form: PassFormState) {
  FormSection(title = "Price", hint = "Optional") {
    PoolFormField(
        value = form.priceText,
        onValueChange = form::onPriceTyped,
        label = "Amount",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.testTag(SubscriptionScreenTestTags.EXPIRATION_PRICE_FIELD),
    )
  }
}

@Composable
private fun PurchaseDatePicker(form: PassFormState, onDismiss: () -> Unit) {
  PoolDatePickerDialog(
      selected = form.purchaseDate ?: LocalDate.now(),
      onPicked = { form.purchaseDate = it },
      onDismiss = onDismiss,
      earliest = EARLIEST_PURCHASE_DATE,
      latest = LocalDate.now(),
  )
}

/** The first day the purchase date may be: documents hold no time before the year 2000. */
private val EARLIEST_PURCHASE_DATE = LocalDate.of(2000, 1, 2)

private fun modeTag(mode: ExpirationMode): String =
    when (mode) {
      ExpirationMode.NONE -> SubscriptionScreenTestTags.EXPIRATION_NONE_BUTTON
      ExpirationMode.DATE -> SubscriptionScreenTestTags.EXPIRATION_DATE_BUTTON
      ExpirationMode.ENTRIES -> SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON
    }
