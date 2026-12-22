package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.navigation.NavigationTestTags

/** The header of a top-level page: its [title] and, at the end, [trailing] (the account avatar). */
@Composable
fun PoolPageHeader(title: String, trailing: @Composable RowScope.() -> Unit) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.weight(1f).testTag(NavigationTestTags.TOP_BAR_TITLE),
    )
    trailing()
  }
}
