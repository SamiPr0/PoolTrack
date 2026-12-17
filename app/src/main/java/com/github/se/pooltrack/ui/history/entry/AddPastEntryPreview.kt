package com.github.se.pooltrack.ui.history.entry

import androidx.compose.runtime.Composable
import com.github.se.pooltrack.ui.components.PoolGlowBackground
import com.github.se.pooltrack.ui.components.PoolPreviews
import com.github.se.pooltrack.ui.history.AddPastEntryError
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

// Sample data of the previews, after the frames of the Add past entry set of the Figma file.
private const val ERROR_DAYS_AGO = 5L
private const val NOON_HOUR = 12
private const val ERROR_HOUR = 19
private const val ERROR_MINUTE = 10
private const val FUTURE_HOUR = 23
private const val FUTURE_MINUTE = 30

private val today: LocalDate = LocalDate.now(ZoneId.systemDefault())
private val noon: LocalTime = LocalTime.of(NOON_HOUR, 0)

@Composable
private fun Page(content: @Composable () -> Unit) {
  PoolTrackTheme { PoolGlowBackground { content() } }
}

@Composable
private fun Sheet(date: LocalDate, time: LocalTime, error: AddPastEntryError? = null) = Page {
  AddPastEntrySheet(
      initialDate = date,
      initialTime = time,
      error = error,
      onInputChanged = {},
      onAdd = { _, _ -> },
      onDismiss = {},
  )
}

@PoolPreviews @Composable internal fun AddPastEntrySheetPreview() = Sheet(today, noon)

@PoolPreviews
@Composable
internal fun AddPastEntryErrorPreview() =
    Sheet(
        today.minusDays(ERROR_DAYS_AGO),
        LocalTime.of(ERROR_HOUR, ERROR_MINUTE),
        AddPastEntryError.AlreadyRecorded,
    )

@PoolPreviews
@Composable
internal fun AddPastEntryFuturePreview() =
    Sheet(today, LocalTime.of(FUTURE_HOUR, FUTURE_MINUTE), AddPastEntryError.InTheFuture)

@PoolPreviews
@Composable
internal fun AddPastEntryYesterdayPreview() = Sheet(today.minusDays(1), noon)

@PoolPreviews
@Composable
internal fun AddPastEntryDatePickerPreview() = Page {
  PastEntryDatePicker(selected = today, today = today, onPicked = {}, onDismiss = {})
}

@PoolPreviews
@Composable
internal fun AddPastEntryTimePickerPreview() = Page {
  PastEntryTimePicker(selected = noon, onPicked = {}, onDismiss = {})
}
