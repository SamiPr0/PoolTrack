package com.github.se.pooltrack.ui.entry

import androidx.compose.runtime.Composable
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolPreviews
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

// Sample data of the previews, after the frames of the Entry details set of the Figma file.
private const val SWUM_METERS = 1250
private const val INVALID_DISTANCE = "0"
private const val OLD_SWIM_MINUTES = 55L
private const val OLD_ENTRY_COST = 8.5
private const val OLD_ENTRY_GAP_DAYS = 12L
private const val RECENT_ENTRY_GAP_DAYS = 4L
private const val NOT_RECORDED_GAP_DAYS = 5L

private fun millisOf(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
    LocalDateTime.of(year, month, day, hour, minute)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

private val unlimited =
    Subscription(
        id = "unlimited",
        uri = "",
        displayName = "Unlimited pass",
        addedAtEpochMilli = 0L,
    )

private val poolTen =
    Subscription(id = "pool-10x", uri = "", displayName = "Pool 10x", addedAtEpochMilli = 0L)

private val swum =
    EntryDetails(
        entry =
            Entry(
                millisOf(2026, 11, 16, 19, 10),
                subscriptionId = unlimited.id,
                swimDistanceMeters = SWUM_METERS,
            ),
        swimDuration = null,
        subscription = unlimited,
        costOfEntry = null,
        daysSincePreviousSwim = RECENT_ENTRY_GAP_DAYS,
    )

private val notRecorded =
    swum.copy(
        entry = Entry(millisOf(2026, 11, 21, 14, 5), subscriptionId = unlimited.id),
        daysSincePreviousSwim = NOT_RECORDED_GAP_DAYS,
    )

private val oldEntry =
    EntryDetails(
        entry = Entry(millisOf(2026, 3, 14, 10, 30), subscriptionId = poolTen.id),
        swimDuration = Duration.ofMinutes(OLD_SWIM_MINUTES),
        subscription = poolTen,
        costOfEntry = OLD_ENTRY_COST,
        daysSincePreviousSwim = OLD_ENTRY_GAP_DAYS,
    )

private val noPass = swum.copy(subscription = null)

@Composable
private fun Page(details: EntryDetails?) {
  PoolTrackTheme {
    EntryDetailsPage(
        details = details,
        onBack = {},
        onEdit = {},
        onDelete = {},
        onAddDistance = {},
    )
  }
}

@PoolPreviews @Composable internal fun EntryDetailsPreview() = Page(swum)

@PoolPreviews @Composable internal fun EntryNotRecordedPreview() = Page(notRecorded)

@PoolPreviews @Composable internal fun EntryOldEntryPreview() = Page(oldEntry)

@PoolPreviews @Composable internal fun EntryNoPassPreview() = Page(noPass)

@PoolPreviews
@Composable
internal fun EntryEditDistancePreview() {
  Page(swum)
  PoolTrackTheme {
    EditDistanceDialog(
        input = SWUM_METERS.toString(),
        isValid = true,
        onInputChange = {},
        onSave = {},
        onCancel = {},
    )
  }
}

@PoolPreviews
@Composable
internal fun EntryEditDistanceInvalidPreview() {
  Page(swum)
  PoolTrackTheme {
    EditDistanceDialog(
        input = INVALID_DISTANCE,
        isValid = false,
        onInputChange = {},
        onSave = {},
        onCancel = {},
    )
  }
}

@PoolPreviews
@Composable
internal fun EntryDeletePreview() {
  Page(swum)
  PoolTrackTheme { DeleteEntryDialog(onConfirm = {}, onDismiss = {}) }
}
