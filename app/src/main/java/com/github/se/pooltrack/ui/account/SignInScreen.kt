package com.github.se.pooltrack.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import kotlinx.coroutines.launch

object SignInScreenTestTags {
  const val SIGN_IN_BUTTON = "SignInScreenSignInButton"
}

/** The diameter of the round mark above the title (`Mark` in the Figma frame). */
private val MarkSize = 96.dp

/** The size of the person icon inside the mark. */
private val MarkIconSize = 44.dp

/** The blur of the halo under the Sign in button (`color/glow/fab`, 6 down, 9 blur). */
private val ButtonGlowElevation = 9.dp

/**
 * The two soft glows behind the page, drawn at the positions of the Figma frame (360 x 800 dp): a
 * 460 dp one centred at the top right and a 380 dp one at the left, under the middle.
 */
private fun Modifier.pageGlows(first: Color, second: Color): Modifier = drawBehind {
  fun glow(color: Color, centerX: Float, centerY: Float, radius: Float) =
      drawCircle(
          brush =
              Brush.radialGradient(
                  listOf(color, color.copy(alpha = 0f)),
                  center = Offset(centerX.dp.toPx(), centerY.dp.toPx()),
                  radius = radius.dp.toPx(),
              ),
          radius = radius.dp.toPx(),
          center = Offset(centerX.dp.toPx(), centerY.dp.toPx()),
      )
  glow(first, centerX = 320f, centerY = 0f, radius = 230f)
  glow(second, centerX = -40f, centerY = 450f, radius = 190f)
}

/**
 * Shown instead of the rest of the app whenever there's no signed-in Google account - PoolTrack
 * requires one, since subscriptions and entries are backed up to it. `PoolTrackApp` in
 * `MainActivity.kt` is what decides whether to show this or the real app. Mirrors the `Sign in` and
 * `Sign in - error` views of the `Account` frame of the v2 Figma file.
 */
@Composable
fun SignInScreen(viewModel: AccountViewModel = viewModel()) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val pool = MaterialTheme.poolColors
  val spacing = MaterialTheme.spacing

  Scaffold(
      modifier =
          Modifier.background(MaterialTheme.colorScheme.background)
              .pageGlows(pool.glowA, pool.glowB),
      containerColor = Color.Transparent,
      snackbarHost = {
        SnackbarHost(
            snackbarHostState,
            modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.lg),
        ) { data ->
          PoolSnackbar(message = data.visuals.message)
        }
      },
  ) { paddingValues ->
    Column(
        modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.xl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(spacing.lg),
          horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
            modifier = Modifier.size(MarkSize),
            shape = PillShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                modifier = Modifier.size(MarkIconSize),
                tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
              text = "Sign in to continue",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
          )
          Text(
              text = "PoolTrack backs up your subscriptions and entries to your Google account.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
          )
        }
      }
      PoolButton(
          text = "Sign in with Google",
          onClick = {
            viewModel.onSignInClick(context) { message ->
              coroutineScope.launch { snackbarHostState.showSnackbar(message) }
            }
          },
          modifier =
              Modifier.fillMaxWidth()
                  .shadow(
                      elevation = ButtonGlowElevation,
                      shape = PillShape,
                      ambientColor = pool.glowFab,
                      spotColor = pool.glowFab,
                  )
                  .testTag(SignInScreenTestTags.SIGN_IN_BUTTON),
      )
      AppVersionText(modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
  }
}
