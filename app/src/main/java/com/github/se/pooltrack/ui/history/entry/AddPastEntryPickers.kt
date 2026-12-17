package com.github.se.pooltrack.ui.history.entry

import android.text.format.DateFormat
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * The day the picker chose ([utcMillis], anchored in UTC), or [fallback] when the user un-selected
 * it and left none.
 */
internal fun pickedDate(utcMillis: Long?, fallback: LocalDate): LocalDate =
    utcMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() } ?: fallback

/** The day picker of the sheet: days after [today] are faded and cannot be chosen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PastEntryDatePicker(
    selected: LocalDate,
    today: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
  // The picker works in UTC, so the selection is anchored there both ways (as in the
  // subscription form). Days after today are not selectable: they can't have happened yet.
  val todayUtcMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
  val state =
      rememberDatePickerState(
          initialSelectedDateMillis =
              selected.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
          selectableDates =
              object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayUtcMillis
              },
      )
  val container = MaterialTheme.colorScheme.surfaceContainerHigh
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
            modifier = Modifier.testTag(AddPastEntrySheetTestTags.PICKER_OK),
        )
      },
      dismissButton = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
            modifier = Modifier.testTag(AddPastEntrySheetTestTags.PICKER_CANCEL),
        )
      },
      shape = MaterialTheme.shapes.extraLarge,
      colors = DatePickerDefaults.colors(containerColor = container),
  ) {
    DatePicker(state = state, colors = DatePickerDefaults.colors(containerColor = container))
  }
}

/** The time picker of the sheet, in the clock format of the device. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PastEntryTimePicker(
    selected: LocalTime,
    onPicked: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
  val state =
      rememberTimePickerState(
          initialHour = selected.hour,
          initialMinute = selected.minute,
          is24Hour = DateFormat.is24HourFormat(LocalContext.current),
      )
  PoolDialog(
      title = null,
      onDismissRequest = onDismiss,
      actions = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(AddPastEntrySheetTestTags.PICKER_CANCEL),
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
        )
        PoolButton(
            text = "OK",
            onClick = {
              onPicked(LocalTime.of(state.hour, state.minute))
              onDismiss()
            },
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(AddPastEntrySheetTestTags.PICKER_OK),
            style = PoolButtonStyle.Confirm,
            height = PoolButtonDialogHeight,
        )
      },
  ) {
    Text(
        text = "Select time",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    TimePicker(
        state = state,
        colors =
            TimePickerDefaults.colors(
                clockDialColor = Color.Transparent,
                timeSelectorSelectedContainerColor = Color.Transparent,
                timeSelectorUnselectedContainerColor = Color.Transparent,
                timeSelectorSelectedContentColor = MaterialTheme.colorScheme.primary,
            ),
    )
  }
}
