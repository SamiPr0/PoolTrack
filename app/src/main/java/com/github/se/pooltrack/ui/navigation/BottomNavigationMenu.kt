package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.github.se.pooltrack.ui.components.RubberDuck
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.icons.TabIcons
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
internal const val INACTIVE_TAB_ALPHA = 0.72f

/** The height of the water, above the system navigation bar. A large font makes it taller. */
private val BAR_HEIGHT = 72.dp

/**
 * From each side of the water to the centre of the outer tab, so the tabs sit towards the middle.
 */
private val TAB_CENTRE_INSET = 73.dp

/** A narrow bar keeps that inset to at most its width divided by this, to leave the labels room. */
private const val NARROW_INSET_DIVISOR = 4

private val TAB_TOP = 10.dp
private val TAB_ICON_SLOT_HEIGHT = 30.dp
private val TAB_ICON_SIZE = 22.dp
private val TAB_LABEL_GAP = 2.dp

/** The smallest a label shrinks to when its tab is too narrow for it. */
private val TAB_LABEL_MIN_SIZE = 6.sp

/** The rounded top corners of the water. */
private val BAR_CORNER_RADIUS = 28.dp

/** Where the duck floats, from the top-left corner of the water (the Figma frame). */
private val DuckStart = 109.dp
private val DuckTop = (-18).dp

/**
 * The bottom bar shared by every top-level screen, letting the user switch between them directly.
 * It is a body of water with rounded top corners and never hides, however the screen scrolls: it is
 * always the screen's `bottomBar`. The water gets darker the deeper it is ([depth]), and never red.
 * Below the surface a pool tile sign says how deep the water is and bubbles rise in it. At
 * [WaterDepth.Abyss] a rubber duck floats on the surface, half above the bar; it is decorative.
 */
@Composable
fun BottomNavigationMenu(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier = Modifier,
    depth: WaterDepth = WaterDepth.Surface,
) {
  val pool = MaterialTheme.poolColors
  val bubble = pool.onWater.copy(alpha = bubbleAlpha(depth))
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
      BoxWithConstraints(
          modifier = Modifier.drawBehind { drawBubbles(bubble) }.navigationBarsPadding()
      ) {
        // As wide as the tabs can be without touching, so the labels have room to grow.
        val inset = min(TAB_CENTRE_INSET, maxWidth / NARROW_INSET_DIVISOR)
        val tabWidth = min(maxWidth / 2 - inset, inset * 2)
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = BAR_HEIGHT)
                    .padding(horizontal = inset - tabWidth / 2)
                    .padding(top = TAB_TOP),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          bottomBarTabs.forEach { tab ->
            TabItem(tab, selected = tab == selectedTab, onTabSelected, Modifier.width(tabWidth))
          }
        }
      }
    }
    if (depth != WaterDepth.Surface) DepthSign(depth)
    if (depth == WaterDepth.Abyss) {
      RubberDuck(
          modifier = Modifier.offset(DuckStart, DuckTop).testTag(NavigationTestTags.BOTTOM_BAR_DUCK)
      )
    }
  }
}

@Composable
private fun TabItem(
    tab: Tab,
    selected: Boolean,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier,
) {
  val labelStyle = MaterialTheme.typography.labelMedium
  Column(
      modifier =
          modifier
              .testTag(tab.testTag)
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
    Text(
        text = tab.name,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.xxs),
        style = labelStyle,
        maxLines = 1,
        softWrap = false,
        autoSize =
            TextAutoSize.StepBased(
                minFontSize = TAB_LABEL_MIN_SIZE,
                maxFontSize = labelStyle.fontSize,
            ),
    )
  }
}
