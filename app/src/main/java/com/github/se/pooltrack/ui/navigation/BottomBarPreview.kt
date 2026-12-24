package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.github.se.pooltrack.ui.theme.PoolTrackTheme

/** The bottom bar on a narrow phone with the largest font, where the labels have the least room. */
@PreviewLightDark
@Preview(name = "Large font", widthDp = 320, fontScale = 2f)
@Composable
internal fun BottomBarLargeFontPreview() {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    BottomNavigationMenu(selectedTab = Tab.History, onTabSelected = {})
  }
}
