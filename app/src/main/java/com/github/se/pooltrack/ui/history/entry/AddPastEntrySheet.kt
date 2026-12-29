// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import com.github.se.pooltrack.ui.components.PoolFilterChip
import com.github.se.pooltrack.ui.components.PoolPickerField
import com.github.se.pooltrack.ui.components.textMinWidth
import com.github.se.pooltrack.ui.history.AddPastEntryError
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

object AddPastEntrySheetTestTags {
  const val SHEET = "AddPastEntrySheet"
  const val TODAY_CHIP = "AddPastEntrySheetTodayChip"
  const val YESTERDAY_CHIP = "AddPastEntrySheetYesterdayChip"
  const val DATE_BUTTON = "AddPastEntrySheetDateButton"
  const val TIME_BUTTON = "AddPastEntrySheetTimeButton"
  const val ERROR = "AddPastEntrySheetError"
  const val ADD_BUTTON = "AddPastEntrySheetAddButton"
  const val PICKER_OK = "AddPastEntrySheetPickerOk"
  const val PICKER_CANCEL = "AddPastEntrySheetPickerCancel"
}

/** The width of the time field next to the date field (`Time field` in Figma). */
private val TimeFieldWidth = 96.dp
private val DateFieldMinWidth = 144.dp

/**
 * A centred dialog for adding an entry that happened in the past: pick a day (with Today /
 * Yesterday shortcuts) and a time, then add it, all in one place. The `Add past entry` set of the
 * v2 Figma file.
 *
 * @param initialDate The day first shown, e.g. the last one the user added.
 * @param initialTime The time first shown.
 * @param error Why the last attempt was refused, shown inline; `null` when there is nothing to say.
 * @param onInputChanged Called when the user edits the day or time, so a stale [error] can go.
 * @param onAdd Called with the chosen day and time (in [zone]) when the user taps "Add".
 * @param onDismiss Called when the dialog is dismissed without adding.
 * @param zone The zone the chosen day and time are in; the device's, outside tests.
 */
@Composable
fun AddPastEntrySheet(
    initialDate: LocalDate,
    initialTime: LocalTime,
    error: AddPastEntryError?,
    onInputChanged: () -> Unit,
    onAdd: (LocalDate, LocalTime) -> Unit,
    onDismiss: () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
) {
  var date by remember { mutableStateOf(initialDate) }
  var time by remember { mutableStateOf(initialTime) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  val today = LocalDate.now(zone)
  val locale = LocalConfiguration.current.locales[0]

  PoolDialog(
      title = "Add a past entry",
      onDismissRequest = onDismiss,
      modifier = Modifier.testTag(AddPastEntrySheetTestTags.SHEET),
      actions = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(PoolDialogActionWeight),
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
        )
        PoolButton(
            text = "Add",
            onClick = { onAdd(date, time) },
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(AddPastEntrySheetTestTags.ADD_BUTTON),
            style = PoolButtonStyle.Confirm,
            height = PoolButtonDialogHeight,
        )
      },
  ) {
    DayShortcuts(
        date = date,
        today = today,
        onPicked = {
          date = it
          onInputChanged()
        },
    )
    DateAndTimeFields(
        date = date,
        time = time,
        locale = locale,
        onDateClick = { showDatePicker = true },
        onTimeClick = { showTimePicker = true },
    )
    if (error != null) {
      Text(
          text = error.message,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.testTag(AddPastEntrySheetTestTags.ERROR),
      )
    }
  }

  if (showDatePicker) {
    PastEntryDatePicker(
        selected = date,
        today = today,
        onPicked = {
          date = it
          onInputChanged()
        },
        onDismiss = { showDatePicker = false },
    )
  }
  if (showTimePicker) {
    PastEntryTimePicker(
        selected = time,
        onPicked = {
          time = it
          onInputChanged()
        },
        onDismiss = { showTimePicker = false },
    )
  }
}

/** The "Today" and "Yesterday" chips. */
@Composable
private fun DayShortcuts(date: LocalDate, today: LocalDate, onPicked: (LocalDate) -> Unit) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
    PoolFilterChip(
        label = "Today",
        selected = date == today,
        onClick = { onPicked(today) },
        modifier = Modifier.testTag(AddPastEntrySheetTestTags.TODAY_CHIP),
    )
    PoolFilterChip(
        label = "Yesterday",
        selected = date == today.minusDays(1),
        onClick = { onPicked(today.minusDays(1)) },
        modifier = Modifier.testTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP),
    )
  }
}

/** The date and time fields side by side; each opens its picker. */
@Composable
private fun DateAndTimeFields(
    date: LocalDate,
    time: LocalTime,
    locale: Locale,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)) {
    PoolPickerField(
        label = "Date",
        value = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)),
        onClick = onDateClick,
        modifier =
            Modifier.weight(1f)
                .textMinWidth(DateFieldMinWidth)
                .testTag(AddPastEntrySheetTestTags.DATE_BUTTON),
    )
    PoolPickerField(
        label = "Time",
        value =
            time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)),
        onClick = onTimeClick,
        modifier =
            Modifier.textMinWidth(TimeFieldWidth).testTag(AddPastEntrySheetTestTags.TIME_BUTTON),
    )
  }
}
