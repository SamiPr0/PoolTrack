package com.github.se.pooltrack.ui.subscription.passes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.MEDIUM_PHONE
import com.github.se.pooltrack.ui.components.PoolPageHeader
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.subscription.EmptyAddCard
import com.github.se.pooltrack.ui.subscription.NoActivePass
import com.github.se.pooltrack.ui.subscription.card.WalletCard
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration
import java.time.Instant

/** Medium Phone, Light and Dark: open a view below in Android Studio to compare it with Figma. */
@Preview(
    name = "Light",
    device = MEDIUM_PHONE,
    showBackground = true,
)
@Preview(
    name = "Dark",
    device = MEDIUM_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class PassesPreviews

// Sample data of the previews, after the passes of the Figma frames.
private const val UNLIMITED_ADDED_DAYS_AGO = 120L
private const val UNLIMITED_DAYS_LEFT = 240L
private const val UNLIMITED_PRICE = 590.0
private const val ENTRIES_ADDED_DAYS_AGO = 60L
private const val ENTRIES_LIMIT = 10
private const val ENTRIES_USED = 6
private const val ENTRIES_PRICE = 85.0
private const val EXPIRED_ADDED_DAYS_AGO = 400L
private const val EXPIRED_DAYS_AGO = 35L
private const val EXPIRED_PRICE = 540.0

private const val LINKED_ENTRY_COUNT = 6

private val now: Instant = Instant.now()

private val unlimited =
    Subscription(
        id = "unlimited",
        uri = "",
        displayName = "Unlimited pass",
        addedAtEpochMilli = now.minus(Duration.ofDays(UNLIMITED_ADDED_DAYS_AGO)).toEpochMilli(),
        expiresAtEpochMilli = now.plus(Duration.ofDays(UNLIMITED_DAYS_LEFT)).toEpochMilli(),
        price = UNLIMITED_PRICE,
        purchasedAtEpochMilli = now.minus(Duration.ofDays(UNLIMITED_ADDED_DAYS_AGO)).toEpochMilli(),
    )

private val entries =
    Subscription(
        id = "entries",
        uri = "",
        displayName = "Pool 10x",
        addedAtEpochMilli = now.minus(Duration.ofDays(ENTRIES_ADDED_DAYS_AGO)).toEpochMilli(),
        maxEntries = ENTRIES_LIMIT,
        price = ENTRIES_PRICE,
    )

private val expired =
    Subscription(
        id = "expired",
        uri = "",
        displayName = "Yearly pass",
        addedAtEpochMilli = now.minus(Duration.ofDays(EXPIRED_ADDED_DAYS_AGO)).toEpochMilli(),
        expiresAtEpochMilli = now.minus(Duration.ofDays(EXPIRED_DAYS_AGO)).toEpochMilli(),
        price = EXPIRED_PRICE,
    )

@Composable
private fun Page(content: @Composable () -> Unit) {
  PoolTrackTheme { Surface(modifier = Modifier.fillMaxSize()) { content() } }
}

@Composable
private fun ListSheet(withActive: Boolean) {
  val spacing = MaterialTheme.spacing
  Column(
      modifier = Modifier.padding(spacing.lg),
      verticalArrangement = Arrangement.spacedBy(spacing.lg),
  ) {
    PoolPageHeader("Passes") {}
    if (withActive) {
      WalletCard(unlimited, isActive = true, usedCount = 0, onClick = {})
    } else {
      NoActivePass()
    }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
      SectionHeader(title = if (withActive) "Other passes" else "Passes")
      WalletCard(entries, isActive = false, usedCount = ENTRIES_USED, onClick = {})
      WalletCard(expired, isActive = false, usedCount = 0, onClick = {})
    }
  }
}

@PassesPreviews @Composable internal fun PassesListPreview() = Page { ListSheet(withActive = true) }

@PassesPreviews
@Composable
internal fun PassesListNoActivePreview() = Page { ListSheet(withActive = false) }

@PassesPreviews
@Composable
internal fun PassesEmptyPreview() = Page {
  EmptyAddCard(onAdd = {}, modifier = Modifier.padding(MaterialTheme.spacing.lg))
}

@Composable
private fun Detail(subscription: Subscription, isActive: Boolean, usedCount: Int = 0) {
  PassDetailPage(
      subscription = subscription,
      isActive = isActive,
      usedCount = usedCount,
      onBack = {},
      onEdit = {},
      onDelete = {},
      onSetActive = {},
      onAttachPdf = {},
  )
}

@PassesPreviews
@Composable
internal fun PassDetailActivePreview() = Page { Detail(unlimited, isActive = true) }

@PassesPreviews
@Composable
internal fun PassDetailInactivePreview() = Page {
  Detail(entries, isActive = false, usedCount = ENTRIES_USED)
}

@PassesPreviews
@Composable
internal fun PassDetailExpiredPreview() = Page { Detail(expired, isActive = false) }

@PassesPreviews
@Composable
internal fun DeletePassPreview() = Page {
  Detail(entries, isActive = false, usedCount = ENTRIES_USED)
  DeletePassDialog(
      subscription = entries,
      entryCount = LINKED_ENTRY_COUNT,
      onConfirm = {},
      onDismiss = {},
  )
}

@Composable
private fun Form(initial: Subscription?, pickedUri: String?) {
  PassFormPage(
      initial = initial,
      pickedUri = pickedUri,
      onClose = {},
      onConfirm = { _, _, _, _, _ -> },
  )
}

@PassesPreviews
@Composable
internal fun EditPassPreview() = Page { Form(initial = unlimited, pickedUri = null) }

@PassesPreviews
@Composable
internal fun EditPassNoPurchaseDatePreview() = Page {
  Form(initial = unlimited.copy(purchasedAtEpochMilli = null), pickedUri = null)
}

@PassesPreviews
@Composable
internal fun EditPassByEntriesPreview() = Page { Form(initial = entries, pickedUri = null) }

@PassesPreviews
@Composable
internal fun EditPassNoLimitPreview() = Page {
  Form(initial = entries.copy(maxEntries = null), pickedUri = null)
}

@PassesPreviews
@Composable
internal fun AddPassPreview() = Page { Form(initial = null, pickedUri = "") }
