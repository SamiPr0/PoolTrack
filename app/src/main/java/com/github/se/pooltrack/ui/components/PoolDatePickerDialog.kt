// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Both buttons of the dialog are this wide. */
private val ButtonWidth = 120.dp

/** The pickers have cells of a fixed size, which hold text enlarged no further than this. */
internal const val MAX_PICKER_FONT_SCALE = 1.25f

/** The picker works in UTC, so dates are anchored there both ways. */
private fun LocalDate.utcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/**
 * The day the picker chose ([utcMillis], anchored in UTC), or [fallback] when the user un-selected
 * it and left none.
 */
internal fun pickedDate(utcMillis: Long?, fallback: LocalDate): LocalDate =
    utcMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() } ?: fallback

/**
 * The date picker of the v2 Figma file: "SELECT DATE" over the picked day, a calendar without the
 * text input mode and `Cancel` / `OK` of the same width. Days before [earliest] or after [latest],
 * when set, are faded and cannot be chosen. [onPicked] is followed by [onDismiss].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoolDatePickerDialog(
    selected: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    latest: LocalDate? = null,
    okModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
    earliest: LocalDate? = null,
) {
  val state =
      rememberDatePickerState(
          initialSelectedDateMillis = selected.utcMillis(),
          selectableDates =
              object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    (earliest == null || utcTimeMillis >= earliest.utcMillis()) &&
                        (latest == null || utcTimeMillis <= latest.utcMillis())
              },
      )
  val container = MaterialTheme.colorScheme.surfaceContainerHigh
  val spacing = MaterialTheme.spacing
  val colors = DatePickerDefaults.colors(containerColor = container)
  val locale = LocalLocale.current.platformLocale
  DatePickerDialog(
      onDismissRequest = onDismiss,
      confirmButton = {
        PoolButton(
            text = "OK",
            onClick = {
              onPicked(pickedDate(state.selectedDateMillis, selected))
              onDismiss()
            },
            style = PoolButtonStyle.Confirm,
            height = PoolButtonDialogHeight,
            modifier = okModifier.widthIn(min = ButtonWidth),
        )
      },
      dismissButton = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
            modifier = cancelModifier.widthIn(min = ButtonWidth),
        )
      },
      shape = MaterialTheme.shapes.extraLarge,
      colors = colors,
  ) {
    CappedFontScale(MAX_PICKER_FONT_SCALE) {
      DatePicker(
          state = state,
          colors = colors,
          showModeToggle = false,
          title = {
            Text(
                text = "SELECT DATE",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = spacing.xl, top = spacing.lg),
            )
          },
          headline = {
            Text(
                text =
                    DateTimeFormatter.ofPattern("EEE, MMM d", locale)
                        .format(pickedDate(state.selectedDateMillis, selected)),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = spacing.xl, bottom = spacing.md),
            )
          },
      )
    }
  }
}
