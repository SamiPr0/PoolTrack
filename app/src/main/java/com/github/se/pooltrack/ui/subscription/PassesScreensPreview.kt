package com.github.se.pooltrack.ui.subscription

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration
import java.time.Instant

/** Medium Phone, Light and Dark: open a view below in Android Studio to compare it with Figma. */
@Preview(
    name = "Light",
    device = "spec:width=411dp,height=914dp,dpi=420",
    showBackground = true,
)
@Preview(
    name = "Dark",
    device = "spec:width=411dp,height=914dp,dpi=420",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class PassesPreviews

private val now: Instant = Instant.now()

private val unlimited =
    Subscription(
        id = "unlimited",
        uri = "",
        displayName = "Unlimited pass",
        addedAtEpochMilli = now.minus(Duration.ofDays(120)).toEpochMilli(),
        expiresAtEpochMilli = now.plus(Duration.ofDays(240)).toEpochMilli(),
        price = 590.0,
    )

private val entries =
    Subscription(
        id = "entries",
        uri = "",
        displayName = "Pool 10x",
        addedAtEpochMilli = now.minus(Duration.ofDays(60)).toEpochMilli(),
        maxEntries = 10,
        price = 85.0,
    )

private val expired =
    Subscription(
        id = "expired",
        uri = "",
        displayName = "Yearly pass",
        addedAtEpochMilli = now.minus(Duration.ofDays(400)).toEpochMilli(),
        expiresAtEpochMilli = now.minus(Duration.ofDays(35)).toEpochMilli(),
        price = 540.0,
    )

@Composable
private fun Page(content: @Composable () -> Unit) {
  PoolTrackTheme { Surface(modifier = Modifier.fillMaxSize()) { content() } }
}

@Composable
private fun ListSheet(withActive: Boolean) {
  Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text("Passes", style = MaterialTheme.typography.headlineMedium)
    if (withActive) {
      WalletCard(unlimited, isActive = true, usedCount = 0, onClick = {})
    } else {
      NoActivePass()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      SectionHeader(title = if (withActive) "Other passes" else "Passes")
      WalletCard(entries, isActive = false, usedCount = 6, onClick = {})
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
  EmptyAddCard(onAdd = {}, modifier = Modifier.padding(16.dp))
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
internal fun PassDetailInactivePreview() = Page { Detail(entries, isActive = false, usedCount = 6) }

@PassesPreviews
@Composable
internal fun PassDetailExpiredPreview() = Page { Detail(expired, isActive = false) }

@PassesPreviews
@Composable
internal fun DeletePassPreview() = Page {
  Detail(entries, isActive = false, usedCount = 6)
  DeletePassDialog(subscription = entries, entryCount = 6, onConfirm = {}, onDismiss = {})
}

@Composable
private fun Form(initial: Subscription?, pickedUri: String?) {
  PassFormPage(
      initial = initial,
      pickedUri = pickedUri,
      onClose = {},
      onConfirm = { _, _, _, _ -> },
  )
}

@PassesPreviews
@Composable
internal fun EditPassPreview() = Page { Form(initial = unlimited, pickedUri = null) }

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
