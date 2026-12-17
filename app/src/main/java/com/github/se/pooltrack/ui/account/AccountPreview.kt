package com.github.se.pooltrack.ui.account

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.se.pooltrack.model.auth.AuthRepository
import com.github.se.pooltrack.model.auth.AuthUser
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.spacing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** A signed-out repository for the previews: nobody is signed in and signing in always fails. */
internal object PreviewAuthRepository : AuthRepository {
  override fun getCurrentUser(): Flow<AuthUser?> = flowOf(null)

  override suspend fun signInWithGoogle(context: Context): Result<AuthUser> =
      Result.failure(IllegalStateException("Sign-in failed"))

  override fun signOut() = Unit
}

private val PreviewUser = AuthUser("uid", displayName = "Sami", email = null, isAnonymous = false)

/** A view model on the signed-out [PreviewAuthRepository], made outside of the composition. */
private fun previewViewModel() = AccountViewModel(PreviewAuthRepository)

private const val PreviewDevice = "id:medium_phone"

@Composable
private fun SignInPreview(darkTheme: Boolean, withError: Boolean) {
  PoolTrackTheme(darkTheme = darkTheme) {
    Box {
      SignInScreen(viewModel = previewViewModel())
      if (withError) {
        PoolSnackbar(
            message = "Sign-in failed",
            modifier = Modifier.align(Alignment.BottomCenter).padding(MaterialTheme.spacing.lg),
        )
      }
    }
  }
}

@Preview(name = "Sign in - Light", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun SignInLightPreview() = SignInPreview(darkTheme = false, withError = false)

@Preview(name = "Sign in - Dark", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun SignInDarkPreview() = SignInPreview(darkTheme = true, withError = false)

@Preview(name = "Sign in error - Light", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun SignInErrorLightPreview() = SignInPreview(darkTheme = false, withError = true)

@Preview(name = "Sign in error - Dark", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun SignInErrorDarkPreview() = SignInPreview(darkTheme = true, withError = true)

@Preview(name = "Account dialog - Light", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun AccountDialogLightPreview() {
  PoolTrackTheme(darkTheme = false) { AccountDialog(PreviewUser, onDismiss = {}, onSignOut = {}) }
}

@Preview(name = "Account dialog - Dark", device = PreviewDevice, showSystemUi = true)
@Composable
internal fun AccountDialogDarkPreview() {
  PoolTrackTheme(darkTheme = true) { AccountDialog(PreviewUser, onDismiss = {}, onSignOut = {}) }
}
