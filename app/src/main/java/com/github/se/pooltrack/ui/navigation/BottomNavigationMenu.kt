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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.RubberDuck
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.poolColors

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

private val TAB_TOP = 10.dp
private val TAB_WIDTH = 50.dp
private val TAB_ICON_SLOT_HEIGHT = 30.dp
private val TAB_ICON_SIZE = 22.dp
private val TAB_LABEL_GAP = 2.dp

/** The fade from the page into the water (`Content fade`), and how dark it gets (`scrim/a85`). */
private val CONTENT_FADE_HEIGHT = 28.dp
private const val CONTENT_FADE_ALPHA = 0.85f

/** The rounded top corners of the water. */
private val BAR_CORNER_RADIUS = 28.dp

/** Where the duck floats, from the top-left corner of the water (the Figma frame). */
private val DuckStart = 109.dp
private val DuckTop = (-18).dp

/**
 * Darkens the content just above the bar. Drawn outside the bar's bounds, so the screens keep their
 * layout; it continues under the rounded corners.
 */
private fun Modifier.contentFade(color: Color): Modifier = drawBehind {
  val height = CONTENT_FADE_HEIGHT.toPx()
  drawRect(
      brush =
          Brush.verticalGradient(
              colors = listOf(color.copy(alpha = 0f), color.copy(alpha = CONTENT_FADE_ALPHA)),
              startY = -height,
              endY = 0f,
          ),
      topLeft = Offset(0f, -height),
      size = Size(size.width, height + BAR_CORNER_RADIUS.toPx()),
  )
}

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
      modifier =
          modifier
              .fillMaxWidth()
              .testTag(NavigationTestTags.BOTTOM_NAVIGATION_MENU)
              .contentFade(MaterialTheme.colorScheme.background),
  ) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = pool.waterAt(depth),
        contentColor = pool.onWater,
        shape = RoundedCornerShape(topStart = BAR_CORNER_RADIUS, topEnd = BAR_CORNER_RADIUS),
        border = poolHairlineBorder(),
    ) {
      Row(
          modifier =
              Modifier.fillMaxWidth()
                  .navigationBarsPadding()
                  .height(BAR_HEIGHT)
                  .padding(start = BAR_SIDE_PADDING, top = TAB_TOP, end = BAR_SIDE_PADDING),
          horizontalArrangement = Arrangement.SpaceBetween,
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
              .width(TAB_WIDTH)
              .alpha(if (selected) 1f else INACTIVE_TAB_ALPHA)
              .selectable(selected = selected, role = Role.Tab, onClick = { onTabSelected(tab) }),
      verticalArrangement = Arrangement.spacedBy(TAB_LABEL_GAP),
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(Modifier.height(TAB_ICON_SLOT_HEIGHT), contentAlignment = Alignment.Center) {
      Icon(
          imageVector = if (selected) tab.selectedIcon else tab.icon,
          contentDescription = null,
          modifier = Modifier.size(TAB_ICON_SIZE),
      )
    }
    Text(text = tab.name, style = MaterialTheme.typography.labelMedium)
  }
}
