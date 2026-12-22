package com.github.se.pooltrack.ui.entry

import androidx.compose.runtime.Composable
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolPreviews
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDateTime
import java.time.ZoneId

// Sample data of the previews, after the frames of the Entry details set of the Figma file.
private const val SWUM_METERS = 1250
private const val INVALID_DISTANCE = "0"
private const val LIMITED_ENTRY_COST = 8.5
private const val LIMITED_ENTRY_GAP_DAYS = 12L
private const val RECENT_ENTRY_GAP_DAYS = 4L
private const val NOT_RECORDED_GAP_DAYS = 5L

private fun millisOf(localDateTime: String): Long =
    LocalDateTime.parse(localDateTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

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
                millisOf("2026-11-16T19:10"),
                subscriptionId = unlimited.id,
                swimDistanceMeters = SWUM_METERS,
            ),
        subscription = unlimited,
        costOfEntry = null,
        daysSincePreviousSwim = RECENT_ENTRY_GAP_DAYS,
    )

private val notRecorded =
    swum.copy(
        entry = Entry(millisOf("2026-11-21T14:05"), subscriptionId = unlimited.id),
        daysSincePreviousSwim = NOT_RECORDED_GAP_DAYS,
    )

private val limitedEntry =
    EntryDetails(
        entry = Entry(millisOf("2026-03-14T10:30"), subscriptionId = poolTen.id),
        subscription = poolTen,
        costOfEntry = LIMITED_ENTRY_COST,
        daysSincePreviousSwim = LIMITED_ENTRY_GAP_DAYS,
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

@PoolPreviews @Composable internal fun EntryLimitedPassPreview() = Page(limitedEntry)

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
