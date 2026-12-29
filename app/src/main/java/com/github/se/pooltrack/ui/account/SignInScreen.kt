// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import kotlinx.coroutines.launch

object SignInScreenTestTags {
  const val SIGN_IN_BUTTON = "SignInScreenSignInButton"
}

/** The diameter of the round mark above the title (`Mark` in the Figma frame). */
private val MarkSize = 96.dp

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
  val spacing = MaterialTheme.spacing

  Scaffold(
      modifier = Modifier.background(MaterialTheme.colorScheme.background).poolGlows(),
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
        modifier =
            Modifier.fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.xl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      SignInHeader()
      PoolButton(
          text = "Sign in with Google",
          onClick = {
            viewModel.onSignInClick(context) { message ->
              coroutineScope.launch { snackbarHostState.showSnackbar(message) }
            }
          },
          modifier = Modifier.fillMaxWidth().testTag(SignInScreenTestTags.SIGN_IN_BUTTON),
      )
      AppVersionText(modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
  }
}

/** The mark over what signing in is for. */
@Composable
private fun SignInHeader() {
  val spacing = MaterialTheme.spacing
  Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(spacing.lg),
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    SignInMark()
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
}

@Composable
private fun SignInMark() {
  Surface(
      modifier = Modifier.size(MarkSize),
      shape = PillShape,
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = poolHairlineBorder(),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
          imageVector = Icons.Rounded.Person,
          contentDescription = null,
          modifier = Modifier.size(PoolDimens.IconButton),
          tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
