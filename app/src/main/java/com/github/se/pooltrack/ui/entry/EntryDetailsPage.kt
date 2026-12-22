package com.github.se.pooltrack.ui.entry

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.github.se.pooltrack.ui.components.PoolCandyEdge
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.components.PoolDetail
import com.github.se.pooltrack.ui.components.PoolDetailsCard
import com.github.se.pooltrack.ui.components.PoolGlowBackground
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.components.PoolTopBarAction
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.ZoneId

/**
 * The page of one entry, the `Entry details` set of the v2 Figma file: a top bar with edit and
 * delete, the swim hero and the details. [details] is `null` once the entry no longer exists.
 * [onAddDistance] is offered in the hero while no distance was recorded.
 */
@Composable
fun EntryDetailsPage(
    details: EntryDetails?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddDistance: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val spacing = MaterialTheme.spacing
  PoolGlowBackground(modifier) {
    Column(
        modifier =
            Modifier.fillMaxSize()
                .statusBarsPadding()
                .padding(start = spacing.lg, top = PoolDimens.PageTop, end = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
      PoolTopBar(
          title = Screen.EntryDetails.name,
          onLeadingClick = onBack,
          centered = true,
          leadingModifier = Modifier.testTag(EntryDetailsScreenTestTags.BACK_BUTTON),
      ) {
        if (details != null) {
          PoolTopBarAction(
              icon = Icons.Filled.Edit,
              description = "Edit distance",
              onClick = onEdit,
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.EDIT_BUTTON),
          )
          PoolTopBarAction(
              icon = Icons.Filled.Delete,
              description = "Delete swim",
              onClick = onDelete,
              modifier = Modifier.testTag(EntryDetailsScreenTestTags.DELETE_BUTTON),
          )
        }
      }
      if (details == null) {
        Text(
            text = "This swim no longer exists",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(EntryDetailsScreenTestTags.NOT_FOUND_MESSAGE),
        )
      } else {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
          SwimHero(details, onAddDistance)
          PoolDetailsCard(detailRows(details))
        }
      }
    }
  }
}

/**
 * The `Swim hero`: the day and time, then how far (or, for old entries, how long) the user swam.
 */
@Composable
private fun SwimHero(details: EntryDetails, onAddDistance: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  val locale = LocalConfiguration.current.locales[0]
  val amount = swimAmount(details, locale)
  val recorded = details.entry.swimDistanceMeters != null
  PoolCard(Modifier) {
    Column {
      PoolCandyEdge()
      Column(
          modifier = Modifier.fillMaxWidth().padding(MaterialTheme.spacing.xl),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      ) {
        Text(
            text =
                entryDateLine(
                    details,
                    LocalDate.now(ZoneId.systemDefault()),
                    ZoneId.systemDefault(),
                    locale,
                ),
            style = MaterialTheme.typography.labelMedium,
            color = scheme.primary,
            modifier = Modifier.testTag(EntryDetailsScreenTestTags.DATE),
        )
        AmountRow(amount, recorded)
        amount.caption?.let {
          Text(
              text = it,
              style = MaterialTheme.typography.bodyMedium,
              color = scheme.onSurfaceVariant,
          )
        }
        if (amount.unit == null) AddDistanceButton(onAddDistance)
      }
    }
  }
}

@Composable
private fun AmountRow(amount: SwimAmount, recorded: Boolean) {
  Row(
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
      verticalAlignment = Alignment.Bottom,
  ) {
    Text(
        text = amount.value,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier =
            Modifier.testTag(
                if (recorded) EntryDetailsScreenTestTags.SWIM_DISTANCE
                else EntryDetailsScreenTestTags.SWIM_DURATION
            ),
    )
    amount.unit?.let {
      Text(
          text = it,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/** The "+ Add distance" action of an entry that has no distance yet. */
@Composable
private fun AddDistanceButton(onClick: () -> Unit) {
  val primary = MaterialTheme.colorScheme.primary
  Row(
      modifier =
          Modifier.clickable(role = Role.Button, onClick = onClick)
              .testTag(EntryDetailsScreenTestTags.ADD_DISTANCE_BUTTON),
      horizontalArrangement = Arrangement.spacedBy(ButtonDefaults.IconSpacing),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
        Icons.Filled.Add,
        contentDescription = null,
        tint = primary,
        modifier = Modifier.size(ButtonDefaults.IconSize),
    )
    Text("Add distance", style = MaterialTheme.typography.labelLarge, color = primary)
  }
}

/** The rows of the details card: the pass, what the entry cost (entry-limited pass) and the gap. */
@Composable
private fun detailRows(details: EntryDetails): List<PoolDetail> {
  val locale = LocalLocale.current.platformLocale
  return buildList {
    add(PoolDetail("Pass", subscriptionLabel(details), EntryDetailsScreenTestTags.SUBSCRIPTION))
    details.costOfEntry?.let { cost ->
      add(
          PoolDetail(
              "Cost of this entry",
              String.format(locale, "%.2f", cost),
              EntryDetailsScreenTestTags.COST,
          )
      )
    }
    add(
        PoolDetail(
            "Since previous swim",
            sincePreviousLabel(details.daysSincePreviousSwim),
            EntryDetailsScreenTestTags.SINCE_PREVIOUS,
        )
    )
  }
}
