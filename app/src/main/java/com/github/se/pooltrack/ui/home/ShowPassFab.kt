package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.home.pass.PassFab
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.theme.PoolDimens
import java.time.Duration

/**
 * The gold "Show pass" button, absent while loading, without a pass or once it expired. While a
 * [cooldown] runs it looks locked but stays clickable, so that [onLocked] can explain why instead
 * of silently doing nothing.
 */
@Composable
internal fun ShowPassFab(
    state: HomeUiState,
    cooldown: Duration?,
    onLocked: (Duration) -> Unit,
    onShowPass: () -> Unit,
) {
  if (state.isLoading || state.pass?.isExpired != false) return
  PassFab(
      locked = cooldown != null,
      onClick = { if (cooldown != null) onLocked(cooldown) else onShowPass() },
      modifier =
          Modifier.padding(bottom = PoolDimens.FabLift)
              .testTag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB),
  )
}
