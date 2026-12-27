// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history.entry

import android.text.format.DateFormat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TimePickerSelectionMode
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.CappedFontScale
import com.github.se.pooltrack.ui.components.MAX_PICKER_FONT_SCALE
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDatePickerDialog
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import java.time.LocalDate
import java.time.LocalTime

/** The day picker of the sheet: days after [today] are faded and cannot be chosen. */
@Composable
internal fun PastEntryDatePicker(
    selected: LocalDate,
    today: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
  PoolDatePickerDialog(
      selected = selected,
      onPicked = onPicked,
      onDismiss = onDismiss,
      latest = today,
      okModifier = Modifier.testTag(AddPastEntrySheetTestTags.PICKER_OK),
      cancelModifier = Modifier.testTag(AddPastEntrySheetTestTags.PICKER_CANCEL),
  )
}

// The sizes of the Material time selectors, which the Figma picker underlines.
private val TimeSelectorWidth = 96.dp
private val TimeSelectorHeight = 80.dp
private val TimeColonWidth = 24.dp
/** The AM / PM toggle of a 12 hour picker, with the gap before it. */
private val TimePeriodWidth = 64.dp
private val UnderlineSelected = 3.dp
private val UnderlineUnselected = 1.dp

/**
 * Where the underlines of the hour and minute selectors start, in pixels, in a picker [width] wide
 * that centres its row of selectors.
 */
internal fun Density.timeSelectorUnderlines(is24Hour: Boolean, width: Float): List<Float> {
  val selectors = TimeSelectorWidth * 2 + TimeColonWidth
  val row = if (is24Hour) selectors else selectors + TimePeriodWidth
  val hour = (width - row.toPx()) / 2
  return listOf(hour, hour + (TimeSelectorWidth + TimeColonWidth).toPx())
}

/** Underlines the hour and minute selectors, the one being set in [selected] and thicker. */
@OptIn(ExperimentalMaterial3Api::class)
internal fun DrawScope.drawTimeSelectorUnderlines(
    state: TimePickerState,
    selected: Color,
    unselected: Color,
) {
  val starts = timeSelectorUnderlines(state.is24hour, size.width)
  starts.forEachIndexed { index, start ->
    val active = (index == 0) == (state.selection == TimePickerSelectionMode.Hour)
    val thickness = if (active) UnderlineSelected else UnderlineUnselected
    drawRect(
        color = if (active) selected else unselected,
        topLeft = Offset(start, TimeSelectorHeight.toPx() - thickness.toPx()),
        size = Size(TimeSelectorWidth.toPx(), thickness.toPx()),
    )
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
    val selected = MaterialTheme.colorScheme.primary
    val unselected = MaterialTheme.colorScheme.outlineVariant
    CappedFontScale(MAX_PICKER_FONT_SCALE) {
      TimePicker(
          state = state,
          layoutType = TimePickerLayoutType.Vertical,
          modifier =
              Modifier.drawWithContent {
                drawContent()
                drawTimeSelectorUnderlines(state, selected, unselected)
              },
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
}
