package com.github.se.pooltrack.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

private const val DEEP_END_PHONE = "spec:width=411dp,height=914dp"

/** A 25 December, so the previews do not depend on the day they are drawn. */
private val CHRISTMAS = Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC)

/** The end of Home: the sunken tree in the footer, and the duck floating on the bar. */
@Preview(
    name = "Dark",
    device = DEEP_END_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Light",
    device = DEEP_END_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
internal fun DeepEndPreview() {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Bottom,
    ) {
      DeepEndFooter(onSwimBackUp = {}, modifier = Modifier.padding(MaterialTheme.spacing.lg))
      BottomNavigationMenu(selectedTab = Tab.Home, onTabSelected = {}, depth = WaterDepth.Abyss)
    }
  }
}

/** The gift of [DeepEndFooter] at Christmas, closed and open. */
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
internal fun ChristmasPreview() {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    Column(
        modifier =
            Modifier.background(MaterialTheme.colorScheme.background)
                .padding(MaterialTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
    ) {
      DeepEndFooter(onSwimBackUp = {}, clock = CHRISTMAS)
      DeepEndFooter(onSwimBackUp = {}, clock = CHRISTMAS, initiallyOpen = true)
    }
  }
}
