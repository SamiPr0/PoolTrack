package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.RubberDuck
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/**
 * One of the app's top-level, always-reachable destinations. A tab that is not selected shows its
 * [icon] (an outline); the selected one shows [selectedIcon] (filled).
 */
sealed class Tab(
    val name: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val destination: Screen,
    val testTag: String,
) {
  object Home :
      Tab(
          "Home",
          TabIcons.HomeOutline,
          TabIcons.HomeFilled,
          Screen.Home,
          NavigationTestTags.HOME_TAB,
      )

  object History :
      Tab(
          "History",
          TabIcons.History,
          TabIcons.History,
          Screen.History,
          NavigationTestTags.HISTORY_TAB,
      )

  /** The passes (subscriptions) list, called "Passes" in the app. */
  object Subscription :
      Tab(
          "Passes",
          TabIcons.PassesOutline,
          TabIcons.PassesFilled,
          Screen.Subscription,
          NavigationTestTags.SUBSCRIPTION_TAB,
      )
}

/** The tabs of the bottom bar, in order. */
val bottomBarTabs: List<Tab> = listOf(Tab.Home, Tab.History, Tab.Subscription)

/** How visible a tab that is not selected is. */
private const val INACTIVE_TAB_ALPHA = 0.72f

/** The height of the water, above the system navigation bar. */
private val BAR_HEIGHT = 72.dp

/** The space left on each side of the tabs, so they sit towards the middle. */
private val BAR_SIDE_PADDING = 48.dp

/** Where the duck floats, from the top-left corner of the water (the Figma frame). */
private val DuckStart = 109.dp
private val DuckTop = (-18).dp

/**
 * The bottom bar shared by every top-level screen, letting the user switch between them directly.
 * It is a body of water with rounded top corners and never hides, however the screen scrolls: it is
 * always the screen's `bottomBar`. The water gets darker the deeper it is ([depth]), and never red.
 * At [WaterDepth.Abyss] a rubber duck floats on the surface, half above the bar; it is decorative.
 */
@Composable
fun BottomNavigationMenu(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier = Modifier,
    depth: WaterDepth = WaterDepth.Surface,
) {
  val pool = MaterialTheme.poolColors
  Box(
      modifier = modifier.fillMaxWidth().testTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU),
  ) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = pool.waterAt(depth),
        contentColor = pool.onWater,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        border = poolHairlineBorder(),
    ) {
      Row(
          modifier =
              Modifier.navigationBarsPadding()
                  .height(BAR_HEIGHT)
                  .padding(horizontal = BAR_SIDE_PADDING),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        bottomBarTabs.forEach { tab -> TabItem(tab, selected = tab == selectedTab, onTabSelected) }
      }
    }
    if (depth == WaterDepth.Abyss) {
      RubberDuck(
          modifier = Modifier.offset(DuckStart, DuckTop).testTag(NavigationTestTags.BOTTOM_BAR_DUCK)
      )
    }
  }
}

@Composable
private fun TabItem(tab: Tab, selected: Boolean, onTabSelected: (Tab) -> Unit) {
  Column(
      modifier =
          Modifier.testTag(tab.testTag)
              .width(56.dp)
              .alpha(if (selected) 1f else INACTIVE_TAB_ALPHA)
              .selectable(selected = selected, role = Role.Tab, onClick = { onTabSelected(tab) })
              .padding(vertical = MaterialTheme.spacing.xs),
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
        imageVector = if (selected) tab.selectedIcon else tab.icon,
        contentDescription = null,
        modifier = Modifier.size(22.dp),
    )
    Text(
        text = tab.name,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.SemiBold else null,
    )
  }
}
