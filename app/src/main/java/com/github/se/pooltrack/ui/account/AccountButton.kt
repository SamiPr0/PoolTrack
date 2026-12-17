package com.github.se.pooltrack.ui.account

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.model.auth.AuthUser
import com.github.se.pooltrack.ui.components.PoolAvatar
import com.github.se.pooltrack.ui.theme.spacing

object AccountButtonTestTags {
  const val BUTTON = "AccountButtonButton"
  const val SIGN_OUT_DIALOG = "AccountButtonSignOutDialog"
  const val SIGN_OUT_BUTTON = "AccountButtonSignOutButton"
}

/**
 * The letter shown in the profile avatar: the first of the [user]'s name, else of their email, or
 * "?" when there is neither (e.g. nobody is signed in).
 */
internal fun accountInitial(user: AuthUser?): String {
  val name = user?.displayName?.trim()?.takeIf { it.isNotEmpty() }
  val email = user?.email?.trim()?.takeIf { it.isNotEmpty() }
  return (name ?: email)?.first()?.uppercase() ?: "?"
}

/**
 * Home's account control, a round profile avatar showing who's signed in and, when tapped, offering
 * to sign out. Reaching Home at all already requires a real (non-anonymous) Google account - see
 * `PoolTrackApp` in `MainActivity.kt` - so the "not signed in" branch here is only a defensive
 * fallback, e.g. for the brief moment right after tapping sign-out. [onError] surfaces a failed
 * sign-in attempt from that fallback, e.g. as a Snackbar.
 */
@Composable
fun RowScope.AccountButton(onError: (String) -> Unit, viewModel: AccountViewModel = viewModel()) {
  val currentUser by viewModel.currentUser.collectAsState()
  val context = LocalContext.current
  var showAccountDialog by remember { mutableStateOf(false) }

  val user = currentUser
  val isRealAccount = user != null && !user.isAnonymous

  PoolAvatar(
      initial = accountInitial(user),
      onClick = {
        if (isRealAccount) showAccountDialog = true else viewModel.onSignInClick(context, onError)
      },
      modifier =
          Modifier.padding(end = MaterialTheme.spacing.sm).testTag(AccountButtonTestTags.BUTTON),
      description = if (isRealAccount) "Account" else "Sign in to back up your data",
  )

  if (showAccountDialog && user != null) {
    AccountDialog(
        user = user,
        onDismiss = { showAccountDialog = false },
        onSignOut = {
          viewModel.onSignOutClick()
          showAccountDialog = false
        },
    )
  }
}
